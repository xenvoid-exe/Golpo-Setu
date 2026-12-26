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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.audio.LocalSoundEffects
import com.example.audio.SfxType
import com.example.data.local.NovelEntity
import com.example.data.model.MoodTag
import com.example.ui.components.BookCover
import com.example.ui.components.GolpoFilterChip
import com.example.ui.components.RatingPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkeletonNovelPlaceholder
import com.example.ui.components.StatusBadge
import com.example.ui.components.categoryIconFor
import com.example.ui.components.formatReadsBn
import com.example.ui.components.toBanglaDigits
import com.example.ui.state.GolpoUiState
import com.example.ui.theme.LocalGolpoColors
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.OrangeMid
import com.example.ui.theme.OrangeStart

@Composable
fun HomeScreen(
    state: GolpoUiState,
    onNovelClick: (Int) -> Unit,
    onResumeClick: (Int, Int) -> Unit,
    onCategorySelected: (String) -> Unit,
    onMoodSelected: (MoodTag) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAllCategories: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWebImport: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalGolpoColors.current
    val sfx = LocalSoundEffects.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val trending = remember(state.novels, state.selectedCategoryId, state.selectedMood) {
        state.novels.filter { n ->
            (state.selectedCategoryId == "all" || n.categoryId == state.selectedCategoryId) &&
                (state.selectedMood == MoodTag.ALL || n.moodId == state.selectedMood.id)
        }.sortedByDescending { if (it.isTrending) it.readsCount + 100000 else it.readsCount }
    }

    val classicCollection = remember(state.novels) {
        state.novels.filter { it.id >= 100 && it.id < 5000 }.sortedByDescending { it.readsCount }
    }

    val editorsPicks = remember(state.novels) {
        state.novels.filter { it.isEditorsPick }
    }

    val completedSeries = remember(state.novels) {
        state.novels.filter { it.isCompleted }.take(8)
    }

    val newChapters = remember(state.novels) {
        state.novels.filter { it.hasNewChapter }
    }

    val anchorNovel = state.resumeNovel ?: state.novels.firstOrNull { it.id in listOf(108, 101, 105) }
    val becauseYouRead = remember(state.novels, anchorNovel?.id) {
        if (anchorNovel == null) emptyList()
        else state.novels
            .filter { it.id != anchorNovel.id && (it.categoryId == anchorNovel.categoryId || it.moodId == anchorNovel.moodId) }
            .sortedByDescending { (if (it.categoryId == anchorNovel.categoryId) 100000 else 0) + it.readsCount }
            .take(8)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Bold Bright-to-Warm Orange Gradient Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(Brush.linearGradient(colors = listOf(OrangeStart, OrangeMid, OrangeDeep)))
                    .padding(top = statusBarTop + 14.dp, bottom = 22.dp, start = 20.dp, end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "গল্পসেতু",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${state.novels.size.toBanglaDigits()}টি উপন্যাস • বাংলা সাহিত্যের উষ্ণ আঙিনা",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    sfx?.play(SfxType.CHIME)
                                    onClaimDailyBonus()
                                }
                                .testTag("coins_bonus_button"),
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF1A1412).copy(alpha = 0.24f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = "কয়েন",
                                    tint = Color(0xFFFFE082),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = state.readerSettings.coins.toBanglaDigits(),
                                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                        ) {
                            IconButton(
                                onClick = {
                                    sfx?.play(SfxType.TAP)
                                    onOpenSettings()
                                },
                                modifier = Modifier.testTag("home_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "সেটিংস ও বাংলা ফন্ট",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }

                // Bold Search Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            sfx?.play(SfxType.TAP)
                            onOpenSearch()
                        }
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "খুঁজুন",
                            tint = OrangeDeep,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "খুঁজুন: প, পদ্মজা, Poddoja, লেখক…",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF6B594D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = extras.amberChip,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${state.readerSettings.streakDays.toBanglaDigits()} দিন",
                                    style = MaterialTheme.typography.labelSmall.copy(color = OrangeDeep, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }

                // Quick Resume Reading Banner ("পড়া চালিয়ে যান")
                val resumeNovel = state.resumeNovel
                val resumeProgress = state.latestReadingProgress
                if (resumeNovel != null && resumeProgress != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                sfx?.play(SfxType.PAGE_TURN)
                                onResumeClick(resumeNovel.id, resumeProgress.chapterId)
                            }
                            .testTag("resume_reading_banner"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF1F1612).copy(alpha = 0.24f),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.30f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BookCover(
                                novel = resumeNovel,
                                modifier = Modifier.width(58.dp),
                                cornerRadius = 10.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = "পড়া চালিয়ে যান • অধ্যায় ${resumeProgress.chapterNumber.toBanglaDigits()}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFFFF3E0),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = resumeNovel.titleBn,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    LinearProgressIndicator(
                                        progress = { resumeProgress.percentComplete.coerceIn(0.05f, 1f) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = Color.White,
                                        trackColor = Color.White.copy(alpha = 0.30f),
                                        strokeCap = StrokeCap.Round,
                                    )
                                    Text(
                                        text = "${(resumeProgress.percentComplete * 100).toInt().toBanglaDigits()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(46.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "পড়া শুরু করুন",
                                        tint = OrangeDeep,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Web Collection CTA Banner (Bangla Wikisource)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        sfx?.play(SfxType.TAP)
                        onOpenWebImport()
                    }
                    .testTag("home_web_import_banner"),
                shape = RoundedCornerShape(20.dp),
                color = extras.softSurface,
                border = BorderStroke(1.5.dp, extras.cardBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = OrangeDeep,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "ওয়েব থেকে আরও উপন্যাস সংগ্রহ করুন",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "বাংলা উইকিসংকলন থেকে মুক্ত ক্লাসিক উপন্যাস সরাসরি আনুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = OrangeDeep,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Category chips row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "বিভাগ অনুযায়ী খুঁজুন",
                    actionLabel = "সব বিভাগ",
                    onActionClick = {
                        sfx?.play(SfxType.TAP)
                        onOpenAllCategories()
                    },
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        GolpoFilterChip(
                            label = "সবগুলো",
                            selected = state.selectedCategoryId == "all",
                            onClick = {
                                sfx?.play(SfxType.TAP)
                                onCategorySelected("all")
                            },
                            testTag = "cat_chip_all",
                        )
                    }
                    items(state.categories, key = { it.id }) { cat ->
                        GolpoFilterChip(
                            label = cat.nameBn,
                            selected = state.selectedCategoryId == cat.id,
                            onClick = {
                                sfx?.play(SfxType.TAP)
                                onCategorySelected(cat.id)
                            },
                            leadingIcon = categoryIconFor(cat.iconKey),
                            testTag = "cat_chip_${cat.id}",
                        )
                    }
                }
            }
        }

        // Mood filters
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(MoodTag.entries, key = { it.id }) { mood ->
                    val selected = state.selectedMood == mood
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                sfx?.play(SfxType.POP)
                                onMoodSelected(mood)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) extras.amberChip else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else extras.cardBorder,
                        ),
                    ) {
                        Text(
                            text = mood.labelBn,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }

        // Shelf 1: Trending This Week
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = "এই সপ্তাহের জনপ্রিয়")
                if (state.isLoading) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) { items(4) { SkeletonNovelPlaceholder() } }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(trending, key = { it.id }) { novel ->
                            NovelShelfCard(
                                novel = novel,
                                authorName = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                                onClick = {
                                    sfx?.play(SfxType.PAGE_TURN)
                                    onNovelClick(novel.id)
                                },
                            )
                        }
                    }
                }
            }
        }

        // Personalized Shelf: Because you read X
        if (anchorNovel != null && becauseYouRead.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "‘${anchorNovel.titleBn}’ পছন্দের ভিত্তিতে")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(becauseYouRead, key = { "byr_${it.id}" }) { novel ->
                            NovelShelfCard(
                                novel = novel,
                                authorName = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                                badgeText = if (novel.authorId in 101..106) "মূল বই" else null,
                                onClick = {
                                    sfx?.play(SfxType.PAGE_TURN)
                                    onNovelClick(novel.id)
                                },
                            )
                        }
                    }
                }
            }
        }

        // Shelf 2: Timeless Classic Bengali Upponnash (From Wikisource Collection)
        if (classicCollection.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "কালজয়ী বাংলা উপন্যাস",
                        actionLabel = "ওয়েব সংগ্রহ",
                        onActionClick = {
                            sfx?.play(SfxType.TAP)
                            onOpenWebImport()
                        },
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(classicCollection, key = { "cls_${it.id}" }) { novel ->
                            NovelShelfCard(
                                novel = novel,
                                authorName = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                                badgeText = "ক্লাসিক",
                                onClick = {
                                    sfx?.play(SfxType.PAGE_TURN)
                                    onNovelClick(novel.id)
                                },
                            )
                        }
                    }
                }
            }
        }

        // Shelf 3: Editor's Pick Featured Card
        if (editorsPicks.isNotEmpty()) {
            item {
                val featured = editorsPicks.first()
                val featuredAuthor = state.authorsById[featured.authorId]
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "সম্পাদকের পছন্দ")
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                sfx?.play(SfxType.PAGE_TURN)
                                onNovelClick(featured.id)
                            }
                            .testTag("editors_pick_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = extras.softSurface,
                        border = BorderStroke(1.5.dp, extras.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BookCover(novel = featured, modifier = Modifier.width(106.dp), cornerRadius = 14.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "সপ্তাহের সেরা উপন্যাস",
                                        style = MaterialTheme.typography.labelMedium.copy(color = OrangeDeep, fontWeight = FontWeight.Bold),
                                    )
                                }
                                Text(
                                    text = featured.titleBn,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = featuredAuthor?.nameBn.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = featured.synopsisBn,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Button(
                                    onClick = {
                                        sfx?.play(SfxType.PAGE_TURN)
                                        onNovelClick(featured.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeDeep, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("এখনই পড়ুন", style = MaterialTheme.typography.labelLarge)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shelf 4: Completed Series
        if (completedSeries.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "সমাপ্ত ধারাবাহিক")
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        completedSeries.forEach { novel ->
                            NovelRowCard(
                                novel = novel,
                                authorName = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                                categoryName = state.categoriesById[novel.categoryId]?.nameBn.orEmpty(),
                                isBookmarked = state.bookmarksByNovelId.containsKey(novel.id),
                                onClick = {
                                    sfx?.play(SfxType.PAGE_TURN)
                                    onNovelClick(novel.id)
                                },
                            )
                        }
                    }
                }
            }
        }

        // Shelf 5: New Chapters
        if (newChapters.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "নতুন অধ্যায় প্রকাশিত")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(newChapters, key = { "new_${it.id}" }) { novel ->
                            NovelShelfCard(
                                novel = novel,
                                authorName = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                                badgeText = "নতুন",
                                onClick = {
                                    sfx?.play(SfxType.PAGE_TURN)
                                    onNovelClick(novel.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NovelShelfCard(
    novel: NovelEntity,
    authorName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
) {
    Column(
        modifier = modifier
            .width(146.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("novel_card_${novel.id}"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box {
            BookCover(novel = novel, modifier = Modifier.fillMaxWidth())
            if (badgeText != null) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    shape = RoundedCornerShape(50),
                    color = OrangeDeep,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }
            RatingPill(
                rating = novel.rating,
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            )
        }
        Text(
            text = novel.titleBn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = authorName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun NovelRowCard(
    novel: NovelEntity,
    authorName: String,
    categoryName: String,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalGolpoColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("novel_row_${novel.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, extras.cardBorder),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCover(novel = novel, modifier = Modifier.width(74.dp), cornerRadius = 10.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = if (novel.isCompleted) "সমাপ্ত" else "চলমান", isPositive = novel.isCompleted)
                    if (categoryName.isNotEmpty()) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = novel.titleBn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = authorName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RatingPill(rating = novel.rating)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${novel.chapterCount.toBanglaDigits()} অধ্যায় • ${formatReadsBn(novel.readsCount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (isBookmarked) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkAdded,
                    contentDescription = "লাইব্রেরিতে আছে",
                    tint = OrangeDeep,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
