package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.LocalSoundEffects
import com.example.audio.SfxType
import com.example.ui.components.GlobalSettingsSheet
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NovelDetailScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.state.GolpoSetuViewModel
import com.example.ui.theme.LocalGolpoColors
import kotlinx.coroutines.launch

private enum class MainTab(
    val labelBn: String,
    val icon: ImageVector,
    val testTag: String,
) {
    HOME("হোম", Icons.Rounded.Home, "nav_home"),
    EXPLORE("অন্বেষণ", Icons.Rounded.Explore, "nav_explore"),
    LIBRARY("লাইব্রেরি", Icons.Rounded.LibraryBooks, "nav_library"),
    COMMUNITY("আড্ডা", Icons.Rounded.Groups, "nav_community"),
}

private sealed interface OverlayRoute {
    data class NovelDetail(val novelId: Int) : OverlayRoute
    data class Reader(val novelId: Int, val chapterId: Int) : OverlayRoute
}

@Composable
fun GolpoSetuApp(
    viewModel: GolpoSetuViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val webImportState by viewModel.webImportState.collectAsStateWithLifecycle()
    val fullBookSyncState by viewModel.fullBookSyncState.collectAsStateWithLifecycle()
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var overlayStack by remember { mutableStateOf<List<OverlayRoute>>(emptyList()) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val extras = LocalGolpoColors.current
    val sfx = LocalSoundEffects.current

    val showToast: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val openNovelDetail: (Int) -> Unit = { novelId ->
        sfx?.play(SfxType.PAGE_TURN)
        overlayStack = overlayStack + OverlayRoute.NovelDetail(novelId)
    }

    val openReader: (Int, Int) -> Unit = { novelId, chapterId ->
        sfx?.play(SfxType.PAGE_TURN)
        overlayStack = overlayStack + OverlayRoute.Reader(novelId, chapterId)
    }

    val popOverlay: () -> Unit = {
        if (overlayStack.isNotEmpty()) {
            sfx?.play(SfxType.PAGE_TURN)
            overlayStack = overlayStack.dropLast(1)
        }
    }

    val topOverlay = overlayStack.lastOrNull()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        when (topOverlay) {
            is OverlayRoute.Reader -> {
                ReaderScreen(
                    novelId = topOverlay.novelId,
                    initialChapterId = topOverlay.chapterId,
                    state = state,
                    highlightsFlowForChapter = { viewModel.observeHighlightsForChapter(it) },
                    reactionsFlowForChapter = { viewModel.observeReactionsForChapter(it) },
                    commentsFlowForChapter = { viewModel.observeCommentsForChapter(it) },
                    onBack = popOverlay,
                    onSaveProgress = viewModel::saveReadingProgress,
                    onRecordMinutes = viewModel::recordReadingMinutes,
                    onAddHighlight = viewModel::addHighlight,
                    onToggleReaction = viewModel::toggleReaction,
                    onAddComment = viewModel::addComment,
                    onUnlockChapter = viewModel::unlockChapter,
                    onThemeModeChange = viewModel::setThemeMode,
                    onFontStyleChange = viewModel::setFontStyle,
                    onFontSizeChange = viewModel::setFontSize,
                    onLineHeightChange = viewModel::setLineHeight,
                    onParagraphSpacingChange = viewModel::setParagraphSpacing,
                    onTtsRateChange = viewModel::setTtsRate,
                    onTtsPitchChange = viewModel::setTtsPitch,
                    onTtsVoiceChange = viewModel::setTtsVoiceId,
                )
            }

            is OverlayRoute.NovelDetail -> {
                NovelDetailScreen(
                    novelId = topOverlay.novelId,
                    state = state,
                    fullBookSyncState = fullBookSyncState,
                    commentsFlow = viewModel.observeCommentsForNovel(topOverlay.novelId),
                    onBack = popOverlay,
                    onReadChapter = openReader,
                    onSetShelf = { nid, shelf ->
                        sfx?.play(SfxType.CHIME)
                        viewModel.setBookmarkShelf(nid, shelf)
                        showToast(if (shelf != null) "‘${shelf.labelBn}’ শেল্ফে যোগ করা হয়েছে" else "লাইব্রেরি থেকে সরানো হয়েছে")
                    },
                    onToggleFollowAuthor = { author ->
                        sfx?.play(SfxType.POP)
                        viewModel.toggleAuthorFollow(author)
                        showToast(if (!author.isFollowed) "${author.nameBn}-কে অনুসরণ করছেন" else "অনুসরণ বাতিল করা হয়েছে")
                    },
                    onToggleNovelDownload = { nid, currentlyAll ->
                        sfx?.play(SfxType.CHIME)
                        viewModel.toggleNovelDownload(nid, currentlyAll)
                        showToast(if (!currentlyAll) "সব অধ্যায় অফলাইনে সংরক্ষিত হয়েছে" else "অফলাইন কপি সরানো হয়েছে")
                    },
                    onToggleChapterDownload = { cid, currentlyDl ->
                        sfx?.play(SfxType.TAP)
                        viewModel.toggleChapterDownload(cid, currentlyDl)
                    },
                    onLoadFullNovel = { nid, title, authorName ->
                        sfx?.play(SfxType.TAP)
                        viewModel.syncWholeNovel(nid, title, authorName)
                    },
                )
            }

            null -> {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp,
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            sfx?.play(SfxType.TAP)
                                            activeTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.labelBn,
                                                modifier = Modifier.size(if (selected) 27.dp else 24.dp),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.labelBn,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                ),
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = extras.amberChip,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.testTag(tab.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isExpanded) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            sfx?.play(SfxType.TAP)
                                            activeTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.labelBn,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        },
                                        label = { Text(tab.labelBn, fontWeight = FontWeight.Bold) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = extras.amberChip,
                                        ),
                                    )
                                }
                            }
                        }

                        val contentModifier = Modifier.weight(1f).fillMaxSize()

                        when (activeTab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    state = state,
                                    onNovelClick = openNovelDetail,
                                    onResumeClick = openReader,
                                    onCategorySelected = viewModel::selectCategory,
                                    onMoodSelected = viewModel::selectMood,
                                    onOpenSearch = { activeTab = MainTab.EXPLORE },
                                    onOpenAllCategories = { activeTab = MainTab.EXPLORE },
                                    onOpenSettings = { showSettingsSheet = true },
                                    onOpenWebImport = {
                                        activeTab = MainTab.EXPLORE
                                        if (webImportState.results.isEmpty()) {
                                            viewModel.searchWikisource("উপন্যাস")
                                        }
                                    },
                                    onClaimDailyBonus = {
                                        viewModel.claimDailyBonusCoins()
                                        showToast("+১৫ বোনাস কয়েন যোগ হয়েছে!")
                                    },
                                    modifier = contentModifier,
                                )
                            }

                            MainTab.EXPLORE -> {
                                val filtered = viewModel.filteredNovels(state)
                                ExploreScreen(
                                    state = state,
                                    filteredNovels = filtered,
                                    webImportState = webImportState,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onCategorySelected = viewModel::selectCategory,
                                    onMoodSelected = viewModel::selectMood,
                                    onToggleCompleted = viewModel::toggleCompletedOnly,
                                    onClearFilters = viewModel::clearFilters,
                                    onNovelClick = openNovelDetail,
                                    onOpenSettings = { showSettingsSheet = true },
                                    onWebSearch = viewModel::searchWikisource,
                                    onWebImport = { result ->
                                        viewModel.importFromWikisource(result) { newId ->
                                            showToast("‘${result.title}’ সংগৃহীত হয়েছে!")
                                            openNovelDetail(newId)
                                        }
                                    },
                                    modifier = contentModifier,
                                )
                            }

                            MainTab.LIBRARY -> {
                                LibraryScreen(
                                    state = state,
                                    onNovelClick = openNovelDetail,
                                    onOpenChapter = openReader,
                                    onDeleteHighlight = { id ->
                                        sfx?.play(SfxType.TAP)
                                        viewModel.deleteHighlight(id)
                                        showToast("হাইলাইট মুছে ফেলা হয়েছে")
                                    },
                                    onToggleFollowAuthor = { author ->
                                        sfx?.play(SfxType.POP)
                                        viewModel.toggleAuthorFollow(author)
                                    },
                                    modifier = contentModifier,
                                )
                            }

                            MainTab.COMMUNITY -> {
                                CommunityScreen(
                                    state = state,
                                    onNovelClick = openNovelDetail,
                                    onCreateReadingList = { title, desc, ids ->
                                        sfx?.play(SfxType.CHIME)
                                        viewModel.createReadingList(title, desc, ids)
                                        showToast("পাঠতালিকা সংরক্ষিত হয়েছে!")
                                    },
                                    onSubmitManuscript = { title, author, catId, syn ->
                                        sfx?.play(SfxType.CHIME)
                                        viewModel.submitManuscript(title, author, catId, syn)
                                        showToast("আপনার পান্ডুলিপি পর্যালোচনার জন্য জমা হয়েছে!")
                                    },
                                    onClaimDailyBonus = {
                                        sfx?.play(SfxType.CHIME)
                                        viewModel.claimDailyBonusCoins()
                                        showToast("+১৫ ফ্রি কয়েন যোগ হয়েছে!")
                                    },
                                    onActivateSupporter = {
                                        sfx?.play(SfxType.CHIME)
                                        viewModel.activateSupporterBadge()
                                        showToast("গল্পসেতু সমর্থক হওয়ার জন্য ধন্যবাদ! +২৫ কয়েন বোনাস")
                                    },
                                    modifier = contentModifier,
                                )
                            }
                        }
                    }
                    @Suppress("UNUSED_EXPRESSION")
                    innerPadding
                }
            }
        }
    }

    if (showSettingsSheet) {
        GlobalSettingsSheet(
            settings = state.readerSettings,
            onDismiss = { showSettingsSheet = false },
            onSelectFont = viewModel::setFontStyle,
            onToggleSfx = viewModel::setSfxEnabled,
            onToggleHaptics = viewModel::setHapticsEnabled,
            onTtsRateChange = viewModel::setTtsRate,
            onTtsPitchChange = viewModel::setTtsPitch,
            onTtsVoiceChange = viewModel::setTtsVoiceId,
        )
    }
}
