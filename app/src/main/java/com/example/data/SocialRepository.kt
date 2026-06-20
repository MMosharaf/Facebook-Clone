package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.random.Random

class SocialRepository(private val dao: SocialDao) {

    // Profiles
    val currentUserProfile: Flow<UserProfile?> = dao.getProfileFlow(1)

    suspend fun getProfileDirect(): UserProfile? = dao.getProfileDirect(1)

    suspend fun updateProfile(profile: UserProfile) {
        dao.insertProfile(profile)
    }

    // Feed / Posts
    val newsFeed: Flow<List<Post>> = dao.getNewsFeedFlow()

    fun getGroupPosts(groupId: Int): Flow<List<Post>> = dao.getGroupPostsFlow(groupId)

    fun getPagePosts(pageId: Int): Flow<List<Post>> = dao.getPagePostsFlow(pageId)

    fun getUserPosts(userId: Int): Flow<List<Post>> = dao.getUserPostsFlow(userId)

    suspend fun createPost(
        content: String,
        imageUrl: String? = null,
        videoUrl: String? = null,
        groupId: Int? = null,
        pageId: Int? = null
    ) {
        val user = dao.getProfileDirect(1)
        val name = user?.name ?: "Arif Hasan"
        val avatar = user?.profilePicUrl ?: "A"
        val userIdVal = user?.userId ?: 1

        val newPost = Post(
            userId = userIdVal,
            authorName = name,
            authorAvatar = avatar,
            content = content,
            imageUrl = imageUrl,
            videoUrl = videoUrl,
            likesCount = 0,
            commentsCount = 0,
            timestamp = System.currentTimeMillis(),
            isLikedByCurrentUser = false,
            groupId = groupId,
            pageId = pageId
        )
        dao.insertPost(newPost)
    }

