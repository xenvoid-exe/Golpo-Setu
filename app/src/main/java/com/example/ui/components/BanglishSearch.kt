package com.example.ui.components

import com.example.data.local.AuthorEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.NovelEntity
import java.util.Locale

data class SearchSuggestion(
    val novel: NovelEntity,
    val authorName: String,
    val romanizedHint: String,
    val isPrefixMatch: Boolean,
)

/**
 * Smart Bengali + Banglish (English transliteration) search helper:
 * - Typing a Bengali prefix like "প" surfaces all novels starting with "প" FIRST.
 * - Typing English/Banglish like "Poddoja", "Pother", "Sheser Kobita", "Debdas"
 *   matches via both curated aliases and phonetic Bengali→Latin transliteration.
 */
object BanglishSearch {

    private val romanAliasesByTitle: Map<String, List<String>> = mapOf(
        "পদ্মজা" to listOf("poddoja", "paddoja", "podmoja", "padmaja", "poddojaa", "poddo"),
        "শেষের কবিতা" to listOf("sheser kobita", "shesher kobita", "sesher kobita", "shesher", "kobita"),
        "চোখের বালি" to listOf("chokher bali", "choker bali", "chokher", "binodini"),
        "নৌকাডুবি" to listOf("noukadubi", "naukadubi", "nouka dubi", "nouka"),
        "গোরা" to listOf("gora", "goura"),
        "ঘরে বাইরে" to listOf("ghore baire", "ghare baire", "bimala", "nikhilesh"),
        "যোগাযোগ" to listOf("jogajog", "yogayog", "kumudini"),
        "চার অধ্যায়" to listOf("char odhyay", "char adhyay", "char adhyaya"),
        "রক্তকরবী" to listOf("raktokorobi", "raktakarabi", "nandini"),
        "কপালকুণ্ডলা" to listOf("kapalkundala", "kopalkundola", "kapal kundala"),
        "দুর্গেশনন্দিনী" to listOf("durgeshnandini", "durgesh nandini", "tilottama"),
        "আনন্দমঠ" to listOf("anandamath", "anondomoth", "bande mataram", "vande mataram"),
        "বিষবৃক্ষ" to listOf("bishbriksho", "bishbriksha", "bishobrikkho", "bish briksho"),
        "কৃষ্ণকান্তের উইল" to listOf("krishnakanter will", "krishnokanter will", "rohini", "bhramar"),
        "চন্দ্রশেখর" to listOf("chandrashekhar", "chondroshekhor", "shaibalini"),
        "রাজসিংহ" to listOf("rajsinha", "rajsingho", "raj singha"),
        "দেবী চৌধুরাণী" to listOf("devi choudhurani", "debi chowdhurani", "prafulla"),
        "দেবদাস" to listOf("debdas", "devdas", "parbati", "chandramukhi"),
        "শ্রীকান্ত" to listOf("srikanto", "srikanta", "shrikanto", "rajlokkhi"),
        "পরিণীতা" to listOf("parineeta", "porinita", "lalita", "shekhar"),
        "গৃহদাহ" to listOf("grihadaho", "grihodaho", "grihadaha", "achala"),
        "চরিত্রহীন" to listOf("choritrohin", "charitraheen", "satish"),
        "পল্লীসমাজ" to listOf("pollisomaj", "pallisamaj", "roma", "ramesh"),
        "পথের দাবি" to listOf("pother dabi", "pather dabi", "sabyasachi"),
        "পথের পাঁচালী" to listOf("pother panchali", "pather panchali", "apu", "durga"),
        "অপরাজিত" to listOf("oporajito", "aparajito", "opu", "sarbajaya"),
        "আরণ্যক" to listOf("aranyak", "aronyok", "satyacharan"),
        "চাঁদের পাহাড়" to listOf("chander pahar", "chader pahar", "shankar", "bunip"),
        "ইছামতী" to listOf("ichamati", "ichhamoti", "ichamoti"),
        "পদ্মানদীর মাঝি" to listOf("podmanadir majhi", "padma nadir majhi", "kuber", "kapila", "podma"),
        "পুতুলনাচের ইতিকথা" to listOf("putulnacher itikotha", "putul nacher itikatha", "shoshi", "kusum"),
        "সুলতানার স্বপ্ন" to listOf("sultanas dream", "sultana's dream", "sultanar swapno", "ladyland"),
        "পুনর্জন্ম" to listOf("punorjonmo", "punarjanma", "punor jonmo"),
        "পলাশের দিন" to listOf("polasher din", "palasher din", "polash"),
        "পাহাড়ের গান" to listOf("paharer gaan", "paharer gan", "pahar"),
        "পদ্মপুকুরের চিঠি" to listOf("podmopukurer chithi", "padmapukurer chithi", "podmopukur"),
        "পানকৌড়ির রাত" to listOf("pankourir raat", "pankouri", "pankowri"),
        "পূর্ণিমার ডাক" to listOf("purnimar daak", "purnimar dak", "purnima"),
        "অপেক্ষা" to listOf("opekkha", "apeksha", "opekha"),
        "জোছনার রাত" to listOf("jochonar raat", "jochonar rat", "jochna"),
        "কালবেলার ছায়া" to listOf("kalbelar chhaya", "kalbelar chaya", "kalbela"),
        "নীল খাম" to listOf("nil kham", "neel kham"),
        "বৃষ্টির ঠিকানা" to listOf("bristir thikana", "brishtir thikana", "bristi"),
        "লাল দালান" to listOf("lal dalan", "laal dalan"),
        "কুয়াশার ওপারে" to listOf("kuashar opare", "kuasha"),
        "মেঘের পর মেঘ" to listOf("megher por megh", "megh"),
        "শেষ স্টেশন" to listOf("shesh station", "sesh station"),
        "রাতের ট্রেন" to listOf("rater train", "raater train"),
    )

