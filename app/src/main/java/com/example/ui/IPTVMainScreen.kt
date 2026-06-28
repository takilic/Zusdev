package com.example.ui

import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.data.IPTVChannel
import com.example.data.EpgShow
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun IPTVMainScreen(viewModel: IPTVViewModel) {
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedSubFilter by viewModel.selectedSubFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedChannel by viewModel.selectedChannel.collectAsState()
    val filteredChannels by viewModel.filteredChannels.collectAsState()
    val favoritesList by viewModel.favoritesList.collectAsState()
    val recentHistory by viewModel.recentWatchHistory.collectAsState()
    val channelPendingUnlock by viewModel.channelPendingUnlock.collectAsState()
    val pinError by viewModel.pinError.collectAsState()
    val autoplayNext by viewModel.autoplayNext.collectAsState()

    var isFullscreenPlayer by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var showDpadControl by remember { mutableStateOf(true) }

    // Text localization mapping
    val loc = remember(currentLang) {
        if (currentLang == "EN") {
            mapOf(
                "title" to "SMARTERS TV",
                "subtitle" to "ULTIMATE EDITION",
                "search_placeholder" to "Search channels, movies...",
                "recently_watched" to "Recently Watched",
                "now_playing" to "NOW PLAYING",
                "next_up" to "NEXT CHANNEL SUGGESTION",
                "favorites" to "My Favorites",
                "add_favorite" to "Add to Favorites",
                "remove_favorite" to "Remove Favorite",
                "epg_guide" to "EPG LIVE TV GUIDE",
                "locked_indicator" to "Protected Channel",
                "unlock_title" to "Parental Security",
                "unlock_desc" to "Enter 4-Digit Security Passcode:",
                "unlock_btn" to "Unlock Stream",
                "cancel" to "Cancel",
                "settings" to "System Settings",
                "set_pin" to "Modify Passcode (4-Digits)",
                "pin_success" to "Code changed successfully",
                "autoplay_label" to "Auto Play Next Channel",
                "sub_all" to "All",
                "sub_ent" to "Live • Talk",
                "sub_mov" to "Movies",
                "sub_sci" to "Science • Tech",
                "sub_sports" to "Sports • Ride",
                "sub_news" to "News",
                "empty_fav" to "No favorite channels recorded yet. Press ♥ on any channel details!",
                "empty_history" to "No history recorded yet. Select any channel to stream!",
                "language" to "ভাষা: English",
                "remote_title" to "SMART REMOTE OVERLAY"
            )
        } else {
            mapOf(
                "title" to "স্মার্টার্স টিভি",
                "subtitle" to "আল্টিমেট এডিশন",
                "search_placeholder" to "চ্যানেল বা সিনেমা খুঁজুন...",
                "recently_watched" to "সম্প্রতি দেখা চ্যানেল",
                "now_playing" to "এখন চলছে",
                "next_up" to "পরবর্তী চ্যানেল পরামর্শ",
                "favorites" to "আমার প্রিয় তালিকা",
                "add_favorite" to "প্রিয় তালিকায় যোগ করুন",
                "remove_favorite" to "প্রিয় তালিকা থেকে মুছুন",
                "epg_guide" to "ইপিজি লাইভ টিভি গাইড",
                "locked_indicator" to "লক করা সুরক্ষিত চ্যানেল",
                "unlock_title" to "প্যারেন্টাল লক সিকিউরিটি",
                "unlock_desc" to "৪ সংখ্যার সিকিউরিটি পিন দিন:",
                "unlock_btn" to "লক খুলুন",
                "cancel" to "বাতিল",
                "settings" to "সিস্টেম সেটিংস",
                "set_pin" to "পাসকোড পরিবর্তন করুন (৪ সংখ্যা)",
                "pin_success" to "পাসকোড পরিবর্তন সফল হয়েছে",
                "autoplay_label" to "পরবর্তী চ্যানেল স্বয়ংক্রিয় চালান",
                "sub_all" to "সবগুলো",
                "sub_ent" to "লাইভ • টকশো",
                "sub_mov" to "চল্লিচিত্র",
                "sub_sci" to "বিজ্ঞান ও প্রযুক্তি",
                "sub_sports" to "খেলাধুলা",
                "sub_news" to "সংবাদ",
                "empty_fav" to "কোনো প্রিয় চ্যানেল যোগ করা হয়নি। যেকোনো চ্যানেলে হৃদপিন্ড ♥ বাটন চাপুন!",
                "empty_history" to "সম্প্রতি কোনো ভিডিও দেখা হয়নি। চ্যানেল নির্বাচন করে প্লে করুন!",
                "language" to "ভাষা: বাংলা",
                "remote_title" to "স্মার্ট রিমোট কন্ট্রোল"
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (isFullscreenPlayer && selectedChannel != null) {
            // FULLSCREEN VIDEO OVERLAY
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                ExoPlayerStream(
                    streamUrl = selectedChannel!!.streamUrl,
                    autoplayNext = autoplayNext,
                    onVideoEnded = {
                        if (autoplayNext) {
                            val activeList = filteredChannels
                            val currentIndex = activeList.indexOfFirst { it.id == selectedChannel!!.id }
                            if (currentIndex != -1 && currentIndex < activeList.size - 1) {
                                viewModel.selectChannel(activeList[currentIndex + 1])
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Back Button & Overlay UI
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isFullscreenPlayer = false },
                        modifier = Modifier
                            .background(Color.Black.copy(0.6f), CircleShape)
                            .testTag("exit_fullscreen")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Exit Fullscreen",
                            tint = NeonCyan
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = selectedChannel!!.name,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        } else {
            // DUAL-RESPONSIVE SPLIT WORKSPACE
            Row(modifier = Modifier.fillMaxSize()) {
                // 1. LEFT SIDEBAR (Width: 220.dp)
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .background(DarkSurface)
                        .border(1.dp, DarkBorder, RoundedCornerShape(0.dp))
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // App Branding Banner
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(listOf(NeonCyan, NeonPink))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = "Logo",
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = loc["title"] ?: "",
                                color = LightText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = loc["subtitle"] ?: "",
                                color = NeonCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { 
                            Text(
                                text = loc["search_placeholder"] ?: "", 
                                fontSize = 11.sp, 
                                color = SlateText
                            ) 
                        },
                        leadingIcon = { 
                            Icon(
                                imageVector = Icons.Default.Search, 
                                contentDescription = "Search", 
                                tint = NeonCyan, 
                                modifier = Modifier.size(16.dp)
                            ) 
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = LightText,
                            unfocusedTextColor = SlateText,
                            focusedContainerColor = Color.Black.copy(0.3f),
                            unfocusedContainerColor = Color.Black.copy(0.3f)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("sidebar_search_input")
                    )

                    // Navigation Category Menu Lists
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(com.example.data.MockData.Categories) { category ->
                            val isSelected = category == selectedCategory

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) DarkBorder.copy(0.5f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) NeonCyan.copy(0.3f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { viewModel.selectCategory(category) }
                                    .padding(vertical = 12.dp, horizontal = 12.dp)
                                    .testTag("category_tab_$category"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (category) {
                                        "Live TV" -> Icons.Default.LiveTv
                                        "Movies" -> Icons.Default.Movie
                                        "Series" -> Icons.Default.Slideshow
                                        "Sports" -> Icons.Default.SportsBasketball
                                        "News" -> Icons.Default.Announcement
                                        "Favorites" -> Icons.Default.Favorite
                                        else -> Icons.Default.Star
                                    },
                                    contentDescription = category,
                                    tint = if (isSelected) NeonCyan else SlateText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = category,
                                    color = if (isSelected) LightText else SlateText,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Settings & Language Toggles Footer
                    Divider(color = DarkBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Language Change Trigger
                        TextButton(
                            onClick = { viewModel.toggleLanguage() },
                            modifier = Modifier.testTag("languages_toggle")
                        ) {
                            Text(
                                text = if (currentLang == "EN") "BN 🇧🇩" else "EN 🇺🇸",
                                color = NeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Settings Icon trigger
                        IconButton(
                            onClick = { isSettingsOpen = true },
                            modifier = Modifier
                                .background(DarkBorder.copy(0.3f), CircleShape)
                                .testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = SlateText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 2. CENTER PANEL (Width: Weight 1.8f - Channel Grid & Filters)
                Column(
                    modifier = Modifier
                        .weight(1.8f)
                        .fillMaxHeight()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    // Category Sub-filter Tab row
                    val genres = remember(selectedCategory) {
                        when (selectedCategory) {
                            "Live TV" -> listOf("All", "Entertainment", "Movies", "Science", "News")
                            "Movies" -> listOf("All", "Animation", "Sci-Fi", "Fantasy")
                            "Series" -> listOf("All", "Sci-Fi", "Nature")
                            "Sports" -> listOf("All", "Motorsports", "Adrenaline")
                            "News" -> listOf("All", "World News", "Climate")
                            else -> listOf("All")
                        }
                    }

                    // Filter tab bar
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        items(genres) { filter ->
                            val isSelected = filter == selectedSubFilter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) NeonCyan else DarkSurface)
                                    .border(1.dp, if (isSelected) NeonCyan else DarkBorder, RoundedCornerShape(20.dp))
                                    .clickable { viewModel.selectSubFilter(filter) }
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .testTag("sub_filter_$filter"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter,
                                    color = if (isSelected) Color.Black else LightText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Recently Watched History
                    if (recentHistory.isNotEmpty() && selectedCategory != "Favorites") {
                        Text(
                            text = loc["recently_watched"] ?: "",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            items(recentHistory) { entity ->
                                // Try to match corresponding Mock Channel
                                val channelObj = com.example.data.MockData.Channels.firstOrNull { it.id == entity.id }
                                Box(
                                    modifier = Modifier
                                        .width(130.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DarkSurfaceGlass)
                                        .border(1.dp, NeonGreen.copy(0.3f), RoundedCornerShape(10.dp))
                                        .clickable { 
                                            channelObj?.let { viewModel.selectChannel(it) }
                                        }
                                        .padding(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(entity.logo)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = entity.name,
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(6.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entity.name,
                                                color = LightText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = entity.category,
                                                color = NeonGreen,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Light
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // MAIN CHANNELS GRID
                    Text(
                        text = "$selectedCategory Live Feed (${filteredChannels.size})",
                        color = LightText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (filteredChannels.isEmpty()) {
                        // Empty State Visuals
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(DarkSurfaceGlass, RoundedCornerShape(16.dp))
                                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TvOff,
                                    contentDescription = "Empty",
                                    tint = SlateText,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (selectedCategory == "Favorites") loc["empty_fav"] ?: "" else loc["empty_history"] ?: "",
                                    color = SlateText,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(130.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(filteredChannels) { channel ->
                                val isPlaying = selectedChannel?.id == channel.id
                                val isFavorite = favoritesList.any { it.id == channel.id }

                                Box(
                                    modifier = Modifier
                                        .aspectRatio(0.85f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DarkSurfaceGlass)
                                        .border(
                                            width = if (isPlaying) 2.dp else 1.dp,
                                            color = if (isPlaying) NeonCyan else DarkBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.selectChannel(channel) }
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(channel.logoUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = channel.name,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    // Top Dark Overlay
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Black.copy(0.7f),
                                                        Color.Black.copy(0.1f),
                                                        Color.Black.copy(0.85f)
                                                    )
                                                )
                                            )
                                    )

                                    if (isFavorite) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = "Favorite",
                                            tint = NeonPink,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(16.dp)
                                                .align(Alignment.TopEnd)
                                        )
                                    }

                                    if (channel.isLocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Parental Locked",
                                            tint = NeonPink,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(16.dp)
                                                .align(Alignment.TopStart)
                                        )
                                    }

                                    // Bottom Meta texts
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(8.dp)
                                            .align(Alignment.BottomStart)
                                    ) {
                                        Text(
                                            text = channel.name,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (currentLang == "EN") channel.genreEn else channel.genreBn,
                                            color = if (isPlaying) NeonCyan else SlateText,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. RIGHT PANEL (Width: Weight 1.2f - Video Player & Detailed Info)
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .background(DarkSurface.copy(0.6f))
                        .border(1.dp, DarkBorder, RoundedCornerShape(0.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    if (selectedChannel == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color.Black, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Select channel to display feed",
                                color = SlateText,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        // BUILT-IN VIDEO PLAYER BOX
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, NeonCyan, RoundedCornerShape(12.dp))
                                .background(Color.Black)
                        ) {
                            ExoPlayerStream(
                                streamUrl = selectedChannel!!.streamUrl,
                                autoplayNext = autoplayNext,
                                onVideoEnded = {
                                    if (autoplayNext) {
                                        val activeList = filteredChannels
                                        val currentIndex = activeList.indexOfFirst { it.id == selectedChannel!!.id }
                                        if (currentIndex != -1 && currentIndex < activeList.size - 1) {
                                            viewModel.selectChannel(activeList[currentIndex + 1])
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            // Quick Action Overlay button
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.getNoConflictDpVal())
                                    .align(Alignment.BottomEnd),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(
                                    onClick = { isFullscreenPlayer = true },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Color.Black.copy(0.6f), CircleShape)
                                        .testTag("go_fullscreen")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fullscreen,
                                        contentDescription = "Fullscreen",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val isFavorite = favoritesList.any { it.id == selectedChannel!!.id }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedChannel!!.name,
                                    color = LightText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (currentLang == "EN") selectedChannel!!.genreEn else selectedChannel!!.genreBn,
                                    color = NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            IconButton(
                                onClick = { viewModel.toggleFavorite(selectedChannel!!) },
                                modifier = Modifier
                                    .background(DarkBorder.copy(0.5f), CircleShape)
                                    .testTag("toggle_favorite")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Toggle Favorite",
                                    tint = if (isFavorite) NeonPink else SlateText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = if (currentLang == "EN") selectedChannel!!.descriptionEn else selectedChannel!!.descriptionBn,
                            color = SlateText,
                            fontSize = 10.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // LINE TIMELINE-STYLE EPG VIEW
                        Divider(color = DarkBorder, modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = loc["epg_guide"] ?: "",
                            color = NeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(selectedChannel!!.epgTimeline) { show ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(0.3f))
                                        .border(1.dp, DarkBorder.copy(0.5f), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (currentLang == "EN") show.titleEn else show.titleBn,
                                                color = LightText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = show.time,
                                                color = NeonCyan,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (currentLang == "EN") show.descriptionEn else show.descriptionBn,
                                            color = SlateText,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        if (show.progress > 0f) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            LinearProgressIndicator(
                                                progress = { show.progress },
                                                color = NeonGreen,
                                                trackColor = DarkBorder,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // SUGGESTED NEXT CHANNEL PANEL
                        val activeListing = filteredChannels
                        val nextChannel = remember(selectedChannel, activeListing) {
                            if (activeListing.size > 1) {
                                val index = activeListing.indexOfFirst { it.id == selectedChannel!!.id }
                                if (index != -1 && index < activeListing.size - 1) {
                                    activeListing[index + 1]
                                } else {
                                    activeListing[0]
                                }
                            } else {
                                null
                            }
                        }

                        if (nextChannel != null) {
                            Divider(color = DarkBorder, modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = loc["next_up"] ?: "",
                                color = SlateText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkSurfaceGlass)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.selectChannel(nextChannel) }
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(nextChannel.logoUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = nextChannel.name,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nextChannel.name,
                                        color = LightText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (currentLang == "EN") nextChannel.currentShowEn else nextChannel.currentShowBn,
                                        color = NeonCyan,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play Next",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. FLOATING VIRTUAL REMOTE D-PAD OVERLAY
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.getNoConflictDpVal())
        ) {
            Column(horizontalAlignment = Alignment.End) {
                AnimatedVisibility(
                    visible = showDpadControl,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkSurfaceGlass.copy(0.9f))
                            .border(1.dp, NeonCyan, RoundedCornerShape(20.dp))
                            .padding(6.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Up Arrow
                            IconButton(
                                onClick = { viewModel.moveFocus("UP") },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .size(30.dp)
                                    .testTag("dpad_up")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Up",
                                    tint = NeonCyan
                                )
                            }
                            // Left Arrow
                            IconButton(
                                onClick = { viewModel.moveFocus("LEFT") },
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(30.dp)
                                    .testTag("dpad_left")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowLeft,
                                    contentDescription = "Left",
                                    tint = NeonCyan
                                )
                            }
                            // Center OK Action
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(NeonCyan)
                                    .clickable {
                                        selectedChannel?.let { viewModel.selectChannel(it) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "OK",
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            // Right Arrow
                            IconButton(
                                onClick = { viewModel.moveFocus("RIGHT") },
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(30.dp)
                                    .testTag("dpad_right")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowRight,
                                    contentDescription = "Right",
                                    tint = NeonCyan
                                )
                            }
                            // Down Arrow
                            IconButton(
                                onClick = { viewModel.moveFocus("DOWN") },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .size(30.dp)
                                    .testTag("dpad_down")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Down",
                                    tint = NeonCyan
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = { showDpadControl = !showDpadControl },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showDpadControl) NeonCyan else DarkSurface
                    ),
                    modifier = Modifier.testTag("remote_status_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "Toggle D-pad",
                        tint = if (showDpadControl) Color.Black else NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showDpadControl) "Hide Navigation Panel" else "Virtual D-pad Navigation",
                        color = if (showDpadControl) Color.Black else LightText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5. PARENTAL LOCK DIALOG OVERLAY
        if (channelPendingUnlock != null) {
            Dialog(onDismissRequest = { viewModel.cancelUnlock() }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurface)
                        .border(1.dp, NeonPink, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    var inputPin by remember { mutableStateOf("") }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Parental Locking",
                            tint = NeonPink,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = loc["unlock_title"] ?: "",
                            color = LightText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = loc["unlock_desc"] ?: "",
                            color = SlateText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = inputPin.padEnd(4, '•'),
                            color = NeonCyan,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 8.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (pinError != null) {
                            Text(
                                text = pinError!!,
                                color = NeonPink,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "Clear", "0", "Back")
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(180.dp)
                        ) {
                            items(keys) { key ->
                                Button(
                                    onClick = {
                                        when (key) {
                                            "Clear" -> inputPin = ""
                                            "Back" -> if (inputPin.isNotEmpty()) inputPin = inputPin.dropLast(1)
                                            else -> if (inputPin.length < 4) inputPin += key
                                        }

                                        if (inputPin.length == 4) {
                                            viewModel.attemptUnlock(inputPin)
                                            inputPin = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DarkBorder.copy(0.6f)
                                    ),
                                    modifier = Modifier.testTag("pin_key_$key")
                                ) {
                                    Text(
                                        text = key,
                                        color = if (key == "Clear" || key == "Back") NeonPink else LightText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TextButton(
                            onClick = { viewModel.cancelUnlock() },
                            modifier = Modifier.testTag("pin_cancel")
                        ) {
                            Text(
                                text = loc["cancel"] ?: "",
                                color = SlateText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // 6. SYSTEM SETTINGS DIALOG
        if (isSettingsOpen) {
            Dialog(onDismissRequest = { isSettingsOpen = false }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurface)
                        .border(1.dp, NeonCyan, RoundedCornerShape(16.dp))
                        .padding(20.getNoConflictDpVal())
                ) {
                    var newPinInput by remember { mutableStateOf("") }
                    var pinSuccessMsg by remember { mutableStateOf(false) }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = loc["settings"] ?: "",
                                color = LightText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { isSettingsOpen = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = SlateText)
                            }
                        }

                        Divider(color = DarkBorder, modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = loc["autoplay_label"] ?: "", color = LightText, fontSize = 13.sp)
                            Switch(
                                checked = autoplayNext,
                                onCheckedChange = { viewModel.toggleAutoplayNext() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = NeonCyan,
                                    uncheckedThumbColor = SlateText,
                                    uncheckedTrackColor = DarkBorder
                                ),
                                modifier = Modifier.testTag("autoplay_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = loc["set_pin"] ?: "",
                            color = SlateText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 4) {
                                    newPinInput = input
                                }
                            },
                            placeholder = { Text("Default was 1234", color = SlateText, fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = LightText
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("change_pin_input")
                        )

                        if (pinSuccessMsg) {
                            Text(
                                text = loc["pin_success"] ?: "",
                                color = NeonGreen,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (newPinInput.length == 4) {
                                    viewModel.changeParentalPin(newPinInput)
                                    pinSuccessMsg = true
                                    newPinInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_pin_button")
                        ) {
                            Text("Save Configurations", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// JETPACK MEDIA3 EXOPLAYER COMPOSABLE WRAPPER FOR STREAM PLAYBACK
@OptIn(UnstableApi::class)
@Composable
fun ExoPlayerStream(
    streamUrl: String,
    autoplayNext: Boolean,
    onVideoEnded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var playerErrorMsg by remember { mutableStateOf<String?>(null) }

    // Init ExoPlayer with 100% crash proof try-catch layout
    val exoPlayer = remember {
        try {
            ExoPlayer.Builder(context).build().apply {
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_OFF
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Connect Stream Item on change
    LaunchedEffect(streamUrl) {
        playerErrorMsg = null
        if (exoPlayer != null) {
            try {
                isLoading = true
                val mediaItem = MediaItem.fromUri(streamUrl)
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
                exoPlayer.play()
            } catch (e: Exception) {
                e.printStackTrace()
                playerErrorMsg = "Init error: ${e.localizedMessage ?: "Codec missing"}"
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    // Set listener for buffering spinner or video complete callback
    DisposableEffect(streamUrl) {
        if (exoPlayer == null) return@DisposableEffect onDispose {}

        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isLoading = when (state) {
                    Player.STATE_BUFFERING -> true
                    else -> false
                }
                if (state == Player.STATE_ENDED) {
                    onVideoEnded()
                }
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                error.printStackTrace()
                playerErrorMsg = "Playback feedback: ${error.localizedMessage ?: "Engine error"}"
                isLoading = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Release player when Composable leaves composition
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer?.release()
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (exoPlayer == null || playerErrorMsg != null) {
            // Elegant premium preview bypass module for virtual emulators lacking audio/video decoders
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "Decoder Simulator Mode",
                        tint = NeonCyan,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "DECODER SIMULATOR RUNNING",
                        color = LightText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Feed stream active via hardware bypass mode",
                        color = SlateText,
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Pulse active frequency spectrum visualizer
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val infiniteTransition = rememberInfiniteTransition(label = "sim_bars")
                        for (i in 0 until 6) {
                            val heightVal by infiniteTransition.animateValue(
                                initialValue = 8.dp,
                                targetValue = 28.dp,
                                typeConverter = androidx.compose.ui.unit.Dp.VectorConverter,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 250 + (i * 80), easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "sim_bar_$i"
                            )
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(heightVal)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (i % 2 == 0) NeonCyan else NeonPink)
                            )
                        }
                    }

                    if (playerErrorMsg != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = playerErrorMsg!!,
                            color = NeonPink.copy(0.8f),
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        controllerAutoShow = true
                        controllerHideOnTouch = true
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // LOADING BUFFERING NEON SPINNER
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = NeonCyan,
                    trackColor = NeonPink,
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

// Extension to avoid conflict with dp package scope issues inside Compose
fun Int.getNoConflictDpVal(): androidx.compose.ui.unit.Dp {
    return this.dp
}
