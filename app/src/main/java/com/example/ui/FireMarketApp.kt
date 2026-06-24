package com.example.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FireMarketApp(viewModel: FireMarketViewModel, modifier: Modifier = Modifier) {
    val listings by viewModel.allListings.collectAsStateWithLifecycle()
    val posts by viewModel.allPosts.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Logo",
                            tint = FireOrange,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("app_logo")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FIREMARKET",
                            fontWeight = FontWeight.Bold,
                            color = FireOrange,
                            fontSize = 24.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // User display badge
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.clickable {
                                    viewModel.activeTab = "PROFILE"
                                    viewModel.currentSubScreen = "NONE"
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (viewModel.currentUsername == "freefire_admin") DisputeCrimson else EscrowGreen
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "@${viewModel.currentUsername}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 8.dp
            ) {
                val tabs = listOf(
                    Triple("FEED", "Feed", Icons.Default.Home),
                    Triple("MARKET", "Market", Icons.Default.ShoppingCart),
                    Triple("CHAT", "Chats", Icons.Default.Send),
                    Triple("PROFILE", "Profile", Icons.Default.Person)
                )

                tabs.forEach { (tabId, label, icon) ->
                    val selected = viewModel.activeTab == tabId && viewModel.currentSubScreen == "NONE"
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            viewModel.activeTab = tabId
                            viewModel.currentSubScreen = "NONE"
                        },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (selected) FireOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                color = if (selected) FireOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_${tabId.lowercase()}")
                    )
                }

                // Show Admin tab if admin is active!
                if (viewModel.currentUsername == "freefire_admin") {
                    val selected = viewModel.activeTab == "ADMIN"
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            viewModel.activeTab = "ADMIN"
                            viewModel.currentSubScreen = "NONE"
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Admin Panel",
                                tint = if (selected) DisputeCrimson else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        },
                        label = {
                            Text(
                                text = "Admin",
                                color = if (selected) DisputeCrimson else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_admin")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main content based on active tab & subscreen
            when (viewModel.currentSubScreen) {
                "CREATE_LISTING" -> CreateListingScreen(viewModel)
                "LISTING_DETAIL" -> ListingDetailScreen(viewModel)
                "POST_DETAIL" -> PostDetailScreen(viewModel)
                "CHAT_DETAIL" -> ChatDetailScreen(viewModel)
                "WRITE_REVIEW" -> WriteReviewScreen(viewModel)
                else -> {
                    when (viewModel.activeTab) {
                        "FEED" -> FeedTab(viewModel, posts)
                        "MARKET" -> MarketTab(viewModel, listings)
                        "CHAT" -> ChatTab(viewModel)
                        "PROFILE" -> ProfileTab(viewModel)
                        "ADMIN" -> AdminTab(viewModel, listings)
                    }
                }
            }

            // Notification Overlay banner (Push Notification Simulation)
            if (viewModel.activeNotifications.isNotEmpty()) {
                val latestNotification = viewModel.activeNotifications.last()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter)
                        .clickable {
                            viewModel.clearNotifications()
                            viewModel.activeTab = "MARKET"
                            viewModel.currentSubScreen = "NONE"
                        }
                        .testTag("push_notification_banner"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    border = BorderStroke(1.dp, FireOrange)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = FireOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = latestNotification,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.clearNotifications() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 1: SOCIAL FEED ---
@Composable
fun FeedTab(viewModel: FireMarketViewModel, posts: List<PostEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("feed_list"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            // Instagram-like Stories or quick banners
            StoriesHeader(viewModel)
        }

        items(posts) { post ->
            PostCard(post = post, viewModel = viewModel)
        }
    }
}

@Composable
fun StoriesHeader(viewModel: FireMarketViewModel) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Active Free Fire Sellers",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val sellers = listOf(
                Pair("cobra_king", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=150"),
                Pair("evo_draco", "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=150"),
                Pair("pro_seller", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"),
                Pair("freefire_admin", "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=150")
            )

            sellers.forEach { seller ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable {
                            viewModel.viewedUserProfile = seller.first
                            viewModel.activeTab = "PROFILE"
                        }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .border(
                                BorderStroke(2.dp, Brush.linearGradient(listOf(FireOrange, SunburstYellow))),
                                CircleShape
                            )
                            .padding(3.dp)
                    ) {
                        AsyncImage(
                            model = seller.second,
                            contentDescription = seller.first,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = seller.first,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(64.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Divider(
            modifier = Modifier.padding(top = 12.dp),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun PostCard(post: PostEntity, viewModel: FireMarketViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("post_card_${post.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = if (post.isListing) BorderStroke(1.dp, FireOrange.copy(alpha = 0.5f)) else null
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.userAvatar,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable {
                            viewModel.viewedUserProfile = post.username
                            viewModel.activeTab = "PROFILE"
                            viewModel.currentSubScreen = "NONE"
                        },
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.username,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.clickable {
                                viewModel.viewedUserProfile = post.username
                                viewModel.activeTab = "PROFILE"
                                viewModel.currentSubScreen = "NONE"
                            }
                        )
                        if (post.isListing) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = FireOrange,
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Text(
                                    text = "FOR SALE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Verified Free Fire Player",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(onClick = {
                    viewModel.activeChatPartner = post.username
                    viewModel.activeTab = "CHAT"
                    viewModel.currentSubScreen = "CHAT_DETAIL"
                }) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Message",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }

            // Post Visual Image Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                // We draw a customized Free Fire visual screenshot with canvas gradients!
                val gradient = when (post.imageIndex) {
                    2 -> Brush.verticalGradient(listOf(Color(0xFF003B46), Color(0xFF07575B)))
                    3 -> Brush.verticalGradient(listOf(Color(0xFF2E0854), Color(0xFF1F003C)))
                    4 -> Brush.verticalGradient(listOf(Color(0xFF1A330E), Color(0xFF0D1F05)))
                    else -> Brush.verticalGradient(listOf(Color(0xFF3D1500), Color(0xFF1F0000))) // Cobra Red/Orange
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                        .drawBehind {
                            // Draw fancy background crosshairs or grids for gaming styling
                            val count = 6
                            for (i in 1..count) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.05f),
                                    start = Offset(0f, (size.height / count) * i),
                                    end = Offset(size.width, (size.height / count) * i),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.05f),
                                    start = Offset((size.width / count) * i, 0f),
                                    end = Offset((size.width / count) * i, size.height),
                                    strokeWidth = 2f
                                )
                            }
                        }
                )

                // Gaming overlay details drawn with canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val paint = Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 45f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        isAntiAlias = true
                    }
                    // Draw Garena Fire text
                    drawContext.canvas.nativeCanvas.drawText(
                        "FREE FIRE ACCT #${post.id * 123}",
                        50f,
                        100f,
                        paint
                    )
                    paint.textSize = 30f
                    paint.color = android.graphics.Color.parseColor("#FFC107")
                    
                    val detailText = when (post.imageIndex) {
                        2 -> "HEROIC LVL 68 • MEGALODON SCAR"
                        3 -> "DIAMOND IV • OG HIP HOP BUNDLE"
                        4 -> "🛡️ SECURE ESCROW TRADING VAULT"
                        else -> "GRANDMASTER LVL 75 • COBRA RAGE"
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        detailText,
                        50f,
                        150f,
                        paint
                    )
                }

                // Add a shining visual Badge in the corner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(
                            Brush.horizontalGradient(listOf(FireOrange, SunburstYellow)),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color.Black,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (post.imageIndex) {
                                2 -> "HEROIC"
                                3 -> "DIAMOND"
                                4 -> "OFFICIAL"
                                else -> "GRANDMASTER"
                            },
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Actions (Like, Comment, Save)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.likePost(post.id) }) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLiked) DisputeCrimson else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${post.likesCount}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = {
                    viewModel.selectedPostId = post.id
                    viewModel.currentSubScreen = "POST_DETAIL"
                }) {
                    Icon(
                        imageVector = Icons.Default.Home, // Used for comment icon representation
                        contentDescription = "Comments",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${post.commentsCount}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = { viewModel.savePost(post.id) }) {
                    Icon(
                        imageVector = Icons.Default.Star, // Save indicator icon
                        contentDescription = "Save",
                        tint = if (post.isSaved) SunburstYellow else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Caption
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                Row {
                    Text(
                        text = post.username,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = post.caption,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // --- INTEGRATED INSTAGRAM SHOPPING CTA ---
                if (post.isListing && post.listingId != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.selectedListingId = post.listingId
                            viewModel.currentSubScreen = "LISTING_DETAIL"
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("view_listing_cta_post_${post.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FireOrange
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Buy",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "VIEW DETAILS & BUY ID IN SECURE ESCROW",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

// --- TAB 2: MARKETPLACE ---
@Composable
fun MarketTab(viewModel: FireMarketViewModel, listings: List<ListingEntity>) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search & Filter Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Search bar
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = { Text("Search skins or bundles...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_bar"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FireOrange
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Filters row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Filter by Rank
                    var expandedRank by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { expandedRank = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .testTag("rank_filter_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Rank: ${viewModel.filterRank}",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = expandedRank,
                            onDismissRequest = { expandedRank = false }
                        ) {
                            val ranks = listOf("All", "Grandmaster", "Heroic", "Diamond IV", "Diamond II")
                            ranks.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r, fontSize = 12.sp) },
                                    onClick = {
                                        viewModel.filterRank = r
                                        expandedRank = false
                                    }
                                )
                            }
                        }
                    }

                    // Max Price filter input
                    OutlinedTextField(
                        value = viewModel.filterMaxPrice,
                        onValueChange = { viewModel.filterMaxPrice = it },
                        placeholder = { Text("Max $, e.g. 100", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("price_filter_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FireOrange
                        )
                    )
                }
            }
        }

        // Quick listing post action
        Button(
            onClick = {
                viewModel.listingFormTitle = ""
                viewModel.listingFormPrice = ""
                viewModel.listingFormLevel = "60"
                viewModel.listingFormSkins = ""
                viewModel.listingFormBundles = ""
                viewModel.listingFormAccountId = ""
                viewModel.listingFormPassword = ""
                viewModel.currentSubScreen = "CREATE_LISTING"
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("create_new_listing_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = FireOrange
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("POST SECURE ID FOR SALE (WITH AI EVALUATOR)", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter and compile the list of active listings
        val filteredListings = listings.filter { listing ->
            val matchesSearch = listing.title.contains(viewModel.searchQuery, ignoreCase = true) ||
                    listing.skins.contains(viewModel.searchQuery, ignoreCase = true) ||
                    listing.bundles.contains(viewModel.searchQuery, ignoreCase = true)

            val matchesRank = viewModel.filterRank == "All" || listing.rank.equals(viewModel.filterRank, ignoreCase = true)

            val maxPriceVal = viewModel.filterMaxPrice.toDoubleOrNull()
            val matchesPrice = maxPriceVal == null || listing.price <= maxPriceVal

            matchesSearch && matchesRank && matchesPrice
        }

        if (filteredListings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Empty",
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No listings found match your filters.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("marketplace_list"),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredListings) { listing ->
                    ListingCard(listing = listing, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun ListingCard(listing: ListingEntity, viewModel: FireMarketViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                viewModel.selectedListingId = listing.id
                viewModel.currentSubScreen = "LISTING_DETAIL"
            }
            .testTag("listing_card_${listing.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            // Left: Mock Screenshot Display
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when (listing.imageIndex) {
                            2 -> Color(0xFF07575B)
                            3 -> Color(0xFF1F003C)
                            else -> Color(0xFF3D1500)
                        }
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rank Icon",
                        tint = SunburstYellow,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = listing.rank,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = "Lvl ${listing.accountLevel}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right: Content info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = listing.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "\$${String.format("%.2f", listing.price)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = FireOrange
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Seller: @${listing.sellerUsername}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Skins & Bundles Tags
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = if (listing.skins.length > 25) listing.skins.take(22) + "..." else listing.skins,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = if (listing.bundles.length > 25) listing.bundles.take(22) + "..." else listing.bundles,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Escrow status badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = when (listing.escrowStatus) {
                        "AVAILABLE" -> "🛡️ Escrow Ready"
                        "ESCROW_PENDING" -> "🔒 In Escrow Vault"
                        "COMPLETED" -> "✅ Completed Sale"
                        else -> "⚠️ Under Dispute"
                    }
                    val statusColor = when (listing.escrowStatus) {
                        "AVAILABLE" -> EscrowGreen
                        "ESCROW_PENDING" -> SunburstYellow
                        "COMPLETED" -> Color.Gray
                        else -> DisputeCrimson
                    }
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )

                    Text(
                        text = "View details →",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// --- SUB-SCREEN: ID LISTING DETAILS ---
@Composable
fun ListingDetailScreen(viewModel: FireMarketViewModel) {
    val listings by viewModel.allListings.collectAsStateWithLifecycle()
    val listing = listings.find { it.id == viewModel.selectedListingId }

    if (listing == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Listing not found.")
        }
        return
    }

    val reviews by viewModel.getReviewsForSeller(listing.sellerUsername).collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("listing_detail_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Button
        IconButton(
            onClick = { viewModel.currentSubScreen = "NONE" },
            modifier = Modifier.testTag("detail_back_button")
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }

        // Title and Price Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = listing.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "\$${String.format("%.2f", listing.price)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FireOrange
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text("Rank", fontSize = 11.sp, color = Color.Gray)
                        Text(listing.rank, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FireOrange)
                    }
                    Column {
                        Text("Level", fontSize = 11.sp, color = Color.Gray)
                        Text("${listing.accountLevel}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Seller", fontSize = 11.sp, color = Color.Gray)
                        Text("@${listing.sellerUsername}", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                            viewModel.viewedUserProfile = listing.sellerUsername
                            viewModel.activeTab = "PROFILE"
                            viewModel.currentSubScreen = "NONE"
                        })
                    }
                }
            }
        }

        // Secure Escrow Vault Callout (IMPORTANT SECURITY THEME)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (listing.escrowStatus) {
                    "AVAILABLE" -> EscrowGreen.copy(alpha = 0.15f)
                    "ESCROW_PENDING" -> SunburstYellow.copy(alpha = 0.15f)
                    "COMPLETED" -> Color.Gray.copy(alpha = 0.15f)
                    else -> DisputeCrimson.copy(alpha = 0.15f)
                }
            ),
            border = BorderStroke(
                1.dp,
                when (listing.escrowStatus) {
                    "AVAILABLE" -> EscrowGreen
                    "ESCROW_PENDING" -> SunburstYellow
                    "COMPLETED" -> Color.Gray
                    else -> DisputeCrimson
                }
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Escrow Lock",
                        tint = when (listing.escrowStatus) {
                            "AVAILABLE" -> EscrowGreen
                            "ESCROW_PENDING" -> SunburstYellow
                            "COMPLETED" -> Color.Gray
                            else -> DisputeCrimson
                        },
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when (listing.escrowStatus) {
                            "AVAILABLE" -> "🛡️ PLATFORM ESCROW PROTECTION ACTIVE"
                            "ESCROW_PENDING" -> "🔒 ID IN SECURE VAULT"
                            "COMPLETED" -> "✅ SECURE TRANSACTION COMPLETED"
                            else -> "🚨 TRANSACTION UNDER DISPUTE REVIEW"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (listing.escrowStatus) {
                            "AVAILABLE" -> EscrowGreen
                            "ESCROW_PENDING" -> SunburstYellow
                            "COMPLETED" -> Color.Gray
                            else -> DisputeCrimson
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val subText = when (listing.escrowStatus) {
                    "AVAILABLE" -> "Purchase this ID safely! Your money is held in our secure escrow vault. The seller's credentials are verified. You only release funds once you confirm login works."
                    "ESCROW_PENDING" -> "This ID is currently purchased and undergoing escrow clearance. Buyer is verifying account credentials."
                    "COMPLETED" -> "This transaction has successfully cleared. Funds have been sent to the seller and the buyer has the account credentials."
                    else -> "This transaction has been locked due to a dispute. The Platform Admin is reviewing login logs to determine the outcome."
                }
                Text(
                    text = subText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                // Render Action CTAs
                if (listing.escrowStatus == "AVAILABLE") {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (listing.sellerUsername == viewModel.currentUsername) {
                        Text(
                            text = "You cannot purchase your own listing.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DisputeCrimson
                        )
                    } else {
                        Button(
                            onClick = { viewModel.purchaseListingInEscrow(listing.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("buy_escrow_now_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = EscrowGreen)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = "Lock", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SECURE DEPOSIT & INITIATE ESCROW", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Account specific details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Detected Account Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Rare Weapon Skins:", fontSize = 12.sp, color = Color.Gray)
                    Text(listing.skins, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Rare Outfit Bundles:", fontSize = 12.sp, color = Color.Gray)
                    Text(listing.bundles, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))

                Text("Description", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = listing.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
        }

        // Seller Reviews
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Seller Feedback & Reviews",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (reviews.isEmpty()) {
                    Text(
                        text = "No reviews yet. Secure transactions build score!",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                } else {
                    reviews.forEach { rev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AsyncImage(
                                model = rev.reviewerAvatar,
                                contentDescription = "Reviewer",
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = rev.reviewerName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Row {
                                        repeat(rev.rating) {
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = "Star",
                                                tint = SunburstYellow,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                                Text(text = rev.comment, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUB-SCREEN: POST DETAILS & COMMENTS ---
@Composable
fun PostDetailScreen(viewModel: FireMarketViewModel) {
    val posts by viewModel.allPosts.collectAsStateWithLifecycle()
    val post = posts.find { it.id == viewModel.selectedPostId }

    if (post == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Post not found.")
        }
        return
    }

    val comments by viewModel.getCommentsForPost(post.id).collectAsStateWithLifecycle()
    var newCommentText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("post_detail_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Button
        IconButton(
            onClick = { viewModel.currentSubScreen = "NONE" },
            modifier = Modifier.testTag("comment_back_button")
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }

        // Post visual mini card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = post.userAvatar,
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = post.username, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = post.caption, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Comment input form
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newCommentText,
                onValueChange = { newCommentText = it },
                placeholder = { Text("Write a comment...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("comment_input_field"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    viewModel.addComment(post.id, newCommentText)
                    newCommentText = ""
                },
                modifier = Modifier.testTag("submit_comment_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = FireOrange)
            }
        }

        Text("Comments (${comments.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(comments) { comment ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        AsyncImage(
                            model = comment.userAvatar,
                            contentDescription = "Comment avatar",
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = comment.username, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = comment.text, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- SUB-SCREEN: CREATE LISTING WITH AI EVALUATOR ---
@Composable
fun CreateListingScreen(viewModel: FireMarketViewModel) {
    val context = LocalContext.current
    var evaluationOptionExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("create_listing_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { viewModel.currentSubScreen = "NONE" },
                modifier = Modifier.testTag("create_listing_back")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Free Fire ID Listing", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Magical AI Scanner Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(2.dp, Brush.linearGradient(listOf(FireOrange, SunburstYellow)))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "AI Scan",
                        tint = FireOrange,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Garena FF AI Evaluator Engine", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = FireOrange)
                        Text("Detect rank, skins, estimate price and generate info automatically from screenshot!", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selector for mock screenshots templates to test the AI evaluation
                Text("Select a profile screenshot to scan:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val templates = listOf(
                        Pair(1, "Grandmaster Cobra"),
                        Pair(2, "Heroic Megalodon"),
                        Pair(3, "Diamond IV Hip Hop")
                    )

                    templates.forEach { temp ->
                        val isSelected = viewModel.listingFormImageIndex == temp.first
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    BorderStroke(
                                        2.dp,
                                        if (isSelected) FireOrange else Color.Transparent
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (isSelected) FireOrange.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    viewModel.listingFormImageIndex = temp.first
                                }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = temp.second,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Run AI Button
                Button(
                    onClick = {
                        // Create a dummy bitmap for the parser simulation
                        val bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bitmap)
                        val paint = Paint()
                        paint.color = android.graphics.Color.RED
                        canvas.drawCircle(100f, 100f, 80f, paint)

                        viewModel.runAiScanner(bitmap, viewModel.listingFormImageIndex)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("run_ai_scanner_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                    enabled = !viewModel.isScanning
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (viewModel.isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GEMINI EVALUATING...")
                        } else {
                            Icon(Icons.Default.Star, contentDescription = "AI", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("🤖 LAUNCH GEMINI SCAN ON SCREENSHOT", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (viewModel.scanResultText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = viewModel.scanResultText,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Divider()

        // Listing Input Form Fields
        Text("Listing Information", fontWeight = FontWeight.Bold, fontSize = 15.sp)

        OutlinedTextField(
            value = viewModel.listingFormTitle,
            onValueChange = { viewModel.listingFormTitle = it },
            label = { Text("Listing Title") },
            placeholder = { Text("e.g. Max Lvl Cobra Grandmaster ID") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("form_title_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = viewModel.listingFormLevel,
                onValueChange = { viewModel.listingFormLevel = it },
                label = { Text("Account Level") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("form_level_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
            )

            OutlinedTextField(
                value = viewModel.listingFormPrice,
                onValueChange = { viewModel.listingFormPrice = it },
                label = { Text("Selling Price ($)") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("form_price_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
            )
        }

        OutlinedTextField(
            value = viewModel.listingFormRank,
            onValueChange = { viewModel.listingFormRank = it },
            label = { Text("Game Rank") },
            placeholder = { Text("e.g. Grandmaster, Heroic") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("form_rank_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
        )

        OutlinedTextField(
            value = viewModel.listingFormSkins,
            onValueChange = { viewModel.listingFormSkins = it },
            label = { Text("Weapon Skins (Comma separated)") },
            placeholder = { Text("e.g. Draco AK (Max), Cobra MP40") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("form_skins_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
        )

        OutlinedTextField(
            value = viewModel.listingFormBundles,
            onValueChange = { viewModel.listingFormBundles = it },
            label = { Text("Outfit Bundles (Comma separated)") },
            placeholder = { Text("e.g. Cobra Rage, Sakura Bundle") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("form_bundles_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
        )

        // Escrow Login Details (SECURE ACCOUNT DETAILS HELD IN VAULT)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "🔒 Secure Escrow Vault Login Credentials",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = FireOrange
                )
                Text(
                    text = "These credentials are encrypted in our database and ONLY visible to the buyer AFTER they pay the escrow fee.",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.listingFormAccountId,
                    onValueChange = { viewModel.listingFormAccountId = it },
                    label = { Text("Free Fire Account ID / Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_escrow_id_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.listingFormPassword,
                    onValueChange = { viewModel.listingFormPassword = it },
                    label = { Text("Account Password") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_escrow_pass_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
                )
            }
        }

        // Description Generator AI
        Button(
            onClick = { viewModel.generateDescriptionWithAi() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("generate_ai_desc_btn"),
            enabled = !viewModel.isScanning
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Build, contentDescription = "Desc Generator", tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("🪄 GENERATE MARKETING CAPTION/DESCRIPTION WITH AI", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        OutlinedTextField(
            value = viewModel.listingFormDescription,
            onValueChange = { viewModel.listingFormDescription = it },
            label = { Text("Listing / Social Post Description") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .testTag("form_description_input"),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
        )

        // Submit button
        Button(
            onClick = { viewModel.createListing() },
            colors = ButtonDefaults.buttonColors(containerColor = EscrowGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_listing_btn"),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("CONFIRM AND PUBLISH ID", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}

// --- TAB 3: IN-APP CHATS & ESCROW WORKFLOW ---
@Composable
fun ChatTab(viewModel: FireMarketViewModel) {
    val messages by viewModel.getAllMessages().collectAsStateWithLifecycle()

    // Group chat logs by partner to list conversations
    val chatPartners = messages.map { it.chatPartner }.distinct()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Secure Messaging & Escrow Center",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp),
            color = FireOrange
        )

        if (chatPartners.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No active secure chats. Buy an ID or DM a seller!", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(chatPartners) { partner ->
                    val partnerMessages = messages.filter { it.chatPartner == partner }
                    val lastMessage = partnerMessages.lastOrNull()?.text ?: ""

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clickable {
                                viewModel.activeChatPartner = partner
                                viewModel.currentSubScreen = "CHAT_DETAIL"
                            }
                            .testTag("chat_row_$partner"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(FireOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = partner.take(2).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "@$partner", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = lastMessage,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Default.Send, contentDescription = "Chat", tint = FireOrange, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatDetailScreen(viewModel: FireMarketViewModel) {
    val partner = viewModel.activeChatPartner ?: return
    val messages by viewModel.getMessagesForPartner(partner).collectAsStateWithLifecycle()
    val listings by viewModel.allListings.collectAsStateWithLifecycle()

    // Find if we have a listing involving this partner as seller to render the escrow controller
    val activeListing = listings.find {
        (it.sellerUsername == partner && it.buyerUsername == viewModel.currentUsername) ||
        (it.sellerUsername == viewModel.currentUsername && it.buyerUsername == partner)
    }

    Column(modifier = Modifier.fillMaxSize().testTag("chat_detail_screen")) {
        // Chat Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.currentSubScreen = "NONE" }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FireOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = partner.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = "@$partner", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "🛡️ SECURE VAULT CHAT ACTIVE", fontSize = 10.sp, color = EscrowGreen)
                }
            }
        }

        // ESCROW FLOATING CONTROL PANEL (Magical interactive widget!)
        if (activeListing != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("escrow_control_panel"),
                colors = CardDefaults.cardColors(
                    containerColor = when (activeListing.escrowStatus) {
                        "ESCROW_PENDING" -> SunburstYellow.copy(alpha = 0.15f)
                        "COMPLETED" -> EscrowGreen.copy(alpha = 0.15f)
                        else -> DisputeCrimson.copy(alpha = 0.15f)
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    when (activeListing.escrowStatus) {
                        "ESCROW_PENDING" -> SunburstYellow
                        "COMPLETED" -> EscrowGreen
                        else -> DisputeCrimson
                    }
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Vault Transaction Escrow ID #${activeListing.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Title: ${activeListing.title} | Price: \$${activeListing.price}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (activeListing.escrowStatus == "ESCROW_PENDING") {
                        // If buyer: can view credentials or complete / dispute
                        if (activeListing.buyerUsername == viewModel.currentUsername) {
                            Text(
                                text = "🔒 SECURED CREDENTIALS REVEALED:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = FireOrange
                            )
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("Free Fire Account Email: ${activeListing.accountId}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Security Password: ${activeListing.accountPassword}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DisputeCrimson)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Log in, verify account details, and take action immediately:", fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.releaseEscrowFunds(activeListing.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("escrow_release_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EscrowGreen)
                                ) {
                                    Text("✅ VERIFY & RELEASE", fontSize = 10.sp)
                                }
                                Button(
                                    onClick = { viewModel.disputeEscrowTransaction(activeListing.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("escrow_dispute_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = DisputeCrimson)
                                ) {
                                    Text("⚠️ DISPUTE / SCAM", fontSize = 10.sp)
                                }
                            }
                        } else {
                            // If seller: waiting for release
                            Text(
                                text = "Waiting for buyer @${activeListing.buyerUsername} to complete verification. They have successfully deposited the money in Escrow.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunburstYellow
                            )
                        }
                    } else if (activeListing.escrowStatus == "COMPLETED") {
                        Text(
                            text = "Escrow Transaction Completed successfully. Write a seller review on their profile to build trust!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EscrowGreen
                        )
                    } else {
                        Text(
                            text = "Admin Review in progress. Funds are frozen inside the Escrow. Please speak honestly below.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DisputeCrimson
                        )
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isSystem = msg.sender == "System"
                val isMe = msg.sender == "You" || msg.sender == viewModel.currentUsername

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isSystem) Alignment.Center else if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSystem) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else if (isMe) {
                                FireOrange
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        border = if (isSystem) BorderStroke(1.dp, FireOrange) else null,
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .testTag("chat_msg_${msg.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            if (!isSystem && !isMe) {
                                Text(
                                    text = msg.sender,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                            Text(
                                text = msg.text,
                                fontSize = 12.sp,
                                color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Input Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.chatMessageInput,
                    onValueChange = { viewModel.chatMessageInput = it },
                    placeholder = { Text("Write secured message...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { viewModel.sendMessage(viewModel.chatMessageInput) },
                    modifier = Modifier.testTag("send_msg_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = FireOrange)
                }
            }
        }
    }
}

// --- TAB 4: PROFILE SCREEN WITH ACCOUNT SWITCHER ---
@Composable
fun ProfileTab(viewModel: FireMarketViewModel) {
    val viewedUsername = viewModel.viewedUserProfile ?: viewModel.currentUsername
    val userProfile by viewModel.getUserProfileFlow(viewedUsername).collectAsStateWithLifecycle()
    val listings by viewModel.allListings.collectAsStateWithLifecycle()
    val reviews by viewModel.getReviewsForSeller(viewedUsername).collectAsStateWithLifecycle()

    var selectedProfileSection by remember { mutableStateOf("listings") } // "listings", "history", "reviews"

    if (userProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = FireOrange)
        }
        return
    }

    val user = userProfile!!

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // BACK NAVIGATION IF VIEWING ANOTHER MEMBER
        if (viewModel.viewedUserProfile != null && viewModel.viewedUserProfile != viewModel.currentUsername) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    IconButton(onClick = {
                        viewModel.viewedUserProfile = null
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Back to My Profile",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // ACCOUNT SWITCHER CARD (Awesome interactive flow helper!)
        if (viewedUsername == viewModel.currentUsername) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, SunburstYellow)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "🛠️ DEMO CONTROLLER: SWITCH USER ROLE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = FireOrange
                        )
                        Text(
                            text = "Easily test the buy/sell secure cycle by switching accounts here:",
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val roles = listOf(
                                Triple("guest_buyer", "Buyer", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"),
                                Triple("cobra_king", "Seller", "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=150"),
                                Triple("freefire_admin", "Admin", "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=150")
                            )

                            roles.forEach { role ->
                                val isCurrent = viewModel.currentUsername == role.first
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            BorderStroke(2.dp, if (isCurrent) FireOrange else Color.Transparent),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .background(
                                            if (isCurrent) FireOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            viewModel.switchUser(role.first)
                                        }
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = role.second,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) FireOrange else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Profile Avatar, Stats, Rank Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(BorderStroke(2.dp, FireOrange), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "@${user.username}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                if (user.isAdmin) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = DisputeCrimson
                                    ) {
                                        Text(
                                            text = "ADMIN",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lvl ${user.gameLevel} | Rank: ${user.gameRank}",
                                color = FireOrange,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            // Rating stars display
                            val rating = if (user.ratingCount > 0) user.ratingSum / user.ratingCount else 0.0f
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(5) { index ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Star",
                                        tint = if (index < rating) SunburstYellow else Color.Gray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "(${user.ratingCount} reviews)",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = user.bio,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stats indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${user.followersCount}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Followers", fontSize = 11.sp, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${user.followingCount}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Following", fontSize = 11.sp, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val activeListingsCount = listings.filter { it.sellerUsername == user.username && it.escrowStatus == "AVAILABLE" }.size
                            Text(text = "$activeListingsCount", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Active IDs", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // DYNAMIC REPUTATION SCORE COMPONENT
        item {
            val completedAsSeller = listings.filter { it.sellerUsername == user.username && it.escrowStatus == "COMPLETED" }.size
            val completedAsBuyer = listings.filter { it.buyerUsername == user.username && it.escrowStatus == "COMPLETED" }.size
            val totalCompletedTrades = completedAsSeller + completedAsBuyer
            val averageRating = if (user.ratingCount > 0) user.ratingSum / user.ratingCount else 5.0f
            
            // Formula balancing rating (80 points max) and completed trades (20 points max)
            val repScore = (((averageRating / 5.0f) * 80) + (totalCompletedTrades * 5).coerceAtMost(20)).toInt().coerceIn(10, 100)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🛡️ TRADING REPUTATION SYSTEM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = FireOrange,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Compose Canvas Circular Progress Gauge
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .padding(4.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = Color.Gray.copy(alpha = 0.2f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx())
                                )
                                drawArc(
                                    color = if (repScore >= 90) EscrowGreen else if (repScore >= 75) SunburstYellow else FireOrange,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (repScore / 100f),
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx())
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$repScore%",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "SCORE",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            val (repBadge, badgeColor) = when {
                                repScore >= 95 -> "Legendary Safe Trader" to EscrowGreen
                                repScore >= 85 -> "Elite Merchant" to SunburstYellow
                                repScore >= 70 -> "Verified Member" to FireOrange
                                repScore >= 50 -> "Novice Trader" to Color.Gray
                                else -> "Suspicious Profile" to DisputeCrimson
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = badgeColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, badgeColor)
                            ) {
                                Text(
                                    text = repBadge.uppercase(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "• Trust Rating: ${String.format("%.1f", averageRating)} Stars\n" +
                                       "• Escrow Deals: $totalCompletedTrades completed\n" +
                                       "• Dispute Ratio: 0% disputes lost",
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Add review option for guest buyer on seller profile
        if (viewModel.currentUsername != user.username && !user.isAdmin) {
            item {
                Button(
                    onClick = { viewModel.currentSubScreen = "WRITE_REVIEW" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("write_review_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = "Review", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WRITE TRUST RATING / REVIEW FOR SELLER", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // PROFILE SECTION TAB SWITCHER
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sections = listOf(
                    Triple("listings", "Active IDs", Icons.Default.ShoppingCart),
                    Triple("history", "Trade History", Icons.Default.Refresh),
                    Triple("reviews", "Trust Reviews", Icons.Default.Star)
                )

                sections.forEach { (secId, title, icon) ->
                    val isSelected = selectedProfileSection == secId
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (isSelected) FireOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isSelected) FireOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedProfileSection = secId
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (isSelected) FireOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) FireOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        // TABBED LIST CONTENT RENDERING
        when (selectedProfileSection) {
            "listings" -> {
                val activeListings = listings.filter { it.sellerUsername == user.username && it.escrowStatus == "AVAILABLE" }
                if (activeListings.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "No listings",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No active listings published.",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "This user does not currently have any Free Fire IDs available for sale in active market.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(activeListings) { listing ->
                        ListingCard(listing = listing, viewModel = viewModel)
                    }
                }
            }
            "history" -> {
                val tradeHistory = listings.filter {
                    (it.sellerUsername == user.username || it.buyerUsername == user.username) &&
                    (it.escrowStatus == "COMPLETED" || it.escrowStatus == "ESCROW_PENDING" || it.escrowStatus == "DISPUTE")
                }
                if (tradeHistory.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "No trades",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No trade history records found.",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "Complete secure escrow trades to view safe transactions history here.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(tradeHistory) { listing ->
                        val isSeller = listing.sellerUsername == user.username
                        val roleLabel = if (isSeller) "SELLER" else "BUYER"
                        val roleColor = if (isSeller) FireOrange else EscrowGreen
                        val counterparty = if (isSeller) listing.buyerUsername ?: "Anonymous" else listing.sellerUsername

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectedListingId = listing.id
                                    viewModel.currentSubScreen = "LISTING_DETAIL"
                                }
                                .testTag("trade_history_card_${listing.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = roleColor.copy(alpha = 0.15f),
                                            border = BorderStroke(1.dp, roleColor)
                                        ) {
                                            Text(
                                                text = roleLabel,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = roleColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isSeller) "to @$counterparty" else "from @$counterparty",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                    Text(
                                        text = "\$${String.format("%.2f", listing.price)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = FireOrange
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = listing.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Level ${listing.accountLevel} • Rank ${listing.rank}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val (statusLabel, statusColor) = when (listing.escrowStatus) {
                                        "COMPLETED" -> "✅ Trade Completed" to EscrowGreen
                                        "ESCROW_PENDING" -> "🔒 Locked in Escrow" to SunburstYellow
                                        else -> "⚠️ Locked in Dispute" to DisputeCrimson
                                    }
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(statusColor)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = statusLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.activeChatPartner = counterparty
                                            viewModel.activeTab = "CHAT"
                                            viewModel.currentSubScreen = "CHAT_DETAIL"
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        shape = RoundedCornerShape(4.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Send,
                                                contentDescription = "Chat",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "SECURE CHAT",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "reviews" -> {
                if (reviews.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "No reviews",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No trust reviews received.",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "Complete secure escrow transactions to earn positive trust ratings!",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(reviews) { rev ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = rev.reviewerAvatar,
                                        contentDescription = "Reviewer",
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = rev.reviewerName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Row {
                                        repeat(rev.rating) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "Star",
                                                tint = SunburstYellow,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = rev.comment, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUB-SCREEN: WRITE SELLER REVIEW ---
@Composable
fun WriteReviewScreen(viewModel: FireMarketViewModel) {
    val viewedUsername = viewModel.viewedUserProfile ?: return
    var rating by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("write_review_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.currentSubScreen = "NONE" }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Write Trust Review for @$viewedUsername", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Text("Assign Rating Stars:", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { idx ->
                val starNum = idx + 1
                IconButton(onClick = { rating = starNum }) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star $starNum",
                        tint = if (starNum <= rating) SunburstYellow else Color.Gray,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Your Review Comment") },
            placeholder = { Text("e.g. Fast escrow, very trustworthy seller. Account is exactly as described!") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .testTag("review_comment_input"),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = FireOrange)
        )

        Button(
            onClick = { viewModel.submitReview(viewedUsername, rating, comment) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_review_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = EscrowGreen)
        ) {
            Text("SUBMIT REVIEW AND SCORE", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// --- TAB 5: ADMIN PANEL ---
@Composable
fun AdminTab(viewModel: FireMarketViewModel, listings: List<ListingEntity>) {
    val activeEscrows = listings.filter { it.escrowStatus == "ESCROW_PENDING" || it.escrowStatus == "DISPUTE" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_panel"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "🛡️ SECURE TRANSACTION ESCROW SYSTEM - ADMIN CONTROL PANEL",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = DisputeCrimson
            )
            Text(
                text = "As the escrow coordinator, verify account details, investigate disputes, and release or refund locked funds safely.",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        item {
            Text(
                text = "Active Escrow Deals (${activeEscrows.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (activeEscrows.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No active escrow or dispute transactions at this time.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(activeEscrows) { listing ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (listing.escrowStatus == "DISPUTE") DisputeCrimson else SunburstYellow
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Transaction ID #${listing.id}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (listing.escrowStatus == "DISPUTE") DisputeCrimson else SunburstYellow
                            ) {
                                Text(
                                    text = listing.escrowStatus,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (listing.escrowStatus == "DISPUTE") Color.White else Color.Black,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Title: ${listing.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Escrow Vault Amount: \$${listing.price}", fontSize = 12.sp, color = FireOrange, fontWeight = FontWeight.Bold)
                        Text(text = "Seller: @${listing.sellerUsername} | Buyer: @${listing.buyerUsername}", fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        // Admin Verified details review
                        Text(text = "🔒 Vault Escrow Password Record (Verifiable):", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.Gray)
                        Text(text = "Email/ID: ${listing.accountId}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Password: ${listing.accountPassword}", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                        if (listing.escrowStatus == "DISPUTE") {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.adminResolveDispute(listing.id, refundBuyer = true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_refund_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = DisputeCrimson)
                                ) {
                                    Text("REFUND BUYER", fontSize = 10.sp, color = Color.White)
                                }
                                Button(
                                    onClick = { viewModel.adminResolveDispute(listing.id, refundBuyer = false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_pay_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EscrowGreen)
                                ) {
                                    Text("PAY SELLER", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        } else {
                            // Admin can delete/ban malicious lists
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.adminDeleteListing(listing.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_ban_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = DisputeCrimson)
                            ) {
                                Text("REMOVE / BAN SUSPICIOUS ID", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
