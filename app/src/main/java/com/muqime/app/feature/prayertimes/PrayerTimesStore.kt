package com.muqime.app.feature.prayertimes

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LearnerGender
import com.muqime.app.core.designsystem.TextSizeMode
import com.muqime.app.core.designsystem.ThemeMode
import com.muqime.app.core.model.BangladeshCities
import com.muqime.app.core.model.CityPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneId

private val Context.muqimeDataStore: DataStore<Preferences> by preferencesDataStore(name = "muqime_prefs")

@Serializable
private data class PersistedPrefs(
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val textSize: TextSizeMode = TextSizeMode.DEFAULT,
    val cityId: String = BangladeshCities.defaultCity.id,
    val calcMethod: CalcMethodId = CalcMethodId.KARACHI,
    val asrMadhab: AsrMadhabId = AsrMadhabId.HANAFI,
    val persistentNotificationEnabled: Boolean = true,
    val wifiOnlyAudioDownload: Boolean = true,
    val showSurahTransliteration: Boolean = true,
    val showComparativeIkhtilaf: Boolean = false,
    val learnerGender: LearnerGender = LearnerGender.MEN,
    val configs: Map<PrayerKey, PrayerAlarmConfig> = defaultPrayerConfigs(),
)

data class PrayerTimesUiState(
    val loaded: Boolean = false,
    val now: Instant = Instant.now(),
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val textSize: TextSizeMode = TextSizeMode.DEFAULT,
    val city: CityPreset = BangladeshCities.defaultCity,
    val calcMethod: CalcMethodId = CalcMethodId.KARACHI,
    val asrMadhab: AsrMadhabId = AsrMadhabId.HANAFI,
    val persistentNotificationEnabled: Boolean = true,
    val wifiOnlyAudioDownload: Boolean = true,
    val showSurahTransliteration: Boolean = true,
    val showComparativeIkhtilaf: Boolean = false,
    val learnerGender: LearnerGender = LearnerGender.MEN,
    val configs: Map<PrayerKey, PrayerAlarmConfig> = defaultPrayerConfigs(),
) {
    val schedule: DailyPrayerSchedule
        get() = PrayerCalculator.computeDay(
            city = city,
            date = now.atZone(ZoneId.systemDefault()).toLocalDate(),
            method = calcMethod,
            madhab = asrMadhab,
        )

    val nextSnapshot: NextPrayerSnapshot
        get() = PrayerCalculator.resolveNextPrayer(
            city = city,
            now = now,
            method = calcMethod,
            madhab = asrMadhab,
            configs = configs,
        )
}

