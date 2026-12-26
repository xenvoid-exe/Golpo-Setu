package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuthorEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.DailyStatsEntity
import com.example.data.local.HighlightEntity
import com.example.data.local.NovelEntity
import com.example.data.local.ReactionEntity
import com.example.data.local.ReadingListEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SubmissionEntity
import com.example.data.model.MoodTag
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderThemeMode
import com.example.data.model.ShelfType
import com.example.data.remote.WebNovelSearchResult
import com.example.data.repository.GolpoSetuRepository
import com.example.ui.components.BanglishSearch
import com.example.ui.components.SearchSuggestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WebImportUiState(
    val isSearching: Boolean = false,
    val isImportingTitle: String? = null,
    val results: List<WebNovelSearchResult> = emptyList(),
    val message: String? = null,
    val error: String? = null,
)

data class FullBookSyncUiState(
    val syncingNovelId: Int? = null,
    val message: String? = null,
    val error: String? = null,
)

data class GolpoUiState(
    val isLoading: Boolean = true,
    val categories: List<CategoryEntity> = emptyList(),
    val authors: List<AuthorEntity> = emptyList(),
    val novels: List<NovelEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val progressList: List<ReadingProgressEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val highlights: List<HighlightEntity> = emptyList(),
    val readingLists: List<ReadingListEntity> = emptyList(),
    val submissions: List<SubmissionEntity> = emptyList(),
    val dailyStats: List<DailyStatsEntity> = emptyList(),
    val readerSettings: ReaderSettings = ReaderSettings(),
    val selectedCategoryId: String = "all",
    val selectedMood: MoodTag = MoodTag.ALL,
    val searchQuery: String = "",
    val completedOnly: Boolean = false,
) {
    val authorsById: Map<Int, AuthorEntity> get() = authors.associateBy { it.id }
    val categoriesById: Map<String, CategoryEntity> get() = categories.associateBy { it.id }
    val progressByNovelId: Map<Int, ReadingProgressEntity> get() = progressList.associateBy { it.novelId }
    val bookmarksByNovelId: Map<Int, BookmarkEntity> get() = bookmarks.associateBy { it.novelId }
    val chaptersByNovelId: Map<Int, List<ChapterEntity>> get() = chapters.groupBy { it.novelId }

    val latestReadingProgress: ReadingProgressEntity?
        get() = progressList.firstOrNull { !it.isChapterCompleted } ?: progressList.firstOrNull()

    val resumeNovel: NovelEntity?
        get() = latestReadingProgress?.let { p -> novels.firstOrNull { it.id == p.novelId } }

    val totalMinutesThisWeek: Int get() = dailyStats.take(7).sumOf { it.minutesRead }
    val totalChaptersCompleted: Int get() = dailyStats.sumOf { it.chaptersCompleted }
    val todayMinutesRead: Int get() = dailyStats.firstOrNull()?.minutesRead ?: 0
}

private data class FilterState(
    val categoryId: String = "all",
    val mood: MoodTag = MoodTag.ALL,
    val query: String = "",
    val completedOnly: Boolean = false,
)

