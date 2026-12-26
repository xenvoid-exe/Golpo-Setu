package com.example.data.repository

import android.content.Context
import com.example.data.local.AuthorEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BundledClassicsLoader
import com.example.data.local.CategoryEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.ClassicSeedData
import com.example.data.local.CommentEntity
import com.example.data.local.DailyStatsEntity
import com.example.data.local.ExtendedSeedData
import com.example.data.local.GolpoSetuDao
import com.example.data.local.HighlightEntity
import com.example.data.local.NovelEntity
import com.example.data.local.ReactionEntity
import com.example.data.local.ReaderPreferences
import com.example.data.local.ReadingListEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SeedData
import com.example.data.local.SubmissionEntity
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderThemeMode
import com.example.data.model.ShelfType
import com.example.data.remote.WebNovelSearchResult
import com.example.data.remote.WikisourceClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class GolpoSetuRepository(
    private val dao: GolpoSetuDao,
    private val preferences: ReaderPreferences,
    private val appContext: Context? = null,
) {
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val authors: Flow<List<AuthorEntity>> = dao.observeAuthors()
    val novels: Flow<List<NovelEntity>> = dao.observeNovels()
    val allChapters: Flow<List<ChapterEntity>> = dao.observeAllChapters()
    val allProgress: Flow<List<ReadingProgressEntity>> = dao.observeAllProgress()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val highlights: Flow<List<HighlightEntity>> = dao.observeAllHighlights()
    val readingLists: Flow<List<ReadingListEntity>> = dao.observeReadingLists()
    val submissions: Flow<List<SubmissionEntity>> = dao.observeSubmissions()
    val dailyStats: Flow<List<DailyStatsEntity>> = dao.observeDailyStats()
    val readerSettings: Flow<ReaderSettings> = preferences.settingsFlow

    fun observeNovel(novelId: Int): Flow<NovelEntity?> = dao.observeNovel(novelId)
    fun observeChapters(novelId: Int): Flow<List<ChapterEntity>> = dao.observeChaptersForNovel(novelId)
    fun observeProgressForNovel(novelId: Int): Flow<ReadingProgressEntity?> = dao.observeProgressForNovel(novelId)
    fun observeHighlightsForChapter(chapterId: Int): Flow<List<HighlightEntity>> = dao.observeHighlightsForChapter(chapterId)
    fun observeReactionsForChapter(chapterId: Int): Flow<List<ReactionEntity>> = dao.observeReactionsForChapter(chapterId)
    fun observeCommentsForChapter(chapterId: Int): Flow<List<CommentEntity>> = dao.observeCommentsForChapter(chapterId)
    fun observeCommentsForNovel(novelId: Int): Flow<List<CommentEntity>> = dao.observeCommentsForNovel(novelId)

    suspend fun ensureSeeded() {
        val currentCount = dao.countNovels()
        if (currentCount == 0) {
            dao.insertCategories(SeedData.categories)
            dao.insertAuthors(SeedData.authors + ClassicSeedData.classicAuthors + ExtendedSeedData.extraAuthors)
            dao.insertNovels(SeedData.novels + ClassicSeedData.classicNovels + ExtendedSeedData.extraNovels)
            dao.insertChapters(SeedData.chapters + ClassicSeedData.classicChapters + ExtendedSeedData.extraChapters)
            dao.insertProgressList(SeedData.initialProgress)
            dao.insertBookmarks(SeedData.initialBookmarks)
            dao.insertHighlights(SeedData.initialHighlights)
            dao.insertReactions(SeedData.initialReactions)
            dao.insertComments(SeedData.initialComments)
            dao.insertReadingLists(SeedData.initialReadingLists)
            dao.insertDailyStatsList(SeedData.initialDailyStats)
        } else if (currentCount < 44) {
            // Upgrade path: automatically populate all 44 built-in classic & curated Bengali novels
            dao.insertAuthors(ClassicSeedData.classicAuthors + ExtendedSeedData.extraAuthors)
            dao.insertNovels(SeedData.novels + ClassicSeedData.classicNovels + ExtendedSeedData.extraNovels)
            dao.insertChapters(ClassicSeedData.classicChapters + ExtendedSeedData.extraChapters)
        } else {
            // Ensure updated multi-chapter offline edition for curated stories like পদ্মজা
            dao.insertChapters(ExtendedSeedData.extraChapters.filter { it.novelId == 201 })
            dao.updateNovelStats(201, 6, 1480)
        }
        // Always ensure bundled verified FULL public-domain classics (Devdas, Shesher Kobita, Kapalkundala) are loaded offline
        appContext?.let { ctx ->
            BundledClassicsLoader.importMissingOrIncomplete(ctx, dao)
        }
    }

    suspend fun syncWholeNovelChapters(
        novelId: Int,
        novelTitleBn: String,
        authorNameBn: String = "",
    ): Result<Int> {
        val fetched = WikisourceClient.fetchWholeNovelChapters(novelTitleBn, authorNameBn)
        return fetched.map { list ->
            val entities = list.map { ch ->
                ChapterEntity(
                    id = novelId * 100 + ch.chapterNumber,
                    novelId = novelId,
                    chapterNumber = ch.chapterNumber,
                    titleBn = ch.titleBn,
                    content = ch.content,
                    wordCount = ch.wordCount,
                    isLocked = false,
                    coinCost = 0,
                    isDownloaded = true,
                    publishedLabelBn = "সম্পূর্ণ মূল পাঠ • উইকিসংকলন",
                )
            }
            val totalWords = entities.sumOf { it.wordCount }
            dao.deleteChaptersForNovel(novelId)
            dao.insertChapters(entities)
            dao.updateNovelStats(novelId, entities.size, totalWords)
            entities.size
        }
    }

    suspend fun searchWikisource(query: String): Result<List<WebNovelSearchResult>> =
        WikisourceClient.searchNovels(query)

    suspend fun importNovelFromWikisource(title: String, snippet: String): Result<Int> {
        val fetched = WikisourceClient.fetchPageText(title)
        return fetched.map { content ->
            val novelId = 5000 + (content.pageId % 40000)
            val authorId = 900
            dao.insertAuthors(
                listOf(
                    AuthorEntity(
                        id = authorId,
                        nameBn = "বাংলা উইকিসংকলন",
                        nameEn = "Bangla Wikisource",
                        bioBn = "মুক্ত পাবলিক-ডোমেইন বাংলা সাহিত্য সংরক্ষণাগার (bn.wikisource.org) থেকে সরাসরি সংগৃহীত রচনা।",
                        cityBn = "ওয়েব সংগ্রহ",
                        initials = "উইকি",
                        accentHex = 0xFFE85D04,
                        followerCount = 52400,
                        isFollowed = true,
                    ),
                ),
            )
            val coverPool = listOf(
                "img_cover_tagore",
                "img_cover_classic",
                "img_cover_historical",
                "img_cover_social",
                "img_cover_romance",
            )
            val pickedCover = coverPool[novelId % coverPool.size]
            dao.insertNovels(
                listOf(
                    NovelEntity(
                        id = novelId,
                        titleBn = content.title,
                        subtitleBn = "বাংলা উইকিসংকলন থেকে সংগৃহীত মূল পাঠ",
                        authorId = authorId,
                        categoryId = "classic",
                        moodId = "nostalgic",
                        synopsisBn = snippet.ifBlank { content.plainText.take(220) },
                        charactersCsv = "মূল ওয়েব পাঠ",
                        tagsCsv = "উইকিসংকলন, ওয়েব সংগ্রহ, ক্লাসিক, বাংলা",
                        coverKey = pickedCover,
                        coverGradientStartHex = 0xFFFF9A44,
                        coverGradientEndHex = 0xFFD9480F,
                        statusBn = "সংগৃহীত",
                        isCompleted = true,
                        totalWords = content.wordCount,
                        chapterCount = 1,
                        rating = 4.9f,
                        ratingCount = 1,
                        readsCount = 1,
                        isTrending = false,
                        isEditorsPick = false,
                        hasNewChapter = true,
                        publishedYear = 2026,
                    ),
                ),
            )
            val chapterId = novelId * 10 + 1
            dao.insertChapters(
                listOf(
                    ChapterEntity(
                        id = chapterId,
                        novelId = novelId,
                        chapterNumber = 1,
                        titleBn = content.title,
                        content = content.plainText,
                        wordCount = content.wordCount,
                        isLocked = false,
                        coinCost = 0,
                        isDownloaded = true,
                        publishedLabelBn = "ওয়েব থেকে সংগৃহীত",
                    ),
                ),
            )
            dao.upsertBookmark(BookmarkEntity(novelId = novelId, shelfId = ShelfType.READING.id))
            novelId
        }
    }

    suspend fun setBookmarkShelf(novelId: Int, shelf: ShelfType?) {
        if (shelf == null) dao.deleteBookmark(novelId)
        else dao.upsertBookmark(BookmarkEntity(novelId = novelId, shelfId = shelf.id))
    }

    suspend fun toggleAuthorFollow(authorId: Int, currentlyFollowed: Boolean) {
        dao.setAuthorFollowed(authorId, !currentlyFollowed)
    }

    suspend fun setNovelDownloaded(novelId: Int, downloaded: Boolean) {
        dao.setNovelDownloaded(novelId, downloaded)
    }

    suspend fun setChapterDownloaded(chapterId: Int, downloaded: Boolean) {
        dao.setChapterDownloaded(chapterId, downloaded)
    }

    suspend fun saveProgress(
        novelId: Int,
        chapterId: Int,
        chapterNumber: Int,
        totalChapters: Int,
        scrollIndex: Int,
        completed: Boolean,
    ) {
        val ratio = if (totalChapters > 0) {
            val base = (chapterNumber - 1).toFloat() / totalChapters.toFloat()
            val chapShare = if (completed) 1f / totalChapters.toFloat() else 0.5f / totalChapters.toFloat()
            (base + chapShare).coerceIn(0f, 1f)
        } else 0f

        dao.upsertProgress(
            ReadingProgressEntity(
                novelId = novelId,
                chapterId = chapterId,
                chapterNumber = chapterNumber,
                scrollIndex = scrollIndex,
                percentComplete = ratio,
                isChapterCompleted = completed,
                updatedAt = System.currentTimeMillis(),
            ),
        )
        if (completed) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val existing = dao.getDailyStats(today)
            dao.upsertDailyStats(
                DailyStatsEntity(
                    dateKey = today,
                    minutesRead = (existing?.minutesRead ?: 0) + 4,
                    chaptersCompleted = (existing?.chaptersCompleted ?: 0) + 1,
                ),
            )
            preferences.adjustCoins(5)
        }
    }

    suspend fun addReadingMinutes(minutes: Int) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val existing = dao.getDailyStats(today)
        dao.upsertDailyStats(
            DailyStatsEntity(
                dateKey = today,
                minutesRead = (existing?.minutesRead ?: 0) + minutes,
                chaptersCompleted = existing?.chaptersCompleted ?: 0,
            ),
        )
    }

    suspend fun addHighlight(novelId: Int, chapterId: Int, paragraphIndex: Int, text: String, note: String, colorHex: Long) {
        dao.insertHighlight(
            HighlightEntity(
                novelId = novelId,
                chapterId = chapterId,
                paragraphIndex = paragraphIndex,
                selectedText = text,
                note = note.trim(),
                colorHex = colorHex,
            ),
        )
    }

    suspend fun deleteHighlight(id: Int) = dao.deleteHighlight(id)

    suspend fun toggleReaction(chapterId: Int, reactionType: String, existing: ReactionEntity?) {
        val next = if (existing == null) {
            ReactionEntity(chapterId = chapterId, reactionType = reactionType, count = 1, selectedByUser = true)
        } else {
            val newSelected = !existing.selectedByUser
            existing.copy(
                selectedByUser = newSelected,
                count = (existing.count + if (newSelected) 1 else -1).coerceAtLeast(0),
            )
        }
        dao.upsertReaction(next)
    }

    suspend fun addComment(novelId: Int, chapterId: Int, userName: String, body: String, isSpoiler: Boolean) {
        dao.insertComment(
            CommentEntity(
                novelId = novelId,
                chapterId = chapterId,
                userName = userName.ifBlank { "পাঠক বন্ধু" },
                body = body.trim(),
                isSpoiler = isSpoiler,
                likes = 0,
                createdAtLabel = "এইমাত্র",
            ),
        )
    }

    suspend fun createReadingList(titleBn: String, descriptionBn: String, novelIds: List<Int>) {
        dao.insertReadingList(
            ReadingListEntity(
                titleBn = titleBn.trim(),
                descriptionBn = descriptionBn.trim(),
                novelIdsCsv = novelIds.joinToString(","),
                curatorName = "আপনি",
                isUserCreated = true,
            ),
        )
    }

    suspend fun submitManuscript(titleBn: String, authorName: String, categoryId: String, synopsisBn: String) {
        dao.insertSubmission(
            SubmissionEntity(
                titleBn = titleBn.trim(),
                authorName = authorName.trim(),
                categoryId = categoryId,
                synopsisBn = synopsisBn.trim(),
            ),
        )
    }

    suspend fun unlockChapterWithCoins(chapterId: Int, cost: Int) {
        dao.unlockChapter(chapterId)
        preferences.markChapterUnlocked(chapterId, cost)
    }

    suspend fun grantDailyBonusCoins(amount: Int = 15) = preferences.adjustCoins(amount)

    suspend fun activateSupporterBadge() {
        preferences.setSupporterBadge(true)
        preferences.adjustCoins(25)
    }

    suspend fun setThemeMode(mode: ReaderThemeMode) = preferences.setThemeMode(mode)
    suspend fun setFontStyle(style: ReaderFontStyle) = preferences.setFontStyle(style)
    suspend fun setFontSize(sizeSp: Float) = preferences.setFontSize(sizeSp)
    suspend fun setLineHeight(mult: Float) = preferences.setLineHeight(mult)
    suspend fun setParagraphSpacing(dp: Float) = preferences.setParagraphSpacing(dp)
    suspend fun setSfxEnabled(enabled: Boolean) = preferences.setSfxEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = preferences.setHapticsEnabled(enabled)
    suspend fun setTtsRate(rate: Float) = preferences.setTtsRate(rate)
    suspend fun setTtsPitch(pitch: Float) = preferences.setTtsPitch(pitch)
    suspend fun setTtsVoiceId(voiceId: String) = preferences.setTtsVoiceId(voiceId)
}