    private val vowelMap = mapOf(
        'অ' to "o", 'আ' to "a", 'ই' to "i", 'ঈ' to "i",
        'উ' to "u", 'ঊ' to "u", 'ঋ' to "ri", 'এ' to "e",
        'ঐ' to "oi", 'ও' to "o", 'ঔ' to "ou",
    )

    private val matraMap = mapOf(
        'া' to "a", 'ি' to "i", 'ী' to "i",
        'ু' to "u", 'ূ' to "u", 'ৃ' to "ri", 'ে' to "e",
        'ৈ' to "oi", 'ো' to "o", 'ৌ' to "ou", '্' to "",
        'ঁ' to "n", 'ং' to "ng", 'ঃ' to "h",
    )

    private val consonantMap = mapOf(
        'ক' to "k", 'খ' to "kh", 'গ' to "g", 'ঘ' to "gh", 'ঙ' to "ng",
        'চ' to "ch", 'ছ' to "chh", 'জ' to "j", 'ঝ' to "jh", 'ঞ' to "n",
        'ট' to "t", 'ঠ' to "th", 'ড' to "d", 'ঢ' to "dh", 'ণ' to "n",
        'ত' to "t", 'থ' to "th", 'দ' to "d", 'ধ' to "dh", 'ন' to "n",
        'প' to "p", 'ফ' to "ph", 'ব' to "b", 'ভ' to "bh", 'ম' to "m",
        'য' to "j", 'র' to "r", 'ল' to "l",
        'শ' to "sh", 'ষ' to "sh", 'স' to "s", 'হ' to "h",
        '\u09DC' to "r", '\u09DD' to "rh", '\u09DF' to "y", 'ৎ' to "t",
    )

    /**
     * Converts Bengali text into a loose phonetic Latin string for Banglish search matching.
     */
    fun transliterate(input: String): String {
        if (input.isBlank()) return ""
        val normalizedInput = input
            .replace("\u09A1\u09BC", "\u09DC") // ড + nukta -> ড়
            .replace("\u09A2\u09BC", "\u09DD") // ঢ + nukta -> ঢ়
            .replace("\u09AF\u09BC", "\u09DF") // য + nukta -> য়
        val sb = StringBuilder()
        val chars = normalizedInput.toCharArray()
        var i = 0
        while (i < chars.size) {
            val c = chars[i]
            val next = chars.getOrNull(i + 1)
            when {
                c in vowelMap -> sb.append(vowelMap[c])
                c in matraMap -> sb.append(matraMap[c])
                c in consonantMap -> {
                    sb.append(consonantMap[c])
                    // Add inherent 'o' when consonant is not followed by matra/hasant/space/end
                    if (next != null && next !in matraMap && !next.isWhitespace() && next != '।' && next != ',') {
                        sb.append('o')
                    }
                }
                c.isLetterOrDigit() || c.isWhitespace() -> sb.append(c.lowercaseChar())
            }
            i++
        }
        return sb.toString()
    }

    /**
     * Normalizes Banglish spelling variants so e.g. "paddoja", "podmoja", "poddoja" all match.
     */
    fun normalizeBanglish(raw: String): String {
        return raw.lowercase(Locale.ROOT)
            .replace("oo", "u")
            .replace("ee", "i")
            .replace("ph", "f")
            .replace("bh", "v")
            .replace("sh", "s")
            .replace("chh", "c")
            .replace("ch", "c")
            .replace("kh", "k")
            .replace("gh", "g")
            .replace("th", "t")
            .replace("dh", "d")
            .replace("dm", "d")
            .replace("dd", "d")
            .replace("tt", "t")
            .replace("nn", "n")
            .replace("ll", "l")
            .replace("a", "o")
            .replace("z", "j")
            .replace("y", "j")
            .replace(Regex("[^a-z0-9\u0980-\u09FF]"), "")
    }

