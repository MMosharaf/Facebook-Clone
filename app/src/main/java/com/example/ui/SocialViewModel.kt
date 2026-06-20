package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatPartner(
    val name: String,
    val lastMessage: String,
    val timestamp: Long,
    val avatarUrl: String
)

class SocialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SocialRepository

    // Exposed States
    val currentUserProfile: StateFlow<UserProfile?>
    val newsFeed: StateFlow<List<Post>>
    val stories: StateFlow<List<Story>>
    val marketplaceItems: StateFlow<List<MarketplaceItem>>
    val groups: StateFlow<List<SocialGroup>>
    val pages: StateFlow<List<SocialPage>>
    val notifications: StateFlow<List<NotificationItem>>

    // Search Marketplace
    private val _marketQuery = MutableStateFlow("")
    val marketQuery: StateFlow<String> = _marketQuery.asStateFlow()

    val searchedMarketplaceItems: StateFlow<List<MarketplaceItem>>

    // Chat Conversation List (Inbox)
    val chatConversations: StateFlow<List<ChatPartner>>

    // Selected Chat Partner in Messenger Screen
    private val _activeChatPartner = MutableStateFlow<String?>(null)
    val activeChatPartner: StateFlow<String?> = _activeChatPartner.asStateFlow()

    // Active Message stream for selected chat partner
    val activeChatMessages: StateFlow<List<ChatMessage>>

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.socialDao()
        repository = SocialRepository(dao)

        // Seed data in background
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }

        currentUserProfile = repository.currentUserProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        newsFeed = repository.newsFeed.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        stories = repository.stories.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        marketplaceItems = repository.marketplaceItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        groups = repository.groups.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        pages = repository.pages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        notifications = repository.notifications.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Marketplace Search Flow
        searchedMarketplaceItems = _marketQuery
            .flatMapLatest { query ->
                repository.searchMarketplace(query)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Aggregate conversations from individual messages
        chatConversations = repository.allChatMessages
            .map { messages ->
                val partners = mutableMapOf<String, ChatMessage>()
                for (m in messages) {
                    val partner = if (m.senderName == "Arif Hasan") m.recipientName else m.senderName
                    val existing = partners[partner]
                    if (existing == null || m.timestamp > existing.timestamp) {
                        partners[partner] = m
                    }
                }
                partners.entries.map { entry ->
                    ChatPartner(
                        name = entry.key,
                        lastMessage = entry.value.messageText,
                        timestamp = entry.value.timestamp,
                        avatarUrl = getMockAvatarForName(entry.key)
                    )
                }.sortedByDescending { it.timestamp }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Track active chat message history
        activeChatMessages = _activeChatPartner
            .flatMapLatest { partnerName ->
                if (partnerName == null) {
                    flowOf(emptyList())
                } else {
                    repository.getMessagesWithPartner(partnerName)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // ==========================================
    // INTERACTION ACTIONS
    // ==========================================

    fun updateSearchQuery(query: String) {
        _marketQuery.value = query
    }

    fun selectActiveChatPartner(partner: String?) {
        _activeChatPartner.value = partner
    }

    // Post details
    fun getPostComments(postId: Int): Flow<List<Comment>> {
        return repository.getComments(postId)
    }

    // News Feed actions
    fun togglePostLike(postId: Int) {
        viewModelScope.launch {
            repository.toggleLike(postId)
        }
    }

    fun addCommentToPost(postId: Int, text: String) {
        viewModelScope.launch {
            if (text.isNotBlank()) {
                repository.addComment(postId, text)
            }
        }
    }

    fun createNewPost(content: String, imageUrl: String? = null, videoUrl: String? = null, groupId: Int? = null, pageId: Int? = null) {
        viewModelScope.launch {
            if (content.isNotBlank()) {
                repository.createPost(content, imageUrl, videoUrl, groupId, pageId)
            }
        }
    }

    // Stories
    fun createStory(imageUrl: String?, content: String?, backgroundColor: Int) {
        viewModelScope.launch {
            if (!imageUrl.isNullOrBlank() || !content.isNullOrBlank()) {
                repository.addStory(imageUrl, content, backgroundColor)
            }
        }
    }

    // Profile settings
    fun updateProfileInfo(name: String, bio: String, profilePicUrl: String, coverPicUrl: String) {
        viewModelScope.launch {
            val user = repository.getProfileDirect()
            val updated = (user ?: UserProfile(name = "Arif Hasan", username = "arif.hasan", bio = "", profilePicUrl = "", coverPicUrl = "", friendsCount = 1420)).copy(
                name = name,
                bio = bio,
                profilePicUrl = profilePicUrl,
                coverPicUrl = coverPicUrl
            )
            repository.updateProfile(updated)
        }
    }

    // Messenger
    fun sendChatMessage(recipient: String, text: String) {
        viewModelScope.launch {
            if (text.isNotBlank()) {
                repository.sendMessage(recipient, text)
            }
        }
    }

    // Groups
    fun toggleGroupJoinState(groupId: Int) {
        viewModelScope.launch {
            repository.toggleGroupJoin(groupId)
        }
    }

    fun createNewGroup(name: String, description: String, coverUrl: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.createGroup(name, description, coverUrl)
            }
        }
    }

    // Pages
    fun togglePageLikeState(pageId: Int) {
        viewModelScope.launch {
            repository.togglePageLike(pageId)
        }
    }

    fun createNewPage(name: String, category: String, coverUrl: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.createPage(name, category, coverUrl)
            }
        }
    }

    // Marketplace
    fun listItemForSale(title: String, price: Double, category: String, location: String, description: String, imageUrl: String?) {
        viewModelScope.launch {
            if (title.isNotBlank() && price > 0) {
                repository.addMarketplaceItem(title, price, category, location, description, imageUrl)
            }
        }
    }

    // Notifications
    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    // Helpers
    fun getMockAvatarForName(name: String): String {
        return when (name) {
            "Sonia Akhter" -> "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=120"
            "Tasnim Alam" -> "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=120"
            "Rafiq Islam" -> "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=120"
            "Farhan Kabir" -> "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=120"
            "Arif Hasan" -> "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=120"
            "Programming Hub" -> "https://images.unsplash.com/photo-1531403009284-440f080d1e12?w=120"
            else -> ""
        }
    }
}
