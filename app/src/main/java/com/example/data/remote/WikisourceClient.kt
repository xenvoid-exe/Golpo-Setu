package com.example.data.remote

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class WebNovelSearchResult(
    val pageId: Int,
    val title: String,
    val snippet: String,
    val sourceName: String = "বাংলা উইকিসংকলন",
)

data class WebNovelContent(
    val pageId: Int,
    val title: String,
    val plainText: String,
    val wordCount: Int,
)

data class FetchedChapter(
    val chapterNumber: Int,
    val titleBn: String,
    val content: String,
    val wordCount: Int,
)

/**
 * Fetches legal public-domain Bengali novels & COMPLETE multi-chapter books directly from
 * Bangla Wikisource (https://bn.wikisource.org/w/api.php) using respectful batched API calls.
 */
object WikisourceClient {

    private const val BASE_API = "https://bn.wikisource.org/w/api.php"

    // Ordered Bengali chapter ordinals so subpages appear in authentic book reading order
    private val bengaliOrdinals = listOf(
        "প্রথম" to 1, "১ম" to 1, "দ্বিতীয়" to 2, "২য়" to 2, "তৃতীয়" to 3, "৩য়" to 3,
        "চতুর্থ" to 4, "৪র্থ" to 4, "পঞ্চম" to 5, "৫ম" to 5, "ষষ্ঠ" to 6, "৬ষ্ঠ" to 6,
        "সপ্তম" to 7, "৭ম" to 7, "অষ্টম" to 8, "৮ম" to 8, "নবম" to 9, "৯ম" to 9,
        "দশম" to 10, "১০ম" to 10, "একাদশ" to 11, "দ্বাদশ" to 12, "ত্রয়োদশ" to 13,
        "চতুর্দশ" to 14, "পঞ্চদশ" to 15, "ষোড়শ" to 16, "সপ্তদশ" to 17, "অষ্টাদশ" to 18,
        "ঊনবিংশ" to 19, "বিংশ" to 20, "একবিংশ" to 21, "দ্বাবিংশ" to 22, "ত্রয়োবিংশ" to 23,
        "চতুর্বিংশ" to 24, "পঞ্চবিংশ" to 25, "ষড়বিংশ" to 26, "সপ্তবিংশ" to 27, "অষ্টাবিংশ" to 28,
        "ঊনত্রিংশ" to 29, "ত্রিংশ" to 30, "একত্রিংশ" to 31, "দ্বাত্রিংশ" to 32,
        "ত্রয়স্ত্রিংশ" to 33, "চতুস্ত্রিংশ" to 34, "পঞ্চত্রিংশ" to 35,
    )

