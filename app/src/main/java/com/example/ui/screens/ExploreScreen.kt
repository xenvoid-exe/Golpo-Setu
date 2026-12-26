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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.audio.LocalSoundEffects
import com.example.audio.SfxType
import com.example.data.local.CategoryEntity
import com.example.data.model.MoodTag
import com.example.data.remote.WebNovelSearchResult
import com.example.ui.components.BanglishSearch
import com.example.ui.components.BookCover
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GolpoFilterChip
import com.example.ui.components.SearchSuggestion
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryIconFor
import com.example.ui.components.toBanglaDigits
import com.example.ui.state.GolpoUiState
import com.example.ui.state.WebImportUiState
import com.example.ui.theme.LocalGolpoColors
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.OrangeMid

@Composable
fun ExploreScreen(
    state: GolpoUiState,
    filteredNovels: List<com.example.data.local.NovelEntity>,
    webImportState: WebImportUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onMoodSelected: (MoodTag) -> Unit,
    onToggleCompleted: () -> Unit,
    onClearFilters: () -> Unit,
    onNovelClick: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onWebSearch: (String) -> Unit,
    onWebImport: (WebNovelSearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalGolpoColors.current
    val sfx = LocalSoundEffects.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val hasActiveFilter = state.selectedCategoryId != "all" ||
        state.selectedMood != MoodTag.ALL ||
        state.completedOnly ||
        state.searchQuery.isNotBlank()

    var webQuery by remember { mutableStateOf("রবীন্দ্রনাথ উপন্যাস") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = statusBarTop + 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "অন্বেষণ ও ওয়েব সংগ্রহ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    IconButton(
                        onClick = {
                            sfx?.play(SfxType.TAP)
                            onOpenSettings()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "সেটিংস",
                            tint = OrangeDeep,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth().testTag("explore_search_input"),
                    placeholder = { Text("বাংলা বা Banglish লিখুন: প, Poddoja, Debdas…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "খুঁজুন", tint = OrangeDeep, modifier = Modifier.size(24.dp)) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                sfx?.play(SfxType.TAP)
                                onSearchQueryChange("")
                            }) { Icon(Icons.Rounded.Close, contentDescription = "মুছুন") }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeDeep,
                        unfocusedBorderColor = extras.cardBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                )

                // Quick Letter & Banglish Search Helper Chips
                val quickHelpers = remember { listOf("প", "চ", "শ", "দ", "গ", "অ", "Poddoja", "Sheser", "Debdas") }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickHelpers) { token ->
                        val active = state.searchQuery.equals(token, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    sfx?.play(SfxType.POP)
                                    onSearchQueryChange(if (active) "" else token)
                                }
                                .testTag("search_helper_$token"),
                            shape = RoundedCornerShape(50),
                            color = if (active) OrangeDeep else extras.softSurface,
                            border = BorderStroke(1.dp, if (active) OrangeDeep else extras.cardBorder),
                        ) {
                            Text(
                                text = token,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (active) Color.White else OrangeDeep,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                // Live Autocomplete Helper Suggestions (prefix-first Bengali & Banglish)
                val liveSuggestions: List<SearchSuggestion> = remember(state.searchQuery, state.novels, state.authors, state.categories) {
                    if (state.searchQuery.isBlank()) emptyList()
                    else BanglishSearch.suggestions(state.novels, state.searchQuery, state.authorsById, state.categoriesById, limit = 8)
                }
                if (liveSuggestions.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, OrangeDeep.copy(alpha = 0.45f)),
                        shadowElevation = 4.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "সার্চ সাজেশন • '${state.searchQuery.trim()}' (${liveSuggestions.size.toBanglaDigits()})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = OrangeDeep,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            )
                            liveSuggestions.forEach { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            sfx?.play(SfxType.PAGE_TURN)
                                            onNovelClick(suggestion.novel.id)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    BookCover(
                                        novel = suggestion.novel,
                                        modifier = Modifier.width(38.dp),
                                        cornerRadius = 6.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = suggestion.novel.titleBn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${suggestion.authorName} • ${suggestion.romanizedHint}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (suggestion.isPrefixMatch) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = extras.amberChip,
                                        ) {
                                            Text(
                                                text = "মিল",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = OrangeDeep,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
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

        // Live Bangla Wikisource Web Collector Panel
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(22.dp),
                color = extras.softSurface,
                border = BorderStroke(1.5.dp, extras.cardBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = OrangeDeep, modifier = Modifier.size(26.dp))
                        Column {
                            Text(
                                text = "ওয়েব থেকে উপন্যাস সংগ্রহ (বাংলা উইকিসংকলন)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "রবীন্দ্রনাথ, বঙ্কিমচন্দ্র, শরৎচন্দ্র ও বিভূতিভূষণের মুক্ত রচনা সরাসরি আনুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = webQuery,
                            onValueChange = { webQuery = it },
                            modifier = Modifier.weight(1f).testTag("wikisource_search_input"),
                            placeholder = { Text("যেমন: শেষের কবিতা, দেবদাস") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                        )
                        Button(
                            onClick = {
                                sfx?.play(SfxType.TAP)
                                onWebSearch(webQuery)
                            },
                            enabled = !webImportState.isSearching,
                            modifier = Modifier.heightIn(min = 52.dp).testTag("wikisource_search_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeDeep),
                        ) {
                            if (webImportState.isSearching) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(Icons.Rounded.Search, contentDescription = "ওয়েবে খুঁজুন", modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // Quick Classic Chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val presets = listOf("শেষের কবিতা", "কপালকুণ্ডলা", "দেবদাস", "চোখের বালি", "পথের পাঁচালী", "আনন্দমঠ")
                        items(presets) { p ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        sfx?.play(SfxType.TAP)
                                        webQuery = p
                                        onWebSearch(p)
                                    },
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                border = BorderStroke(1.dp, extras.cardBorder),
                            ) {
                                Text(
                                    text = p,
                                    style = MaterialTheme.typography.labelSmall.copy(color = OrangeDeep, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    webImportState.error?.let { err ->
                        Text(text = err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    webImportState.message?.let { msg ->
                        Text(text = msg, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF1F6346))
                    }

                    if (webImportState.results.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            webImportState.results.take(6).forEach { result ->
                                val importingThis = webImportState.isImportingTitle == result.title
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, extras.cardBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = result.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = result.snippet,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                sfx?.play(SfxType.CHIME)
                                                onWebImport(result)
                                            },
                                            enabled = webImportState.isImportingTitle == null,
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = OrangeDeep),
                                            modifier = Modifier.heightIn(min = 44.dp),
                                        ) {
                                            if (importingThis) {
                                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                            } else {
                                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("আনুন", style = MaterialTheme.typography.labelMedium)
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

        // Mood & Completed Filters
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    GolpoFilterChip(
                        label = "সমাপ্ত উপন্যাস",
                        selected = state.completedOnly,
                        onClick = {
                            sfx?.play(SfxType.POP)
                            onToggleCompleted()
                        },
                        leadingIcon = Icons.Rounded.CheckCircle,
                        testTag = "filter_completed_chip",
                    )
                }
                items(MoodTag.entries, key = { it.id }) { mood ->
                    GolpoFilterChip(
                        label = mood.labelBn,
                        selected = state.selectedMood == mood,
                        onClick = {
                            sfx?.play(SfxType.POP)
                            onMoodSelected(mood)
                        },
                    )
                }
            }
        }

        // Full Category Explorer Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "সাহিত্য বিভাগ",
                    actionLabel = if (hasActiveFilter) "ফিল্টার মুছুন" else null,
                    onActionClick = if (hasActiveFilter) {
                        {
                            sfx?.play(SfxType.TAP)
                            onClearFilters()
                        }
                    } else null,
                )
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    state.categories.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { cat ->
                                val count = state.novels.count { it.categoryId == cat.id }
                                CategoryExplorerTile(
                                    category = cat,
                                    novelCount = count,
                                    selected = state.selectedCategoryId == cat.id,
                                    onClick = {
                                        sfx?.play(SfxType.TAP)
                                        onCategorySelected(if (state.selectedCategoryId == cat.id) "all" else cat.id)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Filtered Novel Results
        item {
            val activeCat = state.categoriesById[state.selectedCategoryId]
            SectionHeader(
                title = if (activeCat != null) "${activeCat.nameBn} (${filteredNovels.size.toBanglaDigits()})"
                else "সব উপন্যাস (${filteredNovels.size.toBanglaDigits()}টি)",
            )
        }

        if (filteredNovels.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.SearchOff,
                    title = "কোনো উপন্যাস পাওয়া যায়নি",
                    subtitle = "অন্য নাম, চরিত্র বা বিভাগ দিয়ে পুনরায় খুঁজে দেখুন।",
                )
            }
        } else {
            items(filteredNovels, key = { "exp_${it.id}" }) { novel ->
                NovelRowCard(
                    novel = novel,
                    authorName = state.authorsById[novel.authorId]?.nameBn.orEmpty(),
                    categoryName = state.categoriesById[novel.categoryId]?.nameBn.orEmpty(),
                    isBookmarked = state.bookmarksByNovelId.containsKey(novel.id),
                    onClick = {
                        sfx?.play(SfxType.PAGE_TURN)
                        onNovelClick(novel.id)
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }
    }
}

@Composable
private fun CategoryExplorerTile(
    category: CategoryEntity,
    novelCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = if (selected) 6.dp else 2.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = listOf(Color(category.startColorHex), Color(category.endColorHex))))
                .padding(14.dp),
        ) {
            Icon(
                imageVector = categoryIconFor(category.iconKey),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.28f),
                modifier = Modifier.align(Alignment.TopEnd).size(48.dp),
            )
            Column(modifier = Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = category.nameBn,
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${novelCount.toBanglaDigits()}টি উপন্যাস",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.92f), fontWeight = FontWeight.Bold),
                )
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "নির্বাচিত", tint = Color.White, modifier = Modifier.align(Alignment.TopStart).size(22.dp))
            }
        }
    }
}