class PrayerTimesStore(private val appContext: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(PrayerTimesUiState())
    val state: StateFlow<PrayerTimesUiState> = _state.asStateFlow()

    init {
        scope.launch {
            val prefs = appContext.muqimeDataStore.data.first()
            val decoded = decodePrefs(prefs[PREFS_JSON_KEY])
            applyPersisted(decoded, loaded = true)
            scheduleAlarms(decoded)
        }
        scope.launch {
            while (true) {
                delay(30_000L)
                val updated = _state.value.copy(now = Instant.now())
                _state.value = updated
                if (updated.loaded) {
                    PersistentPrayerNotification.updateOrCancel(
                        context = appContext,
                        enabled = updated.persistentNotificationEnabled,
                        city = updated.city,
                        method = updated.calcMethod,
                        madhab = updated.asrMadhab,
                        configs = updated.configs,
                        lang = updated.language,
                        now = updated.now,
                    )
                }
            }
        }
    }

    fun setLanguage(language: AppLanguage) = mutate { it.copy(language = language) }

    fun setThemeMode(mode: ThemeMode) = mutate { it.copy(themeMode = mode) }

    fun setTextSize(size: TextSizeMode) = mutate { it.copy(textSize = size) }

    fun setCity(city: CityPreset) = mutate { it.copy(cityId = city.id) }

    fun setCalcMethod(method: CalcMethodId) = mutate { it.copy(calcMethod = method) }

    fun setAsrMadhab(madhab: AsrMadhabId) = mutate { it.copy(asrMadhab = madhab) }

    fun setPersistentNotification(enabled: Boolean) = mutate {
        it.copy(persistentNotificationEnabled = enabled)
    }

    fun setWifiOnlyAudioDownload(wifiOnly: Boolean) = mutate {
        it.copy(wifiOnlyAudioDownload = wifiOnly)
    }

    fun setShowSurahTransliteration(show: Boolean) = mutate {
        it.copy(showSurahTransliteration = show)
    }

    fun setShowComparativeIkhtilaf(show: Boolean) = mutate {
        it.copy(showComparativeIkhtilaf = show)
    }

    fun setLearnerGender(gender: LearnerGender) = mutate {
        it.copy(learnerGender = gender)
    }

    fun savePrayerConfig(key: PrayerKey, config: PrayerAlarmConfig) = mutate { current ->
        val nextMap = current.configs.toMutableMap().apply { put(key, config) }
        current.copy(configs = nextMap)
    }

    fun resetPrayerConfig(key: PrayerKey) = mutate { current ->
        val defaults = defaultPrayerConfigs()
        val nextMap = current.configs.toMutableMap().apply {
            put(key, defaults[key] ?: PrayerAlarmConfig())
        }
        current.copy(configs = nextMap)
    }

    fun resetAll() = mutate { PersistedPrefs() }

    fun refreshOngoingNotificationNow() {
        val current = _state.value
        if (!current.loaded) return
        PersistentPrayerNotification.updateOrCancel(
            context = appContext,
            enabled = current.persistentNotificationEnabled,
            city = current.city,
            method = current.calcMethod,
            madhab = current.asrMadhab,
            configs = current.configs,
            lang = current.language,
            now = Instant.now(),
        )
    }

    private fun mutate(transform: (PersistedPrefs) -> PersistedPrefs) {
        val current = toPersisted(_state.value)
        val updated = transform(current)
        applyPersisted(updated, loaded = true)
        scope.launch(Dispatchers.IO) {
            appContext.muqimeDataStore.edit { prefs ->
                prefs[PREFS_JSON_KEY] = json.encodeToString(updated)
            }
            scheduleAlarms(updated)
        }
    }

    private fun applyPersisted(p: PersistedPrefs, loaded: Boolean) {
        _state.value = _state.value.copy(
            loaded = loaded,
            now = Instant.now(),
            language = p.language,
            themeMode = p.themeMode,
            textSize = p.textSize,
            city = BangladeshCities.findById(p.cityId),
            calcMethod = p.calcMethod,
            asrMadhab = p.asrMadhab,
            persistentNotificationEnabled = p.persistentNotificationEnabled,
            wifiOnlyAudioDownload = p.wifiOnlyAudioDownload,
            showSurahTransliteration = p.showSurahTransliteration,
            showComparativeIkhtilaf = p.showComparativeIkhtilaf,
            learnerGender = p.learnerGender,
            configs = defaultPrayerConfigs() + p.configs,
        )
    }

    private fun toPersisted(s: PrayerTimesUiState) = PersistedPrefs(
        language = s.language,
        themeMode = s.themeMode,
        textSize = s.textSize,
        cityId = s.city.id,
        calcMethod = s.calcMethod,
        asrMadhab = s.asrMadhab,
        persistentNotificationEnabled = s.persistentNotificationEnabled,
        wifiOnlyAudioDownload = s.wifiOnlyAudioDownload,
        showSurahTransliteration = s.showSurahTransliteration,
        showComparativeIkhtilaf = s.showComparativeIkhtilaf,
        learnerGender = s.learnerGender,
        configs = s.configs,
    )

    private fun scheduleAlarms(p: PersistedPrefs) {
        val resolvedCity = BangladeshCities.findById(p.cityId)
        val mergedConfigs = defaultPrayerConfigs() + p.configs
        PrayerAlarmScheduler.rescheduleAll(
            context = appContext,
            city = resolvedCity,
            method = p.calcMethod,
            madhab = p.asrMadhab,
            configs = mergedConfigs,
            lang = p.language,
        )
        PersistentPrayerNotification.updateOrCancel(
            context = appContext,
            enabled = p.persistentNotificationEnabled,
            city = resolvedCity,
            method = p.calcMethod,
            madhab = p.asrMadhab,
            configs = mergedConfigs,
            lang = p.language,
        )
    }

    companion object {
        private val PREFS_JSON_KEY = stringPreferencesKey("muqime_prefs_v1")
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        private fun decodePrefs(raw: String?): PersistedPrefs {
            if (raw.isNullOrBlank()) return PersistedPrefs()
            return runCatching { json.decodeFromString<PersistedPrefs>(raw) }
                .getOrElse { PersistedPrefs() }
        }

        suspend fun rescheduleFromDisk(context: Context) {
            val prefs = context.muqimeDataStore.data.first()
            val p = decodePrefs(prefs[PREFS_JSON_KEY])
            val resolvedCity = BangladeshCities.findById(p.cityId)
            val mergedConfigs = defaultPrayerConfigs() + p.configs
            PrayerAlarmScheduler.rescheduleAll(
                context = context,
                city = resolvedCity,
                method = p.calcMethod,
                madhab = p.asrMadhab,
                configs = mergedConfigs,
                lang = p.language,
            )
            PersistentPrayerNotification.updateOrCancel(
                context = context,
                enabled = p.persistentNotificationEnabled,
                city = resolvedCity,
                method = p.calcMethod,
                madhab = p.asrMadhab,
                configs = mergedConfigs,
                lang = p.language,
            )
        }
    }
}