    suspend fun searchNovels(query: String, limit: Int = 12): Result<List<WebNovelSearchResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeQuery = URLEncoder.encode(query.trim().ifBlank { "উপন্যাস" }, "UTF-8")
                val urlStr = "$BASE_API?action=query&list=search&srsearch=$safeQuery&srnamespace=0&srlimit=$limit&format=json"
                val json = JSONObject(fetchUrl(urlStr))
                val arr = json.optJSONObject("query")?.optJSONArray("search") ?: return@runCatching emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val rawSnippet = obj.optString("snippet")
                            .replace(Regex("<[^>]*>"), "")
                            .replace("&quot;", "\"")
                            .replace("&amp;", "&")
                            .trim()
                        add(
                            WebNovelSearchResult(
                                pageId = obj.optInt("pageid"),
                                title = obj.optString("title"),
                                snippet = rawSnippet.ifBlank { "বাংলা উইকিসংকলনে উপলব্ধ সাহিত্যকর্ম" },
                            ),
                        )
                    }
                }
            }
        }

    suspend fun fetchPageText(title: String): Result<WebNovelContent> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encTitle = URLEncoder.encode(title.trim(), "UTF-8")
                val urlStr = "$BASE_API?action=query&prop=extracts&explaintext=1&redirects=1&titles=$encTitle&format=json"
                val json = JSONObject(fetchUrl(urlStr))
                val pages = json.optJSONObject("query")?.optJSONObject("pages")
                    ?: error("কোনো পাঠ পাওয়া যায়নি")
                val firstKey = pages.keys().asSequence().firstOrNull()
                    ?: error("পাতাটি খুঁজে পাওয়া যায়নি")
                val pageObj = pages.getJSONObject(firstKey)
                val extract = cleanWikiText(pageObj.optString("extract"))
                val finalContent = if (extract.length >= 40) {
                    extract
                } else {
                    error("এই পাতাটিতে পর্যাপ্ত পাঠ নেই—অন্য অধ্যায় বা শিরোনাম নির্বাচন করুন।")
                }
                val words = countWords(finalContent)
                WebNovelContent(
                    pageId = pageObj.optInt("pageid"),
                    title = pageObj.optString("title", title),
                    plainText = finalContent,
                    wordCount = words,
                )
            }
        }

    /**
     * Downloads ALL chapters of a public-domain Bengali novel from Bangla Wikisource.
     * Uses batched MediaWiki `titles=` queries so an entire multi-chapter book loads in just a few calls.
     */
    suspend fun fetchWholeNovelChapters(
        novelTitleBn: String,
        maxChapters: Int = 36,
    ): Result<List<FetchedChapter>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = novelTitleBn.trim()
            val encPrefix = URLEncoder.encode(cleanTitle, "UTF-8")

            // 1. Discover subpages (both direct "Title/Chapter" and edition "Title (Author)/Chapter")
            val prefixUrl = "$BASE_API?action=query&list=prefixsearch&pssearch=$encPrefix&pslimit=50&psnamespace=0&format=json"
            val prefixJson = JSONObject(fetchUrl(prefixUrl))
            val searchHits = prefixJson.optJSONObject("query")?.optJSONArray("prefixsearch")
            val allFound = mutableListOf<String>()
            if (searchHits != null) {
                for (i in 0 until searchHits.length()) {
                    val t = searchHits.getJSONObject(i).optString("title")
                    if (t.isNotBlank()) allFound.add(t)
                }
            }

            // Pick the richest root prefix among subpages (e.g. "দেবদাস (শরৎচন্দ্র চট্টোপাধ্যায়)/...")
            val subpages = allFound.filter { it.contains("/") }
            val groupedByRoot = subpages.groupBy { it.substringBefore("/") }
            val bestRoot = groupedByRoot.maxByOrNull { it.value.size }?.key

            // If we found a root with subpages, fetch up to 50 more under that exact root prefix
            val orderedSubpageTitles = if (bestRoot != null) {
                val rootEnc = URLEncoder.encode("$bestRoot/", "UTF-8")
                delay(200)
                val fullListJson = JSONObject(
                    fetchUrl("$BASE_API?action=query&list=prefixsearch&pssearch=$rootEnc&pslimit=50&psnamespace=0&format=json"),
                )
                val arr = fullListJson.optJSONObject("query")?.optJSONArray("prefixsearch")
                val rootSubs = mutableListOf<String>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val t = arr.getJSONObject(i).optString("title")
                        if (t.contains("/") && !t.endsWith("/সূচিপত্র") && !t.endsWith("/ভূমিকা")) {
                            rootSubs.add(t)
                        }
                    }
                }
                val combined = (rootSubs + groupedByRoot[bestRoot].orEmpty()).distinct()
                sortChapterTitles(combined).take(maxChapters)
            } else {
                emptyList()
            }

            val fetched = mutableListOf<FetchedChapter>()

            if (orderedSubpageTitles.isNotEmpty()) {
                // Batch-fetch extracts 8 pages per request (gentle on Wikisource servers)
                val batches = orderedSubpageTitles.chunked(8)
                var num = 1
                for ((bIdx, batch) in batches.withIndex()) {
                    if (bIdx > 0) delay(280)
                    val joined = batch.joinToString("|") { it }
                    val encJoined = URLEncoder.encode(joined, "UTF-8")
                    val batchUrl = "$BASE_API?action=query&prop=extracts&explaintext=1&titles=$encJoined&format=json"
                    val resJson = JSONObject(fetchUrl(batchUrl))
                    val pagesObj = resJson.optJSONObject("query")?.optJSONObject("pages") ?: continue

                    val textByTitle = mutableMapOf<String, String>()
                    pagesObj.keys().forEach { key ->
                        val pObj = pagesObj.getJSONObject(key)
                        val t = pObj.optString("title")
                        val txt = cleanWikiText(pObj.optString("extract"))
                        if (txt.length >= 60) textByTitle[t] = txt
                    }

                    for (expectedTitle in batch) {
                        val body = textByTitle[expectedTitle] ?: continue
                        val displayTitle = expectedTitle
                            .substringAfter("/")
                            .replace("/", " — ")
                            .trim()
                            .ifBlank { "অধ্যায় $num" }
                        fetched.add(
                            FetchedChapter(
                                chapterNumber = num++,
                                titleBn = displayTitle,
                                content = body,
                                wordCount = countWords(body),
                            ),
                        )
                    }
                }
            }

            // Fallback: fetch single main page & split long text into readable multi-chapter parts
            if (fetched.isEmpty()) {
                val mainText = fetchPageText(cleanTitle).getOrNull()?.plainText.orEmpty()
                if (mainText.length >= 120) {
                    val parts = splitIntoChapters(mainText, maxWordsPerPart = 900)
                    parts.forEachIndexed { idx, chunk ->
                        fetched.add(
                            FetchedChapter(
                                chapterNumber = idx + 1,
                                titleBn = if (parts.size == 1) "সম্পূর্ণ পাঠ" else "পর্ব ${idx + 1}",
                                content = chunk,
                                wordCount = countWords(chunk),
                            ),
                        )
                    }
                }
            }

            if (fetched.isEmpty()) {
                error("বাংলা উইকিসংকলনে এই উপন্যাসের সম্পূর্ণ অধ্যায় পাওয়া যায়নি।")
            }
            fetched
        }
    }

    private fun sortChapterTitles(titles: List<String>): List<String> {
        return titles.sortedWith(
            compareBy<String> { extractPartNumber(it) }
                .thenBy { extractChapterOrder(it) }
                .thenBy { it },
        )
    }

    private fun extractPartNumber(fullTitle: String): Int {
        val afterRoot = fullTitle.substringAfter("/", "")
        if (!afterRoot.contains("/")) return 0
        val partSegment = afterRoot.substringBefore("/")
        return extractChapterOrder(partSegment)
    }

    private fun extractChapterOrder(title: String): Int {
        val sub = title.substringAfterLast("/")
        for ((word, num) in bengaliOrdinals) {
            if (sub.contains(word)) return num
        }
        val bnDigits = mapOf('০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4', '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9')
        val normalized = sub.map { bnDigits[it] ?: it }.joinToString("")
        val numMatch = Regex("(\\d+)").find(normalized)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return numMatch ?: 999
    }

    private fun splitIntoChapters(text: String, maxWordsPerPart: Int): List<String> {
        val paragraphs = text.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<String>()
        val buffer = mutableListOf<String>()
        var wc = 0
        for (p in paragraphs) {
            val pw = countWords(p)
            if (wc + pw > maxWordsPerPart && buffer.isNotEmpty()) {
                result.add(buffer.joinToString("\n\n"))
                buffer.clear()
                wc = 0
            }
            buffer.add(p)
            wc += pw
        }
        if (buffer.isNotEmpty()) result.add(buffer.joinToString("\n\n"))
        return result
    }

    private fun cleanWikiText(raw: String): String =
        raw.replace(Regex("\\n{3,}"), "\n\n").trim()

    private fun countWords(text: String): Int =
        text.split(Regex("\\s+")).count { it.isNotBlank() }

    private fun fetchUrl(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 15000
            setRequestProperty("User-Agent", "GolpoSetuAndroid/1.1 (https://bn.wikisource.org; BengaliReader)")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                error("সার্ভার সাড়া দেয়নি ($code)")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