class GolpoSetuViewModel(
    private val repository: GolpoSetuRepository,
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())

    private val _webImportState = MutableStateFlow(WebImportUiState())
    val webImportState: StateFlow<WebImportUiState> = _webImportState.asStateFlow()

    private val _fullBookSyncState = MutableStateFlow(FullBookSyncUiState())
    val fullBookSyncState: StateFlow<FullBookSyncUiState> = _fullBookSyncState.asStateFlow()

    val uiState: StateFlow<GolpoUiState> = combine(
        combine(
            repository.categories,
            repository.authors,
            repository.novels,
            repository.allChapters,
        ) { cats, auths, novs, chaps ->
            Quad(cats, auths, novs, chaps)
        },
        combine(
            repository.allProgress,
            repository.bookmarks,
            repository.highlights,
            repository.readingLists,
        ) { prog, bms, hls, rls ->
            Quad(prog, bms, hls, rls)
        },
        combine(
            repository.submissions,
            repository.dailyStats,
            repository.readerSettings,
            filterState,
        ) { subs, stats, settings, filter ->
            Quad(subs, stats, settings, filter)
        },
    ) { first, second, third ->
        val (cats, auths, novs, chaps) = first
        val (prog, bms, hls, rls) = second
        val (subs, stats, settings, filter) = third
        GolpoUiState(
            isLoading = novs.isEmpty(),
            categories = cats,
            authors = auths,
            novels = novs,
            chapters = chaps,
            progressList = prog,
            bookmarks = bms,
            highlights = hls,
            readingLists = rls,
            submissions = subs,
            dailyStats = stats,
            readerSettings = settings,
            selectedCategoryId = filter.categoryId,
            selectedMood = filter.mood,
            searchQuery = filter.query,
            completedOnly = filter.completedOnly,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GolpoUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun searchWikisource(query: String) {
        viewModelScope.launch {
            _webImportState.value = WebImportUiState(isSearching = true)
            val res = repository.searchWikisource(query)
            res.onSuccess { list ->
                _webImportState.value = WebImportUiState(
                    isSearching = false,
                    results = list,
                    error = if (list.isEmpty()) "কোনো ফলাফল পাওয়া যায়নি। অন্য নাম লিখে চেষ্টা করুন।" else null,
                )
            }.onFailure { err ->
                _webImportState.value = WebImportUiState(
                    isSearching = false,
                    error = err.message ?: "ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                )
            }
        }
    }

    fun importFromWikisource(result: WebNovelSearchResult, onImported: (Int) -> Unit) {
        viewModelScope.launch {
            _webImportState.value = _webImportState.value.copy(
                isImportingTitle = result.title,
                error = null,
                message = null,
            )
            repository.importNovelFromWikisource(result.title, result.snippet)
                .onSuccess { novelId ->
                    _webImportState.value = _webImportState.value.copy(
                        isImportingTitle = null,
                        message = "‘${result.title}’ আপনার লাইব্রেরিতে যুক্ত হয়েছে!",
                    )
                    onImported(novelId)
                }
                .onFailure { err ->
                    _webImportState.value = _webImportState.value.copy(
                        isImportingTitle = null,
                        error = err.message ?: "আমদানি করা যায়নি।",
                    )
                }
        }
    }

    fun clearWebMessage() {
        _webImportState.value = _webImportState.value.copy(message = null, error = null)
    }

    fun syncWholeNovel(novelId: Int, novelTitleBn: String, authorNameBn: String = "") {
        if (_fullBookSyncState.value.syncingNovelId == novelId) return
        viewModelScope.launch {
            _fullBookSyncState.value = FullBookSyncUiState(syncingNovelId = novelId)
            repository.syncWholeNovelChapters(novelId, novelTitleBn, authorNameBn)
                .onSuccess { count ->
                    _fullBookSyncState.value = FullBookSyncUiState(
                        syncingNovelId = null,
                        message = "সম্পূর্ণ উপন্যাসের $count টি অধ্যায় অফলাইনে সংরক্ষিত হয়েছে!",
                    )
                }
                .onFailure { err ->
                    _fullBookSyncState.value = FullBookSyncUiState(
                        syncingNovelId = null,
                        error = err.message ?: "সম্পূর্ণ অধ্যায় আনতে ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                    )
                }
        }
    }

    fun clearFullBookMessage() {
        _fullBookSyncState.value = FullBookSyncUiState()
    }

    fun observeReactionsForChapter(chapterId: Int) = repository.observeReactionsForChapter(chapterId)
    fun observeCommentsForChapter(chapterId: Int) = repository.observeCommentsForChapter(chapterId)
    fun observeCommentsForNovel(novelId: Int) = repository.observeCommentsForNovel(novelId)
    fun observeHighlightsForChapter(chapterId: Int) = repository.observeHighlightsForChapter(chapterId)

    fun selectCategory(categoryId: String) { filterState.value = filterState.value.copy(categoryId = categoryId) }
    fun selectMood(mood: MoodTag) { filterState.value = filterState.value.copy(mood = mood) }
    fun updateSearchQuery(query: String) { filterState.value = filterState.value.copy(query = query) }
    fun toggleCompletedOnly() { filterState.value = filterState.value.copy(completedOnly = !filterState.value.completedOnly) }
    fun clearFilters() { filterState.value = FilterState() }

    fun setBookmarkShelf(novelId: Int, shelf: ShelfType?) { viewModelScope.launch { repository.setBookmarkShelf(novelId, shelf) } }
    fun toggleAuthorFollow(author: AuthorEntity) { viewModelScope.launch { repository.toggleAuthorFollow(author.id, author.isFollowed) } }
    fun toggleNovelDownload(novelId: Int, currentlyAllDownloaded: Boolean) { viewModelScope.launch { repository.setNovelDownloaded(novelId, !currentlyAllDownloaded) } }
    fun toggleChapterDownload(chapterId: Int, currentlyDownloaded: Boolean) { viewModelScope.launch { repository.setChapterDownloaded(chapterId, !currentlyDownloaded) } }

    fun saveReadingProgress(novelId: Int, chapterId: Int, chapterNumber: Int, totalChapters: Int, scrollIndex: Int, completed: Boolean) {
        viewModelScope.launch { repository.saveProgress(novelId, chapterId, chapterNumber, totalChapters, scrollIndex, completed) }
    }

    fun recordReadingMinutes(minutes: Int) { viewModelScope.launch { repository.addReadingMinutes(minutes) } }

    fun addHighlight(novelId: Int, chapterId: Int, paragraphIndex: Int, text: String, note: String, colorHex: Long) {
        viewModelScope.launch { repository.addHighlight(novelId, chapterId, paragraphIndex, text, note, colorHex) }
    }

    fun deleteHighlight(id: Int) { viewModelScope.launch { repository.deleteHighlight(id) } }
    fun toggleReaction(chapterId: Int, type: String, existing: ReactionEntity?) { viewModelScope.launch { repository.toggleReaction(chapterId, type, existing) } }
    fun addComment(novelId: Int, chapterId: Int, userName: String, body: String, isSpoiler: Boolean) { viewModelScope.launch { repository.addComment(novelId, chapterId, userName, body, isSpoiler) } }
    fun createReadingList(titleBn: String, descriptionBn: String, novelIds: List<Int>) { viewModelScope.launch { repository.createReadingList(titleBn, descriptionBn, novelIds) } }
    fun submitManuscript(titleBn: String, authorName: String, categoryId: String, synopsisBn: String) { viewModelScope.launch { repository.submitManuscript(titleBn, authorName, categoryId, synopsisBn) } }
    fun unlockChapter(chapterId: Int, cost: Int) { viewModelScope.launch { repository.unlockChapterWithCoins(chapterId, cost) } }
    fun claimDailyBonusCoins() { viewModelScope.launch { repository.grantDailyBonusCoins(15) } }
    fun activateSupporterBadge() { viewModelScope.launch { repository.activateSupporterBadge() } }

    fun setThemeMode(mode: ReaderThemeMode) { viewModelScope.launch { repository.setThemeMode(mode) } }
    fun setFontStyle(style: ReaderFontStyle) { viewModelScope.launch { repository.setFontStyle(style) } }
    fun setFontSize(sizeSp: Float) { viewModelScope.launch { repository.setFontSize(sizeSp) } }
    fun setLineHeight(mult: Float) { viewModelScope.launch { repository.setLineHeight(mult) } }
    fun setParagraphSpacing(dp: Float) { viewModelScope.launch { repository.setParagraphSpacing(dp) } }
    fun setSfxEnabled(enabled: Boolean) { viewModelScope.launch { repository.setSfxEnabled(enabled) } }
    fun setHapticsEnabled(enabled: Boolean) { viewModelScope.launch { repository.setHapticsEnabled(enabled) } }
    fun setTtsRate(rate: Float) { viewModelScope.launch { repository.setTtsRate(rate) } }
    fun setTtsPitch(pitch: Float) { viewModelScope.launch { repository.setTtsPitch(pitch) } }
    fun setTtsVoiceId(voiceId: String) { viewModelScope.launch { repository.setTtsVoiceId(voiceId) } }

    fun filteredNovels(state: GolpoUiState): List<NovelEntity> {
        val base = state.novels.filter { novel ->
            val catOk = state.selectedCategoryId == "all" || novel.categoryId == state.selectedCategoryId
            val moodOk = state.selectedMood == MoodTag.ALL || novel.moodId == state.selectedMood.id
            val doneOk = !state.completedOnly || novel.isCompleted
            catOk && moodOk && doneOk
        }
        return BanglishSearch.rankAndFilter(
            novels = base,
            query = state.searchQuery,
            authorsById = state.authorsById,
            catsById = state.categoriesById,
        )
    }

    fun searchSuggestions(state: GolpoUiState, query: String, limit: Int = 8): List<SearchSuggestion> =
        BanglishSearch.suggestions(
            novels = state.novels,
            query = query,
            authorsById = state.authorsById,
            catsById = state.categoriesById,
            limit = limit,
        )

    class Factory(private val repository: GolpoSetuRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GolpoSetuViewModel(repository) as T
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