    fun romanizedHintFor(novel: NovelEntity): String {
        val alias = romanAliasesByTitle[novel.titleBn]?.firstOrNull()
        if (alias != null) {
            return alias.split(" ").joinToString(" ") { w ->
                w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
            }
        }
        val raw = transliterate(novel.titleBn).trim()
        return raw.split(Regex("\\s+")).filter { it.isNotBlank() }.joinToString(" ") { w ->
            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
        }
    }

    /**
     * Scores a novel against a query:
     * 100+ = exact Bengali/English title prefix (e.g. typing "প" puts all প-titles at top)
     * 80+  = alias or phonetic Banglish prefix
     * 60+  = title substring / alias substring
     * 40+  = author / character / tag match
     * 0    = no match
     */
    fun matchScore(
        novel: NovelEntity,
        rawQuery: String,
        authorsById: Map<Int, AuthorEntity>,
        catsById: Map<String, CategoryEntity>,
    ): Int {
        val q = rawQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return 1

        val titleLower = novel.titleBn.lowercase(Locale.ROOT)
        val authorBn = authorsById[novel.authorId]?.nameBn.orEmpty().lowercase(Locale.ROOT)
        val authorEn = authorsById[novel.authorId]?.nameEn.orEmpty().lowercase(Locale.ROOT)
        val catBn = catsById[novel.categoryId]?.nameBn.orEmpty().lowercase(Locale.ROOT)
        val charsLower = novel.charactersCsv.lowercase(Locale.ROOT)
        val tagsLower = novel.tagsCsv.lowercase(Locale.ROOT)
        val subLower = novel.subtitleBn.lowercase(Locale.ROOT)

        // Direct Bengali / exact prefix checks first
        if (titleLower.startsWith(q)) return 120
        if (authorBn.startsWith(q) || authorEn.startsWith(q)) return 95

        // Any word inside title starts with query
        val titleWords = titleLower.split(Regex("\\s+"))
        if (titleWords.any { it.startsWith(q) }) return 105

        // Latin / Banglish check
        val isLatinQuery = q.any { it in 'a'..'z' }
        if (isLatinQuery) {
            val aliases = romanAliasesByTitle[novel.titleBn].orEmpty()
            val qNorm = normalizeBanglish(q)

            if (aliases.any { it.startsWith(q) || normalizeBanglish(it).startsWith(qNorm) }) {
                return 112
            }
            if (aliases.any { it.contains(q) || (qNorm.length >= 2 && normalizeBanglish(it).contains(qNorm)) }) {
                return 82
            }

            val transTitle = transliterate(novel.titleBn)
            val transTitleNorm = normalizeBanglish(transTitle)
            if (transTitle.startsWith(q) || (qNorm.isNotEmpty() && transTitleNorm.startsWith(qNorm))) {
                return 90
            }
            if (transTitle.contains(q) || (qNorm.length >= 2 && transTitleNorm.contains(qNorm))) {
                return 70
            }

            val transAuthor = transliterate(authorBn)
            if (authorEn.contains(q) || transAuthor.contains(q) || (qNorm.length >= 2 && normalizeBanglish(transAuthor).contains(qNorm))) {
                return 55
            }
            val transTags = transliterate("$charsLower $tagsLower $catBn")
            if (transTags.contains(q) || (qNorm.length >= 3 && normalizeBanglish(transTags).contains(qNorm))) {
                return 42
            }
        }

        // Standard Bengali substring matches
        return when {
            titleLower.contains(q) -> 68
            subLower.contains(q) -> 52
            authorBn.contains(q) || authorEn.contains(q) -> 48
            charsLower.contains(q) -> 45
            tagsLower.contains(q) || catBn.contains(q) -> 38
            else -> 0
        }
    }

    fun rankAndFilter(
        novels: List<NovelEntity>,
        query: String,
        authorsById: Map<Int, AuthorEntity>,
        catsById: Map<String, CategoryEntity>,
    ): List<NovelEntity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return novels
        return novels
            .map { n -> n to matchScore(n, trimmed, authorsById, catsById) }
            .filter { it.second > 0 }
            .sortedWith(
                compareByDescending<Pair<NovelEntity, Int>> { it.second }
                    .thenBy { it.first.titleBn },
            )
            .map { it.first }
    }

    fun suggestions(
        novels: List<NovelEntity>,
        query: String,
        authorsById: Map<Int, AuthorEntity>,
        catsById: Map<String, CategoryEntity>,
        limit: Int = 8,
    ): List<SearchSuggestion> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return novels
            .map { n -> n to matchScore(n, trimmed, authorsById, catsById) }
            .filter { it.second > 0 }
            .sortedWith(
                compareByDescending<Pair<NovelEntity, Int>> { it.second }
                    .thenBy { it.first.titleBn },
            )
            .take(limit)
            .map { (novel, score) ->
                SearchSuggestion(
                    novel = novel,
                    authorName = authorsById[novel.authorId]?.nameBn.orEmpty(),
                    romanizedHint = romanizedHintFor(novel),
                    isPrefixMatch = score >= 100,
                )
            }
    }
}
