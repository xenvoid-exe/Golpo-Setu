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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.ui.components.BookCover
import com.example.ui.components.GolpoFilterChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.toBanglaDigits
import com.example.ui.state.GolpoUiState
import com.example.ui.theme.BengaliSerifFamily
import com.example.ui.theme.LocalGolpoColors
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.OrangeMid

@Composable
fun CommunityScreen(
    state: GolpoUiState,
    onNovelClick: (Int) -> Unit,
    onCreateReadingList: (String, String, List<Int>) -> Unit,
    onSubmitManuscript: (String, String, String, String) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onActivateSupporter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalGolpoColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var showCreateListDialog by remember { mutableStateOf(false) }
    var showSubmissionDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = statusBarTop + 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "পাঠক আড্ডা ও লেখক মঞ্চ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "পাঠতালিকা, নিরাপদ সাহিত্য আড্ডা এবং পান্ডুলিপি জমা দেওয়ার কেন্দ্র",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Curated & User Reading Lists
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "জনপ্রিয় পাঠতালিকা",
                    actionLabel = "তৈরি করুন",
                    onActionClick = { showCreateListDialog = true },
                )
                state.readingLists.forEach { list ->
                    val listNovels = list.novelIdsCsv
                        .split(",")
                        .mapNotNull { it.trim().toIntOrNull() }
                        .mapNotNull { id -> state.novels.firstOrNull { it.id == id } }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = extras.softSurface,
                        border = BorderStroke(1.dp, extras.cardBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = list.titleBn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "সংকলক: ${list.curatorName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                StatusBadge(
                                    text = "${listNovels.size.toBanglaDigits()}টি বই",
                                    isPositive = list.isUserCreated,
                                )
                            }
                            Text(
                                text = list.descriptionBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(listNovels, key = { "rl_${list.id}_${it.id}" }) { novel ->
                                    Box(
                                        modifier = Modifier
                                            .width(64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onNovelClick(novel.id) },
                                    ) {
                                        BookCover(novel = novel, cornerRadius = 8.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Author / Publisher Submission Portal
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Create,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "লেখক ও প্রকাশক পোর্টাল",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "আপনার মৌলিক বাংলা উপন্যাস বা ছোটগল্প গল্পসেতুতে প্রকাশের জন্য সরাসরি পান্ডুলিপির সংক্ষিপ্তসার জমা দিন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { showSubmissionDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_submission_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন পান্ডুলিপি জমা দিন", style = MaterialTheme.typography.labelLarge)
                        }

                        if (state.submissions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "আপনার জমা দেওয়া পান্ডুলিপি",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            state.submissions.forEach { sub ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = extras.softSurface,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sub.titleBn, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${sub.authorName} • ${state.categoriesById[sub.categoryId]?.nameBn.orEmpty()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        StatusBadge(text = sub.statusBn, isPositive = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clearly Separated Monetization-Ready Hook: Reading Pass / Coins & Supporter Tip Jar
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "ঐচ্ছিক পাঠক সহায়তা ও কয়েন পাস",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = OrangeDeep,
                                )
                                Column {
                                    Text(
                                        text = "বর্তমান ব্যালেন্স: ${state.readerSettings.coins.toBanglaDigits()} কয়েন",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        text = "নতুন অধ্যায় পড়তে ও লেখকদের উৎসাহ দিতে",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (state.readerSettings.supporterBadgeActive) {
                                StatusBadge(text = "সমর্থক", isPositive = true)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onClaimDailyBonus,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("claim_daily_coins_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+১৫ ফ্রি কয়েন", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            Button(
                                onClick = onActivateSupporter,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("supporter_tip_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(0.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .background(Brush.horizontalGradient(listOf(OrangeMid, OrangeDeep)))
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (state.readerSettings.supporterBadgeActive) "ধন্যবাদ সমর্থক" else "সমর্থক হোন",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        Text(
                            text = "নোট: এটি মূল পাঠ অভিজ্ঞতা থেকে আলাদা একটি ডেমো মডিউল—কোনো আসল অর্থ লেনদেন হয় না।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showCreateListDialog) {
        CreateReadingListDialog(
            state = state,
            onDismiss = { showCreateListDialog = false },
            onSave = { title, desc, ids ->
                onCreateReadingList(title, desc, ids)
                showCreateListDialog = false
            },
        )
    }

    if (showSubmissionDialog) {
        AuthorSubmissionDialog(
            state = state,
            onDismiss = { showSubmissionDialog = false },
            onSubmit = { title, author, catId, synopsis ->
                onSubmitManuscript(title, author, catId, synopsis)
                showSubmissionDialog = false
            },
        )
    }
}

@Composable
private fun CreateReadingListDialog(
    state: GolpoUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, List<Int>) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(setOf(1, 2)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন পাঠতালিকা তৈরি করুন", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("তালিকার নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("সংক্ষিপ্ত বিবরণ") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("উপন্যাস নির্বাচন করুন:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.novels, key = { it.id }) { novel ->
                        val picked = selectedIds.contains(novel.id)
                        GolpoFilterChip(
                            label = novel.titleBn,
                            selected = picked,
                            onClick = {
                                selectedIds = if (picked) selectedIds - novel.id else selectedIds + novel.id
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.ifBlank { "আমার প্রিয় সংগ্রহ" },
                        desc.ifBlank { "নিজের পছন্দে সাজানো বাংলা উপন্যাস" },
                        selectedIds.toList().ifEmpty { listOf(1) },
                    )
                },
            ) { Text("সংরক্ষণ করুন") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        },
    )
}

@Composable
private fun AuthorSubmissionDialog(
    state: GolpoUiState,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var synopsis by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(state.categories.firstOrNull()?.id ?: "romance") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("পান্ডুলিপি জমা দিন", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("উপন্যাসের শিরোনাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("লেখকের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.categories.take(5), key = { it.id }) { cat ->
                        GolpoFilterChip(
                            label = cat.nameBn,
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                        )
                    }
                }
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("কাহিনির সারসংক্ষেপ") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && author.isNotBlank(),
                onClick = { onSubmit(title, author, categoryId, synopsis.ifBlank { "সংক্ষিপ্তসার যুক্ত করা হবে।" }) },
            ) { Text("জমা দিন") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        },
    )
}
