package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FireMarketRepository(private val dao: FireMarketDao) {

    // --- Users ---
    fun getUserFlow(username: String): Flow<UserEntity?> = dao.getUserFlow(username)
    suspend fun getUser(username: String): UserEntity? = dao.getUser(username)
    fun getAllUsers(): Flow<List<UserEntity>> = dao.getAllUsers()
    suspend fun insertUser(user: UserEntity) = dao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = dao.updateUser(user)

    // --- Listings ---
    fun getAllListings(): Flow<List<ListingEntity>> = dao.getAllListings()
    fun getListingByIdFlow(id: Int): Flow<ListingEntity?> = dao.getListingByIdFlow(id)
    suspend fun getListingById(id: Int): ListingEntity? = dao.getListingById(id)
    suspend fun insertListing(listing: ListingEntity): Long = dao.insertListing(listing)
    suspend fun updateListing(listing: ListingEntity) = dao.updateListing(listing)
    suspend fun deleteListingById(id: Int) = dao.deleteListingById(id)

    // --- Posts ---
    fun getAllPosts(): Flow<List<PostEntity>> = dao.getAllPosts()
    fun getPostByIdFlow(id: Int): Flow<PostEntity?> = dao.getPostByIdFlow(id)
    suspend fun insertPost(post: PostEntity): Long = dao.insertPost(post)
    suspend fun updatePost(post: PostEntity) = dao.updatePost(post)
    suspend fun deletePostById(id: Int) = dao.deletePostById(id)

    // --- Comments ---
    fun getCommentsForPost(postId: Int): Flow<List<CommentEntity>> = dao.getCommentsForPost(postId)
    suspend fun insertComment(comment: CommentEntity) = dao.insertComment(comment)

    // --- Chat ---
    fun getAllMessages(): Flow<List<ChatMessageEntity>> = dao.getAllMessages()
    fun getMessagesForPartner(partner: String): Flow<List<ChatMessageEntity>> = dao.getMessagesForPartner(partner)
    suspend fun insertMessage(message: ChatMessageEntity) = dao.insertMessage(message)

    // --- Reviews ---
    fun getReviewsForSeller(sellerUsername: String): Flow<List<ReviewEntity>> = dao.getReviewsForSeller(sellerUsername)
    suspend fun insertReview(review: ReviewEntity) = dao.insertReview(review)

    // --- Initial database seeding ---
    suspend fun prepopulateIfNeeded() {
        val existingUsers = dao.getAllUsers().first()
        if (existingUsers.isNotEmpty()) return

        // 1. Seed Users
        val admin = UserEntity(
            username = "freefire_admin",
            avatarUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=150",
            gameLevel = 82,
            gameRank = "Grandmaster",
            followersCount = 12500,
            followingCount = 150,
            ratingSum = 49.0f,
            ratingCount = 10,
            bio = "Official Escrow Platform Admin. Trade safely with verified players! Report scammers immediately.",
            isAdmin = true
        )
        val user1 = UserEntity(
            username = "cobra_king",
            avatarUrl = "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=150",
            gameLevel = 75,
            gameRank = "Grandmaster",
            followersCount = 4200,
            followingCount = 420,
            ratingSum = 24.0f,
            ratingCount = 5,
            bio = "Competitive FF Esports player. Selling high-tier Cobra and Crimson accounts. Serious buyers only!",
            isAdmin = false
        )
        val user2 = UserEntity(
            username = "evo_draco",
            avatarUrl = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=150",
            gameLevel = 68,
            gameRank = "Heroic",
            followersCount = 1850,
            followingCount = 200,
            ratingSum = 18.0f,
            ratingCount = 4,
            bio = "Leveling & account decorator. 100% feedback. I specialize in accounts with maxed out Evo-Gun skins.",
            isAdmin = false
        )
        val user3 = UserEntity(
            username = "pro_seller",
            avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            gameLevel = 62,
            gameRank = "Diamond IV",
            followersCount = 950,
            followingCount = 110,
            ratingSum = 15.0f,
            ratingCount = 3,
            bio = "Fast delivery and secure escrow. Check my reviews! Active seller in South Asia.",
            isAdmin = false
        )

        dao.insertUser(admin)
        dao.insertUser(user1)
        dao.insertUser(user2)
        dao.insertUser(user3)

        // 2. Seed Listings
        val listing1Id = dao.insertListing(ListingEntity(
            title = "Grandmaster Cobra & Sakura Special",
            description = "Unbelievable OG Free Fire account. Cobra Rage Bundle, Sakura Bundle, Hip Hop, and Level 7 Maxed Blue Flame Draco AK! High KD ratio. Fully ready for competitive matches.",
            price = 125.00,
            accountLevel = 75,
            rank = "Grandmaster",
            skins = "Draco AK (Max), Megalodon SCAR, Cobra MP40",
            bundles = "Cobra Rage, Sakura Bundle, Hip Hop, Green Criminal",
            accountId = "ff_cobra_king@gmail.com",
            accountPassword = "cobraSecurePassword2026",
            imageIndex = 1, // Pre-defined mock 1
            sellerUsername = "cobra_king",
            escrowStatus = "AVAILABLE"
        )).toInt()

        val listing2Id = dao.insertListing(ListingEntity(
            title = "Heroic Level 68 Maxed Evo-Guns",
            description = "Excellent high level account for Garena Free Fire. Includes Megalodon SCAR, Predatory Cobra MP40, and Imperial Rome M4A1. Level 68, 5500+ likes on profile. Fast transfer through Escrow.",
            price = 55.00,
            accountLevel = 68,
            rank = "Heroic",
            skins = "Megalodon SCAR (Lvl 5), Cobra MP40 (Lvl 6), Rome M4A1",
            bundles = "Street Boy, Cobra Fists, Arctic Blue",
            accountId = "evo_draco_ff@yahoo.com",
            accountPassword = "evoDracoSuperPassword",
            imageIndex = 2, // Pre-defined mock 2
            sellerUsername = "evo_draco",
            escrowStatus = "AVAILABLE"
        )).toInt()

        val listing3Id = dao.insertListing(ListingEntity(
            title = "OG Hip Hop Bundle & Diamond IV",
            description = "Selling my secondary account. Rare 2nd Pass Hip Hop bundle and Angelic Pants. Level 62 with clean history. Real bargain price!",
            price = 79.99,
            accountLevel = 62,
            rank = "Diamond IV",
            skins = "Cupid SCAR, Golden MP40",
            bundles = "Hip Hop Bundle, Angelic Pants, Street Boy",
            accountId = "pro_seller_ff@gmail.com",
            accountPassword = "sellerProPassWord",
            imageIndex = 3, // Pre-defined mock 3
            sellerUsername = "pro_seller",
            escrowStatus = "AVAILABLE"
        )).toInt()

        // 3. Seed Posts (Instagram-like Feed)
        dao.insertPost(PostEntity(
            username = "cobra_king",
            userAvatar = "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=150",
            imageIndex = 1,
            caption = "Just posted my main account for sale on the marketplace! Grandmaster rank, level 75, Cobra Rage and Sakura bundles included. Check it out before someone else snatches it! 🔥 #freefire #ffmarketplace #gamingsale",
            likesCount = 245,
            commentsCount = 3,
            isListing = true,
            listingId = listing1Id
        ))

        dao.insertPost(PostEntity(
            username = "evo_draco",
            userAvatar = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=150",
            imageIndex = 2,
            caption = "Look at this beauty! Megalodon SCAR and Cobra MP40 both maxed out. Listing this Heroic Level 68 account right now! Escrow guaranteed! 🦈🐍 #evo #freefireid #ffsales",
            likesCount = 112,
            commentsCount = 2,
            isListing = true,
            listingId = listing2Id
        ))

        dao.insertPost(PostEntity(
            username = "freefire_admin",
            userAvatar = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=150",
            imageIndex = 4, // Educational banner
            caption = "⚠️ SAFETY NOTICE: Always use our In-App Escrow transaction system! When buying an ID, the money is held safely by the admin until you verify the account details. Never trade outside the app to avoid scams! 🛡️ #safeplay #escrow #gaming",
            likesCount = 892,
            commentsCount = 5,
            isListing = false
        ))

        dao.insertPost(PostEntity(
            username = "pro_seller",
            userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            imageIndex = 3,
            caption = "OG Hip Hop is here! Diamond IV account, level 62. Secure transfer inside the platform. DM me for more pictures! 💎 #hiphop #freefireog #gamers",
            likesCount = 56,
            commentsCount = 1,
            isListing = true,
            listingId = listing3Id
        ))

        // 4. Seed Comments
        dao.insertComment(CommentEntity(
            postId = 1,
            username = "evo_draco",
            userAvatar = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=150",
            text = "That Blue Flame Draco is insane bro! Worth every penny. Best of luck with the sale!"
        ))
        dao.insertComment(CommentEntity(
            postId = 1,
            username = "pro_seller",
            userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            text = "Is the price negotiable? I am really interested in the Sakura bundle!"
        ))
        dao.insertComment(CommentEntity(
            postId = 1,
            username = "cobra_king",
            userAvatar = "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=150",
            text = "@pro_seller hit me up in the in-app chat and we can discuss! Let's use Escrow."
        ))

        dao.insertComment(CommentEntity(
            postId = 2,
            username = "cobra_king",
            userAvatar = "https://images.unsplash.com/photo-1618336753974-aae8e04506aa?w=150",
            text = "Nice Level 68, evo weapon upgrades are very expensive to get. Good price!"
        ))

        // 5. Seed Reviews
        dao.insertReview(ReviewEntity(
            sellerUsername = "cobra_king",
            reviewerName = "evo_draco",
            reviewerAvatar = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=150",
            rating = 5,
            comment = "Bought an elite pass account from him. Clean transaction, escrow took less than 10 mins! A++ seller."
        ))
        dao.insertReview(ReviewEntity(
            sellerUsername = "cobra_king",
            reviewerName = "pro_seller",
            reviewerAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            rating = 5,
            comment = "Verified buyer. Cobra King is a legendary player. Friendly and secure."
        ))

        // 6. Seed Chat Messages
        dao.insertMessage(ChatMessageEntity(
            chatPartner = "cobra_king",
            sender = "cobra_king",
            text = "Hey there! Are you interested in my Grandmaster account?"
        ))
        dao.insertMessage(ChatMessageEntity(
            chatPartner = "cobra_king",
            sender = "You",
            text = "Yes, I am. I wanted to ask about the secure escrow process."
        ))
        dao.insertMessage(ChatMessageEntity(
            chatPartner = "cobra_king",
            sender = "cobra_king",
            text = "It is simple! You pay here, the platform admin holds the funds, I provide the login credentials securely. Once you login and check the level/rank, you release the escrow and I get paid. It protects both of us from scams."
        ))
    }
}
