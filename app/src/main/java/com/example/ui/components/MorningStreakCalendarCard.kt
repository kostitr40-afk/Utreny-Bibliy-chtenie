package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.ChristianCalendarHelper
import com.example.data.calendar.ChristianFeastInfo
import com.example.data.calendar.DayStreakCell
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.contrastColorOn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MorningStreakCalendarCard(
    todayFeast: ChristianFeastInfo,
    currentStreak: Int,
    bestStreak: Int,
    last7Days: List<DayStreakCell>,
    completedDateKeys: Set<String>,
    isTodayCompleted: Boolean,
    onToggleTodayComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    var showCalendarDialog by remember { mutableStateOf(false) }

    val isUk = s.langCode == "uk"
    val buttonContainer by animateColorAsState(
        targetValue = if (isTodayCompleted) {
            tokens.sacredGold
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "checkin_bg"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isTodayCompleted) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "checkin_scale"
    )
    val localizedGreeting = todayFeast.localizedGreeting(isUk)
    val localizedInstruction = todayFeast.localizedInstruction(isUk)
    val localizedVerseRef = todayFeast.localizedVerseRef(isUk)

    SacredNeonCard(
        modifier = modifier,
        goldAccentBorder = todayFeast.isMajorFeast || todayFeast.isNewYear || isTodayCompleted,
        ornateCorners = false
    ) {
        // Compact Feast Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            (if (todayFeast.isMajorFeast || todayFeast.isNewYear) tokens.sacredGold else MaterialTheme.colorScheme.primary)
                                .copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (todayFeast.isNewYear) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = todayFeast.localizedTitle(isUk),
                            tint = tokens.sacredGold,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        SmallCrossGlyph(
                            color = if (todayFeast.isMajorFeast) tokens.sacredGold else MaterialTheme.colorScheme.primary,
                            size = 12.dp
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = todayFeast.localizedTitle(isUk),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 17.sp
                        ),
                        color = if (todayFeast.isMajorFeast || todayFeast.isNewYear) tokens.sacredGold else MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = todayFeast.localizedSubtitle(isUk),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = { showCalendarDialog = true },
                modifier = Modifier.testTag("open_christian_calendar_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = if (isUk) "Відкрити християнський календар" else "Открыть христианский календарь",
                    tint = tokens.sacredGold
                )
            }
        }

        if (localizedGreeting.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = tokens.sacredGold.copy(alpha = if (tokens.isDark) 0.12f else 0.10f),
                border = BorderStroke(1.dp, tokens.sacredGold.copy(alpha = 0.36f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = localizedGreeting,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = if (tokens.isDark) tokens.sacredGold else MaterialTheme.colorScheme.onSurface
                    )
                    if (localizedInstruction.isNotBlank()) {
                        Text(
                            text = localizedInstruction,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (localizedVerseRef.isNotBlank()) {
                        Text(
                            text = (if (isUk) "Слово на свято: " else "Слово на праздник: ") + localizedVerseRef,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Ultra-compact Streak & Record strip (leaves plenty of room for the calendar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StreakStatChip(
                icon = Icons.Default.LocalFireDepartment,
                label = s.streakLabel,
                value = "$currentStreak ${if (s.langCode == "uk") "дн." else "дн."}",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StreakStatChip(
                icon = Icons.Default.WorkspacePremium,
                label = s.recordLabel,
                value = "$bestStreak ${if (s.langCode == "uk") "дн." else "дн."}",
                accent = tokens.sacredGold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // 7-day interactive completion strip with clear, high-contrast date numbers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            last7Days.forEach { day ->
                val dotBg = when {
                    day.isCompleted -> tokens.sacredGold
                    day.isToday -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                }
                val dotBorder = when {
                    day.isToday -> if (tokens.isDark) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                    day.feast?.isMajorFeast == true -> tokens.sacredGold
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showCalendarDialog = true }
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(dotBg)
                            .border(
                                width = if (day.isToday || day.feast?.isMajorFeast == true) 1.5.dp else 1.dp,
                                color = dotBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = s.checkInDone,
                                tint = contrastColorOn(tokens.sacredGold),
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (day.isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                if (day.feast != null) tokens.sacredGold else Color.Transparent
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Action row: sleek Amen check-in + Calendar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SacredCompactButton(
                text = if (isTodayCompleted) s.checkInDone else s.checkInPending,
                icon = Icons.Default.Check,
                style = CompactButtonStyle.PRIMARY,
                accentColor = buttonContainer,
                fullWidthPill = true,
                visualHeight = 34.dp,
                onClick = onToggleTodayComplete,
                testTag = "morning_checkin_toggle_button",
                modifier = Modifier
                    .weight(1f)
                    .scale(badgeScale)
            )
            SacredCompactButton(
                text = s.calendarLabel,
                icon = Icons.Default.CalendarMonth,
                style = CompactButtonStyle.OUTLINED,
                visualHeight = 34.dp,
                onClick = { showCalendarDialog = true },
                testTag = "calendar_dialog_button"
            )
        }
    }

    if (showCalendarDialog) {
        ChristianCalendarMonthDialog(
            completedDateKeys = completedDateKeys,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            onDismiss = { showCalendarDialog = false }
        )
    }
}

@Composable
private fun StreakStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ChristianCalendarMonthDialog(
    completedDateKeys: Set<String>,
    currentStreak: Int,
    bestStreak: Int,
    onDismiss: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val initialCal = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedCell by remember { mutableStateOf<DayStreakCell?>(null) }

    val monthTitle = remember(displayedYear, displayedMonth, s.langCode) {
        val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        SimpleDateFormat("LLLL yyyy", Locale.forLanguageTag(s.langCode)).format(c.time)
            .replaceFirstChar { it.uppercaseChar() }
    }
    val cells = remember(displayedYear, displayedMonth, completedDateKeys) {
        ChristianCalendarHelper.buildMonthCells(displayedYear, displayedMonth, completedDateKeys)
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, tokens.sacredGold.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Month navigation header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        if (displayedMonth == 0) {
                            displayedMonth = 11
                            displayedYear--
                        } else {
                            displayedMonth--
                        }
                        selectedCell = null
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Предыдущий месяц")
                    }
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = LoraFontFamily),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    IconButton(onClick = {
                        if (displayedMonth == 11) {
                            displayedMonth = 0
                            displayedYear++
                        } else {
                            displayedMonth++
                        }
                        selectedCell = null
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Следующий месяц")
                    }
                }

                // Compact streak summary line
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StreakStatChip(
                        icon = Icons.Default.LocalFireDepartment,
                        label = s.streakLabel,
                        value = "$currentStreak дн.",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StreakStatChip(
                        icon = Icons.Default.WorkspacePremium,
                        label = s.recordLabel,
                        value = "$bestStreak дн.",
                        accent = tokens.sacredGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Weekday labels (Mon-Sun)
                val weekDays = if (s.langCode == "uk") {
                    listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд")
                } else {
                    listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekDays.forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Spacious month grid with guaranteed visible numbers
                val rows = cells.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            for (i in 0 until 7) {
                                val cell = week.getOrNull(i)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (cell != null) {
                                        val isSelected = selectedCell?.dateKey == cell.dateKey
                                        val bg = when {
                                            cell.isCompleted -> tokens.sacredGold
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                                            else -> Color.Transparent
                                        }
                                        val borderColor = when {
                                            cell.isToday -> MaterialTheme.colorScheme.primary
                                            isSelected -> tokens.sacredGold
                                            else -> Color.Transparent
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(bg)
                                                .border(
                                                    width = if (borderColor != Color.Transparent) 1.5.dp else 0.dp,
                                                    color = borderColor,
                                                    shape = CircleShape
                                                )
                                                .clickable { selectedCell = cell },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = cell.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (cell.isToday || cell.isCompleted) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = when {
                                                        cell.isCompleted -> contrastColorOn(tokens.sacredGold)
                                                        cell.feast?.isMajorFeast == true -> tokens.sacredGold
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    },
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    textAlign = TextAlign.Center
                                                )
                                                if (cell.feast != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (cell.isCompleted) contrastColorOn(tokens.sacredGold) else tokens.sacredGold
                                                            )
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

                // Selected day details with holiday greeting & instruction
                selectedCell?.let { cell ->
                    val isUkDialog = s.langCode == "uk"
                    val f = cell.feast
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (f?.isNewYear == true || f?.isMajorFeast == true) {
                            tokens.sacredGold.copy(alpha = if (tokens.isDark) 0.14f else 0.10f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = if (f?.isNewYear == true || f?.isMajorFeast == true) {
                            BorderStroke(1.dp, tokens.sacredGold.copy(alpha = 0.35f))
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = ChristianCalendarHelper.formatRussianDate(cell.dateKey) +
                                    if (cell.isCompleted) {
                                        if (isUkDialog) " • Ранок завершено" else " • Утро завершено"
                                    } else "",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (cell.isCompleted || f?.isMajorFeast == true) tokens.sacredGold else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = f?.let { "${it.localizedTitle(isUkDialog)}: ${it.localizedSubtitle(isUkDialog)}" }
                                    ?: if (isUkDialog) "Звичайний день ранкової молитви і читання Писання"
                                    else "Обычный день утренней молитвы и чтения Писания",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            f?.localizedGreeting(isUkDialog)?.takeIf { it.isNotBlank() }?.let { greet ->
                                Text(
                                    text = greet,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = LoraFontFamily),
                                    color = if (tokens.isDark) tokens.sacredGold else MaterialTheme.colorScheme.primary
                                )
                            }
                            f?.localizedInstruction(isUkDialog)?.takeIf { it.isNotBlank() }?.let { instr ->
                                Text(
                                    text = instr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Legend + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(tokens.sacredGold))
                            Spacer(Modifier.width(4.dp))
                            Text("Праздник / серия", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape))
                            Spacer(Modifier.width(4.dp))
                            Text("Сегодня", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Закрыть")
                    }
                }
            }
        }
    }
}
