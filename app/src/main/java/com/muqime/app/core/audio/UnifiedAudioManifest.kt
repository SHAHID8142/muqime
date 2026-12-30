package com.muqime.app.core.audio

import android.content.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class AudioPackId {
    WUDU_SALAH_ESSENTIALS,
    DUA_LIBRARY,
    SURAH_LIBRARY,
}

enum class AudioStorageKind {
    BUNDLED_ASSET,
    REMOTE_CACHEABLE,
}

data class AudioManifestItem(
    val id: String,
    val packId: AudioPackId,
    val storageKind: AudioStorageKind,
    val titleBn: String,
    val titleEn: String,
    val assetPath: String? = null,
    val remoteUrl: String? = null,
    val localRelativePath: String,
    val globalAyahNumber: Int = 0,
    val expectedSizeBytes: Long,
)

data class AudioPackSummary(
    val packId: AudioPackId,
    val titleBn: String,
    val titleEn: String,
    val totalCount: Int,
    val readyCount: Int,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val isBundled: Boolean,
)

/**
 * Single typed registry of every playable audio clip in MUQIME across Wudu/Salah lessons,
 * Dua Library, and Surah Library. Lives in core/audio so feature/settings and feature/learn
 * stay cleanly decoupled without sibling-package imports.
 */
object UnifiedAudioManifest {
    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cachedItems: List<AudioManifestItem>? = null

    /**
     * Exact byte sizes verified against cdn.islamic.network/quran/audio/64/ar.husary/<gn>.mp3
     * for all 56 Quranic ayahs currently in the curriculum.
     */
    val VERIFIED_SURAH_MP3_BYTES: Map<Int, Long> = mapOf(
        1 to 42417L, 2 to 51404L, 3 to 37193L, 4 to 38238L,
        5 to 56001L, 6 to 44090L, 7 to 120786L, 262 to 487130L,
        6189 to 83793L, 6190 to 68747L, 6191 to 75852L, 6192 to 79823L,
        6193 to 69165L, 6194 to 47851L, 6195 to 88601L, 6196 to 71256L,
        6197 to 118276L, 6198 to 67287L, 6199 to 65824L, 6200 to 72303L,
        6201 to 50987L, 6202 to 83587L, 6203 to 64152L, 6204 to 55375L,
        6205 to 72721L, 6206 to 47435L, 6207 to 63944L, 6208 to 78784L,
        6209 to 62066L, 6210 to 86307L, 6211 to 71679L, 6212 to 83172L,
        6213 to 57678L, 6214 to 75226L, 6215 to 104274L, 6216 to 129770L,
        6217 to 78154L, 6218 to 82750L, 6219 to 63734L, 6220 to 61017L,
        6221 to 65614L, 6222 to 47853L, 6223 to 41584L, 6224 to 48689L,
        6225 to 66243L, 6226 to 51613L, 6227 to 44925L, 6228 to 62479L,
        6229 to 75018L, 6230 to 63316L, 6231 to 64568L, 6232 to 38865L,
        6233 to 40955L, 6234 to 76690L, 6235 to 85048L, 6236 to 69166L,
    )

    private const val FALLBACK_MP3_BYTES = 72_000L
    private const val FALLBACK_ASSET_BYTES = 145_000L

    @Serializable
    private data class RawCurriculum(val units: List<RawUnit> = emptyList())

    @Serializable
    private data class RawUnit(val lessons: List<RawLesson> = emptyList())

    @Serializable
    private data class RawLesson(val steps: List<RawStep> = emptyList())

    @Serializable
    private data class RawStep(
        @SerialName("heading_bn") val headingBn: String = "",
        @SerialName("heading_en") val headingEn: String = "",
        val ayahs: List<RawAyah> = emptyList(),
        val duas: List<RawDua> = emptyList(),
        @SerialName("inline_phrases") val inlinePhrases: List<RawPhrase> = emptyList(),
    )

