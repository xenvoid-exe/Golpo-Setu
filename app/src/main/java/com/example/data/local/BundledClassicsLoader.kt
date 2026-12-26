package com.example.data.local

import android.content.Context
import android.util.Log
import org.json.JSONObject

private const val TAG = "BundledClassicsLoader"

/**
 * Loads verified, complete public-domain Bengali classic novels bundled inside
 * `assets/classics/` directly into Room so users get full multi-chapter books offline immediately.
 */
object BundledClassicsLoader {

    private val assetFiles = listOf(
        "classics/devdas.json",
        "classics/shesher_kobita.json",
        "classics/kapalkundala.json",
    )

    suspend fun importMissingOrIncomplete(context: Context, dao: GolpoSetuDao) {
        val assets = context.assets
        for (path in assetFiles) {
            runCatching {
                val raw = assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val json = JSONObject(raw)
                val novelId = json.getInt("novelId")
                val chaptersArr = json.getJSONArray("chapters")
                if (chaptersArr.length() == 0) return@runCatching

                val existingCount = dao.countChaptersForNovel(novelId)
                if (existingCount >= chaptersArr.length()) return@runCatching

                val entities = buildList {
                    for (i in 0 until chaptersArr.length()) {
                        val obj = chaptersArr.getJSONObject(i)
                        val num = obj.getInt("chapterNumber")
                        add(
                            ChapterEntity(
                                id = novelId * 100 + num,
                                novelId = novelId,
                                chapterNumber = num,
                                titleBn = obj.getString("titleBn"),
                                content = obj.getString("content"),
                                wordCount = obj.getInt("wordCount"),
                                isLocked = false,
                                coinCost = 0,
                                isDownloaded = true,
                                publishedLabelBn = "সম্পূর্ণ মূল পাঠ • অফলাইন",
                            ),
                        )
                    }
                }
                val totalWords = entities.sumOf { it.wordCount }
                dao.deleteChaptersForNovel(novelId)
                dao.insertChapters(entities)
                dao.updateNovelStats(novelId, entities.size, totalWords)
                Log.i(TAG, "Loaded bundled full classic novelId=$novelId (${entities.size} chapters, $totalWords words)")
            }.onFailure { err ->
                Log.e(TAG, "Failed loading bundled classic $path", err)
            }
        }
    }
}
