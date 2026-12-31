package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsUiState
import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.VerseSearchResult
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.BibleFontStyle
import com.example.data.prefs.BibleReadingMode
import com.example.data.seed.EthiopianCanonCatalog
import com.example.ui.ReaderTarget
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.semantics.Role
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.CompactButtonStyle
import com.example.ui.components.SacredCompactButton
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.ManropeFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReaderScreen(
    preferences: AppPreferences,
    readerTarget: ReaderTarget,
    books: List<BibleBookEntity>,
    verses: List<BibleVerseEntity>,
    availableChapters: List<Int>,
    loadedBookChapters: Map<Int, Int>,
    activeLanguage: String,
    translations: List<BibleTranslationEntity>,
    bookmarks: List<BookmarkEntity>,
    history: List<ReadingHistoryEntity>,
    searchResults: List<VerseSearchResult>,
    isSearching: Boolean,
    ttsState: TtsUiState,
    onReadChapterTts: (startFromVerse: Int) -> Unit,
    onStopTts: () -> Unit,
    onSkipTtsPrev: () -> Unit,
    onSkipTtsNext: () -> Unit,
    onSetTtsRate: (Float) -> Unit,
    onSetTtsPreferMale: (Boolean) -> Unit,
    onSetTtsDucking: (Boolean) -> Unit,
    onSelectScripture: (bookNumber: Int, chapter: Int, verse: Int) -> Unit,
    onLiveScrollChanged: (firstVisibleIndex: Int, visibleVerse: Int) -> Unit,
    onPersistClosedPosition: () -> Unit,
    onToggleBookmark: (BibleVerseEntity, String, Boolean) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSaveVerseNote: (Int, Int, Int, String, String) -> Unit,
    onShareVerse: (String, String) -> Unit,
    onSwitchTranslation: (String) -> Unit,
    onSetReadingGlowDimmer: (Float) -> Unit,
    onSetFontStyle: (BibleFontStyle) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetLineHeight: (Float) -> Unit,
    onSetHorizontalPadding: (Float) -> Unit,
    onSetReadingMode: (BibleReadingMode) -> Unit,
    onSetPassageRange: (Int, Int) -> Unit,
    onOpenImportSettings: () -> Unit,
    readChaptersSet: Set<Pair<Int, Int>>,
    readCountsByBook: Map<Int, Int>,
    onToggleChapterRead: (bookNumber: Int, chapter: Int) -> Unit,
    onSetPickerGridMode: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val currentBook = remember(readerTarget.bookNumber, books) {
        books.firstOrNull { it.bookNumber == readerTarget.bookNumber }
    }
    val bookSpec = EthiopianCanonCatalog.bookByNumber(readerTarget.bookNumber)
    val bookTitle = remember(readerTarget.bookNumber, activeLanguage, currentBook) {
        EthiopianCanonCatalog.displayName(readerTarget.bookNumber, activeLanguage, currentBook?.nameRu)
    }
    val activeShortCode = remember(translations, readerTarget.translationId, activeLanguage) {
        translations.firstOrNull { it.id == readerTarget.translationId }?.shortCode
            ?: activeLanguage.uppercase()
    }
    val readyBookCount = remember(books, loadedBookChapters) {
        books.count { (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
    }

    val displayedVerses = remember(verses, preferences.bibleReadingMode, preferences.passageStartVerse, preferences.passageEndVerse) {
        if (preferences.bibleReadingMode == BibleReadingMode.PASSAGE) {
            val filtered = verses.filter {
                it.verse in preferences.passageStartVerse..preferences.passageEndVerse
            }
            filtered.ifEmpty { verses }
        } else {
            verses
        }
    }

    val listState = rememberLazyListState()
    val firstVisibleIdx by remember { derivedStateOf { listState.firstVisibleItemIndex } }

    LaunchedEffect(readerTarget.bookNumber, readerTarget.chapter, readerTarget.initialScrollIndex, displayedVerses.size) {
        val targetIndex = displayedVerses.indexOfFirst { it.verse >= readerTarget.targetVerse }
        val scrollTo = when {
            readerTarget.initialScrollIndex > 0 && readerTarget.initialScrollIndex < displayedVerses.size ->
                readerTarget.initialScrollIndex
            targetIndex >= 0 -> targetIndex
            else -> 0
        }
        if (displayedVerses.isNotEmpty()) {
            listState.scrollToItem(scrollTo)
        }
    }

    LaunchedEffect(firstVisibleIdx, displayedVerses) {
        val v = displayedVerses.getOrNull(firstVisibleIdx)?.verse ?: 1
        onLiveScrollChanged(firstVisibleIdx, v)
    }

    // Smooth auto-scroll to active verse during TTS reading
    LaunchedEffect(ttsState.activeVerseNumber, displayedVerses) {
        val activeV = ttsState.activeVerseNumber ?: return@LaunchedEffect
        val idx = displayedVerses.indexOfFirst { it.verse == activeV }
        if (idx >= 0) {
            listState.animateScrollToItem(idx + 1) // +1 for chapter header item
        }
    }

    DisposableEffect(Unit) {
        onDispose { onPersistClosedPosition() }
    }

    var showBookSheet by remember { mutableStateOf(false) }
    var bookPickerSelectedBook by remember { mutableStateOf<BibleBookEntity?>(null) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var showReaderSettingsSheet by remember { mutableStateOf(false) }
    var noteDialogVerse by remember { mutableStateOf<BibleVerseEntity?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var selectedVerseId by remember { mutableStateOf<Int?>(null) }
    var commentaryVerse by remember { mutableStateOf<com.example.data.db.BibleVerseEntity?>(null) }

    val activeFontFamily = if (preferences.bibleFontStyle == BibleFontStyle.SERIF) {
        LoraFontFamily
    } else {
        ManropeFontFamily
    }
    // Lower neon intensity in reading mode according to user dimmer slider
    val readerGlowFactor = (1f - preferences.readingNeonDimmer * 0.85f).coerceIn(0.1f, 1f)

    Column(modifier = modifier.fillMaxSize()) {
        // === Clean 2-Row Reading Top Bar (readable book title + labeled buttons) ===
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                // Row 1: Full-width spacious book & chapter picker
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bible_book_picker_button")
                        .clickable {
                            bookPickerSelectedBook = null
                            showBookSheet = true
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = 0.25f + 0.5f * readerGlowFactor
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = tokens.sacredGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$bookTitle • ${s.chapterWord} ${readerTarget.chapter}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$activeShortCode • $readyBookCount ${s.readyBooksSuffix} • ${s.selectBookOrChapter}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = s.selectBookOrChapter,
                            tint = tokens.sacredGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Row 2: Slim horizontal action bar (sleek 36.dp pills, generous 48.dp touch target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ReaderTopActionButton(
                        icon = if (ttsState.isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                        label = if (ttsState.isSpeaking) s.actionStop else s.actionListen,
                        active = ttsState.isSpeaking,
                        activeColor = tokens.sacredGold,
                        testTag = "bible_tts_toggle_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (ttsState.isSpeaking) {
                                onStopTts()
                            } else {
                                val startV = displayedVerses.getOrNull(firstVisibleIdx)?.verse ?: 1
                                onReadChapterTts(startV)
                            }
                        }
                    )
                    ReaderTopActionButton(
                        icon = Icons.Default.Search,
                        label = s.actionSearch,
                        active = false,
                        activeColor = MaterialTheme.colorScheme.primary,
                        testTag = "bible_search_button",
                        modifier = Modifier.weight(1f),
                        onClick = { showSearchSheet = true }
                    )
                    ReaderTopActionButton(
                        icon = Icons.Default.Bookmarks,
                        label = s.actionBookmarks,
                        active = false,
                        activeColor = MaterialTheme.colorScheme.primary,
                        testTag = "bible_bookmarks_button",
                        modifier = Modifier.weight(1f),
                        onClick = { showSavedSheet = true }
                    )
                    ReaderTopActionButton(
                        icon = Icons.Default.Tune,
                        label = s.actionFont,
                        active = false,
                        activeColor = MaterialTheme.colorScheme.primary,
                        testTag = "bible_settings_button",
                        modifier = Modifier.weight(1f),
                        onClick = { showReaderSettingsSheet = true }
                    )
                }

                // Active TTS voice control strip (appears smoothly while reading aloud)
                AnimatedVisibility(visible = ttsState.isSpeaking) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = null,
                                        tint = tokens.sacredGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = ttsState.activeLabel.ifBlank { "Озвучка..." },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tokens.sacredGold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onSkipTtsPrev,
                                        modifier = Modifier.testTag("tts_prev_verse_button")
                                    ) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = "Предыдущий стих")
                                    }
                                    IconButton(
                                        onClick = onStopTts,
                                        modifier = Modifier.testTag("tts_stop_button")
                                    ) {
                                        Icon(Icons.Default.Stop, contentDescription = "Остановить озвучку", tint = tokens.sacredGold)
                                    }
                                    IconButton(
                                        onClick = onSkipTtsNext,
                                        modifier = Modifier.testTag("tts_next_verse_button")
                                    ) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Следующий стих")
                                    }
                                }
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(listOf(0.75f, 0.9f, 1.0f, 1.15f)) { rate ->
                                    val selected = kotlin.math.abs(ttsState.speechRate - rate) < 0.05f
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSetTtsRate(rate) },
                                        label = { Text("${rate}x") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = ttsState.autoDuckWorship,
                                        onClick = { onSetTtsDucking(!ttsState.autoDuckWorship) },
                                        label = {
                                            Text(
                                                if (s.langCode == "uk") {
                                                    if (ttsState.autoDuckWorship) "Музика тихіше" else "Без приглушення"
                                                } else {
                                                    if (ttsState.autoDuckWorship) "Музыка тише" else "Без приглушения"
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // === Chapter Navigation Chips ===
        if (availableChapters.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(availableChapters) { ch ->
                    val isChRead = (readerTarget.bookNumber to ch) in readChaptersSet
                    FilterChip(
                        selected = ch == readerTarget.chapter,
                        onClick = { onSelectScripture(readerTarget.bookNumber, ch, 1) },
                        leadingIcon = if (isChRead) {
                            {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = s.chapterReadDone,
                                    tint = tokens.statusReady,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        label = { Text("${s.chaptersUnit} $ch") }
                    )
                }
            }
        }

        // === Scripture Text Body ===
        if (displayedVerses.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                SacredNeonCard(glowMultiplier = readerGlowFactor) {
                    Text(
                        text = s.noTextLoadedTitle,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = s.emptyChapterText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SacredCompactButton(
                            text = s.jumpPsalm23,
                            style = CompactButtonStyle.PRIMARY,
                            onClick = { onSelectScripture(23, 23, 1) }
                        )
                        SacredCompactButton(
                            text = s.importFile,
                            style = CompactButtonStyle.OUTLINED,
                            onClick = onOpenImportSettings
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = preferences.bibleHorizontalPaddingDp.dp,
                    end = preferences.bibleHorizontalPaddingDp.dp,
                    top = 8.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        val theses by androidx.compose.runtime.produceState(
                            initialValue = "",
                            readerTarget.bookNumber,
                            readerTarget.chapter
                        ) {
                            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                com.example.data.seed.ChapterTheses.forChapter(
                                    context, readerTarget.bookNumber, readerTarget.chapter
                                )
                            }
                        }
                        if (theses.isNotEmpty()) {
                            var expanded by remember(theses) { mutableStateOf(false) }
                            val uk = s.langCode == "uk"
                            TextButton(
                                onClick = { expanded = !expanded },
                                modifier = Modifier.testTag("chapter_theses_button")
                            ) {
                                Text(
                                    if (expanded) { if (uk) "Сховати" else "Скрыть" }
                                    else { if (uk) "Коротко про розділ (рос.)" else "Кратко о главе" }
                                )
                            }
                            if (expanded) {
                                Text(
                                    text = theses + "\n\nКраткие тезисы по мотивам «Толковой Библии» Лопухина, это не её подлинный текст.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                )
                            }
                        }
                        if (bookSpec.isExtendedCanon) {
                            val headerBadgeText = when {
                                EthiopianCanonCatalog.isApocryphaExtra(bookSpec.number) ->
                                    if (s.langCode == "uk") "Апокриф • Інші книги (АПК)" else "Апокриф • Другие книги (АПК)"
                                EthiopianCanonCatalog.isEthiopianCanonUnique(bookSpec.number) ->
                                    if (s.langCode == "uk") "Ефіопський канон (ЭК)" else "Эфиопский канон (ЭК)"
                                else ->
                                    if (s.langCode == "uk") "Второканон (ВТ)" else "Второканон (ВТ)"
                            }
                            SacredPillBadge(
                                text = headerBadgeText,
                                accentColor = if (EthiopianCanonCatalog.isApocryphaExtra(bookSpec.number)) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    tokens.sacredGold
                                }
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            text = bookTitle,
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = activeFontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (preferences.bibleReadingMode == BibleReadingMode.PASSAGE) {
                                "${s.chapterWord} ${readerTarget.chapter} • ${s.modePassage} ${preferences.passageStartVerse}–${preferences.passageEndVerse}"
                            } else {
                                "${s.chapterWord} ${readerTarget.chapter}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        ChristianCrossDivider()
                    }
                }

                items(displayedVerses, key = { it.id }) { verse ->
                    val isBookmarked = remember(bookmarks, verse) {
                        bookmarks.any {
                            it.translationId == verse.translationId &&
                                it.bookNumber == verse.bookNumber &&
                                it.chapter == verse.chapter &&
                                it.verse == verse.verse
                        }
                    }
                    val isHighlighted = verse.verse == readerTarget.targetVerse && readerTarget.targetVerse > 1
                    val isTtsActive = ttsState.isSpeaking && ttsState.activeVerseNumber == verse.verse
                    val isExpanded = selectedVerseId == verse.id || isTtsActive

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isTtsActive -> tokens.sacredGold.copy(alpha = 0.20f)
                                    isExpanded -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (tokens.isDark) 0.30f else 0.38f)
                                    isHighlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f + 0.28f * readerGlowFactor)
                                    else -> androidx.compose.ui.graphics.Color.Transparent
                                }
                            )
                            .clickable {
                                selectedVerseId = if (selectedVerseId == verse.id) null else verse.id
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = if (isBookmarked) tokens.sacredGold
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.58f + 0.42f * readerGlowFactor),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (preferences.bibleFontSizeSp * 0.72f).sp
                                        )
                                    ) {
                                        append("${verse.verse} ")
                                    }
                                    append(verse.text)
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = activeFontFamily,
                                    fontSize = preferences.bibleFontSizeSp.sp,
                                    lineHeight = (preferences.bibleFontSizeSp * preferences.bibleLineHeightMultiplier).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            if (isBookmarked && !isExpanded) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = s.actionBookmarks,
                                    tint = tokens.sacredGold,
                                    modifier = Modifier.padding(start = 4.dp, top = 3.dp).size(14.dp)
                                )
                            }
                        }
                        // Synodal numbering: only for the built-in Russian and Ukrainian Bibles
                        if (isExpanded && (
                                verse.translationId == com.example.data.seed.SeedScriptureData.RU_TRANSLATION_ID ||
                                    verse.translationId == com.example.data.seed.BundledBibleLoader.UK_TRANSLATION_ID
                                )
                        ) {
                            TextButton(
                                onClick = { commentaryVerse = verse },
                                modifier = Modifier.testTag("verse_commentary_button")
                            ) {
                                Text(if (s.langCode == "uk") "Тлумачення (рос.)" else "Толкование")
                            }
                        }
                        AnimatedVisibility(visible = isExpanded) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isTtsActive) onStopTts() else onReadChapterTts(verse.verse)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isTtsActive) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = if (isTtsActive) "Остановить чтение" else "Читать вслух с этого стиха",
                                        tint = if (isTtsActive) tokens.sacredGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(verse, bookTitle, isBookmarked) }
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Закладка",
                                        tint = if (isBookmarked) tokens.sacredGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        noteDraft = ""
                                        noteDialogVerse = verse
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = "Личная заметка",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onShareVerse("$bookTitle ${verse.chapter}:${verse.verse}", "«${verse.text}»")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Поделиться стихом",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom chapter read toggle & chapter switcher (sleek compact pills)
                item {
                    val isCurrentRead = (readerTarget.bookNumber to readerTarget.chapter) in readChaptersSet
                    val idx = availableChapters.indexOf(readerTarget.chapter)
                    Spacer(Modifier.height(10.dp))
                    ChristianCrossDivider()
                    Spacer(Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        SacredCompactButton(
                            text = if (isCurrentRead) s.chapterReadDone else s.markChapterRead,
                            icon = if (isCurrentRead) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            style = if (isCurrentRead) CompactButtonStyle.TONAL else CompactButtonStyle.OUTLINED,
                            accentColor = if (isCurrentRead) tokens.statusReady else MaterialTheme.colorScheme.primary,
                            onClick = { onToggleChapterRead(readerTarget.bookNumber, readerTarget.chapter) },
                            testTag = "toggle_chapter_read_button"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SacredCompactButton(
                            text = s.prevChapter,
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            style = CompactButtonStyle.OUTLINED,
                            enabled = idx > 0,
                            onClick = {
                                if (idx > 0) onSelectScripture(readerTarget.bookNumber, availableChapters[idx - 1], 1)
                            }
                        )
                        SacredCompactButton(
                            text = s.nextChapter,
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            style = CompactButtonStyle.OUTLINED,
                            enabled = idx in 0 until availableChapters.lastIndex,
                            onClick = {
                                if (idx in 0 until availableChapters.lastIndex) {
                                    onSelectScripture(readerTarget.bookNumber, availableChapters[idx + 1], 1)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // === Full Bible Book & Chapter Picker Dialog (reliable scrolling on all phones) ===
    if (showBookSheet) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {
                showBookSheet = false
                bookPickerSelectedBook = null
            },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var filter by remember { mutableStateOf("CANON") }
            var bookQuery by remember { mutableStateOf("") }
            val canonCount = remember(books, loadedBookChapters) {
                books.count { !it.isExtendedCanon && (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
            }
            val oldCount = remember(books, loadedBookChapters) {
                books.count { !it.isExtendedCanon && it.testament == "OLD" && (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
            }
            val newCount = remember(books, loadedBookChapters) {
                books.count { !it.isExtendedCanon && it.testament == "NEW" && (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
            }
            val extraCount = remember(books) {
                books.count { it.isExtendedCanon }
            }
            val filteredBooks = remember(books, filter, bookQuery, loadedBookChapters, activeLanguage) {
                val base = when (filter) {
                    "CANON" -> books.filter { !it.isExtendedCanon && (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
                    "OLD" -> books.filter { !it.isExtendedCanon && it.testament == "OLD" && (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
                    "NEW" -> books.filter { !it.isExtendedCanon && it.testament == "NEW" && (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
                    "EXTRA" -> books.filter { it.isExtendedCanon }
                    else -> books
                }.sortedBy { EthiopianCanonCatalog.canonicalOrderKey(it.bookNumber) }
                val q = bookQuery.trim()
                if (q.isBlank()) base else base.filter {
                    val localized = EthiopianCanonCatalog.displayName(it.bookNumber, activeLanguage, it.nameRu)
                    localized.contains(q, ignoreCase = true) ||
                        it.nameRu.contains(q, ignoreCase = true) ||
                        it.nameEn.contains(q, ignoreCase = true) ||
                        it.bookNumber.toString() == q
                }
            }
            val canonOldBooks = remember(filteredBooks) {
                filteredBooks.filter { it.testament == "OLD" }
            }
            val canonNewBooks = remember(filteredBooks) {
                filteredBooks.filter { it.testament == "NEW" }
            }
            val extraLoadedBooks = remember(filteredBooks, loadedBookChapters) {
                filteredBooks.filter { (loadedBookChapters[it.bookNumber] ?: 0) > 0 }
            }
            val extraImportBooks = remember(filteredBooks, loadedBookChapters) {
                filteredBooks.filter { (loadedBookChapters[it.bookNumber] ?: 0) == 0 }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.88f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    val chosen = bookPickerSelectedBook
                    if (chosen == null) {
                        // Step 1: Book selection + overall reading progress + quick language switcher
                        val totalRead = remember(readCountsByBook) { readCountsByBook.values.sum() }
                        val overallTotal = 1189
                        val overallFraction = (totalRead.toFloat() / overallTotal.toFloat()).coerceIn(0f, 1f)
                        val overallPercent = (overallFraction * 100f).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.booksTitle, style = MaterialTheme.typography.headlineSmall)
                            IconButton(onClick = { showBookSheet = false }) {
                                Icon(Icons.Default.Close, contentDescription = s.close)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = s.overallProgress,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$totalRead / $overallTotal ($overallPercent%)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (totalRead > 0) tokens.statusReady else tokens.sacredGold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { overallFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = tokens.statusReady,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        }
                        if (translations.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                items(translations, key = { it.id }) { tr ->
                                    val label = when {
                                        tr.language.equals("ru", true) && tr.sourceFormat == "BUILT-IN" -> "Русский"
                                        tr.language.equals("uk", true) && tr.sourceFormat == "BUILT-IN" -> "Українська"
                                        tr.language.equals("en", true) && tr.sourceFormat == "BUILT-IN" -> "English"
                                        else -> tr.shortCode
                                    }
                                    FilterChip(
                                        selected = tr.id == readerTarget.translationId,
                                        onClick = { onSwitchTranslation(tr.id) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = bookQuery,
                            onValueChange = { bookQuery = it },
                            placeholder = { Text(s.searchBookPlaceholder) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("bible_book_search_input"),
                            trailingIcon = {
                                if (bookQuery.isNotEmpty()) {
                                    IconButton(onClick = { bookQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = s.close)
                                    }
                                }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = filter == "CANON",
                                    onClick = { filter = "CANON" },
                                    label = { Text("${s.filterMainCanon} ($canonCount)") },
                                    modifier = Modifier.testTag("filter_canon_chip")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filter == "OLD",
                                    onClick = { filter = "OLD" },
                                    label = { Text("${s.filterOld} ($oldCount)") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filter == "NEW",
                                    onClick = { filter = "NEW" },
                                    label = { Text("${s.filterNew} ($newCount)") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filter == "EXTRA",
                                    onClick = { filter = "EXTRA" },
                                    label = { Text("${s.filterExtraBooks} ($extraCount)") },
                                    modifier = Modifier.testTag("filter_extra_chip")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = preferences.biblePickerGridMode,
                                    onClick = { onSetPickerGridMode(!preferences.biblePickerGridMode) },
                                    label = {
                                        Text(
                                            if (preferences.biblePickerGridMode) {
                                                if (s.langCode == "uk") "Сітка" else "Сетка"
                                            } else {
                                                if (s.langCode == "uk") "Список" else "Список"
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("bible_picker_grid_toggle")
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            if (filter == "EXTRA") {
                                item(key = "extra_info_banner") {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = tokens.sacredGold.copy(alpha = 0.12f),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = s.extraImportHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SacredPillBadge("ЭК • Эфиоп.", tokens.sacredGold)
                                                SacredPillBadge("ВТ • Второкан.", MaterialTheme.colorScheme.primary)
                                                SacredPillBadge("АПК • Апокриф", MaterialTheme.colorScheme.secondary)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            TextButton(
                                                onClick = {
                                                    showBookSheet = false
                                                    onOpenImportSettings()
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(s.importFile, color = tokens.sacredGold, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                                if (extraLoadedBooks.isNotEmpty()) {
                                    item(key = "extra_loaded_header") {
                                        Text(
                                            text = "${s.extraLoadedHeader} (${extraLoadedBooks.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = tokens.statusReady,
                                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp, start = 4.dp)
                                        )
                                    }
                                    items(extraLoadedBooks, key = { "ext_loaded_${it.bookNumber}" }) { book ->
                                        BookPickerRowItem(
                                            book = book,
                                            loadedMax = loadedBookChapters[book.bookNumber] ?: 0,
                                            readCountRaw = readCountsByBook[book.bookNumber] ?: 0,
                                            activeLanguage = activeLanguage,
                                            isCurrent = book.bookNumber == readerTarget.bookNumber,
                                            onClick = { bookPickerSelectedBook = book }
                                        )
                                    }
                                }
                                if (extraImportBooks.isNotEmpty()) {
                                    item(key = "extra_import_header") {
                                        Text(
                                            text = "${s.extraImportHeader} (${extraImportBooks.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 4.dp)
                                        )
                                    }
                                    items(extraImportBooks, key = { "ext_imp_${it.bookNumber}" }) { book ->
                                        BookPickerRowItem(
                                            book = book,
                                            loadedMax = 0,
                                            readCountRaw = readCountsByBook[book.bookNumber] ?: 0,
                                            activeLanguage = activeLanguage,
                                            isCurrent = book.bookNumber == readerTarget.bookNumber,
                                            onClick = { bookPickerSelectedBook = book }
                                        )
                                    }
                                }
                            } else if (filter == "CANON") {
                                if (canonOldBooks.isNotEmpty()) {
                                    item(key = "canon_old_header") {
                                        BookSectionHeader(
                                            title = "${s.sectionOldTestament} (${canonOldBooks.size})",
                                            accent = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (preferences.biblePickerGridMode) {
                                        items(canonOldBooks.chunked(4).size, key = { "old_g_$it" }) { rowIdx ->
                                            BookPickerGridRow(
                                                booksRow = canonOldBooks.chunked(4)[rowIdx],
                                                loadedBookChapters = loadedBookChapters,
                                                readCountsByBook = readCountsByBook,
                                                activeLanguage = activeLanguage,
                                                currentBookNumber = readerTarget.bookNumber,
                                                onSelectBook = { bookPickerSelectedBook = it }
                                            )
                                        }
                                    } else {
                                        items(canonOldBooks.size, key = { "old_${canonOldBooks[it].bookNumber}" }) { idx ->
                                            val book = canonOldBooks[idx]
                                            BookPickerRowItem(
                                                displayIndex = idx + 1,
                                                book = book,
                                                loadedMax = loadedBookChapters[book.bookNumber] ?: 0,
                                                readCountRaw = readCountsByBook[book.bookNumber] ?: 0,
                                                activeLanguage = activeLanguage,
                                                isCurrent = book.bookNumber == readerTarget.bookNumber,
                                                onClick = { bookPickerSelectedBook = book }
                                            )
                                        }
                                    }
                                }
                                if (canonNewBooks.isNotEmpty()) {
                                    item(key = "canon_new_header") {
                                        BookSectionHeader(
                                            title = "${s.sectionNewTestament} (${canonNewBooks.size})",
                                            accent = tokens.sacredGold,
                                            topPadding = 12.dp
                                        )
                                    }
                                    if (preferences.biblePickerGridMode) {
                                        items(canonNewBooks.chunked(4).size, key = { "new_g_$it" }) { rowIdx ->
                                            BookPickerGridRow(
                                                booksRow = canonNewBooks.chunked(4)[rowIdx],
                                                loadedBookChapters = loadedBookChapters,
                                                readCountsByBook = readCountsByBook,
                                                activeLanguage = activeLanguage,
                                                currentBookNumber = readerTarget.bookNumber,
                                                onSelectBook = { bookPickerSelectedBook = it }
                                            )
                                        }
                                    } else {
                                        items(canonNewBooks.size, key = { "new_${canonNewBooks[it].bookNumber}" }) { idx ->
                                            val book = canonNewBooks[idx]
                                            BookPickerRowItem(
                                                displayIndex = idx + 1,
                                                book = book,
                                                loadedMax = loadedBookChapters[book.bookNumber] ?: 0,
                                                readCountRaw = readCountsByBook[book.bookNumber] ?: 0,
                                                activeLanguage = activeLanguage,
                                                isCurrent = book.bookNumber == readerTarget.bookNumber,
                                                onClick = { bookPickerSelectedBook = book }
                                            )
                                        }
                                    }
                                }
                            } else {
                                if (preferences.biblePickerGridMode) {
                                    items(filteredBooks.chunked(4).size, key = { "f_g_$it" }) { rowIdx ->
                                        BookPickerGridRow(
                                            booksRow = filteredBooks.chunked(4)[rowIdx],
                                            loadedBookChapters = loadedBookChapters,
                                            readCountsByBook = readCountsByBook,
                                            activeLanguage = activeLanguage,
                                            currentBookNumber = readerTarget.bookNumber,
                                            onSelectBook = { bookPickerSelectedBook = it }
                                        )
                                    }
                                } else {
                                    items(filteredBooks.size, key = { "f_${filteredBooks[it].bookNumber}" }) { idx ->
                                        val book = filteredBooks[idx]
                                        BookPickerRowItem(
                                            displayIndex = idx + 1,
                                            book = book,
                                            loadedMax = loadedBookChapters[book.bookNumber] ?: 0,
                                            readCountRaw = readCountsByBook[book.bookNumber] ?: 0,
                                            activeLanguage = activeLanguage,
                                            isCurrent = book.bookNumber == readerTarget.bookNumber,
                                            onClick = { bookPickerSelectedBook = book }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Step 2: Chapter grid selection for chosen book
                        val chosenLocalizedName = EthiopianCanonCatalog.displayName(chosen.bookNumber, activeLanguage, chosen.nameRu)
                        val maxLoaded = loadedBookChapters[chosen.bookNumber] ?: 0
                        val totalChapters = if (maxLoaded > 0) maxLoaded else chosen.chapterCount.coerceAtLeast(1)
                        val loadedForCurrent = if (chosen.bookNumber == readerTarget.bookNumber && availableChapters.isNotEmpty()) {
                            availableChapters.toSet()
                        } else if (maxLoaded > 0) {
                            (1..maxLoaded).toSet()
                        } else {
                            emptySet()
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { bookPickerSelectedBook = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (s.langCode == "uk") "До списку книг" else "К списку книг")
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(chosenLocalizedName, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (maxLoaded > 0) {
                                        if (s.langCode == "uk") "Оберіть розділ (1–$maxLoaded готово)" else "Выберите главу (1–$maxLoaded готово)"
                                    } else {
                                        if (s.langCode == "uk") "Ця книга ще не завантажена" else "Эта книга пока не загружена"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                showBookSheet = false
                                bookPickerSelectedBook = null
                            }) {
                                Icon(Icons.Default.Close, contentDescription = s.close)
                            }
                        }
                        if (loadedForCurrent.isNotEmpty() && loadedForCurrent.size < totalChapters) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Загруженные сейчас главы отмечены точкой (остальные появятся после импорта полного файла).",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.sacredGold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items((1..totalChapters).toList()) { ch ->
                                val isCurrent = chosen.bookNumber == readerTarget.bookNumber && ch == readerTarget.chapter
                                val isLoaded = ch in loadedForCurrent
                                val isRead = (chosen.bookNumber to ch) in readChaptersSet
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable {
                                            onSelectScripture(chosen.bookNumber, ch, 1)
                                            showBookSheet = false
                                            bookPickerSelectedBook = null
                                        }
                                        .testTag("pick_chapter_$ch"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        isRead -> tokens.statusReady.copy(alpha = 0.22f)
                                        isLoaded -> tokens.sacredGold.copy(alpha = 0.22f)
                                        else -> MaterialTheme.colorScheme.surfaceContainer
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = ch.toString(),
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (isCurrent || isRead || isLoaded) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = when {
                                                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                                                    isRead -> tokens.statusReady
                                                    isLoaded -> tokens.sacredGold
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                },
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        if (isRead && !isCurrent) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = s.chapterReadDone,
                                                tint = tokens.statusReady,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(3.dp)
                                                    .size(11.dp)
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

    // === Full-Text Search Sheet (FTS4) ===
    if (showSearchSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showSearchSheet = false
                onClearSearch()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var query by remember { mutableStateOf("") }
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f).padding(horizontal = 16.dp)) {
                Text(s.searchTitle, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearch(it)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("bible_fts_search_input"),
                    placeholder = {
                        Text(if (s.langCode == "uk") "Наприклад: світло, Пастир, ранок..." else "Например: свет, Пастырь, утро...")
                    },
                    singleLine = true,
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = ""; onClearSearch() }) {
                                Icon(Icons.Default.Close, contentDescription = if (s.langCode == "uk") "Очистити" else "Очистить")
                            }
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                if (isSearching) {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(searchResults, key = { it.id }) { res ->
                            SacredNeonCard(
                                modifier = Modifier.clickable {
                                    onSelectScripture(res.bookNumber, res.chapter, res.verse)
                                    showSearchSheet = false
                                    onClearSearch()
                                },
                                cornerRadius = 14.dp
                            ) {
                                Text(
                                    text = "${res.bookNameRu} ${res.chapter}:${res.verse}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(res.text, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    // === Bookmarks & Reading History Sheet ===
    if (showSavedSheet) {
        ModalBottomSheet(onDismissRequest = { showSavedSheet = false }) {
            var tab by remember { mutableStateOf(0) }
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f).padding(horizontal = 16.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("${s.bookmarksTab} (${bookmarks.size})") }
                    SegmentedButton(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("${s.historyTab} (${history.size})") }
                }
                Spacer(Modifier.height(12.dp))
                if (tab == 0) {
                    if (bookmarks.isEmpty()) {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(s.bookmarksEmptyHint, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(bookmarks, key = { it.id }) { bm ->
                                SacredNeonCard(
                                    modifier = Modifier.clickable {
                                        onSelectScripture(bm.bookNumber, bm.chapter, bm.verse)
                                        showSavedSheet = false
                                    },
                                    cornerRadius = 14.dp
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("${bm.bookName} ${bm.chapter}:${bm.verse}", style = MaterialTheme.typography.titleMedium, color = tokens.sacredGold)
                                            Text(bm.excerpt, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                        IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = if (s.langCode == "uk") "Видалити закладку" else "Удалить закладку")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        if (history.isNotEmpty()) {
                            TextButton(onClick = onClearHistory) { Text(s.clearHistory) }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(history, key = { it.id }) { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectScripture(h.bookNumber, h.chapter, h.verse)
                                        showSavedSheet = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("${h.bookName} ${h.chapter}:${h.verse}", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    // === Reading Typography, Mode & Translation Sheet ===
    commentaryVerse?.let { verse ->
        val context = androidx.compose.ui.platform.LocalContext.current
        val paragraphs by androidx.compose.runtime.produceState<List<String>?>(null, verse.id) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                com.example.data.seed.Lopukhin.forVerse(context, verse.bookNumber, verse.chapter, verse.verse)
            }
        }
        ModalBottomSheet(onDismissRequest = { commentaryVerse = null }) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Толковая Библия Лопухина • ${verse.chapter}:${verse.verse}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                val loaded = paragraphs
                if (loaded == null) {
                    item { Text("Загрузка…") }
                } else if (loaded.isEmpty()) {
                    item { Text("Для этого стиха толкования в модуле нет.") }
                } else {
                    items(loaded) { Text(it, style = MaterialTheme.typography.bodyLarge) }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showReaderSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showReaderSettingsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.readerSettingsTitle, style = MaterialTheme.typography.headlineSmall)

                Text(s.translationLabel, style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(translations, key = { it.id }) { tr ->
                        FilterChip(
                            selected = tr.id == preferences.activeTranslationId,
                            onClick = { onSwitchTranslation(tr.id) },
                            label = { Text("${tr.shortCode} (${tr.verseCount})") }
                        )
                    }
                }

                Text(s.modeLabel, style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.CHAPTER,
                        onClick = { onSetReadingMode(BibleReadingMode.CHAPTER) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(s.modeChapter) }
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.PASSAGE,
                        onClick = { onSetReadingMode(BibleReadingMode.PASSAGE) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(s.modePassage) }
                }

                if (preferences.bibleReadingMode == BibleReadingMode.PASSAGE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onSetPassageRange((preferences.passageStartVerse - 1).coerceAtLeast(1), preferences.passageEndVerse) }) {
                            Text("Начало: ${preferences.passageStartVerse}")
                        }
                        OutlinedButton(onClick = { onSetPassageRange(preferences.passageStartVerse, preferences.passageEndVerse + 2) }) {
                            Text("Конец: ${preferences.passageEndVerse}")
                        }
                    }
                }

                Text(s.fontLabel, style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SERIF,
                        onClick = { onSetFontStyle(BibleFontStyle.SERIF) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(s.fontBookLabel) }
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SANS,
                        onClick = { onSetFontStyle(BibleFontStyle.SANS) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(s.fontSimpleLabel) }
                }

                SliderSettingRow(s.textSizeLabel, "${preferences.bibleFontSizeSp.toInt()}", preferences.bibleFontSizeSp, 14f..30f, onSetFontSize)
                SliderSettingRow(s.lineHeightLabel, "%.1fx".format(preferences.bibleLineHeightMultiplier), preferences.bibleLineHeightMultiplier, 1.25f..2.2f, onSetLineHeight)
                SliderSettingRow(s.paddingLabel, "${preferences.bibleHorizontalPaddingDp.toInt()}", preferences.bibleHorizontalPaddingDp, 10f..34f, onSetHorizontalPadding)

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Brightness6,
                        contentDescription = null,
                        tint = tokens.sacredGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(s.readingDimmer, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(
                        text = "${(preferences.readingNeonDimmer * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.sacredGold
                    )
                }
                Slider(
                    value = preferences.readingNeonDimmer,
                    onValueChange = onSetReadingGlowDimmer,
                    modifier = Modifier.fillMaxWidth().testTag("reading_neon_dimmer_slider")
                )
                HorizontalDivider()
                Text(s.ttsVoiceTitle, style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = ttsState.preferMaleVoice,
                        onClick = { onSetTtsPreferMale(true) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("tts_voice_male_button")
                    ) { Text(s.ttsVoiceMale, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    SegmentedButton(
                        selected = !ttsState.preferMaleVoice,
                        onClick = { onSetTtsPreferMale(false) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("tts_voice_standard_button")
                    ) { Text(s.ttsVoiceStandard, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
                if (ttsState.activeVoiceLabel.isNotBlank()) {
                    Text(
                        text = ttsState.activeVoiceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    noteDialogVerse?.let { v ->
        AlertDialog(
            onDismissRequest = { noteDialogVerse = null },
            title = { Text("${s.verseNoteTitle} $bookTitle ${v.chapter}:${v.verse}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        modifier = Modifier.fillMaxWidth().height(130.dp),
                        placeholder = { Text(s.notePlaceholder) }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveVerseNote(v.bookNumber, v.chapter, v.verse, bookTitle, noteDraft)
                    noteDialogVerse = null
                }) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogVerse = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun ReaderTopActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(36.dp),
            shape = RoundedCornerShape(10.dp),
            color = when {
                active -> activeColor.copy(alpha = if (tokens.isDark) 0.24f else 0.14f)
                tokens.isFlat -> MaterialTheme.colorScheme.surfaceContainerLow
                tokens.isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> androidx.compose.ui.graphics.Color.White
            },
            shadowElevation = when {
                tokens.isFlat -> 0.dp
                tokens.isDark -> 3.dp
                else -> 4.dp
            },
            border = BorderStroke(
                width = if (active) 1.3.dp else 1.dp,
                color = when {
                    active -> activeColor
                    tokens.isFlat -> MaterialTheme.colorScheme.outline
                    tokens.isDark -> androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
                }
            )
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (active) activeColor else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun BookSectionHeader(
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    topPadding: androidx.compose.ui.unit.Dp = 4.dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = 4.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}

@Composable
private fun BookPickerRowItem(
    book: BibleBookEntity,
    loadedMax: Int,
    readCountRaw: Int,
    activeLanguage: String,
    isCurrent: Boolean,
    displayIndex: Int? = null,
    onClick: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val localizedName = EthiopianCanonCatalog.displayName(book.bookNumber, activeLanguage, book.nameRu)
    val displayChapterCount = if (loadedMax > 0) loadedMax else book.chapterCount
    val readCount = readCountRaw.coerceAtMost(displayChapterCount)
    val bookProgress = if (displayChapterCount > 0) {
        (readCount.toFloat() / displayChapterCount.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val badgeLabel = when {
        EthiopianCanonCatalog.isApocryphaExtra(book.bookNumber) -> "АПК"
        EthiopianCanonCatalog.isEthiopianCanonUnique(book.bookNumber) -> "ЭК"
        book.isExtendedCanon -> "ВТ"
        book.testament == "NEW" -> s.badgeNT
        else -> s.badgeOT
    }
    val badgeColor = when {
        EthiopianCanonCatalog.isApocryphaExtra(book.bookNumber) -> MaterialTheme.colorScheme.secondary
        EthiopianCanonCatalog.isEthiopianCanonUnique(book.bookNumber) -> tokens.sacredGold
        book.isExtendedCanon -> MaterialTheme.colorScheme.primary
        book.testament == "NEW" -> tokens.sacredGold
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCurrent) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "%02d".format(displayIndex ?: book.bookNumber),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (loadedMax > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(28.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    localizedName,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, lineHeight = 19.sp),
                    color = if (loadedMax > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(6.dp))
                SacredPillBadge(text = badgeLabel, accentColor = badgeColor)
            }
            Text(
                if (loadedMax > 0) {
                    if (readCount > 0) "$readCount / $displayChapterCount ${s.chaptersUnit} • ${book.category}"
                    else "${book.category} • $displayChapterCount ${s.chaptersUnit}"
                } else "${book.category} • ${s.badgeImport}",
                style = MaterialTheme.typography.labelSmall,
                color = if (readCount > 0 && readCount >= displayChapterCount) tokens.statusReady else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (readCount > 0) {
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { bookProgress },
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = tokens.statusReady,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
        if (loadedMax > 0 && readCount >= displayChapterCount) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = s.chapterReadDone,
                tint = tokens.statusReady,
                modifier = Modifier.size(18.dp)
            )
        } else if (book.isExtendedCanon) {
            when {
                loadedMax == 0 -> SacredPillBadge(s.badgeImport, MaterialTheme.colorScheme.onSurfaceVariant)
                loadedMax < book.chapterCount -> SacredPillBadge(s.badgeExcerpt, tokens.sacredGold)
                else -> SacredPillBadge(s.badgeOffline, tokens.statusReady)
            }
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = s.selectBookOrChapter,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun BookPickerGridRow(
    booksRow: List<BibleBookEntity>,
    loadedBookChapters: Map<Int, Int>,
    readCountsByBook: Map<Int, Int>,
    activeLanguage: String,
    currentBookNumber: Int,
    onSelectBook: (BibleBookEntity) -> Unit
) {
    val tokens = LocalSacredNeon.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (i in 0 until 4) {
            val book = booksRow.getOrNull(i)
            if (book == null) {
                Spacer(Modifier.weight(1f))
            } else {
                val isCurrent = book.bookNumber == currentBookNumber
                val fullName = EthiopianCanonCatalog.displayName(book.bookNumber, activeLanguage, book.nameRu)
                val shortLabel = fullName.replace(Regex("^(Евангелие от |Євангеліє від |Книга )"), "")
                    .take(5)
                    .trim()
                    .ifBlank { book.code.take(4) }
                val readCount = readCountsByBook[book.bookNumber] ?: 0
                val loaded = (loadedBookChapters[book.bookNumber] ?: 0) > 0
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectBook(book) },
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isCurrent -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (isCurrent) 1.4.dp else 0.8.dp,
                        color = if (isCurrent) tokens.sacredGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                color = if (loaded || !book.isExtendedCanon) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (readCount > 0) {
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(tokens.statusReady)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
