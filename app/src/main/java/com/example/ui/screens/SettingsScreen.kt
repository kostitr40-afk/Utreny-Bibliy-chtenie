package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import android.content.Intent
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.net.toUri
import com.example.data.update.AppUpdateChecker
import com.example.data.update.UpdateCheckResult
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import com.example.data.db.BibleTranslationEntity
import com.example.data.prefs.AccentColorPreset
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.BibleFontStyle
import com.example.data.prefs.BibleReadingMode
import com.example.data.prefs.MorningBlockConfig
import com.example.data.prefs.ThemeMode
import androidx.compose.foundation.layout.Box
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.CompactButtonStyle
import com.example.ui.components.SacredCompactButton
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.accentPresetSwatch
import com.example.ui.theme.contrastColorOn

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    translations: List<BibleTranslationEntity>,
    onSetUiLanguage: (String, Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentColorPreset: (AccentColorPreset) -> Unit,
    onSetNeonIntensity: (Float) -> Unit,
    onSetReadingNeonDimmer: (Float) -> Unit,
    onSetBibleFontStyle: (BibleFontStyle) -> Unit,
    onSetBibleFontSize: (Float) -> Unit,
    onSetBibleReadingMode: (BibleReadingMode) -> Unit,
    onActivateTranslation: (String) -> Unit,
    onDeleteTranslation: (String) -> Unit,
    onImportBibleUri: (Uri) -> Unit,
    onUpdateMorningBlocks: (List<MorningBlockConfig>) -> Unit,
    onExportBackupUri: (Uri) -> Unit = {},
    onImportBackupUri: (Uri) -> Unit = {},
    onResetSettings: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    var showImportGuide by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val resetLabel = if (s.langCode == "uk") "Скинути налаштування" else "Сбросить настройки"

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportBibleUri(uri) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportBackupUri(uri) }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportBackupUri(uri) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(s.settingsTitle, style = MaterialTheme.typography.displaySmall)
            Text(
                s.settingsSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // === App Menu Language (RU / UK) ===
        item {
            SacredNeonCard(goldAccentBorder = true) {
                Text(s.appLanguageTitle, style = MaterialTheme.typography.titleMedium, color = tokens.sacredGold)
                Spacer(Modifier.height(4.dp))
                Text(
                    s.appLanguageSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.uiLanguage == "ru",
                        onClick = { onSetUiLanguage("ru", true) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("ui_lang_ru_button")
                    ) { Text("Русский", maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.uiLanguage == "uk",
                        onClick = { onSetUiLanguage("uk", true) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("ui_lang_uk_button")
                    ) { Text("Українська", maxLines = 1) }
                }
            }
        }

        // === Ergonomic Color Schemes & Glow Controls ===
        item {
            ChristianCrossDivider(label = s.appearanceSection)
            Spacer(Modifier.height(8.dp))
            SacredNeonCard {
                val classicModes = setOf(ThemeMode.SYSTEM, ThemeMode.DARK, ThemeMode.LIGHT)
                var lastClassicThemeName by rememberSaveable { mutableStateOf(ThemeMode.DARK.name) }
                if (preferences.themeMode in classicModes) {
                    lastClassicThemeName = preferences.themeMode.name
                }
                val rollbackTarget = runCatching { ThemeMode.valueOf(lastClassicThemeName) }
                    .getOrDefault(ThemeMode.DARK)
                val isCustomized = preferences.themeMode !in classicModes || preferences.accentColorPreset != AccentColorPreset.DEFAULT

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.themeTitle, style = MaterialTheme.typography.titleMedium)
                    if (isCustomized) {
                        TextButton(
                            onClick = {
                                onSetThemeMode(rollbackTarget)
                                onSetAccentColorPreset(AccentColorPreset.DEFAULT)
                            },
                            modifier = Modifier.testTag("theme_rollback_button")
                        ) {
                            Text(
                                text = if (s.langCode == "uk") "Скинути" else "Сбросить",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.themeMode == ThemeMode.SYSTEM,
                        onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                        shape = SegmentedButtonDefaults.itemShape(0, 3)
                    ) { Text(s.themeSystem, maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.themeMode == ThemeMode.DARK,
                        onClick = { onSetThemeMode(ThemeMode.DARK) },
                        shape = SegmentedButtonDefaults.itemShape(1, 3)
                    ) { Text(s.themeDark, maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.themeMode == ThemeMode.LIGHT,
                        onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                        shape = SegmentedButtonDefaults.itemShape(2, 3)
                    ) { Text(s.themeLight, maxLines = 1) }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (s.langCode == "uk") "Колірна схема" else "Цветовая схема",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))

                val themeGrid = remember(s.langCode) {
                    listOf(
                        ThemeSwatchOption(
                            mode = ThemeMode.DAWN_GOLD,
                            title = if (s.langCode == "uk") "Тихий світанок" else "Тихий рассвет",
                            toneLabel = if (s.langCode == "uk") "Темна" else "Тёмная",
                            bg = Color(0xFF12100E),
                            card = Color(0xFF26201B),
                            primary = Color(0xFFD9A94E),
                            gold = Color(0xFFF3D999),
                            testTag = "theme_preset_dawn_gold"
                        ),
                        ThemeSwatchOption(
                            mode = ThemeMode.HEAVENLY_SAPPHIRE,
                            title = if (s.langCode == "uk") "Небесний мир" else "Небесный мир",
                            toneLabel = if (s.langCode == "uk") "Темна" else "Тёмная",
                            bg = Color(0xFF08101C),
                            card = Color(0xFF162640),
                            primary = Color(0xFF5BA4F5),
                            gold = Color(0xFFF0C978),
                            testTag = "theme_preset_sapphire"
                        ),
                        ThemeSwatchOption(
                            mode = ThemeMode.OLIVE_GROVE,
                            title = if (s.langCode == "uk") "Оливковий гай" else "Оливковая роща",
                            toneLabel = if (s.langCode == "uk") "Темна" else "Тёмная",
                            bg = Color(0xFF0E1410),
                            card = Color(0xFF1F2B23),
                            primary = Color(0xFF7FB086),
                            gold = Color(0xFFE5C687),
                            testTag = "theme_preset_olive"
                        ),
                        ThemeSwatchOption(
                            mode = ThemeMode.ROYAL_BURGUNDY,
                            title = if (s.langCode == "uk") "Бордо і золото" else "Бордо и золото",
                            toneLabel = if (s.langCode == "uk") "Темна" else "Тёмная",
                            bg = Color(0xFF14090D),
                            card = Color(0xFF2B151D),
                            primary = Color(0xFFD96B84),
                            gold = Color(0xFFF0C97D),
                            testTag = "theme_preset_burgundy"
                        ),
                        ThemeSwatchOption(
                            mode = ThemeMode.WARM_PARCHMENT,
                            title = if (s.langCode == "uk") "Пергамент" else "Пергамент",
                            toneLabel = if (s.langCode == "uk") "Світла" else "Светлая",
                            bg = Color(0xFFF3EBDD),
                            card = Color(0xFFFFFCF6),
                            primary = Color(0xFF8C3B2B),
                            gold = Color(0xFF9F6E13),
                            testTag = "theme_preset_parchment"
                        ),
                        ThemeSwatchOption(
                            mode = ThemeMode.MIST_SLATE,
                            title = if (s.langCode == "uk") "Лід і тиша" else "Лёд и тишина",
                            toneLabel = if (s.langCode == "uk") "Світла" else "Светлая",
                            bg = Color(0xFFEAF0F5),
                            card = Color(0xFFFFFFFF),
                            primary = Color(0xFF2A628F),
                            gold = Color(0xFF9E7018),
                            testTag = "theme_preset_mist"
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    themeGrid.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { opt ->
                                ThemeSwatchTile(
                                    option = opt,
                                    selected = preferences.themeMode == opt.mode,
                                    onClick = { onSetThemeMode(opt.mode) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (s.langCode == "uk") "Акцент кнопок" else "Акцент кнопок",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accentItems = listOf(
                        AccentColorPreset.DEFAULT to (if (s.langCode == "uk") "Теми" else "Темы"),
                        AccentColorPreset.GOLD to "Золото",
                        AccentColorPreset.AMETHYST to "Аметист",
                        AccentColorPreset.SAPPHIRE to (if (s.langCode == "uk") "Сапфір" else "Сапфир"),
                        AccentColorPreset.EMERALD to (if (s.langCode == "uk") "Смарагд" else "Изумруд"),
                        AccentColorPreset.BURGUNDY to "Бордо",
                        AccentColorPreset.ROSE to (if (s.langCode == "uk") "Троянда" else "Роза"),
                        AccentColorPreset.AMBER to (if (s.langCode == "uk") "Бурштин" else "Янтарь")
                    )
                    accentItems.forEach { (preset, label) ->
                        val selected = preferences.accentColorPreset == preset
                        val dotColor = accentPresetSwatch(preset, tokens.isDark)
                            ?: MaterialTheme.colorScheme.tertiary
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSetAccentColorPreset(preset) }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("accent_preset_${preset.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = label,
                                        tint = contrastColorOn(dotColor),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                Spacer(Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.neonIntensity, style = MaterialTheme.typography.bodySmall)
                    Text("${(preferences.neonIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = preferences.neonIntensity,
                    onValueChange = onSetNeonIntensity,
                    modifier = Modifier.testTag("global_neon_slider")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.readingDimmer, style = MaterialTheme.typography.bodySmall)
                    Text("${(preferences.readingNeonDimmer * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = tokens.sacredGold)
                }
                Slider(
                    value = preferences.readingNeonDimmer,
                    onValueChange = onSetReadingNeonDimmer,
                    modifier = Modifier.testTag("settings_reading_dimmer_slider")
                )
            }
        }

        // === Home Screen Widget Tip ===
        item {
            SacredNeonCard {
                Text(s.widgetTipTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(
                    s.widgetTipBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // === Offline Bible Translations & Import ===
        item {
            ChristianCrossDivider(label = s.offlineBibleSection)
            Spacer(Modifier.height(8.dp))
            SacredNeonCard(goldAccentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.bundledTranslationsTitle, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { showImportGuide = true }) {
                        Icon(Icons.Default.HelpOutline, contentDescription = s.formats)
                    }
                }
                Spacer(Modifier.height(6.dp))
                translations.forEach { tr ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${tr.shortCode} • ${tr.bookCount} ${if (s.langCode == "uk") "книг" else "книг"} • ${tr.verseCount} ${if (s.langCode == "uk") "вірш." else "ст."}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (tr.id == preferences.activeTranslationId) {
                            Icon(Icons.Default.CheckCircle, contentDescription = s.active, tint = tokens.statusReady, modifier = Modifier.size(22.dp))
                        } else {
                            TextButton(onClick = { onActivateTranslation(tr.id) }) { Text(s.choose) }
                        }
                        if (tr.sourceFormat != "BUILT-IN") {
                            IconButton(onClick = { onDeleteTranslation(tr.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = if (s.langCode == "uk") "Видалити переклад" else "Удалить перевод")
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SacredCompactButton(
                        text = s.formats,
                        style = CompactButtonStyle.OUTLINED,
                        visualHeight = 33.dp,
                        onClick = { showImportGuide = true }
                    )
                    SacredCompactButton(
                        text = s.importFile,
                        icon = Icons.Default.UploadFile,
                        style = CompactButtonStyle.PRIMARY,
                        visualHeight = 33.dp,
                        onClick = { importLauncher.launch(arrayOf("*/*")) },
                        testTag = "import_bible_file_button"
                    )
                }
            }
        }

        // === Bible Reading Defaults ===
        item {
            SacredNeonCard {
                Text(s.textSettingsTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SERIF,
                        onClick = { onSetBibleFontStyle(BibleFontStyle.SERIF) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(s.fontBookLabel) }
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SANS,
                        onClick = { onSetBibleFontStyle(BibleFontStyle.SANS) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(s.fontSimpleLabel) }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.textSizeLabel, style = MaterialTheme.typography.bodyMedium)
                    Text("${preferences.bibleFontSizeSp.toInt()}", style = MaterialTheme.typography.labelMedium)
                }
                Slider(value = preferences.bibleFontSizeSp, onValueChange = onSetBibleFontSize, valueRange = 14f..30f)
                Spacer(Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.CHAPTER,
                        onClick = { onSetBibleReadingMode(BibleReadingMode.CHAPTER) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(s.modeChapter) }
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.PASSAGE,
                        onClick = { onSetBibleReadingMode(BibleReadingMode.PASSAGE) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(s.modePassage) }
                }
            }
        }

        // === Reorderable Morning Blocks ===
        item {
            ChristianCrossDivider(label = s.morningBlocksSection)
            Spacer(Modifier.height(8.dp))
            SacredNeonCard {
                Text(s.morningBlocksOrder, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                preferences.morningBlocks.forEachIndexed { idx, block ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val blockTitle = when (block.type) {
                                com.example.data.prefs.MorningBlockType.PRAYER_INTRO -> s.prayerTitle
                                com.example.data.prefs.MorningBlockType.DAILY_PROMISE -> if (s.langCode == "uk") "Обітниця дня" else "Обетование дня"
                                com.example.data.prefs.MorningBlockType.GOLDEN_VERSE -> if (s.langCode == "uk") "Золотий вірш" else "Золотой стих"
                                com.example.data.prefs.MorningBlockType.SCRIPTURE_READING -> if (s.langCode == "uk") "Читання Писання" else "Чтение Писания"
                            }
                            Text(blockTitle, style = MaterialTheme.typography.titleSmall)
                        }
                        IconButton(
                            onClick = {
                                if (idx > 0) {
                                    val mutable = preferences.morningBlocks.toMutableList()
                                    val tmp = mutable[idx - 1]
                                    mutable[idx - 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    onUpdateMorningBlocks(mutable)
                                }
                            },
                            enabled = idx > 0
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Переместить выше")
                        }
                        IconButton(
                            onClick = {
                                if (idx < preferences.morningBlocks.lastIndex) {
                                    val mutable = preferences.morningBlocks.toMutableList()
                                    val tmp = mutable[idx + 1]
                                    mutable[idx + 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    onUpdateMorningBlocks(mutable)
                                }
                            },
                            enabled = idx < preferences.morningBlocks.lastIndex
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Переместить ниже")
                        }
                        Switch(
                            checked = block.enabled,
                            onCheckedChange = { checked ->
                                val mutable = preferences.morningBlocks.toMutableList()
                                mutable[idx] = block.copy(enabled = checked)
                                onUpdateMorningBlocks(mutable)
                            }
                        )
                    }
                    if (idx < preferences.morningBlocks.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        }

        item(key = "local_backup_card") {
            SacredNeonCard(goldAccentBorder = true) {
                Text(
                    text = if (s.langCode == "uk") "Резервна копія (без хмари)" else "Резервная копия (без облака)",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.sacredGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (s.langCode == "uk") {
                        "Збережіть закладки, нотатки, серію, плани читання, будильники й обране радіо в один файл — зручно перед оновленням чи зміною телефона."
                    } else {
                        "Сохраните закладки, заметки, серию, планы чтения, будильники и избранное радио в один файл — удобно перед обновлением или сменой телефона."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SacredCompactButton(
                        text = if (s.langCode == "uk") "Зберегти файл" else "Сохранить файл",
                        icon = Icons.Default.UploadFile,
                        style = CompactButtonStyle.PRIMARY,
                        fullWidthPill = true,
                        visualHeight = 35.dp,
                        onClick = { exportBackupLauncher.launch("morning_bible_backup.json") },
                        testTag = "backup_export_button",
                        modifier = Modifier.weight(1f)
                    )
                    SacredCompactButton(
                        text = if (s.langCode == "uk") "Відновити" else "Восстановить",
                        style = CompactButtonStyle.OUTLINED,
                        fullWidthPill = true,
                        visualHeight = 35.dp,
                        onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        testTag = "backup_import_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SacredCompactButton(
                    text = resetLabel,
                    style = CompactButtonStyle.OUTLINED,
                    visualHeight = 35.dp,
                    onClick = { showResetDialog = true },
                    testTag = "settings_reset_button"
                )
            }
        }

        item {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            var checkingUpdate by remember { mutableStateOf(false) }
            var updateDialogResult by remember { mutableStateOf<UpdateCheckResult?>(null) }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SacredCompactButton(
                    text = s.exitApp,
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    style = CompactButtonStyle.OUTLINED,
                    visualHeight = 35.dp,
                    onClick = onRequestExit,
                    testTag = "settings_exit_app_button"
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SacredCompactButton(
                    text = if (checkingUpdate) {
                        if (s.langCode == "uk") "Перевірка…" else "Проверка…"
                    } else {
                        if (s.langCode == "uk") "Перевірити оновлення" else "Проверить обновление"
                    },
                    style = CompactButtonStyle.OUTLINED,
                    visualHeight = 34.dp,
                    enabled = !checkingUpdate,
                    onClick = {
                        checkingUpdate = true
                        scope.launch {
                            val result = AppUpdateChecker.checkLatestRelease()
                            checkingUpdate = false
                            updateDialogResult = result
                        }
                    },
                    testTag = "settings_check_update_button"
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (s.langCode == "uk") {
                    "Твій ранок із Біблією • версія ${com.example.BuildConfig.VERSION_NAME} (${com.example.BuildConfig.VERSION_CODE}) • безкоштовно і офлайн"
                } else {
                    "Твоё утро с Библией • версия ${com.example.BuildConfig.VERSION_NAME} (${com.example.BuildConfig.VERSION_CODE}) • бесплатно и офлайн"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
            )

            updateDialogResult?.let { result ->
                AlertDialog(
                    onDismissRequest = { updateDialogResult = null },
                    title = {
                        Text(
                            when (result) {
                                is UpdateCheckResult.UpdateAvailable ->
                                    if (s.langCode == "uk") "Є нова версія ${result.versionName}" else "Есть новая версия ${result.versionName}"
                                is UpdateCheckResult.UpToDate ->
                                    if (s.langCode == "uk") "Оновлення не потрібне" else "Обновление не требуется"
                                is UpdateCheckResult.Error ->
                                    if (s.langCode == "uk") "Не вдалося перевірити" else "Не удалось проверить"
                            }
                        )
                    },
                    text = {
                        Text(
                            when (result) {
                                is UpdateCheckResult.UpdateAvailable ->
                                    if (s.langCode == "uk") {
                                        "Можна оновити прямо поверх старої версії без видалення — усі закладки, нотатки, історія та будильники збережуться."
                                    } else {
                                        "Можно обновить прямо поверх старой версии без удаления — все закладки, заметки, история и будильники сохранятся."
                                    }
                                is UpdateCheckResult.UpToDate ->
                                    if (s.langCode == "uk") {
                                        "У вас встановлена найновіша версія (${result.currentVersion})."
                                    } else {
                                        "У вас установлена последняя версия (${result.currentVersion})."
                                    }
                                is UpdateCheckResult.Error ->
                                    if (s.langCode == "uk") {
                                        "Перевірте інтернет і спробуйте ще раз."
                                    } else {
                                        "Проверьте интернет и попробуйте ещё раз."
                                    }
                            }
                        )
                    },
                    confirmButton = {
                        when (result) {
                            is UpdateCheckResult.UpdateAvailable -> Button(
                                onClick = {
                                    updateDialogResult = null
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, result.apkDownloadUrl.toUri()).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("settings_download_update_button")
                            ) {
                                Text(if (s.langCode == "uk") "Завантажити" else "Скачать")
                            }
                            else -> Button(onClick = { updateDialogResult = null }) {
                                Text(s.close)
                            }
                        }
                    },
                    dismissButton = if (result is UpdateCheckResult.UpdateAvailable) {
                        {
                            TextButton(onClick = { updateDialogResult = null }) {
                                Text(if (s.langCode == "uk") "Пізніше" else "Позже")
                            }
                        }
                    } else null
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("$resetLabel?") },
            text = {
                Text(
                    if (s.langCode == "uk") {
                        "Мова, тема, шрифт, порядок блоків і вибір музики повернуться до початкових. Нотатки, закладки, історія, прогрес, молитва та будильники залишаться."
                    } else {
                        "Язык, тема, шрифт, порядок блоков и выбор музыки вернутся к начальным. Заметки, закладки, история, прогресс, молитва и будильники останутся."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetSettings()
                    },
                    modifier = Modifier.testTag("settings_reset_confirm_button")
                ) { Text(if (s.langCode == "uk") "Скинути" else "Сбросить") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(if (s.langCode == "uk") "Скасувати" else "Отмена")
                }
            }
        )
    }

    if (showImportGuide) {
        AlertDialog(
            onDismissRequest = { showImportGuide = false },
            title = {
                Text(if (s.langCode == "uk") "Як додати свій файл Біблії" else "Как добавить свой файл Библии")
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (s.langCode == "uk") {
                            "Повна українська (66 книг) та російська (78 книг) Біблії вже в телефоні і працюють без інтернету.\n\nЯкщо у вас є додатковий файл (наприклад, рідкісні книги ефіопського канону), натисніть «Додати файл». Підтримуються формати:"
                        } else {
                            "Полная русская (78 книг) и українська (66 книг) Библии уже в телефоне и работают без интернета.\n\nЕсли у вас есть дополнительный файл (например, редкие книги эфиопского канона), нажмите «Добавить файл». Поддерживаются форматы:"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    SacredPillBadge("JSON (.json)")
                    SacredPillBadge("USFM (.usfm / .sfm)")
                    SacredPillBadge("SQLite (.db / .sqlite)")
                }
            },
            confirmButton = {
                Button(onClick = { showImportGuide = false }) { Text(s.close) }
            }
        )
    }
}

private data class ThemeSwatchOption(
    val mode: ThemeMode,
    val title: String,
    val toneLabel: String,
    val bg: Color,
    val card: Color,
    val primary: Color,
    val gold: Color,
    val testTag: String
)

@Composable
private fun ThemeSwatchTile(
    option: ThemeSwatchOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .testTag(option.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Mini visual preview strip showing actual theme surface & accents
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(option.bg)
                    .border(0.8.dp, option.primary.copy(alpha = 0.35f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .height(10.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(option.card)
                )
                Spacer(Modifier.width(5.dp))
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(option.primary))
                Spacer(Modifier.width(3.dp))
                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(option.gold))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = option.toneLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = option.title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
