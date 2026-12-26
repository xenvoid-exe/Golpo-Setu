package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GolpoSetuDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM authors ORDER BY nameBn ASC")
    fun observeAuthors(): Flow<List<AuthorEntity>>

    @Query("SELECT * FROM authors WHERE id = :authorId")
    fun observeAuthor(authorId: Int): Flow<AuthorEntity?>

    @Query("UPDATE authors SET isFollowed = :followed, followerCount = CASE WHEN :followed THEN followerCount + 1 ELSE MAX(0, followerCount - 1) END WHERE id = :authorId")
    suspend fun setAuthorFollowed(authorId: Int, followed: Boolean)

    @Query("SELECT * FROM novels ORDER BY readsCount DESC")
    fun observeNovels(): Flow<List<NovelEntity>>

    @Query("SELECT * FROM novels WHERE id = :novelId")
    fun observeNovel(novelId: Int): Flow<NovelEntity?>

    @Query("SELECT * FROM chapters WHERE novelId = :novelId ORDER BY chapterNumber ASC")
    fun observeChaptersForNovel(novelId: Int): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    fun observeChapter(chapterId: Int): Flow<ChapterEntity?>

    @Query("SELECT * FROM chapters")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("UPDATE chapters SET isDownloaded = :downloaded WHERE novelId = :novelId")
    suspend fun setNovelDownloaded(novelId: Int, downloaded: Boolean)

    @Query("UPDATE chapters SET isDownloaded = :downloaded WHERE id = :chapterId")
    suspend fun setChapterDownloaded(chapterId: Int, downloaded: Boolean)

    @Query("UPDATE chapters SET isLocked = 0 WHERE id = :chapterId")
    suspend fun unlockChapter(chapterId: Int)

    @Query("SELECT COUNT(*) FROM chapters WHERE novelId = :novelId")
    suspend fun countChaptersForNovel(novelId: Int): Int

    @Query("DELETE FROM chapters WHERE novelId = :novelId")
    suspend fun deleteChaptersForNovel(novelId: Int)

    @Query("UPDATE novels SET chapterCount = :chapterCount, totalWords = :totalWords WHERE id = :novelId")
    suspend fun updateNovelStats(novelId: Int, chapterCount: Int, totalWords: Int)

    @Query("SELECT * FROM reading_progress ORDER BY updatedAt DESC")
    fun observeAllProgress(): Flow<List<ReadingProgressEntity>>

    @Query("SELECT * FROM reading_progress WHERE novelId = :novelId")
    fun observeProgressForNovel(novelId: Int): Flow<ReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ReadingProgressEntity)

    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE novelId = :novelId")
    suspend fun deleteBookmark(novelId: Int)

    @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
    fun observeAllHighlights(): Flow<List<HighlightEntity>>

    @Query("SELECT * FROM highlights WHERE chapterId = :chapterId ORDER BY paragraphIndex ASC")
    fun observeHighlightsForChapter(chapterId: Int): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE id = :highlightId")
    suspend fun deleteHighlight(highlightId: Int)

    @Query("SELECT * FROM reactions WHERE chapterId = :chapterId")
    fun observeReactionsForChapter(chapterId: Int): Flow<List<ReactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReaction(reaction: ReactionEntity)

    @Query("SELECT * FROM comments WHERE chapterId = :chapterId ORDER BY createdAt DESC")
    fun observeCommentsForChapter(chapterId: Int): Flow<List<CommentEntity>>

    @Query("SELECT * FROM comments WHERE novelId = :novelId ORDER BY createdAt DESC")
    fun observeCommentsForNovel(novelId: Int): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("SELECT * FROM reading_lists ORDER BY isUserCreated DESC, id ASC")
    fun observeReadingLists(): Flow<List<ReadingListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingList(list: ReadingListEntity)

    @Query("SELECT * FROM submissions ORDER BY createdAt DESC")
    fun observeSubmissions(): Flow<List<SubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: SubmissionEntity)

    @Query("SELECT * FROM daily_stats ORDER BY dateKey DESC")
    fun observeDailyStats(): Flow<List<DailyStatsEntity>>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey")
    suspend fun getDailyStats(dateKey: String): DailyStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStats(stats: DailyStatsEntity)

    @Query("SELECT COUNT(*) FROM novels")
    suspend fun countNovels(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuthors(items: List<AuthorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNovels(items: List<NovelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(items: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressList(items: List<ReadingProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(items: List<BookmarkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlights(items: List<HighlightEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReactions(items: List<ReactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(items: List<CommentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingLists(items: List<ReadingListEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStatsList(items: List<DailyStatsEntity>)
}
