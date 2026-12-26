package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AuthorEntity::class,
        CategoryEntity::class,
        NovelEntity::class,
        ChapterEntity::class,
        ReadingProgressEntity::class,
        BookmarkEntity::class,
        HighlightEntity::class,
        ReactionEntity::class,
        CommentEntity::class,
        ReadingListEntity::class,
        SubmissionEntity::class,
        DailyStatsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class GolpoSetuDatabase : RoomDatabase() {
    abstract fun dao(): GolpoSetuDao

    companion object {
        @Volatile
        private var INSTANCE: GolpoSetuDatabase? = null

        fun getInstance(context: Context): GolpoSetuDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GolpoSetuDatabase::class.java,
                    "golposetu_db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
