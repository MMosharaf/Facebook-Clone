package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// ROOM ENTITIES (Data Models)
// ==========================================

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val userId: Int = 1,
    val name: String,
    val username: String,
    val bio: String,
    val profilePicUrl: String,
    val coverPicUrl: String,
    val friendsCount: Int
)

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val postId: Int = 0,
    val userId: Int,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val imageUrl: String?,
    val videoUrl: String?,
    val likesCount: Int,
    val commentsCount: Int,
    val timestamp: Long,
    val isLikedByCurrentUser: Boolean,
    val groupId: Int?,
    val pageId: Int?
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val commentId: Int = 0,
    val postId: Int,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val timestamp: Long
)

@Entity(tableName = "stories")
data class Story(
    @PrimaryKey(autoGenerate = true) val storyId: Int = 0,
    val authorName: String,
    val authorAvatar: String,
    val imageUrl: String?,
    val content: String?,
    val backgroundColor: Int,
    val timestamp: Long,
    val isViewed: Boolean = false
)

@Entity(tableName = "marketplace_items")
data class MarketplaceItem(
    @PrimaryKey(autoGenerate = true) val itemId: Int = 0,
    val title: String,
    val price: Double,
    val category: String,
    val location: String,
    val description: String,
    val imageUrl: String?,
    val sellerName: String,
    val sellerPhone: String,
    val timestamp: Long
)

@Entity(tableName = "groups")
data class SocialGroup(
    @PrimaryKey(autoGenerate = true) val groupId: Int = 0,
    val name: String,
    val description: String,
    val coverUrl: String,
    val memberCount: Int,
    val isJoined: Boolean
)

@Entity(tableName = "pages")
data class SocialPage(
    @PrimaryKey(autoGenerate = true) val pageId: Int = 0,
    val name: String,
    val category: String,
    val coverUrl: String,
    val likesCount: Int,
    val isLiked: Boolean
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val messageId: Int = 0,
    val senderName: String,
    val recipientName: String,
    val messageText: String,
    val timestamp: Long
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey(autoGenerate = true) val notificationId: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean = false
)

// ==========================================
// DATA ACCESS OBJECT (DAO)
// ==========================================

@Dao
interface SocialDao {
    // Current User Profile
    @Query("SELECT * FROM user_profiles WHERE userId = :id LIMIT 1")
    fun getProfileFlow(id: Int = 1): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE userId = :id LIMIT 1")
    suspend fun getProfileDirect(id: Int = 1): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    // Feed / Posts
    @Query("SELECT * FROM posts WHERE groupId IS NULL AND pageId IS NULL ORDER BY timestamp DESC")
    fun getNewsFeedFlow(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE groupId = :groupId ORDER BY timestamp DESC")
    fun getGroupPostsFlow(groupId: Int): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE pageId = :pageId ORDER BY timestamp DESC")
    fun getPagePostsFlow(pageId: Int): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE userId = :userId AND groupId IS NULL AND pageId IS NULL ORDER BY timestamp DESC")
    fun getUserPostsFlow(userId: Int): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE postId = :id LIMIT 1")
    suspend fun getPostById(id: Int): Post?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post): Long

    @Update
    suspend fun updatePost(post: Post)

    // Comments
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPostFlow(postId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    // Stories
    @Query("SELECT * FROM stories ORDER BY timestamp DESC")
    fun getStoriesFlow(): Flow<List<Story>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: Story)

    // Marketplace
    @Query("SELECT * FROM marketplace_items ORDER BY timestamp DESC")
    fun getMarketplaceFlow(): Flow<List<MarketplaceItem>>

    @Query("SELECT * FROM marketplace_items WHERE title LIKE :query OR category LIKE :query ORDER BY timestamp DESC")
    fun searchMarketplaceFlow(query: String): Flow<List<MarketplaceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItem(item: MarketplaceItem)

    // Groups
    @Query("SELECT * FROM groups ORDER BY memberCount DESC")
    fun getGroupsFlow(): Flow<List<SocialGroup>>

    @Query("SELECT * FROM groups WHERE groupId = :id LIMIT 1")
    suspend fun getGroupById(id: Int): SocialGroup?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: SocialGroup)

    @Update
    suspend fun updateGroup(group: SocialGroup)

    // Pages
    @Query("SELECT * FROM pages ORDER BY likesCount DESC")
    fun getPagesFlow(): Flow<List<SocialPage>>

    @Query("SELECT * FROM pages WHERE pageId = :id LIMIT 1")
    suspend fun getPageById(id: Int): SocialPage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPage(page: SocialPage)

    @Update
    suspend fun updatePage(page: SocialPage)

    // Chat / Messaging
    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllMessagesFlow(): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE (senderName = :user1 AND recipientName = :user2) OR (senderName = :user2 AND recipientName = :user1) ORDER BY timestamp ASC")
    fun getMessagesWithPartnerFlow(user1: String, user2: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotificationsFlow(): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(item: NotificationItem)

    @Query("UPDATE notifications SET isRead = 1 WHERE notificationId = :id")
    suspend fun markNotificationAsRead(id: Int)
}

// ==========================================
// ROOM DATABASE CLASS
// ==========================================

@Database(
    entities = [
        UserProfile::class,
        Post::class,
        Comment::class,
        Story::class,
        MarketplaceItem::class,
        SocialGroup::class,
        SocialPage::class,
        ChatMessage::class,
        NotificationItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun socialDao(): SocialDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "facebook_clone_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
