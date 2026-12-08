package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.LightSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.DarkMidnight
import androidx.compose.ui.text.style.TextAlign
import com.example.viewmodel.AppViewModel

// ==========================================
// 1. DYNAMIC BRANDED LOGIN SCREEN
// ==========================================
@Composable
fun LoginScreen(
    viewModel: AppViewModel,
    onSubmit: () -> Unit
) {
    var emailInput by remember { mutableStateOf("athuladilshan2006@gmail.com") }
    var nameInput by remember { mutableStateOf("Athula Dilshan") }
    var loadingStatus by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060611))
            .testTag("login_hub")
    ) {
        // Decorative Neon Blurs behind
        Box(
            modifier = Modifier
                .offset(x = (-100).dp, y = (-100).dp)
                .size(350.dp)
                .background(Brush.radialGradient(listOf(NeonViolet.copy(alpha = 0.25f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 100.dp)
                .size(350.dp)
                .background(Brush.radialGradient(listOf(NeonCyan.copy(alpha = 0.25f), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Elegant glowing logo container
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(2.dp, Brush.linearGradient(listOf(NeonCyan, NeonViolet)), RoundedCornerShape(32.dp))
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SHAN",
                        color = NeonCyan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "K-DRAMA",
                        color = NeonViolet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "ආයුබෝවන් (Welcome!)",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "කොරියානු ටෙලි නාට්‍ය සිංහල උපසිරැසි සමඟින්න සිංහල භාෂාවෙන්ම නරඹන්න දැන්ම සම්බන්ධ වන්න.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.fillMaxWidth(0.9f),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Text Inputs
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("ඔබගේ නම (Full Name)", color = NeonCyan) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_text_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = emailInput,
                onValueChange = { emailInput = it },
                label = { Text("පරිශීලක ඊමේල් (Gmail Account)", color = NeonViolet) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = NeonViolet,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_text_input")
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (loadingStatus) {
                CircularProgressIndicator(color = NeonCyan)
            } else {
                Button(
                    onClick = {
                        if (emailInput.isNotBlank() && nameInput.isNotBlank()) {
                            loadingStatus = true
                            viewModel.signInWithGoogle(email = emailInput, name = nameInput)
                            onSubmit()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("google_login_button")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(NeonCyan, NeonViolet))),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Google ගිණුම හරහා ඇතුළු වන්න",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. DYNAMIC HOME SCREEN WITH CAROUSELS
// ==========================================
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onSelectDrama: (Drama) -> Unit,
    onOpenNotifications: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    val trending by viewModel.trendingDramas.collectAsState()
    val latest by viewModel.latestDramas.collectAsState()
    val popular by viewModel.popularDramas.collectAsState()
    val recommended by viewModel.recommendedDramas.collectAsState()
    val newEpisodes by viewModel.newEpisodesDramas.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    val unreadCount = notifications.count { !it.isRead }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // High visibility custom branding header card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                // Background Banner representation if any dramas exist
                val bannerDrama = trending.firstOrNull() ?: latest.firstOrNull()
                if (bannerDrama != null) {
                    AsyncImage(
                        model = bannerDrama.posterUrl,
                        contentDescription = "Banner Poster",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.55f)
                    )
                }
                
                // Bottom ambient fade
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xFF070710).copy(alpha = 0.95f), Color(0xFF070710))
                            )
                        )
                )

                // Top content layout: Branding + Notifications alerts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SHAN K DRAMA",
                            color = NeonCyan,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "සිංහල උපසිරැසි මධ්‍යස්ථානය",
                            color = NeonViolet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Admin Panel Access button
                        IconButton(
                            onClick = onNavigateToAdmin,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "පරිපාලක පැනලය",
                                tint = NeonCyan
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Notification Icon badge
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .clickable { onOpenNotifications() }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "දැනුම්දීම්",
                                tint = if (unreadCount > 0) NeonViolet else Color.White
                            )
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2.dp))
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unreadCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Featured Headline card floating on center-bottom
                if (bannerDrama != null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonViolet)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "TRENDING • ජනප්‍රියම",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = bannerDrama.titleSinhala,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )

                        Text(
                            text = bannerDrama.descriptionSinhala,
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            onClick = { onSelectDrama(bannerDrama) },
                            modifier = Modifier.height(36.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("දැන් නරඹන්න (Watch Now)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Horizontal Row: Trending Dramas
        item {
            DramaCarouselRow(
                title = "ජනප්‍රිය කොරියානු නාට්‍ය (Trending)",
                dramas = trending,
                onSelect = onSelectDrama
            )
        }

        // Horizontal Row: New Episodes
        item {
            DramaCarouselRow(
                title = "අලුත්ම කොටස් නිකුත් කිරීම් (New Episodes)",
                dramas = newEpisodes,
                onSelect = onSelectDrama
            )
        }

        // Horizontal Row: Recommended
        item {
            DramaCarouselRow(
                title = "ඔබ සඳහා නිර්දේශිත (Recommended)",
                dramas = recommended,
                onSelect = onSelectDrama
            )
        }

        // Horizontal Row: Latest Releases
        item {
            DramaCarouselRow(
                title = "අලුත්ම නිකුත් කිරීම් (Latest Releases)",
                dramas = latest,
                onSelect = onSelectDrama
            )
        }

        // Horizontal Row: Popular This Week
        item {
            DramaCarouselRow(
                title = "මේ සතියේ ජනප්‍රියම (Popular)",
                dramas = popular,
                onSelect = onSelectDrama
            )
        }
    }
}

@Composable
fun DramaCarouselRow(
    title: String,
    dramas: List<Drama>,
    onSelect: (Drama) -> Unit
) {
    if (dramas.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(dramas) { drama ->
                Column(
                    modifier = Modifier
                        .width(130.dp)
                        .clickable { onSelect(drama) }
                        .testTag("drama_carousel_item_${drama.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = drama.posterUrl,
                            contentDescription = drama.titleSinhala,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Floating Rating badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.7f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(drama.rating.toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = drama.titleSinhala,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = drama.category,
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. CATEGORIES WITH GRID AND FILTER VIEW
// ==========================================
@Composable
fun CategoriesScreen(
    viewModel: AppViewModel,
    onSelectDrama: (Drama) -> Unit
) {
    val matchedList by viewModel.filteredDramas.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val activeCat by viewModel.selectedCategory.collectAsState()

    val categoriesList = listOf(
        "සියල්ල", // All in Sinhala
        "ක්‍රියාදාම", // Action
        "විකට", // Comedy
        "බියජනක", // Horror
        "ආදරණීය", // Romance
        "කුතුහලයෙන්", // Thriller
        "මනඃකල්පිත", // Fantasy
        "ඓතිහාසික" // Historical
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("categories_screen")
    ) {
        // Branded Filter fields
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                text = "වර්ගීකරණය සහ සෙවීම්",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "K-Dramas with Sinhala Subtitles",
                color = NeonCyan,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar Input
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.updateSearchQuery(it) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
                placeholder = { Text("නාට්‍යයක නමක් හෝ විස්තරයක් සොයන්න...", color = Color.White.copy(alpha = 0.5f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_text_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // LazyRow list of filter tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoriesList) { cat ->
                    val isSelected = cat == activeCat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NeonViolet else Color.White.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                if (isSelected) NeonCyan else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.selectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("category_tab_$cat")
                    ) {
                        Text(
                            text = cat,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Grids container
        if (matchedList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FilterListOff,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "කිසිදු ප්‍රතිඵලයක් හමුනොවිය.",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(matchedList) { drama ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDrama(drama) }
                            .testTag("drama_grid_item_${drama.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.72f)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = drama.posterUrl,
                                contentDescription = drama.titleSinhala,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = drama.titleSinhala,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = drama.category,
                            color = NeonCyan,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. DRAMA DETAILS WORKSPACE WITH EPISODES
// ==========================================
@Composable
fun DramaDetailScreen(
    drama: Drama,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onWatchEpisode: (Episode) -> Unit
) {
    val context = LocalContext.current
    val episodes by viewModel.getEpisodesForDrama(drama.id).collectAsState(initial = emptyList())
    val isFav by viewModel.isFavorite(drama.id).collectAsState(initial = false)
    val downloads by viewModel.downloads.collectAsState()

    var showTrailer by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("drama_details_view"),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // High def cover poster back
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
            ) {
                AsyncImage(
                    model = drama.posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Shadow overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xFF070710).copy(alpha = 0.9f), Color(0xFF070710))
                            )
                        )
                )

                // Tool navigation rows
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .testTag("detail_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                    }

                    Row {
                        IconButton(
                            onClick = { viewModel.toggleFavorite(drama.id) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .testTag("favorite_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isFav) Color.Red else Color.White
                            )
                        }
                    }
                }

                // Branded Trailer controller overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .clickable { showTrailer = !showTrailer }
                        .padding(16.dp)
                        .testTag("play_trailer_button")
                ) {
                    Icon(
                        imageVector = if (showTrailer) Icons.Default.Close else Icons.Default.PlayArrow,
                        contentDescription = "Trailer",
                        tint = NeonCyan,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Active Trailer WebView element if clicked!
        if (showTrailer) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(Color.Black)
                        .padding(bottom = 12.dp)
                ) {
                    TrailerPlayer(youtubeVideoId = drama.trailerYoutubeId)
                }
            }
        }

        // Mid-Level Info block
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = drama.titleSinhala,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${drama.title} • Released: ${drama.releaseYear}",
                    color = NeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${drama.rating} / 10 • Rating",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(NeonViolet.copy(alpha = 0.2f))
                            .border(1.dp, NeonViolet, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(drama.category, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sinhala localized Description
                Text(
                    text = "විස්තරය (Overview):",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = drama.descriptionSinhala,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "කථාංග ලැයිස්තුව (Episodes):",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }

        // Scrollable episodes rows
        if (episodes.isEmpty()) {
            item {
                Text(
                    "පරිපාලක විසින් කථාංග තවම එක් කර නොමැත.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }
        } else {
            items(episodes) { ep ->
                val dlState = downloads.find { it.id == ep.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("episode_item_card_${ep.id}"),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ep.titleSinhala}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "කථාංග අංකය: ${ep.episodeNumber}",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "• ${ep.sizeMb} MB",
                                    color = NeonCyan,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Watch Online Button trigger
                            IconButton(
                                onClick = { onWatchEpisode(ep) },
                                modifier = Modifier.testTag("watch_online_btn_${ep.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayCircleOutline,
                                    contentDescription = "නරඹන්න",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Download status management icons
                            if (dlState == null) {
                                IconButton(
                                    onClick = { viewModel.startDownload(ep, drama.titleSinhala) },
                                    modifier = Modifier.testTag("download_btn_${ep.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DownloadForOffline,
                                        contentDescription = "බාගත කරන්න",
                                        tint = NeonViolet,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            } else {
                                when (dlState.status) {
                                    "DOWNLOADING" -> {
                                        IconButton(onClick = { viewModel.cancelDownload(ep.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Cancel,
                                                contentDescription = "අවලංගු කරන්න",
                                                tint = Color.Red,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    "COMPLETED" -> {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "බාගත කර ඇත",
                                            tint = Color.Green,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    else -> {
                                        IconButton(onClick = { viewModel.startDownload(ep, drama.titleSinhala) }) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "නැවත උත්සාහ කරන්න",
                                                tint = Color.Yellow,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Download active progress mini tracking
                    if (dlState != null && dlState.status == "DOWNLOADING") {
                        LinearProgressIndicator(
                            progress = { dlState.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = NeonCyan,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. DOWNLOAD MANAGER PAGE WITH PROGRESS
// ==========================================
@Composable
fun DownloadsScreen(
    viewModel: AppViewModel,
    onWatchDownloadedEpisode: (Episode) -> Unit
) {
    val downloadsList by viewModel.downloads.collectAsState()
    val allDramas by viewModel.allDramas.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("download_manager")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Text(
                text = "බාගත කිරීම් කළමනාකරු",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "මනාව කළමනාකරණය කරන ලද offline නාට්‍යයන්",
                color = NeonCyan,
                fontSize = 11.sp
            )
        }

        if (downloadsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.DownloadForOffline,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "කිසිදු බාගත කිරීමක් මෙතෙක් සිදුවී නොමැත.",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(downloadsList) { dl ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dl.dramaTitle,
                                        color = NeonCyan,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = dl.episodeTitle,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                
                                IconButton(
                                    onClick = { viewModel.cancelDownload(dl.id) },
                                    modifier = Modifier.testTag("delete_download_${dl.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "කපා හරින්න",
                                        tint = Color.Red.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val sizeText = if (dl.status == "COMPLETED") "${dl.sizeMb} MB" else "${(dl.progress * dl.sizeMb).toInt()} MB / ${dl.sizeMb} MB"
                                Text(
                                    text = sizeText,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )

                                val percent = (dl.progress * 100).toInt()
                                val statusText = when (dl.status) {
                                    "DOWNLOADING" -> "බාගත වෙමින්... $percent%"
                                    "COMPLETED" -> "සම්පූර්ණයි"
                                    else -> "අසමත් විය"
                                }
                                Text(
                                    text = statusText,
                                    color = if (dl.status == "COMPLETED") Color.Green else NeonViolet,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LinearProgressIndicator(
                                progress = { dl.progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (dl.status == "COMPLETED") Color.Green else NeonCyan,
                                trackColor = Color.White.copy(alpha = 0.1f)
                            )

                            if (dl.status == "COMPLETED") {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "ගොනු පථය: ${dl.localPath}",
                                    color = Color.Yellow.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    onClick = {
                                        // Package dummy Episode instance to trigger player locally
                                        val mockEp = Episode(
                                            id = dl.id,
                                            dramaId = dl.dramaId,
                                            episodeNumber = dl.episodeNumber,
                                            title = dl.episodeTitle,
                                            titleSinhala = dl.episodeTitle,
                                            durationSec = 3600,
                                            sizeMb = dl.sizeMb,
                                            videoUrl1080p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                                            videoUrl720p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                                            videoUrl480p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                                            videoUrl360p = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
                                        )
                                        onWatchDownloadedEpisode(mockEp)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(36.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("දැන් නරඹන්න (Offline Play)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. PROFILE & MAIN WALLPAPERS SETTINGS
// ==========================================
@Composable
fun ProfileScreen(
    viewModel: AppViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsState()
    val bgList by viewModel.wallpapers.collectAsState()

    var usernameInput by remember { mutableStateOf("") }
    var photoUrlInput by remember { mutableStateOf("") }
    var changesSavedMsg by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        profile?.let {
            usernameInput = it.username
            photoUrlInput = it.profilePhotoUrl
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_section"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp, bottom = 120.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "මගේ ගිණුම සහ පසුබිම්",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Profile details visual
        item {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .border(2.dp, NeonCyan, CircleShape)
            ) {
                if (photoUrlInput.isNotBlank()) {
                    AsyncImage(
                        model = photoUrlInput,
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LightSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = profile?.email ?: "Guest",
                color = NeonCyan,
                fontSize = 12.sp
            )
        }

        // Modify Inputs
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("ගිණුම් තොරතුරු සංස්කරණය (Edit Profile)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("නම (DisplayName)", color = NeonCyan) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_username")
                    )

                    OutlinedTextField(
                        value = photoUrlInput,
                        onValueChange = { photoUrlInput = it },
                        label = { Text("ඡායාරූප සබැඳිය (Avatar URL Link)", color = NeonViolet) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonViolet,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_photo_url")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                            shape = RoundedCornerShape(8.dp),
                            onClick = {
                                viewModel.updateProfile(usernameInput, photoUrlInput)
                                changesSavedMsg = true
                                Toast.makeText(context, "තොරතුරු සාර්ථකව සුරක්ෂිත කරන ලදී!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("save_profile_btn")
                        ) {
                            Text("වෙනස්කම් සුරකින්න", color = Color.White)
                        }

                        TextButton(
                            onClick = {
                                viewModel.signOut()
                                onSignOut()
                            },
                            modifier = Modifier.testTag("logout_btn")
                        ) {
                            Text("ඉවත් වන්න (Sign Out)", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Custom Wallpaper Customization Section
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "පසුබිම් බිත්ති සැරසිලි (Wallpapers Hub)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "සිනමා ශාලාවේ පසුබිම වෙනත් වර්ණ gradient වලට මෙතැනින් උඩුගත කරන්න.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                bgList.forEach { wall ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .clickable {
                                viewModel.changeWallpaper(wall.id)
                                Toast.makeText(context, "පසුබිම සාර්ථකව යොදන ලදී!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(12.dp)
                            .testTag("wallpaper_row_${wall.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(android.graphics.Color.parseColor(wall.colorHex)), Color(android.graphics.Color.parseColor(wall.secondColorHex)))
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(wall.nameSinhala, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        val isCurrent = profile?.selectedWallpaperId == wall.id
                        if (isCurrent) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = NeonCyan)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. INBOX NOTIFICATIONS ALERTS SCREEN
// ==========================================
@Composable
fun NotificationsScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val itemsFlowList by viewModel.notifications.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070710))
            .testTag("notifications_inbox")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("පණිවිඩ සහ දැනුම්දීම්", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("SHAN K DRAMA Alerts", color = NeonCyan, fontSize = 11.sp)
                }
            }

            TextButton(onClick = { viewModel.clearNotifications() }) {
                Text("සියල්ල මකන්න", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (itemsFlowList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("කිසිදු පණිවිඩයක් ලැබී නැත", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(itemsFlowList) { notif ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("notif_card_${notif.id}"),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notif.title,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                if (!notif.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(NeonViolet)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = notif.message,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. RICH ADMIN CONTROL CONSOLE PANEL
// ==========================================
@Composable
fun AdminPanelScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dramasList by viewModel.allDramas.collectAsState()

    var adTitle by remember { mutableStateOf("") }
    var adTitleSinhala by remember { mutableStateOf("") }
    var adDesc by remember { mutableStateOf("") }
    var adDescSinhala by remember { mutableStateOf("") }
    var adCategory by remember { mutableStateOf("Romance") }
    var adYear by remember { mutableStateOf("2026") }
    var adRating by remember { mutableStateOf("9.8") }
    var adTrailerId by remember { mutableStateOf("eXOfg8V-92A") }
    var isTrendingCheckbox by remember { mutableStateOf(true) }
    var isLatestCheckbox by remember { mutableStateOf(true) }

    var alertTitle by remember { mutableStateOf("") }
    var alertMsg by remember { mutableStateOf("") }

    val categoriesOpts = listOf("Romance", "Comedy", "Thriller", "Action", "Horror", "Fantasy", "Historical", "Trending")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060611))
            .testTag("admin_panel"),
        contentPadding = PaddingValues(16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Navigation row
        item {
            Row(
                modifier = Modifier
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .testTag("admin_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("පරිපාලක පාලන පැනලය", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Shan K-Drama Master Dashboard", color = NeonCyan, fontSize = 11.sp)
                }
            }
        }

        // Section 1: Upload Drama Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("upload_drama_form")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("නව කොරියානු නාට්‍යයක් එක් කරන්න", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    
                    OutlinedTextField(
                        value = adTitle,
                        onValueChange = { adTitle = it },
                        label = { Text("English Title", color = NeonCyan) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_eng_title")
                    )

                    OutlinedTextField(
                        value = adTitleSinhala,
                        onValueChange = { adTitleSinhala = it },
                        label = { Text("සිංහල මාතෘකාව", color = NeonCyan) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_sin_title")
                    )

                    OutlinedTextField(
                        value = adDesc,
                        onValueChange = { adDesc = it },
                        label = { Text("English Description", color = NeonCyan) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("admin_eng_desc")
                    )

                    OutlinedTextField(
                        value = adDescSinhala,
                        onValueChange = { adDescSinhala = it },
                        label = { Text("සිංහල විස්තරය", color = NeonCyan) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("admin_sin_desc")
                    )

                    // Pick Category
                    Box {
                        var dropdownOpen by remember { mutableStateOf(false) }
                        OutlinedButton(
                            onClick = { dropdownOpen = true },
                            modifier = Modifier.fillMaxWidth().testTag("pick_category_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("වර්ගීකරණය: $adCategory", color = Color.White)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                            }
                        }
                        DropdownMenu(
                            expanded = dropdownOpen,
                            onDismissRequest = { dropdownOpen = false },
                            modifier = Modifier.background(DarkSurface)
                        ) {
                            categoriesOpts.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt, color = Color.White) },
                                    onClick = {
                                        adCategory = opt
                                        dropdownOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = adYear,
                            onValueChange = { adYear = it },
                            label = { Text("Year (වසර)", color = NeonCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                            modifier = Modifier.weight(1f).testTag("admin_year")
                        )
                        OutlinedTextField(
                            value = adRating,
                            onValueChange = { adRating = it },
                            label = { Text("Rating (තරු පන්තිය)", color = NeonCyan) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                            modifier = Modifier.weight(1f).testTag("admin_rating")
                        )
                    }

                    OutlinedTextField(
                        value = adTrailerId,
                        onValueChange = { adTrailerId = it },
                        label = { Text("YouTube Trailer Video ID", color = NeonCyan) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonCyan),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_trailer_id")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isTrendingCheckbox,
                            onCheckedChange = { isTrendingCheckbox = it },
                            colors = CheckboxDefaults.colors(checkedColor = NeonCyan)
                        )
                        Text("Trending (ජනප්‍රියයි)", color = Color.White, fontSize = 12.sp)
                        
                        Spacer(modifier = Modifier.width(16.dp))

                        Checkbox(
                            checked = isLatestCheckbox,
                            onCheckedChange = { isLatestCheckbox = it },
                            colors = CheckboxDefaults.colors(checkedColor = NeonCyan)
                        )
                        Text("Latest Releases (අලුත්ම)", color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(8.dp),
                        onClick = {
                            if (adTitle.isNotBlank() && adTitleSinhala.isNotBlank()) {
                                viewModel.adminAddNewDrama(
                                    title = adTitle,
                                    titleSinhala = adTitleSinhala,
                                    description = adDesc,
                                    descriptionSinhala = adDescSinhala,
                                    category = adCategory,
                                    releaseYear = adYear.toIntOrNull() ?: 2026,
                                    rating = adRating.toDoubleOrNull() ?: 9.5,
                                    trailerId = adTrailerId,
                                    isTrending = isTrendingCheckbox,
                                    isLatest = isLatestCheckbox
                                )
                                // Clear inputs
                                adTitle = ""
                                adTitleSinhala = ""
                                adDesc = ""
                                adDescSinhala = ""
                                Toast.makeText(context, "කොරියානු ඩ්‍රාමා එක සාර්ථකව එක් විය!", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_drama_btn")
                    ) {
                        Text("පද්ධතියට ඇතුළත් කරන්න", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section 2: Broadcaster Notification
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("send_notif_form")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("පණිවිඩයක් හෝ Push Notification එකක් යවන්න", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    OutlinedTextField(
                        value = alertTitle,
                        onValueChange = { alertTitle = it },
                        label = { Text("දැනුම්දීමේ මාතෘකාව (Alert Title)", color = NeonViolet) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonViolet),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_notif_title")
                    )

                    OutlinedTextField(
                        value = alertMsg,
                        onValueChange = { alertMsg = it },
                        label = { Text("පණිවිඩය (Message)", color = NeonViolet) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = NeonViolet),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("admin_notif_msg")
                    )

                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                        shape = RoundedCornerShape(8.dp),
                        onClick = {
                            if (alertTitle.isNotBlank() && alertMsg.isNotBlank()) {
                                viewModel.sendAdminNotification(alertTitle, alertMsg)
                                alertTitle = ""
                                alertMsg = ""
                                Toast.makeText(context, "පණිවිඩය සාර්ථකව විකාශනය කෙරිණි!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("send_notif_btn")
                    ) {
                        Text("සන්නිවේදනය කරන්න", color = Color.White)
                    }
                }
            }
        }

        // Section 3: Existing Dramas List for Management
        item {
            Text("දැනට පවතින නාට්‍යයන් කළමනාකරණය", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(dramasList) { drama ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(drama.titleSinhala, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(drama.category, color = NeonCyan, fontSize = 10.sp)
                }

                IconButton(
                    onClick = { viewModel.deleteDrama(drama.id) },
                    modifier = Modifier.testTag("delete_drama_btn_${drama.id}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "මකන්න", tint = Color.Red.copy(alpha = 0.8f))
                }
            }
        }
    }
}