    @Serializable
    private data class RawAyah(
        val number: Int = 0,
        @SerialName("global_number") val globalNumber: Int = 0,
        @SerialName("audio_url") val audioUrl: String? = null,
    )

    @Serializable
    private data class RawDua(
        val id: String = "",
        @SerialName("label_bn") val labelBn: String = "",
        @SerialName("label_en") val labelEn: String = "",
        @SerialName("audio_asset") val audioAsset: String? = null,
    )

    @Serializable
    private data class RawPhrase(
        val id: String = "",
        @SerialName("label_bn") val labelBn: String = "",
        @SerialName("label_en") val labelEn: String = "",
        @SerialName("audio_asset") val audioAsset: String? = null,
    )

    @Serializable
    private data class RawDailyDuaTreasury(val duas: List<RawDailyDua> = emptyList())

    @Serializable
    private data class RawDailyDua(
        val id: String = "",
        @SerialName("title_bn") val titleBn: String = "",
        @SerialName("title_en") val titleEn: String = "",
        @SerialName("audio_asset") val audioAsset: String? = null,
        @SerialName("remote_audio_url") val remoteAudioUrl: String? = null,
    )

    fun loadFromContext(context: Context): List<AudioManifestItem> {
        cachedItems?.let { return it }
        val appContext = context.applicationContext
        val raw = appContext.assets.open("content/salah/lessons.json")
            .bufferedReader()
            .use { it.readText() }
        val dailyRaw = runCatching {
            appContext.assets.open("content/duas/daily_duas.json")
                .bufferedReader()
                .use { it.readText() }
        }.getOrNull()
        val sizeProvider: (String) -> Long = { assetPath ->
            runCatching {
                appContext.assets.openFd(assetPath).use { afd -> afd.length }
            }.getOrElse {
                runCatching {
                    appContext.assets.open(assetPath).use { it.available().toLong() }
                }.getOrDefault(FALLBACK_ASSET_BYTES)
            }.coerceAtLeast(1024L)
        }
        val built = parseFromJson(raw, sizeProvider, dailyRaw)
        cachedItems = built
        return built
    }

