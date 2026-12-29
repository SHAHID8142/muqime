package com.muqime.app.feature.prayertimes

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeButtonContentPadding
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.model.BangladeshCities
import com.muqime.app.core.model.CityPreset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    currentCity: CityPreset,
    onSelectCity: (CityPreset) -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var detectingGps by remember { mutableStateOf(false) }
    var gpsError by remember { mutableStateOf<String?>(null) }

    fun detectUsingNativeGps() {
        detectingGps = true
        gpsError = null
        val loc = readBestLastKnownLocation(context)
        detectingGps = false
        if (loc != null) {
            val nearest = BangladeshCities.nearestTo(loc.latitude, loc.longitude)
            onSelectCity(nearest)
            onDismiss()
        } else {
            gpsError = strings.gpsNotFound
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            detectUsingNativeGps()
        } else {
            gpsError = strings.gpsPermissionDenied
        }
    }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            BangladeshCities.all
        } else {
            BangladeshCities.all.filter {
                it.nameBn.lowercase().contains(q) ||
                    it.divisionBn.lowercase().contains(q) ||
                    it.id.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        contentColor = palette.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = MuqimeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val countText = if (strings.lang == AppLanguage.BN) {
                    "${toBanglaDigits(BangladeshCities.all.size)} জেলা"
                } else {
                    "${BangladeshCities.all.size}"
                }
                Text(
                    text = "${strings.selectDistrictTitle} ($countText)",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(18f),
                            fontWeight = FontWeight.Bold,
                        )
                    ),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            // Native Android GPS Auto-Detect Button
            OutlinedButton(
                enabled = !detectingGps,
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        detectUsingNativeGps()
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                shape = RoundedCornerShape(MuqimeRadius.row),
                contentPadding = MuqimeButtonContentPadding,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                if (detectingGps) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.gpsDetectBtn,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = banglaStyle(
                        TextStyle(
                            fontSize = theme.chromeSp(14.5f),
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }

            gpsError?.let { err ->
                Text(
                    text = err,
                    style = banglaStyle(TextStyle(color = palette.destructiveInk, fontSize = theme.sp(14f))),
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchDistrictPlaceholder, fontSize = theme.sp(14f)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(MuqimeRadius.row),
                modifier = Modifier.fillMaxWidth(),
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(filtered, key = { it.id }) { city ->
                    val selected = city.id == currentCity.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectCity(city)
                                onDismiss()
                            }
                            .padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            val cityDisplay = if (strings.lang == AppLanguage.BN) {
                                city.nameBn
                            } else {
                                city.id.replace("_", " ").replaceFirstChar { it.uppercase() }
                            }
                            Text(
                                text = cityDisplay,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(16f),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                ),
                            )
                            Text(
                                text = city.divisionBn,
                                style = banglaStyle(
                                    TextStyle(color = palette.mutedText, fontSize = theme.sp(14f))
                                ),
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "নির্বাচিত",
                                tint = palette.brandPine,
                            )
                        }
                    }
                    HorizontalDivider(color = palette.hairline)
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun readBestLastKnownLocation(context: android.content.Context): Location? {
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    val providers = lm.getProviders(true)
    var best: Location? = null
    for (provider in providers) {
        val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
        if (best == null || loc.accuracy < best.accuracy) {
            best = loc
        }
    }
    return best
}
