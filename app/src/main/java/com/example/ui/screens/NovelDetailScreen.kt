package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AuthorEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.CommentEntity
import com.example.data.model.ShelfType
import com.example.ui.components.AuthorAvatar
import com.example.ui.components.BookCover
import com.example.ui.components.RatingPill
import com.example.ui.components.StatusBadge
import com.example.ui.components.estimateMinutesBn
import com.example.ui.components.formatReadsBn
import com.example.ui.components.formatWordsBn
import com.example.ui.components.toBanglaDigits
import com.example.ui.state.FullBookSyncUiState
import com.example.ui.state.GolpoUiState
import com.example.ui.theme.BengaliSerifFamily
import com.example.ui.theme.LocalGolpoColors
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.OrangeMid
import com.example.ui.theme.OrangeStart
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovelDetailScreen(
    novelId: Int,
    state: GolpoUiState,
    fullBookSyncState: FullBookSyncUiState,
    commentsFlow: Flow<List<CommentEntity>>,
    onBack: () -> Unit,
    onReadChapter: (Int, Int) -> Unit,
    onSetShelf: (Int, ShelfType?) -> Unit,
    onToggleFollowAuthor: (AuthorEntity) -> Unit,
    onToggleNovelDownload: (Int, Boolean) -> Unit,
    onToggleChapterDownload: (Int, Boolean) -> Unit,
    onLoadFullNovel: (Int, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val extras = LocalGolpoColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val novel = state.novels.firstOrNull { it.id == novelId } ?: return
    val author = state.authorsById[novel.authorId]
    val category = state.categoriesById[novel.categoryId]
    val chapters = state.chaptersByNovelId[novel.id].orEmpty().sortedBy { it.chapterNumber }
    val progress = state.progressByNovelId[novel.id]
    val bookmark = state.bookmarksByNovelId[novel.id]
    val allDownloaded = chapters.isNotEmpty() && chapters.all { it.isDownloaded }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val isPublicDomainClassic = novel.authorId in 101..106
    val isSyncingThisNovel = fullBookSyncState.syncingNovelId == novel.id

    // Automatically fetch the complete multi-chapter book once when opening a public-domain classic with short excerpts
    LaunchedEffect(novel.id) {
        if (isPublicDomainClassic && chapters.size <= 2 && fullBookSyncState.syncingNovelId == null) {
            onLoadFullNovel(novel.id, novel.titleBn, author?.nameBn.orEmpty())
        }
    }

    val recommendations = remember(state.novels, novel.id) {
        state.novels
            .filter { it.id != novel.id && (it.categoryId == novel.categoryId || it.moodId == novel.moodId || it.authorId == novel.authorId) }
            .sortedByDescending { (if (it.authorId == novel.authorId) 200000 else 0) + (if (it.categoryId == novel.categoryId) 100000 else 0) + it.readsCount }
            .take(8)
    }

    var showShelfPicker by remember { mutableStateOf(false) }

    val targetChapter = remember(progress, chapters) {
        if (progress != null) {
            chapters.firstOrNull { it.id == progress.chapterId } ?: chapters.firstOrNull()
        } else {
            chapters.firstOrNull()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Hero Header with Orange Gradient Backdrop + Cover
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(OrangeStart, OrangeMid, OrangeDeep),
                            ),
                        )
                        .padding(top = statusBarTop + 8.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "পেছনে যান",
                                tint = Color.White,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { onToggleNovelDownload(novel.id, allDownloaded) },
                                modifier = Modifier.testTag("detail_download_all_button"),
                            ) {
                                Icon(
                                    imageVector = if (allDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                    contentDescription = "অফলাইনে সংরক্ষণ করুন",
                                    tint = Color.White,
                                )
                            }
                            IconButton(
                                onClick = { showShelfPicker = true },
                                modifier = Modifier.testTag("detail_bookmark_button"),
                            ) {
                                Icon(
                                    imageVector = if (bookmark != null) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "লাইব্রেরিতে রাখুন",
                                    tint = Color.White,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BookCover(
                            novel = novel,
                            modifier = Modifier.width(122.dp),
                            cornerRadius = 16.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                StatusBadge(
                                    text = when {
                                        isPublicDomainClassic && chapters.size >= 5 -> "সম্পূর্ণ মূল পাঠ"
                                        novel.id == 201 -> "অনুপ্রাণিত সংকলন"
                                        novel.isCompleted -> "সমাপ্ত"
                                        else -> "চলমান"
                                    },
                                    isPositive = novel.isCompleted || (isPublicDomainClassic && chapters.size >= 5),
                                )
                                if (category != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.22f),
                                    ) {
                                        Text(
                                            text = category.nameBn,
                                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = novel.titleBn,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = author?.nameBn.orEmpty(),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color(0xFFFFF3E0),
                                ),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                RatingPill(rating = novel.rating)
                                Text(
                                    text = "${formatReadsBn(novel.readsCount)} পাঠক",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                )
                            }
                        }
                    }

                    // Key Stats Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        DetailStat("${novel.chapterCount.toBanglaDigits()}টি", "অধ্যায়")
                        DetailStat(formatWordsBn(novel.totalWords), "মোট শব্দ")
                        DetailStat(if (allDownloaded) "প্রস্তুত" else "অনলাইন", "অফলাইন অবস্থা")
                    }
                }
            }

            // Synopsis & Genre Tags
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "কাহিনি সংক্ষেপ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = novel.synopsisBn,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 30.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(novel.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }) { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = extras.softSurface,
                                border = BorderStroke(1.dp, extras.cardBorder),
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Author Bio Card with Follow Toggle
            if (author != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = extras.softSurface,
                        border = BorderStroke(1.dp, extras.cardBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AuthorAvatar(initials = author.initials, accentColor = Color(author.accentHex), sizeDp = 48)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = author.nameBn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        text = "${author.cityBn} • ${formatReadsBn(author.followerCount)} অনুসরণকারী",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onToggleFollowAuthor(author) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("follow_author_button"),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                ) {
                                    Text(
                                        text = if (author.isFollowed) "অনুসরণকৃত" else "অনুসরণ করুন",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                            Text(
                                text = author.bioBn,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 21.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Full-Book Multi-Chapter Loader Banner for Public-Domain Classics
            if (isPublicDomainClassic && (chapters.size <= 2 || isSyncingThisNovel || fullBookSyncState.error != null)) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = extras.amberChip,
                        border = BorderStroke(1.5.dp, OrangeDeep.copy(alpha = 0.45f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (isSyncingThisNovel) {
                                    CircularProgressIndicator(
                                        color = OrangeDeep,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDownload,
                                        contentDescription = null,
                                        tint = OrangeDeep,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isSyncingThisNovel) "সম্পূর্ণ উপন্যাসের সব অধ্যায় লোড হচ্ছে…"
                                        else "সম্পূর্ণ মূল উপন্যাস ডাউনলোড করুন",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = fullBookSyncState.error
                                            ?: "বাংলা উইকিসংকলন থেকে এই বইয়ের প্রতিটি অধ্যায় অফলাইনে সংরক্ষণ করুন।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (fullBookSyncState.error != null) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (!isSyncingThisNovel) {
                                Button(
                                    onClick = { onLoadFullNovel(novel.id, novel.titleBn, author?.nameBn.orEmpty()) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("load_full_novel_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeDeep),
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("সম্পূর্ণ উপন্যাস আনুন (সব অধ্যায়)")
                                }
                            }
                        }
                    }
                }
            }

            // Chapter / Episode List
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "অধ্যায় তালিকা (${chapters.size.toBanglaDigits()})",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = if (allDownloaded) "সব অফলাইনে আছে" else "ট্যাপ করে সংরক্ষণ করুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (allDownloaded) Color(0xFF1F6346) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(chapters, key = { it.id }) { chapter ->
                val isRead = progress != null && chapter.chapterNumber < progress.chapterNumber ||
                    (progress != null && chapter.id == progress.chapterId && progress.isChapterCompleted)
                val isCurrent = progress?.chapterId == chapter.id
                val unlocked = !chapter.isLocked || state.readerSettings.unlockedChapterIds.contains(chapter.id)

                ChapterListRow(
                    chapter = chapter,
                    isRead = isRead,
                    isCurrent = isCurrent,
                    isUnlocked = unlocked,
                    onClick = { onReadChapter(novel.id, chapter.id) },
                    onToggleDownload = { onToggleChapterDownload(chapter.id, chapter.isDownloaded) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            // Recommendations ("Because you viewed this novel")
            if (recommendations.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "এর মতো আরও উপন্যাস",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(recommendations, key = { "rec_${it.id}" }) { rec ->
                                Column(
                                    modifier = Modifier
                                        .width(126.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onReadChapter(rec.id, state.chaptersByNovelId[rec.id].orEmpty().minByOrNull { c -> c.chapterNumber }?.id ?: return@clickable) },
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    BookCover(novel = rec, modifier = Modifier.fillMaxWidth(), cornerRadius = 12.dp)
                                    Text(
                                        text = rec.titleBn,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = state.authorsById[rec.authorId]?.nameBn.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Comments Preview (with Spoiler Masking)
            if (comments.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "পাঠকের মন্তব্য (${comments.size.toBanglaDigits()})",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        comments.take(3).forEach { comment ->
                            SpoilerCommentCard(comment = comment)
                        }
                    }
                }
            }
        }

        // Sticky Bottom CTA ("Continue from Chapter X")
        if (targetChapter != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, extras.cardBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp + navBarBottom),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { showShelfPicker = true },
                        modifier = Modifier.heightIn(min = 50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, extras.cardBorder),
                    ) {
                        Icon(
                            imageVector = if (bookmark != null) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "শেল্ফ",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Button(
                        onClick = { onReadChapter(novel.id, targetChapter.id) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("continue_reading_cta"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (progress != null) "অধ্যায় ${targetChapter.chapterNumber.toBanglaDigits()} থেকে পড়ুন"
                            else "অধ্যায় ১ থেকে শুরু করুন",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }

    if (showShelfPicker) {
        ModalBottomSheet(onDismissRequest = { showShelfPicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "লাইব্রেরি শেল্ফ নির্বাচন করুন",
                    style = MaterialTheme.typography.titleLarge,
                )
                ShelfType.entries.forEach { shelf ->
                    val selected = bookmark?.shelfId == shelf.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSetShelf(novel.id, if (selected) null else shelf)
                                showShelfPicker = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) extras.amberChip else extras.softSurface,
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else extras.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(shelf.labelBn, style = MaterialTheme.typography.titleMedium)
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "নির্বাচিত", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DetailStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                color = Color.White.copy(alpha = 0.85f),
            ),
        )
    }
}

@Composable
private fun ChapterListRow(
    chapter: ChapterEntity,
    isRead: Boolean,
    isCurrent: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    onToggleDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalGolpoColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_row_${chapter.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) extras.amberChip else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isCurrent) MaterialTheme.colorScheme.primary else extras.cardBorder,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrent -> MaterialTheme.colorScheme.primary
                            isRead -> Color(0xFFE3F5EC)
                            else -> extras.softSurface
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isRead && !isCurrent) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "পড়া শেষ",
                        tint = Color(0xFF1F6346),
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = chapter.chapterNumber.toBanglaDigits(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = chapter.titleBn,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${estimateMinutesBn(chapter.wordCount)} • ${chapter.publishedLabelBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!isUnlocked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(12.dp))
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(12.dp))
                            Text(
                                text = chapter.coinCost.toBanglaDigits(),
                                style = MaterialTheme.typography.labelSmall.copy(color = OrangeDeep, fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onToggleDownload) {
                Icon(
                    imageVector = if (chapter.isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                    contentDescription = "অফলাইন সংরক্ষণ",
                    tint = if (chapter.isDownloaded) Color(0xFF1F6346) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun SpoilerCommentCard(
    comment: CommentEntity,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    subTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    surfaceColor: Color = LocalGolpoColors.current.softSurface,
    borderColor: Color = LocalGolpoColors.current.cardBorder,
) {
    var revealed by remember(comment.id) { mutableStateOf(!comment.isSpoiler) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = comment.userName,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                )
                Text(
                    text = comment.createdAtLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = subTextColor,
                )
            }
            if (revealed) {
                Text(
                    text = comment.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                )
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { revealed = true },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFEBD6),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = OrangeDeep,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "স্পয়লার সতর্কতা — মন্তব্য দেখতে ট্যাপ করুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color(0xFF7A3200),
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "দেখুন",
                            tint = OrangeDeep,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
