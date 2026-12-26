package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SettingsVoice
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.BengaliTtsManager
import com.example.audio.GeminiTtsNarrator
import com.example.audio.GeminiVoicePreset
import com.example.audio.LocalSoundEffects
import com.example.audio.SfxType
import com.example.data.local.CommentEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.ReactionEntity
import com.example.data.model.HighlightColor
import com.example.data.model.ReactionType
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderThemeMode
import com.example.ui.components.estimateMinutesBn
import com.example.ui.components.toBanglaDigits
import com.example.ui.state.GolpoUiState
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.fontFamilyForStyle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    novelId: Int,
    initialChapterId: Int,
    state: GolpoUiState,
    highlightsFlowForChapter: (Int) -> Flow<List<HighlightEntity>>,
    reactionsFlowForChapter: (Int) -> Flow<List<ReactionEntity>>,
    commentsFlowForChapter: (Int) -> Flow<List<CommentEntity>>,
    onBack: () -> Unit,
    onSaveProgress: (Int, Int, Int, Int, Int, Boolean) -> Unit,
    onRecordMinutes: (Int) -> Unit,
    onAddHighlight: (Int, Int, Int, String, String, Long) -> Unit,
    onToggleReaction: (Int, String, ReactionEntity?) -> Unit,
    onAddComment: (Int, Int, String, String, Boolean) -> Unit,
    onUnlockChapter: (Int, Int) -> Unit,
    onThemeModeChange: (ReaderThemeMode) -> Unit,
    onFontStyleChange: (ReaderFontStyle) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onLineHeightChange: (Float) -> Unit,
    onParagraphSpacingChange: (Float) -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onTtsPitchChange: (Float) -> Unit,
    onTtsVoiceChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sfx = LocalSoundEffects.current
    BackHandler {
        sfx?.play(SfxType.PAGE_TURN)
        onBack()
    }

    val context = LocalContext.current
    val settings = state.readerSettings
    val mode = settings.themeMode
    val fontFamily = fontFamilyForStyle(settings.fontStyle)

    val novel = state.novels.firstOrNull { it.id == novelId } ?: return
    val chapters = remember(state.chapters, novelId) {
        state.chaptersByNovelId[novelId].orEmpty().sortedBy { it.chapterNumber }
    }
    var currentChapterId by remember(novelId, initialChapterId) { mutableStateOf(initialChapterId) }
    val currentIndex = chapters.indexOfFirst { it.id == currentChapterId }.coerceAtLeast(0)
    val chapter = chapters.getOrNull(currentIndex) ?: return

    val isUnlocked = !chapter.isLocked || settings.unlockedChapterIds.contains(chapter.id)

    val highlights by highlightsFlowForChapter(chapter.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val reactions by reactionsFlowForChapter(chapter.id).collectAsStateWithLifecycle(initialValue = emptyList())
    val comments by commentsFlowForChapter(chapter.id).collectAsStateWithLifecycle(initialValue = emptyList())

    val paragraphs = remember(chapter.content) {
        chapter.content.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
    }

    var chromeVisible by remember { mutableStateOf(true) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showTocSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var selectedParagraphForHighlight by remember { mutableStateOf<Pair<Int, String>?>(null) }

    // Gemini AI Studio Narrator (Enzo, Finn-style Puck, Charon, Fenrir, Aoede, Kore, Zephyr) + offline Android TTS
    val geminiNarrator = remember { GeminiTtsNarrator() }
    val geminiState by geminiNarrator.state.collectAsStateWithLifecycle()

    val ttsManager = remember(context) {
        BengaliTtsManager(
            context = context,
            initialVoiceId = settings.ttsVoiceId,
            initialRate = settings.ttsRate,
            initialPitch = settings.ttsPitch,
        )
    }
    val ttsState by ttsManager.state.collectAsStateWithLifecycle()

    val activeVoicePreset = remember(settings.ttsVoiceId) {
        GeminiVoicePreset.fromId(settings.ttsVoiceId)
    }

    var autoAdvanceEnabled by remember { mutableStateOf(false) }
    var pendingAutoStartChapterId by remember { mutableStateOf<Int?>(null) }
    var usingDeviceOfflineForSession by remember { mutableStateOf(false) }

    val isUsingDevice = usingDeviceOfflineForSession || !activeVoicePreset.isAiStudioVoice
    val isAnyLoading = geminiState.isLoading && !isUsingDevice
    val isAnyPaused = if (isUsingDevice) ttsState.isPaused else geminiState.isPaused
    val isAnySpeaking = if (isUsingDevice) ttsState.isSpeaking else (geminiState.isSpeaking || geminiState.isLoading)
    val isAudioBarVisible = isAnySpeaking || isAnyPaused || geminiState.error != null

    val activeSpeakingIdx = when {
        !isUsingDevice && (geminiState.isSpeaking || geminiState.isLoading) -> geminiState.speakingParagraphIndex
        isUsingDevice && ttsState.isSpeaking -> ttsState.speakingParagraphIndex
        else -> -1
    }

    val stopAllNarration: () -> Unit = {
        autoAdvanceEnabled = false
        pendingAutoStartChapterId = null
        usingDeviceOfflineForSession = false
        geminiNarrator.stop()
        ttsManager.stop()
    }

    val currentChapters by rememberUpdatedState(chapters)
    val currentChapterIdx by rememberUpdatedState(currentIndex)
    val currentChapterObj by rememberUpdatedState(chapter)
    val currentParagraphCount by rememberUpdatedState(paragraphs.size)
    val currentAutoAdvance by rememberUpdatedState(autoAdvanceEnabled)

    // Uses updated Compose state so sequential auto-advance across chapters never sees stale indices
    val handleChapterCompleted: () -> Unit = {
        val list = currentChapters
        val idx = currentChapterIdx
        val currChap = currentChapterObj
        if (currentAutoAdvance && idx < list.lastIndex) {
            val nextChap = list[idx + 1]
            onSaveProgress(novel.id, currChap.id, currChap.chapterNumber, list.size, currentParagraphCount, true)
            sfx?.play(SfxType.PAGE_TURN)
            pendingAutoStartChapterId = nextChap.id
            currentChapterId = nextChap.id
        } else {
            autoAdvanceEnabled = false
            pendingAutoStartChapterId = null
            if (idx >= list.lastIndex) {
                sfx?.play(SfxType.CHIME)
                Toast.makeText(context, "সম্পূর্ণ উপন্যাস পাঠ শেষ হয়েছে!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val startNarration: (Int, Boolean) -> Unit = { startIdx, forceDeviceOffline ->
        geminiNarrator.stop()
        ttsManager.stop()
        autoAdvanceEnabled = true
        usingDeviceOfflineForSession = forceDeviceOffline
        val useOffline = forceDeviceOffline || !activeVoicePreset.isAiStudioVoice
        if (!useOffline) {
            geminiNarrator.speakParagraphs(
                paragraphs = paragraphs,
                startIndex = startIdx,
                voicePreset = activeVoicePreset,
                onChapterCompleted = handleChapterCompleted,
            )
        } else {
            ttsManager.speakParagraphs(
                paragraphs = paragraphs,
                startIndex = startIdx,
                onChapterCompleted = handleChapterCompleted,
            )
        }
    }

    val togglePlayPause: () -> Unit = {
        if (isAnyPaused) {
            if (isUsingDevice) ttsManager.resume() else geminiNarrator.resume()
        } else if (isAnySpeaking) {
            if (isUsingDevice) ttsManager.pause() else geminiNarrator.pause()
        } else {
            startNarration(0, usingDeviceOfflineForSession)
        }
    }

    LaunchedEffect(settings.ttsRate, settings.ttsPitch, settings.ttsVoiceId) {
        ttsManager.updateSettings(settings.ttsRate, settings.ttsPitch, settings.ttsVoiceId)
    }

    DisposableEffect(geminiNarrator, ttsManager) {
        onDispose {
            geminiNarrator.release()
            ttsManager.release()
        }
    }

    // Auto-start narration when seamlessly advancing to the next chapter; otherwise stop manual change
    LaunchedEffect(chapter.id) {
        if (pendingAutoStartChapterId == chapter.id) {
            pendingAutoStartChapterId = null
            val useOffline = usingDeviceOfflineForSession || !activeVoicePreset.isAiStudioVoice
            if (!useOffline) {
                geminiNarrator.speakParagraphs(
                    paragraphs = paragraphs,
                    startIndex = 0,
                    voicePreset = activeVoicePreset,
                    onChapterCompleted = handleChapterCompleted,
                )
            } else {
                ttsManager.speakParagraphs(
                    paragraphs = paragraphs,
                    startIndex = 0,
                    onChapterCompleted = handleChapterCompleted,
                )
            }
        } else if (isAnySpeaking || isAnyPaused) {
            stopAllNarration()
        }
    }

    LaunchedEffect(chapter.id) {
        while (true) {
            delay(60_000L)
            onRecordMinutes(1)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(chapter.id) {
        listState.scrollToItem(0)
        onSaveProgress(novel.id, chapter.id, chapter.chapterNumber, chapters.size, 0, false)
    }

    // Smoothly auto-scroll to whichever paragraph is being read aloud
    LaunchedEffect(activeSpeakingIdx) {
        if (isAnySpeaking && activeSpeakingIdx in paragraphs.indices) {
            runCatching { listState.animateScrollToItem(activeSpeakingIdx + 1) }
        }
    }

    LaunchedEffect(chapter.id, paragraphs.size) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { (firstIdx, lastIdx) ->
                val atBottom = lastIdx != null && lastIdx >= paragraphs.size
                onSaveProgress(novel.id, chapter.id, chapter.chapterNumber, chapters.size, firstIdx, atBottom && isUnlocked)
            }
    }

    val readProgress by remember(paragraphs.size) {
        derivedStateOf {
            if (paragraphs.isEmpty()) 0f
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            (lastVisible.toFloat() / (paragraphs.size + 1).toFloat()).coerceIn(0f, 1f)
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val goPrev: () -> Unit = {
        if (currentIndex > 0) {
            sfx?.play(SfxType.PAGE_TURN)
            currentChapterId = chapters[currentIndex - 1].id
        }
    }
    val goNext: () -> Unit = {
        if (currentIndex < chapters.lastIndex) {
            sfx?.play(SfxType.PAGE_TURN)
            currentChapterId = chapters[currentIndex + 1].id
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(mode.background)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft, Key.PageUp -> { goPrev(); true }
                        Key.DirectionRight, Key.PageDown -> { goNext(); true }
                        Key.Spacebar -> { chromeVisible = !chromeVisible; true }
                        else -> false
                    }
                } else false
            },
    ) {
        if (!isUnlocked) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(74.dp).clip(CircleShape).background(mode.surface).border(1.5.dp, mode.divider, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = mode.accent, modifier = Modifier.size(36.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "অধ্যায় ${chapter.chapterNumber.toBanglaDigits()}: ${chapter.titleBn}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = fontFamily, color = mode.textPrimary),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "এই প্রিমিয়াম অধ্যায়টি খুলতে ${chapter.coinCost.toBanglaDigits()} কয়েন প্রয়োজন। আপনার কাছে আছে ${settings.coins.toBanglaDigits()} কয়েন।",
                    style = MaterialTheme.typography.bodyMedium.copy(color = mode.textSecondary),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        if (settings.coins >= chapter.coinCost) {
                            sfx?.play(SfxType.CHIME)
                            onUnlockChapter(chapter.id, chapter.coinCost)
                        } else {
                            Toast.makeText(context, "পর্যাপ্ত কয়েন নেই — আড্ডা পাতায় ফ্রি কয়েন নিন।", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("unlock_chapter_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = mode.accent, contentColor = Color.White),
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${chapter.coinCost.toBanglaDigits()} কয়েনে অধ্যায় খুলুন")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = goPrev, modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("আগের অধ্যায়ে ফিরুন", color = mode.textPrimary)
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        sfx?.play(SfxType.TAP)
                        chromeVisible = !chromeVisible
                    },
                contentPadding = PaddingValues(top = statusBarTop + 72.dp, bottom = navBarBottom + 116.dp, start = 26.dp, end = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Column(
                        modifier = Modifier.widthIn(max = 660.dp).fillMaxWidth().padding(top = 8.dp, bottom = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = novel.titleBn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = fontFamily,
                                color = mode.textSecondary.copy(alpha = 0.80f),
                                letterSpacing = 0.6.sp,
                            ),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HorizontalDivider(modifier = Modifier.width(24.dp), color = mode.accent.copy(alpha = 0.55f), thickness = 1.dp)
                            Text(
                                text = "অধ্যায় ${chapter.chapterNumber.toBanglaDigits()}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = fontFamily,
                                    color = mode.accent,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            HorizontalDivider(modifier = Modifier.width(24.dp), color = mode.accent.copy(alpha = 0.55f), thickness = 1.dp)
                        }
                        Text(
                            text = chapter.titleBn,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = fontFamily,
                                color = mode.textPrimary,
                                lineHeight = 40.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = estimateMinutesBn(chapter.wordCount),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = fontFamily,
                                color = mode.textSecondary.copy(alpha = 0.75f),
                            ),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(mode.accent.copy(alpha = 0.55f)),
                        )
                    }
                }

                itemsIndexed(paragraphs, key = { idx, _ -> "${chapter.id}_p_$idx" }) { idx, para ->
                    val paraHighlight = highlights.firstOrNull { it.paragraphIndex == idx }
                    val isBeingSpoken = isAnySpeaking && activeSpeakingIdx == idx
                    Box(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .padding(bottom = settings.paragraphSpacingDp.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isBeingSpoken -> mode.accent.copy(alpha = 0.16f)
                                    paraHighlight != null -> Color(paraHighlight.colorHex).copy(alpha = if (mode.isDark) 0.28f else 0.48f)
                                    else -> Color.Transparent
                                },
                            )
                            .then(
                                if (isBeingSpoken) Modifier.border(1.5.dp, mode.accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                else Modifier,
                            )
                            .clickable {
                                sfx?.play(SfxType.POP)
                                selectedParagraphForHighlight = idx to para
                            }
                            .padding(
                                horizontal = if (paraHighlight != null || isBeingSpoken) 12.dp else 0.dp,
                                vertical = if (paraHighlight != null || isBeingSpoken) 8.dp else 2.dp,
                            ),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (isBeingSpoken) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = mode.accent, modifier = Modifier.size(14.dp))
                                    Text("পড়া হচ্ছে…", style = MaterialTheme.typography.labelSmall.copy(color = mode.accent, fontWeight = FontWeight.Bold))
                                }
                            }
                            Text(
                                text = para,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = fontFamily,
                                    fontSize = settings.fontSizeSp.sp,
                                    lineHeight = (settings.fontSizeSp * settings.lineHeightMultiplier).sp,
                                    letterSpacing = 0.12.sp,
                                    color = mode.textPrimary,
                                    fontWeight = if (settings.fontStyle == ReaderFontStyle.BALOO_DA_2) FontWeight.Medium else FontWeight.Normal,
                                ),
                            )
                            if (paraHighlight != null && paraHighlight.note.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.BorderColor, contentDescription = null, tint = mode.accent, modifier = Modifier.size(13.dp))
                                    Text(paraHighlight.note, style = MaterialTheme.typography.labelSmall.copy(color = mode.textSecondary, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }

                // Chapter End Controls, Reactions & Comments
                item {
                    Column(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        HorizontalDivider(color = mode.divider)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = goPrev,
                                enabled = currentIndex > 0,
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, mode.divider),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = if (currentIndex > 0) mode.textPrimary else mode.textSecondary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("আগের অধ্যায়", color = if (currentIndex > 0) mode.textPrimary else mode.textSecondary)
                            }
                            Button(
                                onClick = goNext,
                                enabled = currentIndex < chapters.lastIndex,
                                modifier = Modifier.weight(1f).heightIn(min = 50.dp).testTag("next_chapter_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = mode.accent, contentColor = Color.White),
                            ) {
                                Text(if (currentIndex < chapters.lastIndex) "পরের অধ্যায়" else "সমাপ্ত")
                                if (currentIndex < chapters.lastIndex) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        Text("এই অধ্যায়টি আপনার কেমন লাগল?", style = MaterialTheme.typography.titleMedium.copy(color = mode.textPrimary))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val reactionIcons = listOf(Icons.Rounded.Favorite, Icons.Rounded.SentimentVerySatisfied, Icons.Rounded.AutoAwesome, Icons.Rounded.CheckCircle)
                            ReactionType.entries.forEachIndexed { idx, rType ->
                                val rec = reactions.firstOrNull { it.reactionType == rType.id }
                                val selected = rec?.selectedByUser == true
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            sfx?.play(SfxType.POP)
                                            onToggleReaction(chapter.id, rType.id, rec)
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) mode.accent.copy(alpha = 0.20f) else mode.surface,
                                    border = BorderStroke(1.5.dp, if (selected) mode.accent else mode.divider),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Icon(reactionIcons[idx], contentDescription = rType.labelBn, tint = if (selected) mode.accent else mode.textSecondary, modifier = Modifier.size(22.dp))
                                        Text((rec?.count ?: 0).toBanglaDigits(), style = MaterialTheme.typography.labelSmall.copy(color = mode.textPrimary, fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }

                        var commentText by remember { mutableStateOf("") }
                        var markAsSpoiler by remember { mutableStateOf(false) }

                        Text("পাঠক মন্তব্য (${comments.size.toBanglaDigits()})", style = MaterialTheme.typography.titleMedium.copy(color = mode.textPrimary))
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it },
                            placeholder = { Text("আপনার অনুভূতি লিখুন…", color = mode.textSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { markAsSpoiler = !markAsSpoiler }.padding(end = 8.dp)) {
                                Checkbox(checked = markAsSpoiler, onCheckedChange = { markAsSpoiler = it })
                                Text("স্পয়লার হিসেবে লুকান", style = MaterialTheme.typography.labelMedium.copy(color = mode.textSecondary))
                            }
                            Button(
                                enabled = commentText.isNotBlank(),
                                onClick = {
                                    sfx?.play(SfxType.CHIME)
                                    onAddComment(novel.id, chapter.id, "পাঠক বন্ধু", commentText, markAsSpoiler)
                                    commentText = ""
                                    markAsSpoiler = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = mode.accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) { Text("পোস্ট করুন") }
                        }

                        comments.forEach { comment ->
                            SpoilerCommentCard(comment = comment, textColor = mode.textPrimary, subTextColor = mode.textSecondary, surfaceColor = mode.surface, borderColor = mode.divider)
                        }
                    }
                }
            }
        }

        // Subtle always-on edge reading progress hairline (book-like, zero panel clutter)
        LinearProgressIndicator(
            progress = { readProgress },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(2.5.dp),
            color = mode.accent.copy(alpha = 0.85f),
            trackColor = Color.Transparent,
            strokeCap = StrokeCap.Round,
        )

        // Minimal Floating Book-Style Controls (no opaque web header bar)
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop + 10.dp, start = 14.dp, end = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = mode.surface.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, mode.divider.copy(alpha = 0.7f)),
                    shadowElevation = 2.dp,
                ) {
                    IconButton(
                        onClick = { sfx?.play(SfxType.PAGE_TURN); onBack() },
                        modifier = Modifier.testTag("reader_back_button"),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "পেছনে যান",
                            tint = mode.textPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Compact floating action cluster (Audio, Narrator Voice, TOC)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = mode.surface.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, mode.divider.copy(alpha = 0.7f)),
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    ) {
                        IconButton(
                            onClick = {
                                sfx?.play(SfxType.TAP)
                                if (isAnySpeaking || isAnyPaused) {
                                    stopAllNarration()
                                } else {
                                    startNarration(0, false)
                                }
                            },
                            modifier = Modifier.testTag("reader_tts_button"),
                        ) {
                            if (isAnyLoading) {
                                CircularProgressIndicator(
                                    color = mode.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = if (isAnySpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = "অডিও পাঠ",
                                    tint = if (isAnySpeaking) mode.accent else mode.textPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = { sfx?.play(SfxType.TAP); showVoiceSheet = true },
                            modifier = Modifier.testTag("reader_voice_button"),
                        ) {
                            Icon(
                                Icons.Rounded.RecordVoiceOver,
                                contentDescription = "কণ্ঠ নির্বাচন",
                                tint = mode.textPrimary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        IconButton(
                            onClick = { sfx?.play(SfxType.TAP); showTocSheet = true },
                            modifier = Modifier.testTag("reader_toc_button"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.FormatListBulleted,
                                contentDescription = "সূচিপত্র",
                                tint = mode.textPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        // Floating Audiobook Mini-Player (when listening continuously or displaying Studio TTS error)
        AnimatedVisibility(
            visible = isAudioBarVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarBottom + 14.dp, start = 14.dp, end = 14.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                shape = RoundedCornerShape(22.dp),
                color = mode.surface.copy(alpha = 0.97f),
                border = BorderStroke(1.5.dp, if (geminiState.error != null) MaterialTheme.colorScheme.error else mode.accent.copy(alpha = 0.55f)),
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val studioError = geminiState.error
                    if (studioError != null && !isUsingDevice) {
                        Text(
                            text = studioError,
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    sfx?.play(SfxType.TAP)
                                    startNarration(activeSpeakingIdx.coerceAtLeast(0), false)
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = mode.accent),
                            ) {
                                Text("আবার চেষ্টা করুন")
                            }
                            OutlinedButton(
                                onClick = {
                                    sfx?.play(SfxType.TAP)
                                    geminiNarrator.clearError()
                                    startNarration(activeSpeakingIdx.coerceAtLeast(0), true)
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("অফলাইন বাংলা কণ্ঠ", color = mode.textPrimary)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isAnyLoading) {
                                CircularProgressIndicator(
                                    color = mode.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = if (isAnyPaused) mode.textSecondary else mode.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUsingDevice) "অফলাইন বাংলা কণ্ঠ" else activeVoicePreset.labelBn,
                                    style = MaterialTheme.typography.labelLarge.copy(color = mode.textPrimary, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = buildString {
                                        append("অধ্যায় ${chapter.chapterNumber.toBanglaDigits()}/${chapters.size.toBanglaDigits()} • ")
                                        append(
                                            when {
                                                isAnyLoading -> "স্টুডিও অডিও তৈরি হচ্ছে…"
                                                isAnyPaused -> "বিরতিতে আছে"
                                                else -> "ধারাবাহিকভাবে চলছে"
                                            },
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(color = mode.textSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (currentIndex > 0) {
                                        sfx?.play(SfxType.PAGE_TURN)
                                        pendingAutoStartChapterId = chapters[currentIndex - 1].id
                                        currentChapterId = chapters[currentIndex - 1].id
                                    }
                                },
                                enabled = currentIndex > 0,
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "আগের অধ্যায়", tint = if (currentIndex > 0) mode.textPrimary else mode.textSecondary.copy(alpha = 0.35f))
                            }
                            Surface(
                                shape = CircleShape,
                                color = mode.accent,
                            ) {
                                IconButton(
                                    onClick = { sfx?.play(SfxType.TAP); togglePlayPause() },
                                    modifier = Modifier.testTag("mini_player_play_pause"),
                                ) {
                                    Icon(
                                        imageVector = if (isAnyPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = if (isAnyPaused) "চালান" else "বিরতি",
                                        tint = Color.White,
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (currentIndex < chapters.lastIndex) {
                                        sfx?.play(SfxType.PAGE_TURN)
                                        pendingAutoStartChapterId = chapters[currentIndex + 1].id
                                        currentChapterId = chapters[currentIndex + 1].id
                                    }
                                },
                                enabled = currentIndex < chapters.lastIndex,
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "পরের অধ্যায়", tint = if (currentIndex < chapters.lastIndex) mode.textPrimary else mode.textSecondary.copy(alpha = 0.35f))
                            }
                            IconButton(
                                onClick = { sfx?.play(SfxType.TAP); stopAllNarration() },
                                modifier = Modifier.testTag("mini_player_stop"),
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "বন্ধ করুন", tint = mode.textPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Minimal Floating Bottom Capsule (shown when Audiobook Mini-Player is hidden)
        AnimatedVisibility(
            visible = chromeVisible && !isAudioBarVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarBottom + 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = mode.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, mode.divider.copy(alpha = 0.8f)),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(onClick = goPrev, enabled = currentIndex > 0) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "আগের অধ্যায়",
                            tint = if (currentIndex > 0) mode.textPrimary else mode.textSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { sfx?.play(SfxType.TAP); showAppearanceSheet = true }
                            .padding(horizontal = 14.dp)
                            .testTag("reader_appearance_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.TextFields, contentDescription = null, tint = mode.accent, modifier = Modifier.size(19.dp))
                        Text(
                            text = "${settings.fontStyle.labelBn} • ${settings.fontSizeSp.toInt().toBanglaDigits()}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = fontFamily,
                                color = mode.textPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    IconButton(onClick = goNext, enabled = currentIndex < chapters.lastIndex) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "পরের অধ্যায়",
                            tint = if (currentIndex < chapters.lastIndex) mode.textPrimary else mode.textSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }

    // Appearance Sheet with 4 Reader Themes & ALL 5 Bengali Fonts
    if (showAppearanceSheet) {
        ModalBottomSheet(onDismissRequest = { showAppearanceSheet = false }, containerColor = mode.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("পাঠের পরিবেশ ও বাংলা ফন্ট", style = MaterialTheme.typography.titleLarge.copy(color = mode.textPrimary))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderThemeMode.entries.forEach { tMode ->
                        val selected = mode == tMode
                        Surface(
                            modifier = Modifier.weight(1f).heightIn(min = 60.dp).clip(RoundedCornerShape(14.dp)).clickable { sfx?.play(SfxType.TAP); onThemeModeChange(tMode) }.testTag("theme_mode_${tMode.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = tMode.background,
                            border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) OrangeDeep else tMode.divider),
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text("অ", style = MaterialTheme.typography.titleMedium.copy(color = tMode.textPrimary, fontWeight = FontWeight.Bold))
                                Text(tMode.labelBn, style = MaterialTheme.typography.labelSmall.copy(color = tMode.textSecondary, fontSize = 10.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // All 5 Bengali Fonts
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ReaderFontStyle.entries, key = { it.id }) { style ->
                        val selected = settings.fontStyle == style
                        Surface(
                            modifier = Modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).clickable { sfx?.play(SfxType.TAP); onFontStyleChange(style) }.testTag("font_style_${style.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) mode.accent.copy(alpha = 0.18f) else mode.background,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) mode.accent else mode.divider),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(style.labelBn, style = MaterialTheme.typography.titleSmall.copy(fontFamily = fontFamilyForStyle(style), color = mode.textPrimary, fontWeight = FontWeight.Bold))
                                Text(style.tagBn, style = MaterialTheme.typography.labelSmall.copy(color = mode.accent))
                            }
                        }
                    }
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("অক্ষরের আকার", style = MaterialTheme.typography.labelLarge.copy(color = mode.textPrimary))
                        Text("${settings.fontSizeSp.toInt().toBanglaDigits()} sp", style = MaterialTheme.typography.labelMedium.copy(color = mode.accent))
                    }
                    Slider(value = settings.fontSizeSp, onValueChange = onFontSizeChange, valueRange = 15f..25f, colors = SliderDefaults.colors(thumbColor = mode.accent, activeTrackColor = mode.accent))
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("লাইনের ফাঁকা জায়গা", style = MaterialTheme.typography.labelLarge.copy(color = mode.textPrimary))
                        Text("${String.format(Locale.US, "%.2f", settings.lineHeightMultiplier)}x", style = MaterialTheme.typography.labelMedium.copy(color = mode.accent))
                    }
                    Slider(value = settings.lineHeightMultiplier, onValueChange = onLineHeightChange, valueRange = 1.75f..2.25f, colors = SliderDefaults.colors(thumbColor = mode.accent, activeTrackColor = mode.accent))
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("অনুচ্ছেদের ব্যবধান", style = MaterialTheme.typography.labelLarge.copy(color = mode.textPrimary))
                        Text("${settings.paragraphSpacingDp.toInt().toBanglaDigits()} dp", style = MaterialTheme.typography.labelMedium.copy(color = mode.accent))
                    }
                    Slider(value = settings.paragraphSpacingDp, onValueChange = onParagraphSpacingChange, valueRange = 8f..28f, colors = SliderDefaults.colors(thumbColor = mode.accent, activeTrackColor = mode.accent))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Gemini Studio Narrator Voice Sheet (Enzo, Finn-style Puck, Charon, Fenrir, Aoede, Kore + Offline Device TTS)
    if (showVoiceSheet) {
        ModalBottomSheet(onDismissRequest = { showVoiceSheet = false }, containerColor = mode.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("স্টুডিও বর্ণনাকারী কণ্ঠ (Gemini TTS)", style = MaterialTheme.typography.titleLarge.copy(color = mode.textPrimary))
                Text(
                    text = "সক্রিয় কণ্ঠ: ${activeVoicePreset.labelBn}",
                    style = MaterialTheme.typography.bodySmall.copy(color = mode.accent, fontWeight = FontWeight.Bold),
                )

                GeminiVoicePreset.entries.forEach { preset ->
                    val picked = activeVoicePreset == preset
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                sfx?.play(SfxType.TAP)
                                onTtsVoiceChange(preset.id)
                            }
                            .testTag("reader_voice_${preset.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (picked) mode.accent.copy(alpha = 0.16f) else mode.background,
                        border = BorderStroke(if (picked) 2.dp else 1.dp, if (picked) mode.accent else mode.divider),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.labelBn, style = MaterialTheme.typography.bodyMedium.copy(color = mode.textPrimary, fontWeight = FontWeight.Bold))
                                Text(preset.descriptionBn, style = MaterialTheme.typography.labelSmall.copy(color = mode.textSecondary))
                            }
                            if (picked) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = mode.accent)
                        }
                    }
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("অফলাইন কণ্ঠের গতি", style = MaterialTheme.typography.labelLarge.copy(color = mode.textPrimary))
                        Text("${String.format(Locale.US, "%.2f", settings.ttsRate)}x", style = MaterialTheme.typography.labelMedium.copy(color = mode.accent))
                    }
                    Slider(value = settings.ttsRate, onValueChange = onTtsRateChange, valueRange = 0.65f..1.35f, colors = SliderDefaults.colors(thumbColor = mode.accent, activeTrackColor = mode.accent))
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("অফলাইন কণ্ঠের সুর (Pitch)", style = MaterialTheme.typography.labelLarge.copy(color = mode.textPrimary))
                        Text("${String.format(Locale.US, "%.2f", settings.ttsPitch)}x", style = MaterialTheme.typography.labelMedium.copy(color = mode.accent))
                    }
                    Slider(value = settings.ttsPitch, onValueChange = onTtsPitchChange, valueRange = 0.80f..1.25f, colors = SliderDefaults.colors(thumbColor = mode.accent, activeTrackColor = mode.accent))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            sfx?.play(SfxType.TAP)
                            runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.SettingsVoice, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ভয়েস প্যাক", color = mode.textPrimary)
                    }
                    Button(
                        onClick = {
                            sfx?.play(SfxType.CHIME)
                            if (isAnySpeaking || isAnyPaused) stopAllNarration() else startNarration(0, false)
                            showVoiceSheet = false
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = mode.accent),
                    ) {
                        Icon(if (isAnySpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAnySpeaking) "বন্ধ করুন" else "শুনুন")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showTocSheet) {
        ModalBottomSheet(onDismissRequest = { showTocSheet = false }, containerColor = mode.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("সূচিপত্র — ${novel.titleBn}", style = MaterialTheme.typography.titleLarge.copy(color = mode.textPrimary))
                chapters.forEach { chap ->
                    val active = chap.id == chapter.id
                    Surface(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).clickable {
                            sfx?.play(SfxType.PAGE_TURN)
                            currentChapterId = chap.id
                            showTocSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) mode.accent.copy(alpha = 0.16f) else mode.background,
                        border = BorderStroke(1.dp, if (active) mode.accent else mode.divider),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("অধ্যায় ${chap.chapterNumber.toBanglaDigits()}: ${chap.titleBn}", style = MaterialTheme.typography.titleSmall.copy(color = mode.textPrimary), modifier = Modifier.weight(1f))
                            if (chap.isLocked && !settings.unlockedChapterIds.contains(chap.id)) Icon(Icons.Rounded.Lock, contentDescription = "লক করা", tint = mode.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    val targetPara = selectedParagraphForHighlight
    if (targetPara != null) {
        var noteText by remember(targetPara.first) { mutableStateOf("") }
        var pickedHex by remember { mutableLongStateOf(HighlightColor.AMBER.hex) }
        ModalBottomSheet(onDismissRequest = { selectedParagraphForHighlight = null }, containerColor = mode.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("হাইলাইট, নোট ও এখান থেকে শুনুন", style = MaterialTheme.typography.titleLarge.copy(color = mode.textPrimary))
                Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(pickedHex).copy(alpha = 0.55f)).padding(12.dp)) {
                    Text(targetPara.second, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF1A1412)), maxLines = 4, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HighlightColor.entries.forEach { color ->
                        val selected = pickedHex == color.hex
                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(color.hex)).border(if (selected) 3.dp else 1.dp, if (selected) mode.accent else mode.divider, CircleShape).clickable { sfx?.play(SfxType.TAP); pickedHex = color.hex })
                    }
                }
                OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("ব্যক্তিগত নোট (ঐচ্ছিক)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            sfx?.play(SfxType.TAP)
                            startNarration(targetPara.first, false)
                            selectedParagraphForHighlight = null
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("শুনুন", color = mode.textPrimary)
                    }
                    OutlinedButton(
                        onClick = {
                            sfx?.play(SfxType.TAP)
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("GolpoSetu Quote", targetPara.second))
                            Toast.makeText(context, "কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                            selectedParagraphForHighlight = null
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Button(
                        onClick = {
                            sfx?.play(SfxType.CHIME)
                            onAddHighlight(novel.id, chapter.id, targetPara.first, targetPara.second, noteText, pickedHex)
                            Toast.makeText(context, "হাইলাইট সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
                            selectedParagraphForHighlight = null
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = mode.accent, contentColor = Color.White),
                    ) { Text("সংরক্ষণ") }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
