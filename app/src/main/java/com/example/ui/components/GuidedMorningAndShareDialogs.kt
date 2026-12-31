package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.WorshipPlayerState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.share.VerseCardStyle
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily

/**
 * Persistent compact audio bar shown above the bottom navigation bar across all tabs
 * (except Music) whenever worship music or Christian radio is playing or buffering.
 */
@Composable
fun GlobalMiniPlayerBar(
    playerState: WorshipPlayerState,
    onOpenMusicTab: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenMusicTab)
            .testTag("global_mini_player"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, tokens.sacredGold.copy(alpha = 0.40f)),
        shadowElevation = if (tokens.isFlat) 0.dp else 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tokens.sacredGold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                if (playerState.isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = tokens.sacredGold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = tokens.sacredGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playerState.currentTitle.ifBlank { s.musicDefaultTitle },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when {
                        playerState.isBuffering -> s.worshipBufferingStatus
                        playerState.currentSubtitle.isNotBlank() -> playerState.currentSubtitle
                        else -> s.worshipPlayingStatus
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.testTag("mini_player_toggle_btn")
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "Пауза" else "Воспроизвести",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onStop,
                modifier = Modifier.testTag("mini_player_stop_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = s.actionStop,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Calm 4-step "Quiet Morning" guided routine:
 * 1. Background music / favorite radio
 * 2. Scripture verse of the day
 * 3. Personal morning prayer
 * 4. Mark morning complete
 */
@Composable
fun GuidedMorningDialog(
    verseTitle: String,
    verseRef: String,
    verseText: String,
    prayerText: String,
    isAlreadyCompleted: Boolean,
    onPlayOfflinePad: () -> Unit,
    onPlayFavoriteRadio: () -> Unit,
    onOpenInBible: () -> Unit,
    onCompleteMorning: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val isUk = s.langCode == "uk"
    var step by remember { mutableIntStateOf(0) } // 0..3
    val totalSteps = 4

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("guided_morning_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.2.dp, tokens.sacredGold.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = tokens.sacredGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isUk) "Тихий ранок • ${step + 1}/$totalSteps" else "Тихое утро • ${step + 1}/$totalSteps",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = tokens.sacredGold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = s.close)
                    }
                }

                LinearProgressIndicator(
                    progress = { (step + 1).toFloat() / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = tokens.sacredGold,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )

                when (step) {
                    0 -> {
                        Text(
                            text = if (isUk) "Крок 1: Спокійний фон" else "Шаг 1: Спокойный фон",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isUk) {
                                "Увімкніть тихий фон або улюблене радіо, щоб налаштуватися на зустріч із Богом."
                            } else {
                                "Включите тихий фон или любимое радио, чтобы спокойно настроиться на встречу с Богом."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SacredCompactButton(
                                text = s.worshipOfflinePadShort,
                                icon = Icons.Default.MusicNote,
                                style = CompactButtonStyle.PRIMARY,
                                fullWidthPill = true,
                                visualHeight = 36.dp,
                                onClick = onPlayOfflinePad,
                                testTag = "guided_play_pad_btn",
                                modifier = Modifier.weight(1f)
                            )
                            SacredCompactButton(
                                text = s.worshipRadioShort,
                                icon = Icons.Default.Radio,
                                style = CompactButtonStyle.OUTLINED,
                                fullWidthPill = true,
                                visualHeight = 36.dp,
                                onClick = onPlayFavoriteRadio,
                                testTag = "guided_play_radio_btn",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    1 -> {
                        Text(
                            text = verseTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.sacredGold
                        )
                        Text(
                            text = "«$verseText»",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = LoraFontFamily,
                                lineHeight = 25.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = verseRef,
                            style = MaterialTheme.typography.labelLarge.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = {
                            onDismiss()
                            onOpenInBible()
                        }) {
                            Text(s.openInBible)
                        }
                    }

                    2 -> {
                        Text(
                            text = if (isUk) "Крок 3: Ранкова молитва" else "Шаг 3: Утренняя молитва",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = prayerText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = LoraFontFamily,
                                lineHeight = 25.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    else -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = tokens.sacredGold
                            )
                            Text(
                                text = if (isUk) "Благословенного дня!" else "Благословенного дня!",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = LoraFontFamily),
                                color = tokens.sacredGold
                            )
                        }
                        Text(
                            text = if (isUk) {
                                "Позначте ранок, щоб зберегти вашу серію читання й молитви."
                            } else {
                                "Отметьте утро, чтобы сохранить вашу серию чтения и молитвы."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(onClick = { step-- }) {
                            Text(if (isUk) "Назад" else "Назад")
                        }
                    } else {
                        TextButton(onClick = onDismiss) {
                            Text(s.close)
                        }
                    }

                    if (step < totalSteps - 1) {
                        Button(
                            onClick = { step++ },
                            modifier = Modifier.testTag("guided_morning_next_btn")
                        ) {
                            Text(if (isUk) "Далі" else "Далее")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (!isAlreadyCompleted) onCompleteMorning()
                                onDismiss()
                            },
                            modifier = Modifier.testTag("guided_morning_finish_btn")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isAlreadyCompleted) {
                                    if (isUk) "Готово" else "Готово"
                                } else {
                                    if (isUk) "Позначити ранок" else "Отметить утро"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean chooser allowing users to share a Scripture verse either as a styled PNG postcard
 * (Dawn Gold or Sacred Night) or as plain text.
 */
@Composable
fun VerseShareStyleDialog(
    reference: String,
    onShareDawnCard: () -> Unit,
    onShareNightCard: () -> Unit,
    onSharePlainText: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isUk = s.langCode == "uk"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isUk) "Поділитися словом" else "Поделиться словом")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = reference,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = {
                        onDismiss()
                        onShareDawnCard()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("share_card_dawn_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isUk) "Листівка — Світанок" else "Открытка — Рассвет")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onShareNightCard()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("share_card_night_btn")
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isUk) "Листівка — Нічне небо" else "Открытка — Ночное небо")
                }
                TextButton(
                    onClick = {
                        onDismiss()
                        onSharePlainText()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("share_plain_text_btn")
                ) {
                    Text(if (isUk) "Просто текстом" else "Просто текстом")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}
