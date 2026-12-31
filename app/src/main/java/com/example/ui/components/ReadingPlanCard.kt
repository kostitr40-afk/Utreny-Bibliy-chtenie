package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.ReadingPlanProgressEntity
import com.example.data.seed.ReadingPlanSpec
import com.example.data.seed.ReadingPlansCatalog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalSacredNeon

@Composable
fun ReadingPlanCard(
    allProgress: List<ReadingPlanProgressEntity>,
    bibleLanguage: String,
    onActivatePlan: (String) -> Unit,
    onToggleDayComplete: (planId: String, dayNumber: Int, totalDays: Int) -> Unit,
    onOpenPassage: (bookNumber: Int, chapter: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val uiLang = s.langCode
    var showPickerDialog by remember { mutableStateOf(false) }

    val activeProgress = remember(allProgress) {
        allProgress.firstOrNull { it.isActive }
    }
    val activePlan: ReadingPlanSpec = remember(activeProgress) {
        activeProgress?.let { ReadingPlansCatalog.planById(it.planId) }
            ?: ReadingPlansCatalog.allPlans.first()
    }
    val completedSet = remember(activeProgress) {
        activeProgress?.completedDaysSet() ?: emptySet()
    }
    val currentDayNumber = remember(activeProgress, activePlan) {
        (activeProgress?.currentDay ?: 1).coerceIn(1, activePlan.totalDays)
    }
    val currentDaySpec = remember(activePlan, currentDayNumber) {
        activePlan.days.firstOrNull { it.dayNumber == currentDayNumber } ?: activePlan.days.first()
    }
    val isDayDone = currentDayNumber in completedSet
    val progressFraction = (completedSet.size.toFloat() / activePlan.totalDays.toFloat()).coerceIn(0f, 1f)
    val allFinished = completedSet.size >= activePlan.totalDays

    SacredNeonCard(
        modifier = modifier.fillMaxWidth(),
        goldAccentBorder = true,
        ornateCorners = false
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = tokens.sacredGold,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activePlan.title(uiLang),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 18.sp
                        ),
                        color = tokens.sacredGold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${s.planDay} $currentDayNumber ${s.planOf} ${activePlan.totalDays} • ${completedSet.size}/${activePlan.totalDays} ${s.planDaysUnit}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            TextButton(
                onClick = { showPickerDialog = true },
                modifier = Modifier.testTag("reading_plan_change_button")
            ) {
                Text(
                    text = if (activeProgress == null) s.planChoose else s.planChange,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = if (allFinished) tokens.statusReady else tokens.sacredGold,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )

        Spacer(Modifier.height(10.dp))
        if (allFinished) {
            Text(
                text = s.planCompletedAll,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.statusReady
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(currentDaySpec.passages) { passage ->
                    FilterChip(
                        selected = false,
                        onClick = { onOpenPassage(passage.bookNumber, passage.startChapter) },
                        label = {
                            Text(
                                text = passage.formatLabel(bibleLanguage),
                                maxLines = 1
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val firstPassage = currentDaySpec.passages.firstOrNull()
            SacredCompactButton(
                text = s.planReadToday,
                icon = Icons.AutoMirrored.Filled.MenuBook,
                style = CompactButtonStyle.PRIMARY,
                enabled = firstPassage != null,
                fullWidthPill = true,
                visualHeight = 34.dp,
                onClick = {
                    if (firstPassage != null) {
                        onOpenPassage(firstPassage.bookNumber, firstPassage.startChapter)
                    }
                },
                testTag = "reading_plan_open_today_button",
                modifier = Modifier.weight(1f)
            )
            SacredCompactButton(
                text = if (isDayDone) s.planDone else s.planMarkDone,
                icon = if (isDayDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                style = if (isDayDone) CompactButtonStyle.TONAL else CompactButtonStyle.OUTLINED,
                accentColor = if (isDayDone) tokens.statusReady else null,
                fullWidthPill = true,
                visualHeight = 34.dp,
                onClick = {
                    onToggleDayComplete(activePlan.id, currentDayNumber, activePlan.totalDays)
                },
                testTag = "reading_plan_mark_done_button",
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showPickerDialog) {
        Dialog(
            onDismissRequest = { showPickerDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .fillMaxHeight(0.75f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.planChoose, style = MaterialTheme.typography.headlineSmall)
                        IconButton(onClick = { showPickerDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = s.planClose)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(ReadingPlansCatalog.allPlans, key = { it.id }) { plan ->
                            val prog = allProgress.firstOrNull { it.planId == plan.id }
                            val doneCount = prog?.completedDaysSet()?.size ?: 0
                            val isSelected = plan.id == activePlan.id
                            val pct = (doneCount.toFloat() / plan.totalDays.toFloat()).coerceIn(0f, 1f)

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .clickable {
                                        onActivatePlan(plan.id)
                                        showPickerDialog = false
                                    }
                                    .padding(14.dp),
                                color = androidx.compose.ui.graphics.Color.Transparent
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = plan.title(uiLang),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isSelected) tokens.sacredGold else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SacredPillBadge(
                                            text = "${plan.totalDays} ${s.planDaysUnit} • ${plan.approxChaptersPerDay}",
                                            accentColor = if (isSelected) tokens.sacredGold else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = plan.description(uiLang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (doneCount > 0) {
                                        Spacer(Modifier.height(8.dp))
                                        LinearProgressIndicator(
                                            progress = { pct },
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                                            color = tokens.statusReady,
                                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "$doneCount / ${plan.totalDays} ${s.planDaysUnit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.statusReady
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
