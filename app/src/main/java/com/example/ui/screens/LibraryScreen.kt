package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AuthorEntity
import com.example.data.model.ShelfType
import com.example.ui.components.AuthorAvatar
import com.example.ui.components.BookCover
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GolpoFilterChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.toBanglaDigits
import com.example.ui.state.GolpoUiState
import com.example.ui.theme.BengaliSerifFamily
import com.example.ui.theme.LocalGolpoColors
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.OrangeMid
import com.example.ui.theme.OrangeStart

@Composable
fun LibraryScreen(
    state: GolpoUiState,
    onNovelClick: (Int) -> Unit,
    onOpenChapter: (Int, Int) -> Unit,
    onDeleteHighlight: (Int) -> Unit,
    onToggleFollowAuthor: (AuthorEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalGolpoColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Reading, 1: Want, 2: Finished, 3: Downloads, 4: Highlights

    val tabs = listOf("পড়ছি", "পড়তে চাই", "সমাপ্ত", "অফলাইন", "হাইলাইট")
    val followedAuthors = remember(state.authors) { state.authors.filter { it.isFollowed } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = statusBarTop + 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Text(
                text = "আমার লাইব্রেরি",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // Smart Reading Tracker Card (Streak, Minutes Read, Daily Goal, Chapters Completed)
        item {
            val goal = state.readerSettings.dailyGoalMinutes.coerceAtLeast(10)
            val todayMin = state.todayMinutesRead
            val progressRatio = (todayMin.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("reading_tracker_card"),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(OrangeStart, OrangeMid, OrangeDeep),
                            ),
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "স্মার্ট পাঠ-পরিসংখ্যান",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White.copy(alpha = 0.90f),
                                ),
                            )
                            Text(
                                text = "${state.readerSettings.streakDays.toBanglaDigits()} দিনের ধারাবাহিকতা",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.22f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFFFF3CD),
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(28.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TrackerMetricBox(
                            value = "${state.totalMinutesThisWeek.toBanglaDigits()} মি.",
                            label = "এই সপ্তাহে পাঠ",
                            modifier = Modifier.weight(1f),
                        )
                        TrackerMetricBox(
                            value = "${state.totalChaptersCompleted.toBanglaDigits()}টি",
                            label = "অধ্যায় সমাপ্ত",
                            modifier = Modifier.weight(1f),
                        )
                        TrackerMetricBox(
                            value = "${state.highlights.size.toBanglaDigits()}টি",
                            label = "হাইলাইট ও নোট",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "আজকের লক্ষ্য: ${todayMin.toBanglaDigits()} / ${goal.toBanglaDigits()} মিনিট",
                                style = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                            )
                            Text(
                                text = "${(progressRatio * 100).toInt().toBanglaDigits()}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            strokeCap = StrokeCap.Round,
                        )
                    }

                    // Mini 7-day bar chart
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        val lastSeven = state.dailyStats.take(7).reversed()
                        val maxMins = (lastSeven.maxOfOrNull { it.minutesRead } ?: 30).coerceAtLeast(10)
                        lastSeven.forEach { stat ->
                            val frac = (stat.minutesRead.toFloat() / maxMins.toFloat()).coerceIn(0.18f, 1f)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height((34 * frac).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(Color.White.copy(alpha = 0.85f)),
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = stat.dateKey.takeLast(2).toIntOrNull()?.toBanglaDigits().orEmpty(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 10.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Shelf Tabs
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(tabs.size) { index ->
                    GolpoFilterChip(
                        label = tabs[index],
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        testTag = "library_tab_$index",
                    )
                }
            }
        }

        when (selectedTab) {
            0, 1, 2 -> {
                val targetShelf = when (selectedTab) {
                    0 -> ShelfType.READING
                    1 -> ShelfType.WANT_TO_READ
                    else -> ShelfType.FINISHED
                }
                val shelfNovels = state.bookmarks
                    .filter { it.shelfId == targetShelf.id }
                    .mapNotNull { bm -> state.novels.firstOrNull { it.id == bm.novelId } }

                if (shelfNovels.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = "এই শেল্ফে এখনো কোনো উপন্যাস নেই",
                            subtitle = "পছন্দের উপন্যাসে গিয়ে বুকমার্ক বোতামে ট্যাপ করে যোগ করুন।",
                        )
                    }
                } else {
                    items(shelfNovels, key = { "shelf_${targetShelf.id}_${it.id}" }) { novel ->
                        val prog = state.progressByNovelId[novel.id]
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onNovelClick(novel.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BookCover(novel = novel, modifier = Modifier.width(68.dp), cornerRadius = 10.dp)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = novel.titleBn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (prog != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            LinearProgressIndicator(
                                                progress = { prog.percentComplete.coerceIn(0.05f, 1f) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = extras.amberChip,
                                                strokeCap = StrokeCap.Round,
                                            )
                                            Text(
                                                text = "${(prog.percentComplete * 100).toInt().toBanglaDigits()}%",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = "${novel.chapterCount.toBanglaDigits()}টি অধ্যায়",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                val downloadedNovels = state.novels.filter { novel ->
                    state.chaptersByNovelId[novel.id].orEmpty().any { it.isDownloaded }
                }
                if (downloadedNovels.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Rounded.DownloadDone,
                            title = "অফলাইনে সংরক্ষিত কোনো অধ্যায় নেই",
                            subtitle = "উপন্যাসের বিস্তারিত পাতায় গিয়ে অফলাইন টগল চালু করলে ইন্টারনেট ছাড়াই পড়তে পারবেন।",
                        )
                    }
                } else {
                    items(downloadedNovels, key = { "dl_${it.id}" }) { novel ->
                        val chs = state.chaptersByNovelId[novel.id].orEmpty()
                        val dlCount = chs.count { it.isDownloaded }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onNovelClick(novel.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                BookCover(novel = novel, modifier = Modifier.width(60.dp), cornerRadius = 10.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = novel.titleBn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${dlCount.toBanglaDigits()}/${chs.size.toBanglaDigits()} অধ্যায় অফলাইনে প্রস্তুত",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF1F6346),
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.DownloadDone,
                                    contentDescription = "সংরক্ষিত",
                                    tint = Color(0xFF1F6346),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            4 -> {
                if (state.highlights.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Rounded.FormatQuote,
                            title = "কোনো হাইলাইট বা নোট নেই",
                            subtitle = "পড়ার সময় যেকোনো অনুচ্ছেদে ট্যাপ করে পছন্দের লাইন হাইলাইট ও নোট সংরক্ষণ করুন।",
                        )
                    }
                } else {
                    items(state.highlights, key = { "hl_${it.id}" }) { hl ->
                        val novel = state.novels.firstOrNull { it.id == hl.novelId }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenChapter(hl.novelId, hl.chapterId) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = novel?.titleBn.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                    IconButton(onClick = { onDeleteHighlight(hl.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "হাইলাইট মুছুন",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(hl.colorHex).copy(alpha = 0.45f))
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = "“${hl.selectedText}”",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            lineHeight = 26.sp,
                                        ),
                                        color = Color(0xFF1F1814),
                                    )
                                }
                                if (hl.note.isNotBlank()) {
                                    Text(
                                        text = "নোট: ${hl.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Followed Authors Alert Section
        if (followedAuthors.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "অনুসরণকৃত লেখক")
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        followedAuthors.forEach { author ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = extras.softSurface,
                                border = BorderStroke(1.dp, extras.cardBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AuthorAvatar(initials = author.initials, accentColor = Color(author.accentHex))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = author.nameBn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${author.cityBn} • নতুন অধ্যায়ের নোটিফিকেশন চালু",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onToggleFollowAuthor(author) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = "অনুসরণ বন্ধ করুন",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackerMetricBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.18f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.88f),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
