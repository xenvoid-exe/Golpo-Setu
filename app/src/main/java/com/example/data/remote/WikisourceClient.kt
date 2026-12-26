package com.example.data.remote

import android.text.Html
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
 * Fetches COMPLETE, exact-edition public-domain Bengali novels from Bangla Wikisource
 * (https://bn.wikisource.org/w/api.php).
 *
 * Key engineering details:
 * - Matches ONE verified edition page using title + author name (never mixes editions).
 * - Parses the edition index page's wikitext to preserve TRUE book chapter reading order
 *   (essential for books like শেষের কবিতা where chapter names are unnumbered).
 * - Uses `action=parse&prop=text` to read ProofreadPage `<pages .../>` transclusions
 *   (where `prop=extracts` returns 0 chars).
 */
object WikisourceClient {

    private const val BASE_API = "https://bn.wikisource.org/w/api.php"
    private const val USER_AGENT = "GolpoSetuAndroid/2.0 (https://bn.wikisource.org; BengaliReader)"

    private val bengaliOrdinals = listOf(
        "প্রথম" to 1, "১ম" to 1, "দ্বিতীয়" to 2, "২য়" to 2, "তৃতীয়" to 3, "৩য়" to 3,
        "চতুর্থ" to 4, "৪র্থ" to 4, "পঞ্চম" to 5, "৫ম" to 5, "ষষ্ঠ" to 6, "৬ষ্ঠ" to 6,
        "সপ্তম" to 7, "৭ম" to 7, "অষ্টম" to 8, "৮ম" to 8, "নবম" to 9, "৯ম" to 9,
        "দশম" to 10, "১০ম" to 10, "একাদশ" to 11, "দ্বাদশ" to 12, "ত্রয়োদশ" to 13,
        "চতুর্দশ" to 14, "চতুর্দ্দশ" to 14, "পঞ্চদশ" to 15, "ষোড়শ" to 16, "সপ্তদশ" to 17,
        "অষ্টাদশ" to 18, "ঊনবিংশ" to 19, "বিংশ" to 20, "একবিংশ" to 21, "দ্বাবিংশ" to 22,
        "ত্রয়োবিংশ" to 23, "চতুর্বিংশ" to 24, "চতুর্ব্বিংশ" to 24, "পঞ্চবিংশ" to 25,
        "ষড়বিংশ" to 26, "সপ্তবিংশ" to 27, "অষ্টাবিংশ" to 28, "ঊনত্রিংশ" to 29, "ত্রিংশ" to 30,
    )

    private val skipSuffixes = setOf("সূচিপত্র", "ভূমিকা", "প্রচ্ছদ", "নির্দেশিকা", "পরিশিষ্ট", "উৎসর্গ")

    suspend fun searchNovels(query: String, limit: Int = 15): Result<List<WebNovelSearchResult>> =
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
                val cleanTitle = title.trim()
                val parsed = fetchParsedPageText(cleanTitle)
                val finalContent = if (parsed.length >= 60) {
                    parsed
                } else {
                    val encTitle = URLEncoder.encode(cleanTitle, "UTF-8")
                    val urlStr = "$BASE_API?action=query&prop=extracts&explaintext=1&redirects=1&titles=$encTitle&format=json"
                    val json = JSONObject(fetchUrl(urlStr))
                    val pages = json.optJSONObject("query")?.optJSONObject("pages")
                    val firstKey = pages?.keys()?.asSequence()?.firstOrNull()
                    val ext = firstKey?.let { cleanText(pages.getJSONObject(it).optString("extract")) }.orEmpty()
                    if (ext.length >= 40) ext else error("এই পাতাটিতে পর্যাপ্ত পাঠ নেই—অন্য অধ্যায় বা সংস্করণ নির্বাচন করুন।")
                }
                WebNovelContent(
                    pageId = cleanTitle.hashCode().and(0x7FFFFFFF),
                    title = cleanTitle,
                    plainText = finalContent,
                    wordCount = countWords(finalContent),
                )
            }
        }

    /**
     * Downloads ALL chapters of a specific public-domain Bengali novel in authentic reading order.
     */
    suspend fun fetchWholeNovelChapters(
        novelTitleBn: String,
        authorNameBn: String = "",
        maxChapters: Int = 100,
    ): Result<List<FetchedChapter>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = novelTitleBn.trim()
            val cleanAuthor = authorNameBn.trim()

            // 1. Find candidate editions via prefixsearch + exact search
            val encPrefix = URLEncoder.encode(cleanTitle, "UTF-8")
            val prefixJson = JSONObject(
                fetchUrl("$BASE_API?action=query&list=prefixsearch&pssearch=$encPrefix&pslimit=50&psnamespace=0&format=json"),
            )
            val hits = mutableListOf<String>()
            val prefixArr = prefixJson.optJSONObject("query")?.optJSONArray("prefixsearch")
            if (prefixArr != null) {
                for (i in 0 until prefixArr.length()) {
                    val t = prefixArr.getJSONObject(i).optString("title")
                    if (t.isNotBlank()) hits.add(t)
                }
            }

            // 2. Pick ONE exact edition root matching title + author (never mix editions!)
            val editionRoot = selectBestEditionRoot(hits, cleanTitle, cleanAuthor)

            // 3. Extract chapter list in TRUE book reading order from the edition's wikitext TOC
            val orderedChapters = mutableListOf<String>()
            if (editionRoot != null) {
                delay(180)
                val tocLinks = fetchOrderedTocLinks(editionRoot)
                orderedChapters.addAll(tocLinks)
            }

            // 4. Fallback: if TOC page had no wikilinks, collect subpages under ONLY that single edition root
            if (orderedChapters.isEmpty() && editionRoot != null) {
                delay(180)
                val rootEnc = URLEncoder.encode("$editionRoot/", "UTF-8")
                val subJson = JSONObject(
                    fetchUrl("$BASE_API?action=query&list=prefixsearch&pssearch=$rootEnc&pslimit=100&psnamespace=0&format=json"),
                )
                val arr = subJson.optJSONObject("query")?.optJSONArray("prefixsearch")
                val rootSubs = mutableListOf<String>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val t = arr.getJSONObject(i).optString("title")
                        val tail = t.substringAfterLast("/")
                        if (t.startsWith("$editionRoot/") && tail !in skipSuffixes) {
                            rootSubs.add(t)
                        }
                    }
                }
                orderedChapters.addAll(sortChapterTitles(rootSubs.distinct()))
            }

            val targets = orderedChapters.distinct().take(maxChapters)
            val fetched = mutableListOf<FetchedChapter>()

            if (targets.isNotEmpty()) {
                var chapterNum = 1
                for ((idx, pageTitle) in targets.withIndex()) {
                    if (idx > 0) delay(280)
                    val displayTitle = pageTitle
                        .substringAfter("/")
                        .replace("/", " • ")
                        .trim()
                        .ifBlank { "অধ্যায় $chapterNum" }

                    val body = runCatching { fetchParsedPageText(pageTitle, displayTitle) }
                        .getOrDefault("")
                    if (body.length < 60) continue

                    fetched.add(
                        FetchedChapter(
                            chapterNumber = chapterNum++,
                            titleBn = displayTitle,
                            content = body,
                            wordCount = countWords(body),
                        ),
                    )
                }
            }

            // 5. Fallback for single-page novels/novellas
            if (fetched.isEmpty()) {
                val mainCandidates = listOfNotNull(editionRoot, cleanTitle).distinct()
                for (cand in mainCandidates) {
                    val mainText = runCatching { fetchParsedPageText(cand) }.getOrDefault("")
                    if (mainText.length >= 160) {
                        val parts = splitIntoChapters(mainText, maxWordsPerPart = 1100)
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
                        break
                    }
                }
            }

            if (fetched.isEmpty()) {
                error("বাংলা উইকিসংকলনে ‘$cleanTitle’-এর সম্পূর্ণ মূল পাঠ এখনো পাওয়া যায়নি।")
            }
            fetched
        }
    }

    private fun selectBestEditionRoot(
        hits: List<String>,
        novelTitle: String,
        authorName: String,
    ): String? {
        if (hits.isEmpty()) return null

        val subpagesByRoot = hits.filter { it.contains("/") }
            .groupBy { it.substringBefore("/") }

        val topLevelRoots = hits.filter { !it.contains("/") && it.startsWith(novelTitle) }
        val candidateRoots = (subpagesByRoot.keys + topLevelRoots).distinct()
        if (candidateRoots.isEmpty()) return null

        val authorTokens = authorName.split(" ").map { it.trim() }.filter { it.length >= 2 }

        return candidateRoots.maxByOrNull { root ->
            var score = 0
            // Strongest match: exact novel title prefix
            if (root == novelTitle) score += 20
            else if (root.startsWith("$novelTitle (")) score += 45
            else if (!root.startsWith(novelTitle)) score -= 50

            // Strong match: author surname/name appears in edition disambiguation
            if (authorTokens.isNotEmpty() && authorTokens.any { root.contains(it) }) {
                score += 60
            }

            // Favor editions that actually have multiple chapter subpages
            val subCount = subpagesByRoot[root]?.size ?: 0
            score += subCount.coerceAtMost(35)

            // Prefer earlier classic editions slightly over random reprints if tied
            if (root.contains("১৯৩৮") && candidateRoots.any { it.contains("১৮৮৩") }) {
                score -= 2
            }
            score
        }
    }

    private fun fetchOrderedTocLinks(indexPage: String): List<String> {
        val enc = URLEncoder.encode(indexPage, "UTF-8")
        val json = JSONObject(
            fetchUrl("$BASE_API?action=query&prop=revisions&rvprop=content&rvslots=main&titles=$enc&format=json"),
        )
        val pages = json.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
        val firstKey = pages.keys().asSequence().firstOrNull() ?: return emptyList()
        val wt = pages.getJSONObject(firstKey)
            .optJSONArray("revisions")
            ?.optJSONObject(0)
            ?.optJSONObject("slots")
            ?.optJSONObject("main")
            ?.optString("*")
            .orEmpty()
        if (wt.isBlank()) return emptyList()

        val ordered = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        val regex = Regex("\\[\\[([^|\\]]+)")
        for (match in regex.findAll(wt)) {
            val rawLink = match.groupValues[1].trim().trimEnd('/')
            val full = when {
                rawLink.startsWith("/") -> "$indexPage$rawLink"
                rawLink.startsWith("$indexPage/") -> rawLink
                else -> continue
            }.trimEnd('/')
            val tail = full.substringAfterLast("/")
            if (tail in skipSuffixes || full == indexPage) continue
            if (seen.add(full)) {
                ordered.add(full)
            }
        }
        return ordered
    }

    private fun fetchParsedPageText(pageTitle: String, displayTitle: String = ""): String {
        val enc = URLEncoder.encode(pageTitle, "UTF-8")
        val json = JSONObject(
            fetchUrl("$BASE_API?action=parse&page=$enc&prop=text&disabletoc=1&format=json"),
        )
        val rawHtml = json.optJSONObject("parse")
            ?.optJSONObject("text")
            ?.optString("*")
            .orEmpty()
        if (rawHtml.isBlank()) return ""

        // Strip style/script/table/noscript blocks
        val withoutNoise = rawHtml
            .replace(Regex("<(style|script|table|noscript)[^>]*>.*?</\\1>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), " ")

        val paraRegex = Regex("<p[^>]*>(.*?)</p>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val singleWordsSkip = setOf("এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ")
        val paragraphs = mutableListOf<String>()

        paraRegex.findAll(withoutNoise).forEachIndexed { idx, m ->
            var p = m.groupValues[1]
            p = p.replace(Regex("<sup[^>]*>.*?</sup>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
            p = p.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            p = p.replace(Regex("<[^>]+>"), "")
            p = Html.fromHtml(p, Html.FROM_HTML_MODE_LEGACY).toString()
            p = p.replace(Regex("[ \\t]+"), " ").trim()
            if (p.isEmpty()) return@forEachIndexed
            if (idx == 0 && (p == displayTitle || p in singleWordsSkip)) return@forEachIndexed
            paragraphs.add(p)
        }
        return cleanText(paragraphs.joinToString("\n\n"))
    }

    private fun sortChapterTitles(titles: List<String>): List<String> =
        titles.sortedWith(
            compareBy<String> { extractPartNumber(it) }
                .thenBy { extractChapterOrder(it) }
                .thenBy { it },
        )

    private fun extractPartNumber(fullTitle: String): Int {
        val afterRoot = fullTitle.substringAfter("/", "")
        if (!afterRoot.contains("/")) return 0
        return extractChapterOrder(afterRoot.substringBefore("/"))
    }

    private fun extractChapterOrder(title: String): Int {
        val sub = title.substringAfterLast("/")
        for ((word, num) in bengaliOrdinals) {
            if (sub.contains(word)) return num
        }
        val bnDigits = mapOf('০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4', '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9')
        val normalized = sub.map { bnDigits[it] ?: it }.joinToString("")
        return Regex("(\\d+)").find(normalized)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 999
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

    private fun cleanText(raw: String): String =
        raw.replace("\r\n", "\n").replace(Regex("\\n{3,}"), "\n\n").trim()

    private fun countWords(text: String): Int =
        text.split(Regex("\\s+")).count { it.isNotBlank() }

    private fun fetchUrl(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 20000
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                error("উইকিসংকলন সার্ভার সাড়া দেয়নি ($code)")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
