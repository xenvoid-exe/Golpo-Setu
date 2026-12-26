package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "authors")
data class AuthorEntity(
    @PrimaryKey val id: Int,
    val nameBn: String,
    val nameEn: String,
    val bioBn: String,
    val cityBn: String,
    val initials: String,
    val accentHex: Long,
    val followerCount: Int,
    val isFollowed: Boolean = false,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val nameBn: String,
    val nameEn: String,
    val subtitleBn: String,
    val iconKey: String,
    val startColorHex: Long,
    val endColorHex: Long,
    val sortOrder: Int,
)

@Entity(tableName = "novels")
data class NovelEntity(
    @PrimaryKey val id: Int,
    val titleBn: String,
    val subtitleBn: String,
    val authorId: Int,
    val categoryId: String,
    val moodId: String,
    val synopsisBn: String,
    val charactersCsv: String,
    val tagsCsv: String,
    val coverKey: String,
    val coverGradientStartHex: Long,
    val coverGradientEndHex: Long,
    val statusBn: String,
    val isCompleted: Boolean,
    val totalWords: Int,
    val chapterCount: Int,
    val rating: Float,
    val ratingCount: Int,
    val readsCount: Int,
    val isTrending: Boolean = false,
    val isEditorsPick: Boolean = false,
    val hasNewChapter: Boolean = false,
    val publishedYear: Int = 2025,
)

@Entity(
    tableName = "chapters",
    indices = [Index(value = ["novelId", "chapterNumber"], unique = true)],
)
data class ChapterEntity(
    @PrimaryKey val id: Int,
    val novelId: Int,
    val chapterNumber: Int,
    val titleBn: String,
    val content: String,
    val wordCount: Int,
    val isLocked: Boolean = false,
    val coinCost: Int = 0,
    val isDownloaded: Boolean = false,
    val publishedLabelBn: String,
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val novelId: Int,
    val chapterId: Int,
    val chapterNumber: Int,
    val scrollIndex: Int = 0,
    val percentComplete: Float = 0f,
    val isChapterCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val novelId: Int,
    val shelfId: String,
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "highlights",
    indices = [Index(value = ["novelId"]), Index(value = ["chapterId"])],
)
data class HighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val novelId: Int,
    val chapterId: Int,
    val paragraphIndex: Int,
    val selectedText: String,
    val note: String,
    val colorHex: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "reactions",
    primaryKeys = ["chapterId", "reactionType"],
)
data class ReactionEntity(
    val chapterId: Int,
    val reactionType: String,
    val count: Int,
    val selectedByUser: Boolean = false,
)

@Entity(
    tableName = "comments",
    indices = [Index(value = ["novelId"]), Index(value = ["chapterId"])],
)
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val novelId: Int,
    val chapterId: Int,
    val userName: String,
    val body: String,
    val isSpoiler: Boolean = false,
    val likes: Int = 0,
    val createdAtLabel: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reading_lists")
data class ReadingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleBn: String,
    val descriptionBn: String,
    val novelIdsCsv: String,
    val curatorName: String,
    val isUserCreated: Boolean = false,
)

@Entity(tableName = "submissions")
data class SubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleBn: String,
    val authorName: String,
    val categoryId: String,
    val synopsisBn: String,
    val statusBn: String = "পর্যালোচনাধীন",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_stats")
data class DailyStatsEntity(
    @PrimaryKey val dateKey: String,
    val minutesRead: Int = 0,
    val chaptersCompleted: Int = 0,
)
