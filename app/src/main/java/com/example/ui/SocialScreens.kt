package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.data.*
import kotlinx.coroutines.launch

enum class FBTab {
    NEWS_FEED,
    WATCH,
    GROUPS,
    MARKETPLACE,
    PROFILE,
    MESSENGER,
    NOTIFICATIONS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacebookAppContent(
    viewModel: SocialViewModel,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(FBTab.NEWS_FEED) }
    var previousTabs = remember { mutableStateListOf<FBTab>() }

    // Intercept Back button presses to return to NEWS_FEED or previous state, ensuring smooth UX
    BackHandler(enabled = activeTab != FBTab.NEWS_FEED || viewModel.activeChatPartner.value != null) {
        if (viewModel.activeChatPartner.value != null) {
            viewModel.selectActiveChatPartner(null)
        } else if (previousTabs.isNotEmpty()) {
            activeTab = previousTabs.removeAt(previousTabs.size - 1)
        } else {
            activeTab = FBTab.NEWS_FEED
        }
    }

    // Dynamic state collection
    val profile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val newsFeed by viewModel.newsFeed.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val marketplaceItems by viewModel.searchedMarketplaceItems.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val pages by viewModel.pages.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val chatPartner by viewModel.activeChatPartner.collectAsStateWithLifecycle()
    val chatConversationsState by viewModel.chatConversations.collectAsStateWithLifecycle()

    // Dialog state controllers
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showSellProductDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showCreatePageDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var selectedPostForComments by remember { mutableStateOf<Post?>(null) }
    var selectedStoryForViewer by remember { mutableStateOf<Story?>(null) }

