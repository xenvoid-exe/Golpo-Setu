package com.example.ui.components

import com.example.R

fun Int.toBanglaDigits(): String {
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return toString().map { ch ->
        if (ch in '0'..'9') map[ch - '0'] else ch
    }.joinToString("")
}

fun Float.toBanglaRating(): String {
    val raw = String.format(java.util.Locale.US, "%.1f", this)
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return raw.map { ch -> if (ch in '0'..'9') map[ch - '0'] else ch }.joinToString("")
}

fun formatReadsBn(reads: Int): String = when {
    reads >= 10000 -> "${(reads / 1000).toBanglaDigits()} হাজার"
    reads >= 1000 -> "${(reads / 1000f).let { String.format(java.util.Locale.US, "%.1f", it) }.map { if (it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it - '0'] else it }.joinToString("")}k"
    else -> reads.toBanglaDigits()
}

fun formatWordsBn(words: Int): String = when {
    words >= 1000 -> "${(words / 1000).toBanglaDigits()},${((words % 1000) / 100).toBanglaDigits()}০০ শব্দ"
    else -> "${words.toBanglaDigits()} শব্দ"
}

fun estimateMinutesBn(words: Int): String {
    val mins = (words / 140).coerceAtLeast(2)
    return "${mins.toBanglaDigits()} মিনিট পাঠ"
}

fun resolveCoverDrawable(coverKey: String): Int? = when (coverKey) {
    "img_cover_romance" -> R.drawable.img_cover_romance
    "img_cover_thriller" -> R.drawable.img_cover_thriller
    "img_cover_historical" -> R.drawable.img_cover_historical
    "img_cover_scifi" -> R.drawable.img_cover_scifi
    "img_cover_classic" -> R.drawable.img_cover_classic
    "img_cover_social" -> R.drawable.img_cover_social
    "img_cover_horror" -> R.drawable.img_cover_horror
    "img_cover_novella" -> R.drawable.img_cover_novella
    "img_cover_tagore" -> R.drawable.img_cover_tagore
    else -> null
}