    suspend fun toggleLike(postId: Int) {
        val post = dao.getPostById(postId) ?: return
        val isCurrentlyLiked = post.isLikedByCurrentUser
        val newLikesCount = if (isCurrentlyLiked) post.likesCount - 1 else post.likesCount + 1
        val updatedPost = post.copy(
            isLikedByCurrentUser = !isCurrentlyLiked,
            likesCount = maxOf(0, newLikesCount)
        )
        dao.updatePost(updatedPost)

        // Generate a positive notification if they are liking someone else's post
        if (!isCurrentlyLiked && post.userId != 1) {
            dao.insertNotification(
                NotificationItem(
                    title = "Post Liked",
                    content = "You liked ${post.authorName}'s post.",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // Comments
    fun getComments(postId: Int): Flow<List<Comment>> = dao.getCommentsForPostFlow(postId)

    suspend fun addComment(postId: Int, content: String) {
        val user = dao.getProfileDirect(1)
        val name = user?.name ?: "Arif Hasan"
        val avatar = user?.profilePicUrl ?: "A"

        val comment = Comment(
            postId = postId,
            authorName = name,
            authorAvatar = avatar,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        dao.insertComment(comment)

        // Increment comment count on the post
        val post = dao.getPostById(postId)
        if (post != null) {
            dao.updatePost(post.copy(commentsCount = post.commentsCount + 1))
        }
    }

    // Stories
    val stories: Flow<List<Story>> = dao.getStoriesFlow()

    suspend fun addStory(imageUrl: String?, content: String?, backgroundColor: Int) {
        val user = dao.getProfileDirect(1)
        val name = user?.name ?: "Arif Hasan"
        val avatar = user?.profilePicUrl ?: "A"

        val story = Story(
            authorName = name,
            authorAvatar = avatar,
            imageUrl = imageUrl,
            content = content,
            backgroundColor = backgroundColor,
            timestamp = System.currentTimeMillis()
        )
        dao.insertStory(story)
    }

    // Marketplace
    val marketplaceItems: Flow<List<MarketplaceItem>> = dao.getMarketplaceFlow()

    fun searchMarketplace(query: String): Flow<List<MarketplaceItem>> {
        return if (query.isEmpty()) {
            dao.getMarketplaceFlow()
        } else {
            dao.searchMarketplaceFlow("%$query%")
        }
    }

    suspend fun addMarketplaceItem(
        title: String,
        price: Double,
        category: String,
        location: String,
        description: String,
        imageUrl: String?
    ) {
        val user = dao.getProfileDirect(1)
        val name = user?.name ?: "Arif Hasan"

        val item = MarketplaceItem(
            title = title,
            price = price,
            category = category,
            location = location,
            description = description,
            imageUrl = imageUrl,
            sellerName = name,
            sellerPhone = "01712-345678",
            timestamp = System.currentTimeMillis()
        )
        dao.insertMarketplaceItem(item)
    }

    // Groups
    val groups: Flow<List<SocialGroup>> = dao.getGroupsFlow()

    suspend fun toggleGroupJoin(groupId: Int) {
        val group = dao.getGroupById(groupId) ?: return
        val currentJoined = group.isJoined
        val newMemberCount = if (currentJoined) group.memberCount - 1 else group.memberCount + 1
        dao.updateGroup(
            group.copy(
                isJoined = !currentJoined,
                memberCount = maxOf(0, newMemberCount)
            )
        )
    }

    suspend fun createGroup(name: String, description: String, coverUrl: String) {
        val group = SocialGroup(
            name = name,
            description = description,
            coverUrl = coverUrl,
            memberCount = 1,
            isJoined = true
        )
        dao.insertGroup(group)
    }

    // Pages
    val pages: Flow<List<SocialPage>> = dao.getPagesFlow()

    suspend fun togglePageLike(pageId: Int) {
        val page = dao.getPageById(pageId) ?: return
        val currentLiked = page.isLiked
        val newLikesCount = if (currentLiked) page.likesCount - 1 else page.likesCount + 1
        dao.updatePage(
            page.copy(
                isLiked = !currentLiked,
                likesCount = maxOf(0, newLikesCount)
            )
        )
    }

    suspend fun createPage(name: String, category: String, coverUrl: String) {
        val page = SocialPage(
            name = name,
            category = category,
            coverUrl = coverUrl,
            likesCount = 1,
            isLiked = true
        )
        dao.insertPage(page)
    }

    // Chat / Messenger
    fun getMessagesWithPartner(partnerName: String): Flow<List<ChatMessage>> {
        return dao.getMessagesWithPartnerFlow("Arif Hasan", partnerName)
    }

    val allChatMessages: Flow<List<ChatMessage>> = dao.getAllMessagesFlow()

    suspend fun sendMessage(recipientName: String, text: String) {
        val user = dao.getProfileDirect(1)
        val name = user?.name ?: "Arif Hasan"

        val msg = ChatMessage(
            senderName = name,
            recipientName = recipientName,
            messageText = text,
            timestamp = System.currentTimeMillis()
        )
        dao.insertMessage(msg)

        // Mock automated response from the friend after 1 second for higher realism
        delayResponse(recipientName, text)
    }

    private suspend fun delayResponse(partnerName: String, userText: String) {
        // Run as automated friend's replies
        val triggerAutoReply = true
        if (triggerAutoReply) {
            val responseText = when {
                userText.contains("হ্যালো", ignoreCase = true) || userText.contains("hi", ignoreCase = true) -> "হ্যালো Arif! কেমন আছেন? অনেক দিন পর যোগাযোগ হলো।"
                userText.contains("কেমন", ignoreCase = true) || userText.contains("how", ignoreCase = true) -> "আমি ভালো আছি! আপনি কেমন আছেন? আপনার নতুন প্রজেক্টের কাজ কেমন চলছে?"
                userText.contains("কাজ", ignoreCase = true) || userText.contains("work", ignoreCase = true) -> "দারুণ! জেনে খুব ভালো লাগলো।"
                else -> "${partnerName} typing... \nআমি আপনার কথা বার্তা বুঝতে পেরেছি। চলো আমরা কালকে দেখা করে এটা নিয়ে বিস্তারিত কথা বলি!"
            }
            dao.insertMessage(
                ChatMessage(
                    senderName = partnerName,
                    recipientName = "Arif Hasan",
                    messageText = responseText,
                    timestamp = System.currentTimeMillis() + 500
                )
            )

            // Inject a notification for high realism
            dao.insertNotification(
                NotificationItem(
                    title = "New Messenger Message",
                    content = "$partnerName sent you a message: \"$responseText\"",
                    timestamp = System.currentTimeMillis() + 500
                )
            )
        }
    }

    // Notifications
    val notifications: Flow<List<NotificationItem>> = dao.getNotificationsFlow()

    suspend fun markNotificationAsRead(id: Int) {
        dao.markNotificationAsRead(id)
    }

    // Seeding Logic
    suspend fun checkAndSeedDatabase() {
        val existingProfile = dao.getProfileDirect(1)
        if (existingProfile != null) return // Already seeded

        // 1. Seed User Profile
        dao.insertProfile(
            UserProfile(
                userId = 1,
                name = "Arif Hasan",
                username = "arif.hasan",
                bio = "Software Engineer & Jetpack Compose Aficionado. Building clean, high-design social apps.",
                profilePicUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=120&q=80",
                coverPicUrl = "https://images.unsplash.com/photo-1707343843437-caacff5cfa74?auto=format&fit=crop&w=800&q=80",
                friendsCount = 1420
            )
        )

        // 2. Seed Mock Stories
        val mockStories = listOf(
            Story(authorName = "Sonia Akhter", authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100", imageUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=400", content = null, backgroundColor = 0, timestamp = System.currentTimeMillis() - 1000 * 60 * 15),
            Story(authorName = "Rafiq Islam", authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100", imageUrl = null, content = "আজকের দিনে নতুন কিছু শেখা যাক! 🚀 #Motivation", backgroundColor = 0xFF512DA8.toInt(), timestamp = System.currentTimeMillis() - 1000 * 60 * 60),
            Story(authorName = "Tasnim Alam", authorAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100", imageUrl = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=400", content = "Code, Compile, Conquer! 💻☕", backgroundColor = 0, timestamp = System.currentTimeMillis() - 1000 * 60 * 120),
            Story(authorName = "Farhan Kabir", authorAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100", imageUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=400", content = "Weekend Getaway 🌄🏕️", backgroundColor = 0, timestamp = System.currentTimeMillis() - 1000 * 60 * 300)
        )
        mockStories.forEach { dao.insertStory(it) }

        // 3. Seed Mock Posts
        val mockPosts = listOf(
            Post(
                userId = 2,
                authorName = "Tasnim Alam",
                authorAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100",
                content = "অবশেষে আমার নতুন মোবাইল অ্যাপ্লিকেশন লঞ্চ করলাম! প্লে স্টোর আর আইওএস-এর জন্য পাওয়া যাচ্ছে। Jetpack Compose দিয়ে তৈরি করা চমৎকার অনুভুতি। কেমন হয়েছে অবশ্যই কমেন্ট করে জানাবেন! ❤️📱💻",
                imageUrl = "https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=600",
                videoUrl = null,
                likesCount = 85,
                commentsCount = 12,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30, // 30m ago
                isLikedByCurrentUser = false,
                groupId = null,
                pageId = null
            ),
            Post(
                userId = 3,
                authorName = "Sonia Akhter",
                authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100",
                content = "বৃষ্টি ভেজা সকালে এক কাপ চা আর প্রিয় বই। এর চেয়ে সুন্দর এবং প্রশান্তিময় অনুভূতি আর কি হতে পারে? ☕📖🌧️ সবাইকে শুভ সকাল!",
                imageUrl = "https://images.unsplash.com/photo-1515694346937-94d85e41e6f0?w=600",
                videoUrl = null,
                likesCount = 128,
                commentsCount = 20,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120, // 2h ago
                isLikedByCurrentUser = false,
                groupId = null,
                pageId = null
            ),
            Post(
                userId = 4,
                authorName = "Programming Hub",
                authorAvatar = "https://images.unsplash.com/photo-1531403009284-440f080d1e12?w=100",
                content = "ভিডিও টিউটোরিয়াল: Kotlin Context Receivers এবং Compose Performance Tuning। আপনার অ্যাপের লেটেন্সি সহজে দূর করুন।",
                imageUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=600",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                likesCount = 42,
                commentsCount = 5,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 240, // 4h ago
                isLikedByCurrentUser = false,
                groupId = null,
                pageId = null
            ),
            Post(
                userId = 5,
                authorName = "Rafiq Islam",
                authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100",
                content = "সাজেক ভ্যালিতে কাটানো সকালের সূর্যোদয়। কুয়াশার চাদর আর পাহাড়ের মেলবন্ধন সত্যি অপার্থিব এক দৃশ্য। ট্রাভেলার বন্ধুদের জন্য সাজেক ঘুরে আসার অভিজ্ঞতা শীঘ্রই ব্লগে লিখবো! ☁️☀️🏞️",
                imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=600",
                videoUrl = null,
                likesCount = 256,
                commentsCount = 45,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 600, // 10h ago
                isLikedByCurrentUser = false,
                groupId = null,
                pageId = null
            )
        )
        mockPosts.forEach { dao.insertPost(it) }

        // Seed some Comments
        val mockComments = listOf(
            Comment(postId = 1, authorName = "Farhan Kabir", authorAvatar = "A", content = "অনেক অনেক শুভকামনা তাসনিম আপু! দারুণ উদ্যোগ।", timestamp = System.currentTimeMillis() - 1000 * 60 * 15),
            Comment(postId = 1, authorName = "Rafiq Islam", authorAvatar = "R", content = "অ্যাপের UI টা দারুণ লাগছে! আমিও ট্রাই করব আজই।", timestamp = System.currentTimeMillis() - 1000 * 60 * 10),
            Comment(postId = 2, authorName = "Tasnim Alam", authorAvatar = "T", content = "আমারও একই রিচুয়াল বৃষ্টি হলেই! শুভ সকাল সোনিয়া আপু।", timestamp = System.currentTimeMillis() - 1000 * 60 * 60)
        )
        mockComments.forEach { dao.insertComment(it) }

        // 4. Seed Mock Groups
        val mockGroups = listOf(
            SocialGroup(name = "Bangladesh Developers Community", description = "A space for coders, designers, and innovators in Bangladesh.", coverUrl = "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=500", memberCount = 12450, isJoined = true),
            SocialGroup(name = "Travelers of Bengal 🗺️", description = "Discover hidden gems, organize meetups, and share trip reports.", coverUrl = "https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=500", memberCount = 48200, isJoined = false),
            SocialGroup(name = "Bangla Book Collectors", description = "For the love of physical books, rare copies, and good discussions.", coverUrl = "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=500", memberCount = 5400, isJoined = false)
        )
        mockGroups.forEach { dao.insertGroup(it) }

        // 5. Seed Mock Pages
        val mockPages = listOf(
            SocialPage(name = "Tech Bangla 24", category = "Tech Company", coverUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?w=500", likesCount = 230400, isLiked = true),
            SocialPage(name = "The Gourmet Kitchen Bangla", category = "Food & Beverage", coverUrl = "https://images.unsplash.com/photo-1556910103-1c02745aae4d?w=500", likesCount = 120500, isLiked = false)
        )
        mockPages.forEach { dao.insertPage(it) }

        // 6. Seed Marketplace
        val mockMarket = listOf(
            MarketplaceItem(title = "iPhone 13 Pro Max - 256GB Gold", price = 72000.0, category = "Electronics", location = "Dhaka, Bangladesh", description = "Battery Health 87%, extremely fresh condition, carefully used as a secondary device. No scratches, box and charging cable available. Selling because I upgraded.", imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=400", sellerName = "Rafiq Islam", sellerPhone = "01811-123456", timestamp = System.currentTimeMillis() - 1000 * 60 * 50),
            MarketplaceItem(title = "Mechanical Keyboard - Gateron Brown", price = 3200.0, category = "Accessories", location = "Chittagong", description = "RGB backlit hot-swappable keyboard with tactile Gateron Brown switches. Excellent for typing and gaming. Includes some custom keycaps.", imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400", sellerName = "Tasnim Alam", sellerPhone = "01999-555666", timestamp = System.currentTimeMillis() - 1000 * 60 * 180),
            MarketplaceItem(title = "Trek Domane AL 2 Road Bike", price = 54000.0, category = "Sports & Outdoors", location = "Sylhet", description = "Matte Black, frameset size 54cm, light weight sports bike. Shimano drivetrain. Cycle is in pristine shape, serviced last week. Ready to ride.", imageUrl = "https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=400", sellerName = "Farhan Kabir", sellerPhone = "01511-999333", timestamp = System.currentTimeMillis() - 1000 * 60 * 400)
        )
        mockMarket.forEach { dao.insertMarketplaceItem(it) }

        // 7. Seed Messenger Chat
        val mockMessages = listOf(
            ChatMessage(senderName = "Sonia Akhter", recipientName = "Arif Hasan", messageText = "আসসালামু আলাইকুম Arif ভাই! কেমন আছেন?", timestamp = System.currentTimeMillis() - 1000 * 60 * 60),
            ChatMessage(senderName = "Arif Hasan", recipientName = "Sonia Akhter", messageText = "ওয়া আলাইকুম আসসালাম Sonia আপু! আমিও ভালো আছি। আপনি কেমন আছেন?", timestamp = System.currentTimeMillis() - 1000 * 60 * 55),
            ChatMessage(senderName = "Sonia Akhter", recipientName = "Sonia Akhter", messageText = "আমি বেশ ভালো। আপনার সেই নতুন প্রজেক্টের কাজ শেষ হয়েছে?", timestamp = System.currentTimeMillis() - 1000 * 60 * 50),
            ChatMessage(senderName = "Arif Hasan", recipientName = "Sonia Akhter", messageText = "হ্যাঁ, প্রায় শেষ! এখন Jetpack Compose দিয়ে UI-টার কাজ দারুণভাবে সম্পন্ন করছি।", timestamp = System.currentTimeMillis() - 1000 * 60 * 45),
            ChatMessage(senderName = "Sonia Akhter", recipientName = "Arif Hasan", messageText = "দারুণ! অ্যাপের ফাইনাল লিংকটা শেয়ার করতে ভুলবেন না যেন। দেখার অপেক্ষায় রইলাম!", timestamp = System.currentTimeMillis() - 1000 * 60 * 40),

            ChatMessage(senderName = "Tasnim Alam", recipientName = "Arif Hasan", messageText = "Arif, কালকে বসার কথা কোডিঙের সেশনটার জন্য। সময় হবে কি?", timestamp = System.currentTimeMillis() - 1000 * 60 * 120),
            ChatMessage(senderName = "Arif Hasan", recipientName = "Tasnim Alam", messageText = "অবশ্যই Tasnim! কাল বিকাল ৪টায় ধানমন্ডি কফিশপে দেখা করা যাক।", timestamp = System.currentTimeMillis() - 1000 * 60 * 100)
        )
        mockMessages.forEach { dao.insertMessage(it) }

        // 8. Seed Notifications
        val mockNotifs = listOf(
            NotificationItem(title = "Post Liked", content = "Sonia Akhter and 15 others liked your status update about Jetpack Compose.", timestamp = System.currentTimeMillis() - 1000 * 60 * 10, isRead = false),
            NotificationItem(title = "New Group Member", content = "Your request to join Bangladesh Tech Hub has been approved.", timestamp = System.currentTimeMillis() - 1000 * 60 * 45, isRead = false),
            NotificationItem(title = "Page Update", content = "Tech Bangla 24 shared an article: 'The future of mobile development with Flutter vs KMP.'", timestamp = System.currentTimeMillis() - 1000 * 60 * 120, isRead = true),
            NotificationItem(title = "Friend Anniversary", content = "You and Rafiq Islam are friends for 3 years on Facebook Clone today!", timestamp = System.currentTimeMillis() - 1000 * 60 * 360, isRead = true)
        )
        mockNotifs.forEach { dao.insertNotification(it) }
    }
}