    // Navigation trigger helper supporting back stack
    fun navigateTo(tab: FBTab) {
        if (activeTab != tab) {
            previousTabs.add(activeTab)
            activeTab = tab
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (chatPartner == null) {
                TopAppBar(
                    navigationIcon = {
                        Text(
                            text = "facebook",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Normal,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    },
                    title = {},
                    actions = {
                        val isDark = isSystemInDarkTheme()
                        val backdropColor = if (isDark) Color(0xFF3A3B3C) else Color(0xFFE4E6EB)
                        
                        // Search Market Trigger
                        IconButton(
                            onClick = { navigateTo(FBTab.MARKETPLACE) },
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(backdropColor)
                                .testTag("action_search")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Products",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Notifications Tracker Icon with dynamic Badge
                        val unreadNotifs = notifications.count { !it.isRead }
                        Box(modifier = Modifier.wrapContentSize()) {
                            IconButton(
                                onClick = { navigateTo(FBTab.NOTIFICATIONS) },
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(backdropColor)
                                    .testTag("action_notifications")
                            ) {
                                Icon(
                                    imageVector = if (activeTab == FBTab.NOTIFICATIONS) Icons.Default.Notifications else Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (unreadNotifs > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 0.dp, end = 4.dp)
                                ) {
                                    Text(text = "$unreadNotifs", fontSize = 9.sp)
                                }
                            }
                        }

                        // Messenger Trigger Icon
                        IconButton(
                            onClick = { navigateTo(FBTab.MESSENGER) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(backdropColor)
                                .testTag("action_messenger")
                        ) {
                            Icon(
                                imageVector = if (activeTab == FBTab.MESSENGER) Icons.Default.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Messenger",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (chatPartner == null) {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    tonalElevation = 8.dp
                ) {
                    val tabsList = listOf(
                        Triple(FBTab.NEWS_FEED, Icons.Default.Home, Icons.Outlined.Home),
                        Triple(FBTab.WATCH, Icons.Default.OndemandVideo, Icons.Outlined.OndemandVideo),
                        Triple(FBTab.GROUPS, Icons.Default.Group, Icons.Outlined.Group),
                        Triple(FBTab.MARKETPLACE, Icons.Default.Storefront, Icons.Outlined.Storefront),
                        Triple(FBTab.PROFILE, Icons.Default.AccountCircle, Icons.Outlined.AccountCircle)
                    )

                    tabsList.forEach { (tab, filledIcon, outlinedIcon) ->
                        val isSelected = activeTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { navigateTo(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) filledIcon else outlinedIcon,
                                    contentDescription = tab.name
                                )
                            },
                            label = {
                                Text(
                                    text = when(tab) {
                                        FBTab.NEWS_FEED -> "Feed"
                                        FBTab.WATCH -> "Watch"
                                        FBTab.GROUPS -> "Groups"
                                        FBTab.MARKETPLACE -> "Market"
                                        FBTab.PROFILE -> "Profile"
                                        else -> tab.name
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen Routing Engine
            when (activeTab) {
                FBTab.NEWS_FEED -> NewsFeedScreen(
                    newsFeed = newsFeed,
                    stories = stories,
                    profile = profile,
                    onPostClick = { showCreatePostDialog = true },
                    onLikeToggle = { viewModel.togglePostLike(it.postId) },
                    onCommentClick = { selectedPostForComments = it },
                    onStoryClick = { selectedStoryForViewer = it },
                    onCreateStoryClick = {
                        // Quick-generate a story for Arif Hasan
                        viewModel.createStory(
                            imageUrl = null,
                            content = "সবাই কেমন আছেন? নতুন এই ফেসবুক ক্লোন অ্যাপটি বানালাম! 📱💻🚀 #CodeArt",
                            backgroundColor = 0xFF1877F2.toInt()
                        )
                    }
                )
                FBTab.WATCH -> VideoWatchScreen(
                    posts = newsFeed.filter { !it.videoUrl.isNullOrBlank() },
                    onLikeToggle = { viewModel.togglePostLike(it.postId) },
                    onCommentClick = { selectedPostForComments = it }
                )
                FBTab.GROUPS -> GroupsDirectoryScreen(
                    groups = groups,
                    groupPosts = newsFeed.filter { it.groupId != null },
                    onToggleJoin = { viewModel.toggleGroupJoinState(it.groupId) },
                    onCreateGroupClick = { showCreateGroupDialog = true },
                    onLikeToggle = { viewModel.togglePostLike(it.postId) },
                    onCommentClick = { selectedPostForComments = it }
                )
                FBTab.MARKETPLACE -> MarketplaceHubScreen(
                    items = marketplaceItems,
                    searchQuery = viewModel.marketQuery.collectAsStateWithLifecycle().value,
                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                    onSellClick = { showSellProductDialog = true },
                    onBuyClick = { sellerName ->
                        viewModel.selectActiveChatPartner(sellerName)
                        navigateTo(FBTab.MESSENGER)
                    }
                )
                FBTab.PROFILE -> ProfileScreen(
                    profile = profile,
                    posts = newsFeed.filter { it.userId == 1 },
                    onEditProfileClick = { showEditProfileDialog = true },
                    onLikeToggle = { viewModel.togglePostLike(it.postId) },
                    onCommentClick = { selectedPostForComments = it },
                    onCreatePageClick = { showCreatePageDialog = true },
                    pages = pages,
                    onPageLikeToggle = { viewModel.togglePageLikeState(it.pageId) }
                )
                FBTab.MESSENGER -> MessengerInboxScreen(
                    viewModel = viewModel,
                    chatConversations = chatConversationsState,
                    chatPartner = chatPartner,
                    activeChatMessages = viewModel.activeChatMessages.collectAsStateWithLifecycle().value,
                    onBackClick = { viewModel.selectActiveChatPartner(null) }
                )
                FBTab.NOTIFICATIONS -> NotificationsScreen(
                    notifications = notifications,
                    onNotificationClick = {
                        viewModel.markNotificationRead(it.notificationId)
                    }
                )
            }

            // Dialogue: Write Post Overlay
            if (showCreatePostDialog) {
                CreatePostDialog(
                    onDismiss = { showCreatePostDialog = false },
                    onPublish = { text, url, isVideo, targetGroup ->
                        viewModel.createNewPost(
                            content = text,
                            imageUrl = if (!isVideo) url else null,
                            videoUrl = if (isVideo) url else null,
                            groupId = targetGroup
                        )
                        showCreatePostDialog = false
                    },
                    availableGroups = groups.filter { it.isJoined }
                )
            }

            // Dialogue: Sell Item Overlay
            if (showSellProductDialog) {
                SellProductDialog(
                    onDismiss = { showSellProductDialog = false },
                    onPublish = { title, price, category, location, desc, img ->
                        viewModel.listItemForSale(title, price, category, location, desc, img)
                        showSellProductDialog = false
                    }
                )
            }

            // Dialogue: Create Group Overlay
            if (showCreateGroupDialog) {
                CreateGroupDialog(
                    onDismiss = { showCreateGroupDialog = false },
                    onPublish = { name, desc, cover ->
                        viewModel.createNewGroup(name, desc, cover)
                        showCreateGroupDialog = false
                    }
                )
            }

            // Dialogue: Create Page Overlay
            if (showCreatePageDialog) {
                CreatePageDialog(
                    onDismiss = { showCreatePageDialog = false },
                    onPublish = { name, cat, cover ->
                        viewModel.createNewPage(name, cat, cover)
                        showCreatePageDialog = false
                    }
                )
            }

            // Dialogue: Edit Profile Overlay
            if (showEditProfileDialog) {
                profile?.let { userPr ->
                    EditProfileDialog(
                        profile = userPr,
                        onDismiss = { showEditProfileDialog = false },
                        onSave = { name, bio, avatar, cover ->
                            viewModel.updateProfileInfo(name, bio, avatar, cover)
                            showEditProfileDialog = false
                        }
                    )
                }
            }

            // Dynamic Slide-up Sheet: Post Comments
            selectedPostForComments?.let { post ->
                val commentList by viewModel.getPostComments(post.postId).collectAsStateWithLifecycle(initialValue = emptyList())
                CommentSheet(
                    post = post,
                    comments = commentList,
                    onDismiss = { selectedPostForComments = null },
                    onSendComment = { text ->
                        viewModel.addCommentToPost(post.postId, text)
                    }
                )
            }

            // Overlay: Full Screen Story Viewer
            selectedStoryForViewer?.let { story ->
                StoryViewerModal(
                    story = story,
                    onDismiss = { selectedStoryForViewer = null }
                )
            }
        }
    }
}

// ============================================================
// 1. NEWS FEED MODULE & STORIES
// ============================================================

@Composable
fun NewsFeedScreen(
    newsFeed: List<Post>,
    stories: List<Story>,
    profile: UserProfile?,
    onPostClick: () -> Unit,
    onLikeToggle: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onStoryClick: (Story) -> Unit,
    onCreateStoryClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // "What's on your mind" Box
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LetterAvatar(
                            name = profile?.name ?: "Arif Hasan",
                            imageUrl = profile?.profilePicUrl,
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .clickable { onPostClick() }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "What's on your mind, ${profile?.name?.split(" ")?.firstOrNull() ?: "Arif"}?",
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionItem(imageVector = Icons.Default.VideoCall, label = "Live Video", color = Color(0xFFF02849), onClick = onPostClick)
                        QuickActionItem(imageVector = Icons.Default.PhotoLibrary, label = "Photo/Video", color = Color(0xFF45BD62), onClick = onPostClick)
                        QuickActionItem(imageVector = Icons.Default.EmojiEmotions, label = "Feeling/Activity", color = Color(0xFFF7B125), onClick = onPostClick)
                    }
                }
            }
        }

        // Horizontal Story Tray
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        text = "Stories",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp)
                    )
                    
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Create Story Card for User
                        item {
                            Card(
                                modifier = Modifier
                                    .size(110.dp, 175.dp)
                                    .clickable { onCreateStoryClick() }
                                    .testTag("create_story_card"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (profile != null) {
                                        AsyncImage(
                                            model = profile.profilePicUrl,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(115.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(modifier = Modifier.fillMaxWidth().height(115.dp).background(Color(0xFF1877F2)))
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .height(60.dp)
                                            .background(MaterialTheme.colorScheme.surface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Create\nStory",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 14.sp,
                                            modifier = Modifier.padding(top = 12.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .offset(y = 100.dp)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1877F2))
                                            .border(2.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Active Stories
                        items(stories) { story ->
                            Card(
                                modifier = Modifier
                                    .size(110.dp, 175.dp)
                                    .clickable { onStoryClick(story) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (!story.imageUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = story.imageUrl,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(story.backgroundColor))
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = story.content ?: "",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                textAlign = TextAlign.Center,
                                                maxLines = 5,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    // Gradient Cover overlay to read names
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Black.copy(alpha = 0.4f),
                                                        Color.Transparent,
                                                        Color.Black.copy(alpha = 0.6f)
                                                    )
                                                )
                                            )
                                    )

                                    // Avatar circle of publisher at Top Left
                                    LetterAvatar(
                                        name = story.authorName,
                                        imageUrl = story.authorAvatar,
                                        size = 28.dp,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .align(Alignment.TopStart)
                                            .border(2.dp, Color(0xFF1877F2), CircleShape)
                                    )

                                    // Name text at bottom
                                    Text(
                                        text = story.authorName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .align(Alignment.BottomStart)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Services & Mini-Apps Section (China-inspired Super-App Layout)
        item {
            ServicesMiniAppsSection()
        }

        // Posts list
        items(newsFeed) { post ->
            PostCard(
                post = post,
                onLikeToggle = { onLikeToggle(post) },
                onCommentClick = { onCommentClick(post) }
            )
        }
    }
}

@Composable
fun ServicesMiniAppsSection() {
    val isDark = isSystemInDarkTheme()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SERVICES & MINI-APPS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFFB0B3B8) else Color(0xFF65676B)
                )
                Text(
                    text = "See All",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color(0xFF1877F2),
                    modifier = Modifier.clickable { /* Tab click simulation */ }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val serviceItems = listOf(
                    ServiceItemInfo("Pay", "💳", Color(0xFFE8F0FE), Color(0xFF1877F2)),
                    ServiceItemInfo("Food", "🍱", Color(0xFFE6F4EA), Color(0xFF137333)),
                    ServiceItemInfo("Ride", "🚕", Color(0xFFFEF7E0), Color(0xFFB06000)),
                    ServiceItemInfo("Play", "🕹️", Color(0xFFF3E8FD), Color(0xFF8AB4F8))
                )
                serviceItems.forEach { svc ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { /* Simulates service launch */ }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isDark) svc.bgColor.copy(alpha = 0.15f) else svc.bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = svc.emoji, fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = svc.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

data class ServiceItemInfo(
    val name: String,
    val emoji: String,
    val bgColor: Color,
    val accentColor: Color
)

@Composable
fun QuickActionItem(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = imageVector, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.secondary)
    }
}

// Reusable Feed Post Card
@Composable
fun PostCard(
    post: Post,
    onLikeToggle: () -> Unit,
    onCommentClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Post Author Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LetterAvatar(name = post.authorName, imageUrl = post.authorAvatar, size = 42.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = post.authorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format("%.1fm ago", (System.currentTimeMillis() - post.timestamp) / 60000.0),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                    }
                }
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.MoreHoriz, contentDescription = "Options")
                }
            }

            // Post Content Text
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = post.content,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Dynamic Image or Interactive Video Player attachment
            if (!post.imageUrl.isNullOrBlank() || !post.videoUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                if (!post.videoUrl.isNullOrBlank()) {
                    VideoPlayerPlaceholder(
                        videoTitle = "Watch: ${post.authorName}'s Share",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                } else if (!post.imageUrl.isNullOrBlank()) {
                    ImagePlaceholder(
                        seedText = post.authorName,
                        imageUrl = post.imageUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                }
            }

            // Feed Metrics (likes count, comments count)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1877F2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.ThumbUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "${post.likesCount}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
                Text(text = "${post.commentsCount} comments • 4 shares", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.surfaceVariant)

            // Interactive Post Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Like Button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onLikeToggle() }
                        .padding(vertical = 8.dp)
                        .testTag("post_like_button_${post.postId}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (post.isLikedByCurrentUser) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Like",
                        tint = if (post.isLikedByCurrentUser) Color(0xFF1877F2) else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Like",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (post.isLikedByCurrentUser) Color(0xFF1877F2) else MaterialTheme.colorScheme.secondary
                    )
                }

                // Comment Button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCommentClick() }
                        .padding(vertical = 8.dp)
                        .testTag("post_comment_button_${post.postId}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Outlined.Comment, contentDescription = "Comment", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Comment", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                }

                // Share Button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Outlined.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Share", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

// ============================================================
// 2. WATCH (VIDEO FEED) MODULE
// ============================================================

@Composable
fun VideoWatchScreen(
    posts: List<Post>,
    onLikeToggle: (Post) -> Unit,
    onCommentClick: (Post) -> Unit
) {
    if (posts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Default.OndemandVideo, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No videos currently listed in feed.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            items(posts) { post ->
                PostCard(
                    post = post,
                    onLikeToggle = { onLikeToggle(post) },
                    onCommentClick = { onCommentClick(post) }
                )
            }
        }
    }
}

// ============================================================
// 3. GROUPS & DIRECTORY Screen
// ============================================================

@Composable
fun GroupsDirectoryScreen(
    groups: List<SocialGroup>,
    groupPosts: List<Post>,
    onToggleJoin: (SocialGroup) -> Unit,
    onCreateGroupClick: () -> Unit,
    onLikeToggle: (Post) -> Unit,
    onCommentClick: (Post) -> Unit
) {
    var selectedGroupTab by remember { mutableStateOf(0) } // 0 = Discover, 1 = My Groups Feed

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TabRow(selectedTabIndex = selectedGroupTab) {
            Tab(selected = selectedGroupTab == 0, onClick = { selectedGroupTab = 0 }) {
                Box(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text("Discover Groups", fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedGroupTab == 1, onClick = { selectedGroupTab = 1 }) {
                Box(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text("Joined Feed", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (selectedGroupTab == 0) {
            // Discovery Hub for Groups
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = { onCreateGroupClick() },
                        modifier = Modifier.fillMaxWidth().testTag("create_group_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Create New Facebook Group", fontWeight = FontWeight.Bold)
                    }
                }

                items(groups) { group ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column {
                            ImagePlaceholder(
                                seedText = group.name,
                                imageUrl = group.coverUrl,
                                modifier = Modifier.fillMaxWidth().height(130.dp)
                            )
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(text = group.name, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(text = "${group.memberCount} members • Live Community", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = group.description, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = { onToggleJoin(group) },
                                    modifier = Modifier.fillMaxWidth().testTag("group_join_toggle_${group.groupId}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (group.isJoined) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF1877F2),
                                        contentColor = if (group.isJoined) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                                    )
                                ) {
                                    Text(text = if (group.isJoined) "✓ Joined" else "Join Group", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Filtered Joint Feedposts
            if (groupPosts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Icon(imageVector = Icons.Default.Group, contentDescription = null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No posts in joined groups yet. Join a group and create posts!", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    items(groupPosts) { post ->
                        PostCard(
                            post = post,
                            onLikeToggle = { onLikeToggle(post) },
                            onCommentClick = { onCommentClick(post) }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// 4. MARKETPLACE MODULE
// ============================================================

@Composable
fun MarketplaceHubScreen(
    items: List<MarketplaceItem>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSellClick: () -> Unit,
    onBuyClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Search bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth().testTag("market_search_input"),
                    placeholder = { Text("Search products (categories, title)") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSellClick() },
                        modifier = Modifier.weight(1f).testTag("market_sell_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2))
                    ) {
                        Icon(imageVector = Icons.Default.Sell, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sell an Item", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.weight(1.0f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                    ) {
                        Text("Clear Filter")
                    }
                }
            }
        }

        // Active Product listings grid
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(imageVector = Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No listings matched your query in Marketplace.", color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("market_item_card_${item.itemId}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column {
                            ImagePlaceholder(
                                seedText = item.title,
                                imageUrl = item.imageUrl,
                                modifier = Modifier.fillMaxWidth().height(120.dp)
                            )
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "৳ ${String.format("%,.0f", item.price)}", fontWeight = FontWeight.Black, color = Color(0xFF1877F2), fontSize = 16.sp)
                                Text(text = item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = item.location, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 1)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onBuyClick(item.sellerName) },
                                    modifier = Modifier.fillMaxWidth().height(36.dp).testTag("buy_product_button_${item.itemId}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF31A24C)),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Message Seller", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 5. PROFILE SCREEN
// ============================================================

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    posts: List<Post>,
    onEditProfileClick: () -> Unit,
    onLikeToggle: (Post) -> Unit,
    onCommentClick: (Post) -> Unit,
    onCreatePageClick: () -> Unit,
    pages: List<SocialPage>,
    onPageLikeToggle: (SocialPage) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Cover Photo & Details header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // Cover Image
                ImagePlaceholder(
                    seedText = "${profile?.name} Cover",
                    imageUrl = profile?.coverPicUrl,
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                )

                // Large Overlapping profile avatar
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, bottom = 10.dp)
                ) {
                    LetterAvatar(
                        name = profile?.name ?: "Arif Hasan",
                        imageUrl = profile?.profilePicUrl,
                        size = 110.dp,
                        modifier = Modifier.border(4.dp, Color.White, CircleShape)
                    )
                }

                // Edit Profile Floating trigger
                IconButton(
                    onClick = onEditProfileClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 45.dp)
                        .testTag("edit_profile_trigger"),
                    colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile")
                }
            }
        }

        // Profile Bio details
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = profile?.name ?: "Arif Hasan",
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                    Text(
                        text = "@${profile?.username ?: "arif.hasan"}",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = profile?.bio ?: "No bio defined yet.",
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${profile?.friendsCount ?: 1420} Friends",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onEditProfileClick,
                            modifier = Modifier.weight(1f).testTag("profile_edit_actions_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2))
                        ) {
                            Text("Edit Profile Properties")
                        }
                    }
                }
            }
        }

        // My Pages section
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("My Pages / Created Pages", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        IconButton(onClick = onCreatePageClick, modifier = Modifier.testTag("create_page_button")) {
                            Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Create Page", tint = Color(0xFF1877F2))
                        }
                    }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(pages) { page ->
                            Card(
                                modifier = Modifier.width(170.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column {
                                    ImagePlaceholder(
                                        seedText = page.name,
                                        imageUrl = page.coverUrl,
                                        modifier = Modifier.fillMaxWidth().height(70.dp)
                                    )
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(text = page.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(text = page.category, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = { onPageLikeToggle(page) },
                                            modifier = Modifier.fillMaxWidth().height(28.dp).testTag("page_like_toggle_${page.pageId}"),
                                            contentPadding = PaddingValues(0.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = if (page.isLiked) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF1877F2))
                                        ) {
                                            Text(text = if (page.isLiked) "Liked" else "Like Page", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section label: My Posts
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "My Posts", fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        }

        // Localized User Created Feed Posts
        if (posts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No personal status posts written yet.", color = MaterialTheme.colorScheme.secondary)
                }
            }
        } else {
            items(posts) { post ->
                PostCard(
                    post = post,
                    onLikeToggle = { onLikeToggle(post) },
                    onCommentClick = { onCommentClick(post) }
                )
            }
        }
    }
}

// ============================================================
// 6. MESSENGER CHAT SCREEN MODULE
// ============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerInboxScreen(
    viewModel: SocialViewModel,
    chatConversations: List<ChatPartner>,
    chatPartner: String?,
    activeChatMessages: List<ChatMessage>,
    onBackClick: () -> Unit
) {
    if (chatPartner == null) {
        // Conversation List (Inbox)
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (chatConversations.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Messenger conversations started yet.", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        Text(
                            text = "Chats Active",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    items(chatConversations) { partner ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectActiveChatPartner(partner.name) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("chat_partner_row_${partner.name.replace(" ", "_")}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LetterAvatar(name = partner.name, imageUrl = partner.avatarUrl, size = 50.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = partner.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = partner.lastMessage,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Detailed Two-Way Chat Panel with dynamic input
        var chatInputText by remember { mutableStateOf("") }
        val scrollState = rememberScrollState()

        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            // Chat Header
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("chat_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back to Inbox")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LetterAvatar(name = chatPartner, imageUrl = viewModel.getMockAvatarForName(chatPartner), size = 36.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = chatPartner, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(imageVector = Icons.Default.Phone, contentDescription = null) }
                    IconButton(onClick = {}) { Icon(imageVector = Icons.Default.VideoCall, contentDescription = null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )

            // Chat Messages stream
            Box(modifier = Modifier.weight(1f).padding(10.dp)) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(activeChatMessages) { msg ->
                        val isCurrentUser = msg.senderName == "Arif Hasan"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start
                        ) {
                            if (!isCurrentUser) {
                                LetterAvatar(name = msg.senderName, imageUrl = viewModel.getMockAvatarForName(msg.senderName), size = 28.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentUser) Color(0xFF1877F2) else MaterialTheme.colorScheme.surface,
                                    contentColor = if (isCurrentUser) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.widthIn(max = 260.dp)
                            ) {
                                Text(text = msg.messageText, modifier = Modifier.padding(10.dp), fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // Chat Input Row
            Card(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {}) { Icon(imageVector = Icons.Default.AddCircle, contentDescription = null, tint = Color(0xFF1877F2)) }
                    IconButton(onClick = {}) { Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF1877F2)) }

                    OutlinedTextField(
                        value = chatInputText,
                        onValueChange = { chatInputText = it },
                        modifier = Modifier.weight(1f).testTag("messenger_text_input"),
                        placeholder = { Text("Type an interactive message...") },
                        maxLines = 3,
                        singleLine = false,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (chatInputText.isNotBlank()) {
                                viewModel.sendChatMessage(chatPartner, chatInputText)
                                chatInputText = ""
                            }
                        }),
                        shape = RoundedCornerShape(24.dp)
                    )

                    IconButton(
                        onClick = {
                            if (chatInputText.isNotBlank()) {
                                viewModel.sendChatMessage(chatPartner, chatInputText)
                                chatInputText = ""
                            }
                        },
                        modifier = Modifier.testTag("messenger_send_button")
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF1877F2))
                    }
                }
            }
        }
    }
}

// ============================================================
// 7. NOTIFICATIONS SCREEN MODULE
// ============================================================

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onNotificationClick: (NotificationItem) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your notification list is empty.", color = MaterialTheme.colorScheme.secondary)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Text(
                        text = "Notifications List",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                items(notifications) { notif ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (notif.isRead) Color.Transparent else Color(0xFF1877F2).copy(alpha = 0.08f))
                            .clickable { onNotificationClick(notif) }
                            .padding(14.dp)
                            .testTag("notification_item_${notif.notificationId}"),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (notif.title.contains("Message")) Color(0xFF31A24C) else Color(0xFF1877F2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (notif.title.contains("Message")) Icons.Default.Chat else Icons.Default.ThumbUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = notif.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = notif.content, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format("%.0f seconds ago", (System.currentTimeMillis() - notif.timestamp) / 1000.0),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// POPUPS / DIALOG MODALS IMPLEMENTATION
// ============================================================

@Composable
fun CreatePostDialog(
    onDismiss: () -> Unit,
    onPublish: (text: String, mediaUrl: String, isVideo: Boolean, groupId: Int?) -> Unit,
    availableGroups: List<SocialGroup>
) {
    var text by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var isVideoType by remember { mutableStateOf(false) }
    var selectedGroupIdx by remember { mutableStateOf(-1) } // -1 is Public Feed

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Status Post", fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("What's on your mind?") },
                    modifier = Modifier.fillMaxWidth().testTag("post_content_input"),
                    minLines = 3
                )

                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text("Direct Link URL for Image/Video (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isVideoType, onCheckedChange = { isVideoType = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload as Video clip attachment")
                }

                // Choose Destination: Public feed or chosen group
                Text("Select publishing destination:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedGroupIdx == -1) Color(0xFF1877F2).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { selectedGroupIdx = -1 }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Public, contentDescription = null, tint = Color(0xFF1877F2))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Publish to Public Feed")
                }

                availableGroups.forEachIndexed { idx, group ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedGroupIdx == idx) Color(0xFF1877F2).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedGroupIdx = idx }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Group, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Post inside group: ${group.name}")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targetGroupId = if (selectedGroupIdx >= 0) availableGroups[selectedGroupIdx].groupId else null
                    onPublish(text, mediaUrl, isVideoType, targetGroupId)
                },
                modifier = Modifier.testTag("publish_post_confirm")
            ) {
                Text("Publish Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SellProductDialog(
    onDismiss: () -> Unit,
    onPublish: (title: String, price: Double, category: String, location: String, description: String, image: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electronics") }
    var location by remember { mutableStateOf("Dhaka") }
    var desc by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("List item in Marketplace", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Listing title") }, modifier = Modifier.fillMaxWidth().testTag("sell_title_input"))
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price in BDT (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("sell_price_input")
                )
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (e.g. Electronics, Sports)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location City") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Full specifications/details") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Listing Image URL link") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    onPublish(title, price, category, location, desc, imageUrl.ifBlank { null })
                },
                modifier = Modifier.testTag("sell_item_confirm")
            ) {
                Text("Post Listing")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    )
}

@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onPublish: (name: String, desc: String, coverImage: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var coverUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Facebook Group", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Group Name") }, modifier = Modifier.fillMaxWidth().testTag("group_name_input"))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Mission & Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coverUrl, onValueChange = { coverUrl = it }, label = { Text("Cover Photo Banner URL") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(name, desc, coverUrl) },
                modifier = Modifier.testTag("create_group_confirm")
            ) {
                Text("Form Group")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreatePageDialog(
    onDismiss: () -> Unit,
    onPublish: (name: String, category: String, coverImage: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var coverUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Form Business/Artist Page", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Page Display Name") }, modifier = Modifier.fillMaxWidth().testTag("page_name_input"))
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category Class (e.g. Creator, Blog)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coverUrl, onValueChange = { coverUrl = it }, label = { Text("Page Banner Photo URL") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(name, category, coverUrl) },
                modifier = Modifier.testTag("create_page_confirm")
            ) {
                Text("Create Page")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    )
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, bio: String, avatar: String, cover: String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var bio by remember { mutableStateOf(profile.bio) }
    var avatar by remember { mutableStateOf(profile.profilePicUrl) }
    var cover by remember { mutableStateOf(profile.coverPicUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Personal Information", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Enter Public Display Name") }, modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input"))
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Short Bio Greeting") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = avatar, onValueChange = { avatar = it }, label = { Text("Profile Pic direct photo link") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cover, onValueChange = { cover = it }, label = { Text("Cover photo image link") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, bio, avatar, cover) },
                modifier = Modifier.testTag("edit_profile_confirm_button")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// Comments sliding container modal (replaces BottomSheet to prevent library version crashes)
@Composable
fun CommentSheet(
    post: Post,
    comments: List<Comment>,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Comments (${post.commentsCount})", fontWeight = FontWeight.Black, fontSize = 16.sp)
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().height(400.dp)) {
                // Comments lists
                Box(modifier = Modifier.weight(1f)) {
                    if (comments.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "Be the first to express opinion under post! ✍️", color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(comments) { comment ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    LetterAvatar(name = comment.authorName, imageUrl = comment.authorAvatar, size = 32.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(text = comment.authorName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(text = comment.content, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Input bar
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Write local comment...") },
                    modifier = Modifier.fillMaxWidth().testTag("add_comment_input_box"),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (textInput.isNotBlank()) {
                                    onSendComment(textInput)
                                    textInput = ""
                                }
                            },
                            modifier = Modifier.testTag("send_comment_trigger")
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Publish Comment", tint = Color(0xFF1877F2))
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}

// Immersive Story fullscreen container
@Composable
fun StoryViewerModal(
    story: Story,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {},
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                if (!story.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = story.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(story.backgroundColor))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = story.content ?: "",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Overlay details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LetterAvatar(name = story.authorName, imageUrl = story.authorAvatar, size = 36.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = story.authorName, color = Color.White, fontWeight = FontWeight.Bold)
                }

                // Dismiss button top-right
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Story", tint = Color.White)
                }
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}
