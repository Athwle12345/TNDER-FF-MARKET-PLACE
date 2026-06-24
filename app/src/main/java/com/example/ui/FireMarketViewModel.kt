package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import com.example.service.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FireMarketViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        FireMarketDatabase::class.java,
        "fire_market_db"
    ).build()

    private val repository = FireMarketRepository(db.dao())

    // --- State Management ---
    val allListings: StateFlow<List<ListingEntity>> = repository.getAllListings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPosts: StateFlow<List<PostEntity>> = repository.getAllPosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Navigation / Sub-screens ---
    var activeTab by mutableStateOf("FEED") // "FEED", "MARKET", "CHAT", "PROFILE", "ADMIN"
    var currentSubScreen by mutableStateOf("NONE") // "NONE", "LISTING_DETAIL", "POST_DETAIL", "CREATE_LISTING", "CHAT_DETAIL", "WRITE_REVIEW", "SCANNER_SCREEN"

    // --- Active Item Details ---
    var selectedListingId by mutableStateOf<Int?>(null)
    var selectedPostId by mutableStateOf<Int?>(null)
    var activeChatPartner by mutableStateOf<String?>(null)
    var viewedUserProfile by mutableStateOf<String?>(null)

    // --- Current User State ---
    var currentUsername by mutableStateOf("guest_buyer")
    var currentUserProfile by mutableStateOf<UserEntity?>(null)

    // --- Form States (Create Listing) ---
    var listingFormTitle by mutableStateOf("")
    var listingFormDescription by mutableStateOf("")
    var listingFormPrice by mutableStateOf("")
    var listingFormLevel by mutableStateOf("60")
    var listingFormRank by mutableStateOf("Heroic")
    var listingFormSkins by mutableStateOf("")
    var listingFormBundles by mutableStateOf("")
    var listingFormAccountId by mutableStateOf("")
    var listingFormPassword by mutableStateOf("")
    var listingFormImageIndex by mutableStateOf(1) // Defaults to preloaded mock screenshot 1
    var listingFormCustomUri by mutableStateOf<String?>(null)

    // --- AI Scanner State ---
    var isScanning by mutableStateOf(false)
    var scanResultText by mutableStateOf("")
    var scannedSuccessfully by mutableStateOf(false)

    // --- Search & Filters ---
    var searchQuery by mutableStateOf("")
    var filterRank by mutableStateOf("All")
    var filterMinLevel by mutableStateOf("")
    var filterMaxPrice by mutableStateOf("")
    var filterSkinsKeyword by mutableStateOf("")

    // --- Chat Input ---
    var chatMessageInput by mutableStateOf("")

    init {
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
            loadCurrentUserProfile()
        }
    }

    fun loadCurrentUserProfile() {
        viewModelScope.launch {
            var profile = repository.getUser(currentUsername)
            if (profile == null) {
                // If it's a guest buyer, create them!
                profile = UserEntity(
                    username = "guest_buyer",
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                    gameLevel = 45,
                    gameRank = "Diamond II",
                    followersCount = 120,
                    followingCount = 45,
                    ratingSum = 5.0f,
                    ratingCount = 1,
                    bio = "Casual Free Fire enthusiast looking for an elite Grandmaster account to buy securely."
                )
                repository.insertUser(profile)
            }
            currentUserProfile = profile
        }
    }

    fun switchUser(username: String) {
        currentUsername = username
        viewModelScope.launch {
            loadCurrentUserProfile()
        }
        activeTab = "PROFILE"
        currentSubScreen = "NONE"
    }

    // --- Active Observation Flows ---
    fun getCommentsForPost(postId: Int): StateFlow<List<CommentEntity>> {
        return repository.getCommentsForPost(postId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getMessagesForPartner(partner: String): StateFlow<List<ChatMessageEntity>> {
        return repository.getMessagesForPartner(partner)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getAllMessages(): StateFlow<List<ChatMessageEntity>> {
        return repository.getAllMessages()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getReviewsForSeller(sellerUsername: String): StateFlow<List<ReviewEntity>> {
        return repository.getReviewsForSeller(sellerUsername)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun getUserProfileFlow(username: String): StateFlow<UserEntity?> {
        return repository.getUserFlow(username)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    }

    // --- User Actions ---

    fun likePost(postId: Int) {
        viewModelScope.launch {
            val posts = allPosts.value
            val post = posts.find { it.id == postId } ?: return@launch
            val updatedPost = post.copy(
                isLiked = !post.isLiked,
                likesCount = if (post.isLiked) post.likesCount - 1 else post.likesCount + 1
            )
            repository.updatePost(updatedPost)
        }
    }

    fun savePost(postId: Int) {
        viewModelScope.launch {
            val posts = allPosts.value
            val post = posts.find { it.id == postId } ?: return@launch
            val updatedPost = post.copy(isSaved = !post.isSaved)
            repository.updatePost(updatedPost)
        }
    }

    fun addComment(postId: Int, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val user = currentUserProfile ?: return@launch
            val comment = CommentEntity(
                postId = postId,
                username = user.username,
                userAvatar = user.avatarUrl,
                text = text
            )
            repository.insertComment(comment)

            // Update comment count on post
            val posts = allPosts.value
            val post = posts.find { it.id == postId }
            if (post != null) {
                repository.updatePost(post.copy(commentsCount = post.commentsCount + 1))
            }
        }
    }

    fun submitReview(sellerUsername: String, rating: Int, comment: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            val user = currentUserProfile ?: return@launch
            val review = ReviewEntity(
                sellerUsername = sellerUsername,
                reviewerName = user.username,
                reviewerAvatar = user.avatarUrl,
                rating = rating,
                comment = comment
            )
            repository.insertReview(review)

            // Update seller rating stats
            val seller = repository.getUser(sellerUsername)
            if (seller != null) {
                repository.updateUser(seller.copy(
                    ratingSum = seller.ratingSum + rating,
                    ratingCount = seller.ratingCount + 1
                ))
            }
            currentSubScreen = "NONE"
        }
    }

    fun sendMessage(text: String) {
        val partner = activeChatPartner ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            val msg = ChatMessageEntity(
                chatPartner = partner,
                sender = if (currentUsername == "cobra_king" || currentUsername == "evo_draco" || currentUsername == "pro_seller") currentUsername else "You",
                text = text
            )
            repository.insertMessage(msg)
            chatMessageInput = ""
        }
    }

    // --- AI Scanner Workflow ---
    fun runAiScanner(bitmap: Bitmap, templateIndex: Int) {
        isScanning = true
        scannedSuccessfully = false
        scanResultText = "Uploading screenshot to Gemini AI for deep-learning analysis..."

        viewModelScope.launch {
            try {
                val prompt = """
                    You are an expert Free Fire account inspector. Analyze the provided lobby/profile.
                    Extract precisely and return as a flat JSON object:
                    1. "level" (int, e.g. 75)
                    2. "rank" (string, e.g. "Grandmaster", "Heroic", "Diamond IV")
                    3. "skins" (string, rare weapons)
                    4. "bundles" (string, rare bundles)
                    5. "estimatedValue" (double, suggested price in USD)
                    6. "title" (catchy listing title)
                    7. "description" (engaging markdown description highlighting these rares and mentioning Safe escrow)
                    
                    Use values fitting this screenshot (template index is $templateIndex).
                    Return ONLY the JSON. No backticks, no wrapping other than valid JSON.
                """.trimIndent()

                val result = GeminiService.scanFreeFireScreenshot(bitmap, prompt)
                
                // Prefill Create Listing form based on AI analysis
                listingFormTitle = result.title
                listingFormDescription = result.description
                listingFormPrice = result.estimatedValue.toString()
                listingFormLevel = result.level.toString()
                listingFormRank = result.rank
                listingFormSkins = result.skins
                listingFormBundles = result.bundles
                listingFormImageIndex = templateIndex

                scanResultText = "AI Scanner Successfully Extracted Account Details!\n\nRank: ${result.rank}\nLevel: ${result.level}\nEstimated Value: \$${result.estimatedValue}\nSkins: ${result.skins}\nBundles: ${result.bundles}"
                scannedSuccessfully = true
            } catch (e: Exception) {
                scanResultText = "AI Scanner failed: ${e.message}. Falling back to default pre-set data."
                scannedSuccessfully = false
            } finally {
                isScanning = false
            }
        }
    }

    fun generateDescriptionWithAi() {
        if (listingFormTitle.isBlank()) {
            scanResultText = "Please fill in the title first!"
            return
        }
        isScanning = true
        viewModelScope.launch {
            try {
                val generated = GeminiService.generateListingDescription(
                    title = listingFormTitle,
                    rank = listingFormRank,
                    level = listingFormLevel.toIntOrNull() ?: 60,
                    skins = listingFormSkins,
                    bundles = listingFormBundles
                )
                listingFormDescription = generated
                scanResultText = "AI Generated Description successfully!"
            } catch (e: Exception) {
                scanResultText = "AI failed to generate description: ${e.message}"
            } finally {
                isScanning = false
            }
        }
    }

    // --- Marketplace Actions ---
    fun createListing() {
        if (listingFormTitle.isBlank() || listingFormPrice.isBlank()) return
        viewModelScope.launch {
            val priceVal = listingFormPrice.toDoubleOrNull() ?: 50.0
            val levelVal = listingFormLevel.toIntOrNull() ?: 60

            val newListing = ListingEntity(
                title = listingFormTitle,
                description = listingFormDescription,
                price = priceVal,
                accountLevel = levelVal,
                rank = listingFormRank,
                skins = listingFormSkins.ifBlank { "Standard skin collection" },
                bundles = listingFormBundles.ifBlank { "Elite pass outfits" },
                accountId = listingFormAccountId.ifBlank { "$currentUsername@fflogin.com" },
                accountPassword = listingFormPassword.ifBlank { "secPass2026" },
                imageIndex = listingFormImageIndex,
                customImageUri = listingFormCustomUri,
                sellerUsername = currentUsername,
                escrowStatus = "AVAILABLE"
            )

            val listingId = repository.insertListing(newListing).toInt()

            // Automatically create a companion social feed post, just like Instagram Marketplace!
            val user = currentUserProfile
            val captionText = "🔥 NEW LISTING 🔥\n\nI just listed my elite $listingFormRank account on the marketplace! Level: $levelVal, Price: \$$priceVal. Fully secured in safe Escrow. Check it out now!\n\n$listingFormTitle"
            
            val companionPost = PostEntity(
                username = currentUsername,
                userAvatar = user?.avatarUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                imageIndex = listingFormImageIndex,
                customImageUri = listingFormCustomUri,
                caption = captionText,
                isListing = true,
                listingId = listingId
            )
            repository.insertPost(companionPost)

            // Trigger simulated push notification to followers!
            triggerPushNotification(currentUsername, listingFormTitle)

            // Reset Form
            clearListingForm()
            currentSubScreen = "NONE"
            activeTab = "MARKET"
        }
    }

    private fun clearListingForm() {
        listingFormTitle = ""
        listingFormDescription = ""
        listingFormPrice = ""
        listingFormLevel = "60"
        listingFormRank = "Heroic"
        listingFormSkins = ""
        listingFormBundles = ""
        listingFormAccountId = ""
        listingFormPassword = ""
        listingFormImageIndex = 1
        listingFormCustomUri = null
        scanResultText = ""
        scannedSuccessfully = false
    }

    // --- Escrow & Transaction Workflow ---
    fun purchaseListingInEscrow(listingId: Int) {
        viewModelScope.launch {
            val listing = repository.getListingById(listingId) ?: return@launch
            if (listing.escrowStatus != "AVAILABLE") return@launch

            // Lock ID details inside secure Escrow!
            val updated = listing.copy(
                escrowStatus = "ESCROW_PENDING",
                buyerUsername = currentUsername
            )
            repository.updateListing(updated)

            // Create notification message in system/admin logs or open chat automatically with seller!
            val chatMsg = ChatMessageEntity(
                chatPartner = listing.sellerUsername,
                sender = "System",
                text = "🛡️ ESCROW TRANSACTIONS STARTED!\n\nBuyer $currentUsername has deposited \$${listing.price} into the secure Escrow Vault. Seller ${listing.sellerUsername}, your account ID & password are now held securely in the vault. Once the buyer verifies login details, funds will be released."
            )
            repository.insertMessage(chatMsg)

            // Switch to chat so they can negotiate details
            activeChatPartner = listing.sellerUsername
            activeTab = "CHAT"
            currentSubScreen = "CHAT_DETAIL"
        }
    }

    fun releaseEscrowFunds(listingId: Int) {
        viewModelScope.launch {
            val listing = repository.getListingById(listingId) ?: return@launch
            if (listing.escrowStatus != "ESCROW_PENDING") return@launch

            // Update status to COMPLETED
            val updated = listing.copy(escrowStatus = "COMPLETED")
            repository.updateListing(updated)

            // Notify in Chat
            val chatMsg = ChatMessageEntity(
                chatPartner = listing.sellerUsername,
                sender = "System",
                text = "🎉 ESCROW COMPLETED SUCCESSFULLY!\n\nBuyer $currentUsername has approved and released the Escrow funds. \$${listing.price} has been successfully credited to seller ${listing.sellerUsername}. Thank you for using safe trading!"
            )
            repository.insertMessage(chatMsg)
        }
    }

    fun disputeEscrowTransaction(listingId: Int) {
        viewModelScope.launch {
            val listing = repository.getListingById(listingId) ?: return@launch
            if (listing.escrowStatus != "ESCROW_PENDING") return@launch

            // Update status to DISPUTE
            val updated = listing.copy(escrowStatus = "DISPUTE")
            repository.updateListing(updated)

            // Notify in Chat
            val chatMsg = ChatMessageEntity(
                chatPartner = listing.sellerUsername,
                sender = "System",
                text = "🚨 TRANSACTION UNDER DISPUTE!\n\nBuyer $currentUsername has raised a dispute! The transaction is locked. Official Admin 'freefire_admin' is reviewing the account details and password."
            )
            repository.insertMessage(chatMsg)
        }
    }

    // --- Admin Actions ---
    fun adminResolveDispute(listingId: Int, refundBuyer: Boolean) {
        viewModelScope.launch {
            val listing = repository.getListingById(listingId) ?: return@launch
            if (listing.escrowStatus != "DISPUTE") return@launch

            if (refundBuyer) {
                // Revert status to AVAILABLE and remove buyer
                val updated = listing.copy(
                    escrowStatus = "AVAILABLE",
                    buyerUsername = null
                )
                repository.updateListing(updated)

                val chatMsg = ChatMessageEntity(
                    chatPartner = listing.sellerUsername,
                    sender = "System",
                    text = "⚖️ DISPUTE RESOLVED BY ADMIN\n\nAdmin freefire_admin resolved the dispute. Funds have been REFUNDED to the buyer. The listing is back online on the marketplace."
                )
                repository.insertMessage(chatMsg)
            } else {
                // Complete trade
                val updated = listing.copy(escrowStatus = "COMPLETED")
                repository.updateListing(updated)

                val chatMsg = ChatMessageEntity(
                    chatPartner = listing.sellerUsername,
                    sender = "System",
                    text = "⚖️ DISPUTE RESOLVED BY ADMIN\n\nAdmin freefire_admin resolved the dispute. Credentials verified. Funds have been RELEASED to seller ${listing.sellerUsername}."
                )
                repository.insertMessage(chatMsg)
            }
        }
    }

    fun adminDeleteListing(listingId: Int) {
        viewModelScope.launch {
            repository.deleteListingById(listingId)
        }
    }

    // --- Simulated Notification system ---
    var activeNotifications by mutableStateOf<List<String>>(emptyList())

    private fun triggerPushNotification(seller: String, title: String) {
        val message = "🔔 PUSH NOTIFICATION: $seller just uploaded a new elite listing: '$title'! Tap to inspect."
        activeNotifications = activeNotifications + message
    }

    fun clearNotifications() {
        activeNotifications = emptyList()
    }
}