    fun parseFromJson(
        rawJson: String,
        assetSizeProvider: (String) -> Long = { FALLBACK_ASSET_BYTES },
        dailyDuasJson: String? = null,
    ): List<AudioManifestItem> {
        val parsed = json.decodeFromString<RawCurriculum>(rawJson)
        val items = mutableListOf<AudioManifestItem>()
        val seenAssets = linkedSetOf<String>()
        val seenGlobals = linkedSetOf<Int>()

        // 1. Register standalone Dua Library tracks first so shared prayer duas fall cleanly under DUA_LIBRARY
        //    and lesson-exclusive phrases fall cleanly under WUDU_SALAH_ESSENTIALS without double counting.
        parsed.units.forEach { unit ->
            unit.lessons.forEach { lesson ->
                lesson.steps.forEach { step ->
                    step.duas.forEach { dua ->
                        val key = dua.audioAsset?.trim().orEmpty()
                        if (key.isNotEmpty() && seenAssets.add(key)) {
                            val assetPath = "audio/duas/$key.m4a"
                            items += AudioManifestItem(
                                id = "dua:$key",
                                packId = AudioPackId.DUA_LIBRARY,
                                storageKind = AudioStorageKind.BUNDLED_ASSET,
                                titleBn = dua.labelBn,
                                titleEn = dua.labelEn,
                                assetPath = assetPath,
                                localRelativePath = assetPath,
                                expectedSizeBytes = assetSizeProvider(assetPath),
                            )
                        }
                    }
                }
            }
        }

        // 1B. Register Daily Life Dua Treasury clips (bundled Phase 1 + downloadable Phase 2/3) under DUA_LIBRARY
        if (!dailyDuasJson.isNullOrBlank()) {
            runCatching { json.decodeFromString<RawDailyDuaTreasury>(dailyDuasJson) }.getOrNull()?.duas?.forEach { d ->
                val rel = d.audioAsset?.trim().orEmpty()
                val remote = d.remoteAudioUrl?.trim()
                if (rel.isNotEmpty() && rel.startsWith("daily_duas/") && seenAssets.add(rel)) {
                    val assetPath = "audio/$rel"
                    items += AudioManifestItem(
                        id = "daily_dua:${d.id}",
                        packId = AudioPackId.DUA_LIBRARY,
                        storageKind = AudioStorageKind.BUNDLED_ASSET,
                        titleBn = d.titleBn,
                        titleEn = d.titleEn,
                        assetPath = assetPath,
                        localRelativePath = assetPath,
                        expectedSizeBytes = assetSizeProvider(assetPath),
                    )
                } else if (OfflineAudioStorage.isAllowedRemoteUrl(remote) && seenAssets.add("remote:${d.id}")) {
                    items += AudioManifestItem(
                        id = "daily_dua_remote:${d.id}",
                        packId = AudioPackId.DUA_LIBRARY,
                        storageKind = AudioStorageKind.REMOTE_CACHEABLE,
                        titleBn = d.titleBn,
                        titleEn = d.titleEn,
                        remoteUrl = remote,
                        localRelativePath = OfflineAudioStorage.dailyDuaRelativePath(d.id),
                        expectedSizeBytes = 320_000L,
                    )
                }
            }
        }

        // 2. Register Wudu & Salah lesson-exclusive inline phrases
        parsed.units.forEach { unit ->
            unit.lessons.forEach { lesson ->
                lesson.steps.forEach { step ->
                    step.inlinePhrases.forEach { phrase ->
                        val key = phrase.audioAsset?.trim().orEmpty()
                        if (key.isNotEmpty() && seenAssets.add(key)) {
                            val assetPath = "audio/duas/$key.m4a"
                            items += AudioManifestItem(
                                id = "lesson:$key",
                                packId = AudioPackId.WUDU_SALAH_ESSENTIALS,
                                storageKind = AudioStorageKind.BUNDLED_ASSET,
                                titleBn = phrase.labelBn,
                                titleEn = phrase.labelEn,
                                assetPath = assetPath,
                                localRelativePath = assetPath,
                                expectedSizeBytes = assetSizeProvider(assetPath),
                            )
                        }
                    }
                }
            }
        }

        // 3. Register all Surah / Ayatul Kursi Quran recitations (downloadable & auto-cached)
        parsed.units.forEach { unit ->
            unit.lessons.forEach { lesson ->
                lesson.steps.forEach { step ->
                    val shortTitleBn = step.headingBn.substringBefore(" (").trim()
                    val shortTitleEn = step.headingEn.substringBefore(" (").trim()
                    step.ayahs.forEach { ayah ->
                        val url = ayah.audioUrl?.trim()
                        if (ayah.globalNumber in 1..6236 &&
                            OfflineAudioStorage.isAllowedRemoteUrl(url) &&
                            seenGlobals.add(ayah.globalNumber)
                        ) {
                            items += AudioManifestItem(
                                id = "surah:${ayah.globalNumber}",
                                packId = AudioPackId.SURAH_LIBRARY,
                                storageKind = AudioStorageKind.REMOTE_CACHEABLE,
                                titleBn = "$shortTitleBn · আয়াত ${ayah.number}",
                                titleEn = "$shortTitleEn · Ayah ${ayah.number}",
                                remoteUrl = url,
                                localRelativePath = OfflineAudioStorage.surahRelativePath(ayah.globalNumber),
                                globalAyahNumber = ayah.globalNumber,
                                expectedSizeBytes = VERIFIED_SURAH_MP3_BYTES[ayah.globalNumber] ?: FALLBACK_MP3_BYTES,
                            )
                        }
                    }
                }
            }
        }

        return items
    }
}
