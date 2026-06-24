package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val avatarUrl: String,
    val gameLevel: Int,
    val gameRank: String,
    val followersCount: Int,
    val followingCount: Int,
    val ratingSum: Float,
    val ratingCount: Int,
    val bio: String,
    val isAdmin: Boolean = false
)

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val price: Double,
    val accountLevel: Int,
    val rank: String,
    val skins: String, // Comma-separated list of weapon skins
    val bundles: String, // Comma-separated list of rare bundles
    val accountId: String, // Secure account ID info
    val accountPassword: String, // Secure account password (held in escrow)
    val imageIndex: Int, // Index to a pre-defined mock FF screenshot, or 0 for uploaded
    val customImageUri: String? = null,
    val sellerUsername: String,
    val escrowStatus: String, // "AVAILABLE", "ESCROW_PENDING", "COMPLETED", "DISPUTE"
    val buyerUsername: String? = null,
    val isSaved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val userAvatar: String,
    val imageIndex: Int, // Index to mock content or 0 for custom
    val customImageUri: String? = null,
    val caption: String,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isListing: Boolean = false,
    val listingId: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val username: String,
    val userAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatPartner: String, // The username of the user the log is with
    val sender: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sellerUsername: String,
    val reviewerName: String,
    val reviewerAvatar: String,
    val rating: Int, // 1 to 5 stars
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)
