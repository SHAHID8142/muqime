package com.muqime.app.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muqime.app.core.audio.OfflineAudioManager
import com.muqime.app.core.audio.OfflineDownloadStatus
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeButtonContentPadding
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.banglaStyle

/**
 * Seamless open-canvas Offline Audio Library manager for Settings.
 * Zero enclosed cards or card-inside-card nesting; all copy uses Noto Serif Bengali >= 14sp.
 */
@Composable
fun OfflineAudioSettingsSection(
    wifiOnly: Boolean,
    onToggleWifiOnly: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = com.muqime.app.core.designsystem.LocalMuqimeStrings.current.lang == AppLanguage.BN
    val motionEnabled = MuqimeMotion.rememberEnabled()

    LaunchedEffect(context) {
        OfflineAudioManager.initializeObserver(context)
    }

    val snapshot by OfflineAudioManager.snapshot.collectAsState()
    var showPacks by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMobileDataConfirm by remember { mutableStateOf(false) }
    var showWifiRequiredPrompt by remember { mutableStateOf(false) }

    val readyText = if (isBn) {
        OfflineAudioManager.formatBnDigits(snapshot.readyCount)
    } else {
        snapshot.readyCount.toString()
    }
    val totalText = if (isBn) {
        OfflineAudioManager.formatBnDigits(snapshot.totalCount)
    } else {
        snapshot.totalCount.toString()
    }
    val remainingMbText = OfflineAudioManager.formatBytesAsMb(snapshot.remainingBytes, bn = isBn)
    val usedMbText = OfflineAudioManager.formatBytesAsMb(snapshot.usedDownloadBytes, bn = isBn)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = MuqimeMotion.duration(220, motionEnabled),
                    easing = MuqimeMotion.EmphasizedDecelerate,
                ),
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (isBn) "অফলাইন অডিও লাইব্রেরি" else "Offline Audio Library",
            style = banglaStyle(
                TextStyle(
                    color = palette.onSurface,
                    fontSize = theme.sp(18f),
                    fontWeight = FontWeight.Bold,
                ),
            ),
        )
        Text(
            text = if (isBn) {
                "একবার ডাউনলোড করে ইন্টারনেট ছাড়াই সব সূরা, দোয়া ও পাঠ শুনুন"
            } else {
                "Download once to listen to every Surah, Dua, and lesson offline"
            },
            style = banglaStyle(
                TextStyle(
                    color = palette.secondaryText,
                    fontSize = theme.sp(14f),
                    lineHeight = theme.sp(21f),
                ),
            ),
        )

        // Status & Progress Block (open on canvas)
        when {
            !snapshot.loaded -> {
                Text(
                    text = if (isBn) "অডিও লাইব্রেরি যাচাই হচ্ছে..." else "Checking audio library...",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                        ),
                    ),
                )
            }

            snapshot.status == OfflineDownloadStatus.DOWNLOADING ||
                snapshot.status == OfflineDownloadStatus.WAITING_FOR_WIFI -> {
                val totalDl = snapshot.activeProgressTotal.coerceAtLeast(1)
                val doneDl = snapshot.activeProgressDone.coerceIn(0, totalDl)
                val fraction = (doneDl.toFloat() / totalDl.toFloat()).coerceIn(0f, 1f)
                val pct = ((doneDl * 100) / totalDl).coerceIn(0, 100)

                val statusLabel = if (snapshot.status == OfflineDownloadStatus.WAITING_FOR_WIFI) {
                    if (isBn) {
                        "Wi-Fi সংযোগের অপেক্ষায় (${OfflineAudioManager.formatBnDigits(doneDl)}/${OfflineAudioManager.formatBnDigits(totalDl)})"
                    } else {
                        "Waiting for Wi-Fi ($doneDl/$totalDl)"
                    }
                } else {
                    if (isBn) {
                        "ডাউনলোড হচ্ছে... ${OfflineAudioManager.formatBnDigits(pct)}% (${OfflineAudioManager.formatBnDigits(doneDl)}/${OfflineAudioManager.formatBnDigits(totalDl)})"
                    } else {
                        "Downloading... $pct% ($doneDl/$totalDl)"
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = statusLabel,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(14.5f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = palette.primary,
                        trackColor = palette.track,
                    )
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            OfflineAudioManager.cancelDownload(context)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        contentPadding = MuqimeButtonContentPadding,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.hairline),
                    ) {
                        Text(
                            text = if (isBn) "বিরতি / বাতিল" else "Pause / Cancel",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.chromeSp(14.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                }
            }

            snapshot.isFullyDownloaded -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.brandPine,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isBn) {
                                    "সব অডিও অফলাইনে প্রস্তুত ($readyText / $totalText)"
                                } else {
                                    "All audio ready offline ($readyText / $totalText)"
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(15f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                            Text(
                                text = if (isBn) {
                                    "ব্যবহৃত স্পেস: $usedMbText MB"
                                } else {
                                    "Space used: $usedMbText MB"
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                    ),
                                ),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showDeleteConfirm = true
                            }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = palette.destructiveInk,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (isBn) "অফলাইন অডিও মুছুন" else "Delete downloaded audio",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.destructiveInk,
                                    fontSize = theme.sp(14.5f),
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                        )
                    }
                }
            }

            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isBn) {
                            "$readyText / ${totalText}টি অডিও অফলাইনে সংরক্ষিত"
                        } else {
                            "$readyText / $totalText audio files saved offline"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    Text(
                        text = if (isBn) {
                            "বাকি সাইজ: ~$remainingMbText MB"
                        } else {
                            "Remaining size: ~$remainingMbText MB"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                    )

                    val err = if (isBn) snapshot.errorBn else snapshot.errorEn
                    if (!err.isNullOrBlank()) {
                        Text(
                            text = err,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.destructiveInk,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.destructiveBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }

                    // Primary 1-Tap Vibrant Lime CTA (#A8EA3B + #0E291B dark ink)
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when {
                                !OfflineAudioManager.isNetworkAvailable(context) -> {
                                    OfflineAudioManager.startDownloadAll(context, wifiOnly = wifiOnly)
                                }
                                wifiOnly && !OfflineAudioManager.isUnmeteredConnection(context) -> {
                                    showWifiRequiredPrompt = true
                                }
                                !wifiOnly && OfflineAudioManager.isMeteredConnection(context) -> {
                                    showMobileDataConfirm = true
                                }
                                else -> {
                                    OfflineAudioManager.startDownloadAll(context, wifiOnly = wifiOnly)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        contentPadding = MuqimeButtonContentPadding,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        val btnText = if (snapshot.downloadableReadyCount > 0) {
                            if (isBn) "বাকি অডিও ডাউনলোড করুন" else "Resume Offline Download"
                        } else {
                            if (isBn) "সব অডিও ডাউনলোড করুন" else "Download All Audio"
                        }
                        Text(
                            text = btnText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onPrimary,
                                    fontSize = theme.chromeSp(15f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }

                    if (snapshot.usedDownloadBytes > 0L) {
                        Text(
                            text = if (isBn) {
                                "অফলাইন ফাইল মুছে জায়গা খালি করুন ($usedMbText MB)"
                            } else {
                                "Clear partial offline audio ($usedMbText MB)"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.destructiveInk,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button) { showDeleteConfirm = true }
                                .padding(vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Wi-Fi Only Switch Row (48dp touch target)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(role = Role.Switch) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleWifiOnly(!wifiOnly)
                }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = null,
                tint = palette.brandPine,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = if (isBn) "শুধুমাত্র Wi-Fi-তে ডাউনলোড" else "Download over Wi-Fi only",
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(15f),
                        fontWeight = FontWeight.Medium,
                    ),
                ),
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = wifiOnly,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleWifiOnly(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = palette.onPrimary,
                    checkedTrackColor = palette.primary,
                ),
            )
        }

        // Optional Expandable Pack Breakdown (open canvas, 48dp hit target)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showPacks = !showPacks
                }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (isBn) "প্যাক অনুযায়ী অডিও অবস্থা দেখুন" else "View pack breakdown",
                style = banglaStyle(
                    TextStyle(
                        color = palette.secondaryText,
                        fontSize = theme.sp(14f),
                        fontWeight = FontWeight.SemiBold,
                    ),
                ),
            )
            Icon(
                imageVector = if (showPacks) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = palette.mutedText,
            )
        }

        AnimatedVisibility(
            visible = showPacks,
            enter = expandVertically(
                animationSpec = tween(MuqimeMotion.duration(220, motionEnabled), easing = MuqimeMotion.EmphasizedDecelerate),
            ) + fadeIn(tween(MuqimeMotion.duration(180, motionEnabled))),
            exit = shrinkVertically(
                animationSpec = tween(MuqimeMotion.duration(180, motionEnabled), easing = MuqimeMotion.EmphasizedAccelerate),
            ) + fadeOut(tween(MuqimeMotion.duration(140, motionEnabled))),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                snapshot.packSummaries.forEach { pack ->
                    val rStr = if (isBn) OfflineAudioManager.formatBnDigits(pack.readyCount) else pack.readyCount.toString()
                    val tStr = if (isBn) OfflineAudioManager.formatBnDigits(pack.totalCount) else pack.totalCount.toString()
                    val mbStr = OfflineAudioManager.formatBytesAsMb(pack.totalBytes, bn = isBn)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = if (isBn) pack.titleBn else pack.titleEn,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(14.5f),
                                        fontWeight = FontWeight.Medium,
                                    ),
                                ),
                            )
                            Text(
                                text = if (pack.isBundled) {
                                    if (isBn) "অ্যাপে বিল্ট-ইন প্রস্তুত · $mbStr MB" else "Built-in offline · $mbStr MB"
                                } else {
                                    if (isBn) "মোট সাইজ ~$mbStr MB" else "Total size ~$mbStr MB"
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                    ),
                                ),
                            )
                        }
                        Text(
                            text = if (isBn) "${rStr}/${tStr}টি" else "$rStr/$tStr",
                            style = banglaStyle(
                                TextStyle(
                                    color = if (pack.readyCount >= pack.totalCount) palette.brandPine else palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    text = if (isBn) "অফলাইন অডিও মুছবেন?" else "Delete offline audio?",
                    style = banglaStyle(TextStyle(fontWeight = FontWeight.Bold, fontSize = theme.sp(17f))),
                )
            },
            text = {
                Text(
                    text = if (isBn) {
                        "ডাউনলোড করা সূরা অডিও ($usedMbText MB) মুছে ফেলা হবে। বিল্ট-ইন দোয়া ও পাঠ অডিও অক্ষত থাকবে।"
                    } else {
                        "Downloaded Surah audio ($usedMbText MB) will be removed. Built-in lesson and Dua audio stays offline."
                    },
                    style = banglaStyle(TextStyle(fontSize = theme.sp(14.5f), lineHeight = theme.sp(22f))),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        OfflineAudioManager.deleteAllDownloaded(context)
                    },
                ) {
                    Text(
                        text = if (isBn) "মুছে ফেলুন" else "Delete",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.destructiveInk,
                                fontSize = theme.chromeSp(14.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(
                        text = if (isBn) "বাতিল" else "Cancel",
                        style = banglaStyle(TextStyle(fontSize = theme.chromeSp(14.5f))),
                    )
                }
            },
        )
    }

    if (showMobileDataConfirm) {
        AlertDialog(
            onDismissRequest = { showMobileDataConfirm = false },
            title = {
                Text(
                    text = if (isBn) "মোবাইল ডেটায় ডাউনলোড করবেন?" else "Download using mobile data?",
                    style = banglaStyle(TextStyle(fontWeight = FontWeight.Bold, fontSize = theme.sp(17f))),
                )
            },
            text = {
                Text(
                    text = if (isBn) {
                        "বাকি অডিও ডাউনলোডে প্রায় $remainingMbText MB মোবাইল ডেটা ব্যয় হবে। শুরু করবেন?"
                    } else {
                        "Downloading remaining audio will use ~$remainingMbText MB of mobile data. Proceed?"
                    },
                    style = banglaStyle(TextStyle(fontSize = theme.sp(14.5f), lineHeight = theme.sp(22f))),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMobileDataConfirm = false
                        OfflineAudioManager.startDownloadAll(context, wifiOnly = false)
                    },
                ) {
                    Text(
                        text = if (isBn) "ডাউনলোড করুন" else "Download",
                        style = banglaStyle(
                            TextStyle(
                                fontSize = theme.chromeSp(14.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showMobileDataConfirm = false }) {
                    Text(
                        text = if (isBn) "না" else "Cancel",
                        style = banglaStyle(TextStyle(fontSize = theme.chromeSp(14.5f))),
                    )
                }
            },
        )
    }

    if (showWifiRequiredPrompt) {
        AlertDialog(
            onDismissRequest = { showWifiRequiredPrompt = false },
            title = {
                Text(
                    text = if (isBn) "এখন Wi-Fi সংযোগ নেই" else "No Wi-Fi connected",
                    style = banglaStyle(TextStyle(fontWeight = FontWeight.Bold, fontSize = theme.sp(17f))),
                )
            },
            text = {
                Text(
                    text = if (isBn) {
                        "‘শুধুমাত্র Wi-Fi-তে ডাউনলোড’ চালু আছে। Wi-Fi পেলে স্বয়ংক্রিয়ভাবে শুরু হবে, অথবা মোবাইল ডেটা (~$remainingMbText MB) দিয়ে এখনই নামাতে পারেন।"
                    } else {
                        "Wi-Fi only is enabled. Wait for Wi-Fi automatically or download now over mobile data (~$remainingMbText MB)."
                    },
                    style = banglaStyle(TextStyle(fontSize = theme.sp(14.5f), lineHeight = theme.sp(22f))),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWifiRequiredPrompt = false
                        onToggleWifiOnly(false)
                        OfflineAudioManager.startDownloadAll(context, wifiOnly = false)
                    },
                ) {
                    Text(
                        text = if (isBn) "মোবাইল ডেটায় নামান" else "Use mobile data",
                        style = banglaStyle(
                            TextStyle(
                                fontSize = theme.chromeSp(14f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showWifiRequiredPrompt = false
                        OfflineAudioManager.startDownloadAll(context, wifiOnly = true)
                    },
                ) {
                    Text(
                        text = if (isBn) "Wi-Fi-এর অপেক্ষা" else "Wait for Wi-Fi",
                        style = banglaStyle(TextStyle(fontSize = theme.chromeSp(14f))),
                    )
                }
            },
        )
    }
}
