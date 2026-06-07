package com.example.data.repository

import com.example.data.db.TikkoDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TikkoRepository(private val tikkoDao: TikkoDao) {

    // Streams and Flow mappings
    val allUsersFlow: Flow<List<User>> = tikkoDao.getAllUsersFlow()
    val activeRoomsFlow: Flow<List<LiveRoom>> = tikkoDao.getActiveRoomsFlow()
    val allTransactionsFlow: Flow<List<WalletTransaction>> = tikkoDao.getAllTransactionsFlow()
    val allGiftsFlow: Flow<List<Gift>> = tikkoDao.getAllGiftsFlow()

    fun getCurrentUserFlow(): Flow<User?> = tikkoDao.getCurrentUserFlow()
    fun getRoomByIdFlow(roomId: String): Flow<LiveRoom?> = tikkoDao.getRoomByIdFlow(roomId)
    fun getGuestsForRoomFlow(roomId: String): Flow<List<RoomGuest>> = tikkoDao.getGuestsForRoomFlow(roomId)
    fun getMessagesForRoomFlow(roomId: String): Flow<List<ChatMessage>> = tikkoDao.getMessagesForRoomFlow(roomId)
    fun getPrivateMessagesFlow(myId: String, otherId: String): Flow<List<ChatMessage>> = tikkoDao.getPrivateMessagesFlow(myId, otherId)
    fun getTransactionsForUserFlow(userId: String): Flow<List<WalletTransaction>> = tikkoDao.getTransactionsForUserFlow(userId)

    suspend fun getCurrentUser(): User? = tikkoDao.getCurrentUser()
    suspend fun getUserById(userId: String): User? = tikkoDao.getUserById(userId)
    suspend fun getRoomById(roomId: String): LiveRoom? = tikkoDao.getRoomById(roomId)

    suspend fun loginWithEmail(email: String, passwordKey: String): User? = withContext(Dispatchers.IO) {
        val user = tikkoDao.getAllUsersFlow().firstOrNull()?.find { it.email.equals(email.trim(), ignoreCase = true) }
        if (user != null && user.passwordKey == passwordKey) {
            // Log out any other current user
            tikkoDao.getAllUsersFlow().firstOrNull()?.forEach {
                if (it.isCurrentUser) {
                    tikkoDao.updateUser(it.copy(isCurrentUser = false))
                }
            }
            val loggedInUser = user.copy(isCurrentUser = true)
            tikkoDao.updateUser(loggedInUser)
            loggedInUser
        } else {
            null
        }
    }

    suspend fun registerUser(email: String, passwordKey: String, name: String, gender: String): User = withContext(Dispatchers.IO) {
        // Log out any current user
        tikkoDao.getAllUsersFlow().firstOrNull()?.forEach {
            if (it.isCurrentUser) {
                tikkoDao.updateUser(it.copy(isCurrentUser = false))
            }
        }
        val newUser = User(
            id = "user_" + System.currentTimeMillis(),
            name = name.ifBlank { "Tikko Guest" },
            avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&q=80&w=200",
            bio = "Live streamer in Tikko BD! 🇧🇩",
            gender = gender,
            country = "Bangladesh",
            language = "Bangla",
            coins = 1200, // fresh starter bonus coins
            diamonds = 50, // bonus diamonds
            vipBadge = "None",
            level = 1,
            exp = 20,
            followers = 0,
            following = 0,
            isSuspended = false,
            isVerified = false,
            isCurrentUser = true,
            email = email.trim(),
            passwordKey = passwordKey
        )
        tikkoDao.insertUser(newUser)
        newUser
    }

    suspend fun logoutCurrentUser() = withContext(Dispatchers.IO) {
        tikkoDao.getAllUsersFlow().firstOrNull()?.forEach {
            if (it.isCurrentUser) {
                tikkoDao.updateUser(it.copy(isCurrentUser = false))
            }
        }
    }

    // First time database seeding
    suspend fun seedDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        val currentUser = tikkoDao.getCurrentUser()
        val allUsers = tikkoDao.getAllUsersFlow().firstOrNull()
        if (currentUser == null && (allUsers == null || allUsers.isEmpty())) {
            // 1. Seed default Current User (can login via mdridhoy938@gmail.com and password 123456)
            val myUser = User(
                id = "user_me",
                name = "Md Ridhoy",
                avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&q=80&w=200",
                bio = "Tikko BD is my favorite app! Streamer element, singer, and developer. 🇧🇩",
                gender = "Male",
                country = "Bangladesh",
                language = "Bangla",
                coins = 25000,
                diamonds = 120,
                vipBadge = "Silver",
                level = 15,
                exp = 14500,
                followers = 1420,
                following = 240,
                isSuspended = false,
                isVerified = true,
                isCurrentUser = false, // Starts at Login screen
                email = "mdridhoy938@gmail.com",
                passwordKey = "123456"
            )
            tikkoDao.insertUser(myUser)

            // 2. Seed other users (streamers, friends, level-based ranks with default login credentials)
            val users = listOf(
                User("user_rifa", "Rifa", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200", "Singing is my hobby. 🎶 Join my audio room!", "Female", "Bangladesh", "Bangla", 8000, 10200, "Silver", 28, 27500, 8400, 520, isVerified = true, email = "rifa@gmail.com", passwordKey = "rifa123"),
                User("user_fahim", "Fahim", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200", "Lobby master, chat with me!", "Male", "Bangladesh", "Bangla", 12000, 24500, "Gold", 42, 41200, 15400, 1200, isVerified = true, email = "fahim@gmail.com", passwordKey = "fahim123"),
                User("user_niloy", "Niloy", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200", "Gaming stream. Multi guest, PK open!", "Male", "Bangladesh", "Bangla", 1500, 48000, "Diamond", 58, 57800, 32100, 840, isVerified = true, email = "niloy@gmail.com", passwordKey = "niloy123"),
                User("user_samantha", "Samantha", "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&q=80&w=200", "Let's make friends. ☕ Acoustic session tonight.", "Female", "Bangladesh", "English", 6200, 4500, "Bronze", 19, 18200, 4200, 150, email = "samantha@gmail.com", passwordKey = "samantha123"),
                User("user_shakib", "Shakib", "https://images.unsplash.com/photo-1519345182560-3f2917c472ef?auto=format&fit=crop&q=80&w=200", "Cozy lounge chat for selective minds.", "Male", "Bangladesh", "Bangla", 180, 1400, "None", 8, 7200, 850, 400, email = "shakib@gmail.com", passwordKey = "shakib123"),
                User("user_rival", "Anik", "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?auto=format&fit=crop&q=80&w=200", "Challenge me to PK! ⚔️ Keep sending rockets.", "Male", "Malaysia", "Bangla", 4200, 12000, "Gold", 33, 32500, 9800, 310, email = "anik@gmail.com", passwordKey = "anik123")
            )
            users.forEach { tikkoDao.insertUser(it) }

            // 3. Seed default Rooms
            val rooms = listOf(
                LiveRoom(
                    id = "room_rifa_live",
                    title = "BD Voice Fest 🎉 Sing & Chat",
                    ownerId = "user_rifa",
                    ownerName = "Rifa",
                    ownerAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200",
                    type = "Audio Live",
                    viewerCount = 840,
                    tag = "Music"
                ),
                LiveRoom(
                    id = "room_fahim_lobby",
                    title = "Adda Hub ☕ Group Chat Open Mic",
                    ownerId = "user_fahim",
                    ownerName = "Fahim",
                    ownerAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    type = "Voice Chat",
                    viewerCount = 220,
                    tag = "Chat"
                ),
                LiveRoom(
                    id = "room_niloy_battle",
                    title = "Gaming PK Battle ⚔️ BD vs MY!!",
                    ownerId = "user_niloy",
                    ownerName = "Niloy",
                    ownerAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200",
                    type = "Video Live",
                    viewerCount = 1530,
                    tag = "PK",
                    pkStreamerId = "user_rival",
                    pkStreamerName = "Anik",
                    pkScoreSelf = 950,
                    pkScoreRival = 1200
                ),
                LiveRoom(
                    id = "room_samantha_melodies",
                    title = "Acoustic Night & Melodies 🎸",
                    ownerId = "user_samantha",
                    ownerName = "Samantha",
                    ownerAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&q=80&w=200",
                    type = "Audio Live",
                    viewerCount = 450,
                    tag = "Music"
                ),
                LiveRoom(
                    id = "room_shakib_secure",
                    title = "VIP Lounge 🔒 Password (1234)",
                    ownerId = "user_shakib",
                    ownerName = "Shakib",
                    ownerAvatar = "https://images.unsplash.com/photo-1519345182560-3f2917c472ef?auto=format&fit=crop&q=80&w=200",
                    type = "Voice Chat",
                    password = "1234",
                    viewerCount = 15,
                    tag = "Trending"
                )
            )
            rooms.forEach { tikkoDao.insertRoom(it) }

            // 4. Seed default Guest slots for Voice Chat rooms
            // Let's seed slots for Fahim's Adda Hub room
            tikkoDao.insertGuest(RoomGuest(id = "room_fahim_lobby_1", roomId = "room_fahim_lobby", slotIndex = 1, userId = "user_rifa", userName = "Rifa", userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200"))
            tikkoDao.insertGuest(RoomGuest(id = "room_fahim_lobby_2", roomId = "room_fahim_lobby", slotIndex = 2, userId = "user_samantha", userName = "Samantha", userAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&q=80&w=200"))
            tikkoDao.insertGuest(RoomGuest(id = "room_fahim_lobby_3", roomId = "room_fahim_lobby", slotIndex = 3, userId = null, userName = null, userAvatar = null))
            tikkoDao.insertGuest(RoomGuest(id = "room_fahim_lobby_4", roomId = "room_fahim_lobby", slotIndex = 4, userId = null, userName = null, userAvatar = null))
            tikkoDao.insertGuest(RoomGuest(id = "room_fahim_lobby_5", roomId = "room_fahim_lobby", slotIndex = 5, userId = null, userName = null, userAvatar = null))
            tikkoDao.insertGuest(RoomGuest(id = "room_fahim_lobby_6", roomId = "room_fahim_lobby", slotIndex = 6, userId = null, userName = null, userAvatar = null))

            // 5. Seed standard Gifts
            val gifts = listOf(
                Gift("gift_rose", "Rose", 10, "🌹", "Float", "Regular"),
                Gift("gift_love", "Heart Balloon", 50, "🎈", "Hearts", "Regular"),
                Gift("gift_shield", "VIP Shield", 200, "🛡️", "Sparkle", "Regular"),
                Gift("gift_crown", "Supreme Crown", 500, "👑", "Sparkle", "Luxury"),
                Gift("gift_sports_car", "Hyper Car", 2000, "🏎️", "Blast", "Exclusive"),
                Gift("gift_private_jet", "VIP Private Jet", 5000, "🛩️", "Blast", "Exclusive"),
                Gift("gift_unicorn", "Dream Unicorn", 10000, "🦄", "Float", "Exclusive")
            )
            gifts.forEach { tikkoDao.insertGift(it) }

            // 6. Seed mock transaction history for myUser
            val initialHistory = listOf(
                WalletTransaction(userId = "user_me", type = "Buy Coins", amount = 10000, currency = "Coins", description = "Purchased 10,000 Coins via bKash", timestamp = System.currentTimeMillis() - 86400000 * 2, status = "Completed"),
                WalletTransaction(userId = "user_me", type = "Buy Coins", amount = 15000, currency = "Coins", description = "Purchased 15,000 Coins via Nagad", timestamp = System.currentTimeMillis() - 86400000, status = "Completed"),
                WalletTransaction(userId = "user_me", type = "VIP Purchase", amount = -12000, currency = "Coins", description = "Subscribed to VIP Silver membership", timestamp = System.currentTimeMillis() - 43200000, status = "Completed"),
                WalletTransaction(userId = "user_me", type = "Gift Given", amount = -500, currency = "Coins", description = "Sent Supreme Crown to Rifa in Audio room", timestamp = System.currentTimeMillis() - 3600000, status = "Completed")
            )
            initialHistory.forEach { tikkoDao.insertTransaction(it) }

            // 7. Seed some initial chat chat messages for rooms
            tikkoDao.insertMessage(ChatMessage(roomId = "room_rifa_live", senderId = "user_rifa", senderName = "Rifa", senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=200", senderVip = "Silver", message = "Welcome to BD Voice Fest! Leave your song requests below! 🎤"))
            tikkoDao.insertMessage(ChatMessage(roomId = "room_rifa_live", senderId = "user_samantha", senderName = "Samantha", senderAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&q=80&w=200", senderVip = "Bronze", message = "Your voice is amazing Rifa!! 👏❤️"))
            tikkoDao.insertMessage(ChatMessage(roomId = "room_rifa_live", senderId = "system", senderName = "System", senderAvatar = "", senderVip = "None", message = "Samantha sent Rose 🌹 to Rifa!", isSystemMessage = true))
        }
    }

    // Gifting operation
    suspend fun sendGift(roomId: String, giftId: String, currentUserId: String, targetUserId: String): Boolean = withContext(Dispatchers.IO) {
        val currentUser = tikkoDao.getUserById(currentUserId) ?: return@withContext false
        val targetUser = tikkoDao.getUserById(targetUserId) ?: return@withContext false
        val gift = tikkoDao.getGiftById(giftId) ?: return@withContext false

        if (currentUser.coins < gift.coinsPrice) return@withContext false

        // Deduct coins from sender, increase sender exp
        val newSenderCoins = currentUser.coins - gift.coinsPrice
        val newSenderExp = currentUser.exp + gift.coinsPrice
        // Level up formula: exp / 1000 + 1
        val newSenderLevel = (newSenderExp / 1000) + 1
        val updatedSender = currentUser.copy(
            coins = newSenderCoins,
            exp = newSenderExp,
            level = if (newSenderLevel > currentUser.level) newSenderLevel else currentUser.level
        )
        tikkoDao.updateUser(updatedSender)

        // Add diamonds to receiver (convert 50% of gift coins value to diamonds)
        val diamondsEarned = (gift.coinsPrice * 0.5f).toInt().coerceAtLeast(1)
        val updatedReceiver = targetUser.copy(
            diamonds = targetUser.diamonds + diamondsEarned,
            exp = targetUser.exp + gift.coinsPrice, // receiver gets exp too!
            level = ((targetUser.exp + gift.coinsPrice) / 1000) + 1
        )
        tikkoDao.updateUser(updatedReceiver)

        // Insert Transaction Logs
        tikkoDao.insertTransaction(
            WalletTransaction(
                userId = currentUserId,
                type = "Gift Given",
                amount = -gift.coinsPrice,
                currency = "Coins",
                description = "Sent ${gift.name} ${gift.emojiIcon} to ${targetUser.name}"
            )
        )
        tikkoDao.insertTransaction(
            WalletTransaction(
                userId = targetUserId,
                type = "Gift Received",
                amount = diamondsEarned,
                currency = "Diamonds",
                description = "Received ${gift.name} ${gift.emojiIcon} from ${currentUser.name}"
            )
        )

        // Insert System Message in current room
        tikkoDao.insertMessage(
            ChatMessage(
                roomId = roomId,
                senderId = "system_gift",
                senderName = "Gift",
                senderAvatar = "",
                senderVip = "",
                message = "${currentUser.name} sent ${gift.name} ${gift.emojiIcon} to ${targetUser.name}!",
                isSystemMessage = true
            )
        )

        // If it is a PK battle room, update PK scores!
        val room = tikkoDao.getRoomById(roomId)
        if (room != null && room.pkStreamerId != null) {
            if (targetUserId == room.ownerId) {
                // Sent to room owner
                val updatedRoom = room.copy(pkScoreSelf = room.pkScoreSelf + gift.coinsPrice)
                tikkoDao.updateRoom(updatedRoom)
            } else if (targetUserId == room.pkStreamerId) {
                // Sent to pk model rival
                val updatedRoom = room.copy(pkScoreRival = room.pkScoreRival + gift.coinsPrice)
                tikkoDao.updateRoom(updatedRoom)
            }
        }

        return@withContext true
    }

    // Direct room messaging
    suspend fun postChatMessage(roomId: String, senderId: String, senderName: String, senderAvatar: String, senderVip: String, text: String) = withContext(Dispatchers.IO) {
        val msg = ChatMessage(
            roomId = roomId,
            senderId = senderId,
            senderName = senderName,
            senderAvatar = senderAvatar,
            senderVip = senderVip,
            message = text,
            isSystemMessage = false
        )
        tikkoDao.insertMessage(msg)
    }

    // Private Message
    suspend fun postPrivateMessage(senderId: String, receiverId: String, senderName: String, senderAvatar: String, senderVip: String, messageText: String) = withContext(Dispatchers.IO) {
        val msg = ChatMessage(
            roomId = null, // null identifies as Private message
            senderId = senderId,
            senderName = senderName,
            senderAvatar = senderAvatar,
            senderVip = receiverId, // Storing receiverId in senderVip as an elegant schema trick for filtering
            message = messageText,
            isSystemMessage = false
        )
        tikkoDao.insertMessage(msg)
    }

    // Room Host Controls
    suspend fun createRoom(title: String, ownerId: String, ownerName: String, ownerAvatar: String, type: String, password: String = ""): String = withContext(Dispatchers.IO) {
        val newRoomId = "room_${System.currentTimeMillis()}"
        val room = LiveRoom(
            id = newRoomId,
            title = title,
            ownerId = ownerId,
            ownerName = ownerName,
            ownerAvatar = ownerAvatar,
            type = type,
            password = password,
            viewerCount = 1,
            tag = if (type == "Video Live") "PK" else if (type == "Audio Live") "Music" else "Chat"
        )
        tikkoDao.insertRoom(room)

        // Seed 15 default guest empty seats matching the board layout perfectly
        for (i in 1..15) {
            tikkoDao.insertGuest(RoomGuest(id = "${newRoomId}_${i}", roomId = newRoomId, slotIndex = i, userId = null, userName = null, userAvatar = null, isMuted = false))
        }

        return@withContext newRoomId
    }

    // Join room guest seating
    suspend fun joinGuestSeat(roomId: String, slotIndex: Int, user: User): Boolean = withContext(Dispatchers.IO) {
        tikkoDao.insertGuest(
            RoomGuest(
                id = "${roomId}_${slotIndex}",
                roomId = roomId,
                slotIndex = slotIndex,
                userId = user.id,
                userName = user.name,
                userAvatar = user.avatar,
                isMuted = false
            )
        )
        // Send a system message indicating seat taken
        tikkoDao.insertMessage(
            ChatMessage(
                roomId = roomId,
                senderId = "system",
                senderName = "System",
                senderAvatar = "",
                senderVip = "",
                message = "${user.name} joined Guest Seat #$slotIndex Mic 🎙️",
                isSystemMessage = true
            )
        )
        return@withContext true
    }

    // Leave seat
    suspend fun leaveGuestSeat(roomId: String, slotIndex: Int, userName: String) = withContext(Dispatchers.IO) {
        tikkoDao.insertGuest(
            RoomGuest(
                id = "${roomId}_${slotIndex}",
                roomId = roomId,
                slotIndex = slotIndex,
                userId = null,
                userName = null,
                userAvatar = null
            )
        )
        tikkoDao.insertMessage(
            ChatMessage(
                roomId = roomId,
                senderId = "system",
                senderName = "System",
                senderAvatar = "",
                senderVip = "",
                message = "$userName left the mic slot.",
                isSystemMessage = true
            )
        )
    }

    // Mute/Unmute seat
    suspend fun toggleGuestMute(roomId: String, slotIndex: Int, isMuted: Boolean) = withContext(Dispatchers.IO) {
        tikkoDao.setGuestMuted(roomId, slotIndex, isMuted)
    }

    // Wallet transaction - Buy Coins (with simulated payment gateway bKash, Nagad, etc.)
    suspend fun purchaseCoins(userId: String, coinsAmount: Int, costBdt: Double, gatewayName: String): Boolean = withContext(Dispatchers.IO) {
        val currentUser = tikkoDao.getUserById(userId) ?: return@withContext false
        val updatedUser = currentUser.copy(coins = currentUser.coins + coinsAmount)
        tikkoDao.updateUser(updatedUser)

        tikkoDao.insertTransaction(
            WalletTransaction(
                userId = userId,
                type = "Buy Coins",
                amount = coinsAmount,
                currency = "Coins",
                description = "Recharged $coinsAmount Coins via $gatewayName (Paid ৳$costBdt)"
            )
        )
        return@withContext true
    }

    // Wallet transaction - VIP purchase
    suspend fun purchaseVip(userId: String, vipTier: String, costCoins: Int): Boolean = withContext(Dispatchers.IO) {
        val currentUser = tikkoDao.getUserById(userId) ?: return@withContext false
        if (currentUser.coins < costCoins) return@withContext false

        val updatedUser = currentUser.copy(
            coins = currentUser.coins - costCoins,
            vipBadge = vipTier
        )
        tikkoDao.updateUser(updatedUser)

        tikkoDao.insertTransaction(
            WalletTransaction(
                userId = userId,
                type = "VIP Purchase",
                amount = -costCoins,
                currency = "Coins",
                description = "Purchased $vipTier VIP Package"
            )
        )
        return@withContext true
    }

    // Wallet transaction - Place withdraw request (Diamonds to BDT converter)
    suspend fun requestWithdrawal(userId: String, diamondsToRedeem: Int, amountBdt: Double, gatewayName: String, accountNo: String): Boolean = withContext(Dispatchers.IO) {
        val currentUser = tikkoDao.getUserById(userId) ?: return@withContext false
        if (currentUser.diamonds < diamondsToRedeem) return@withContext false

        // Deduct diamonds instantly, register pending tx log
        val updatedUser = currentUser.copy(diamonds = currentUser.diamonds - diamondsToRedeem)
        tikkoDao.updateUser(updatedUser)

        tikkoDao.insertTransaction(
            WalletTransaction(
                userId = userId,
                type = "Withdraw Request",
                amount = -diamondsToRedeem,
                currency = "Diamonds",
                description = "Withdrawal request for ৳$amountBdt BDT via $gatewayName to $accountNo",
                status = "Pending"
            )
        )
        return@withContext true
    }

    // Admin Panel Actions
    suspend fun insertUserAdmin(user: User) = withContext(Dispatchers.IO) {
        tikkoDao.insertUser(user)
    }

    suspend fun suspendUser(userId: String, isSuspended: Boolean) = withContext(Dispatchers.IO) {
        val user = tikkoDao.getUserById(userId) ?: return@withContext
        tikkoDao.updateUser(user.copy(isSuspended = isSuspended))
    }

    suspend fun verifyUser(userId: String, isVerified: Boolean) = withContext(Dispatchers.IO) {
        val user = tikkoDao.getUserById(userId) ?: return@withContext
        tikkoDao.updateUser(user.copy(isVerified = isVerified))
    }

    suspend fun deleteRoomByAdmin(roomId: String) = withContext(Dispatchers.IO) {
        tikkoDao.deleteRoomById(roomId)
        tikkoDao.clearGuestsForRoom(roomId)
    }

    suspend fun deleteUserByAdmin(userId: String) = withContext(Dispatchers.IO) {
        tikkoDao.deleteUserById(userId)
    }

    suspend fun approveWithdrawal(transactionId: Int) = withContext(Dispatchers.IO) {
        // Find the transaction (Dao doesn't have direct find but we could write customized or get all first)
        val list = tikkoDao.getAllTransactionsFlow().firstOrNull() ?: return@withContext
        val tx = list.find { it.id == transactionId } ?: return@withContext
        tikkoDao.updateTransaction(tx.copy(status = "Approved"))
    }

    suspend fun rejectWithdrawal(transactionId: Int) = withContext(Dispatchers.IO) {
        val list = tikkoDao.getAllTransactionsFlow().firstOrNull() ?: return@withContext
        val tx = list.find { it.id == transactionId } ?: return@withContext
        tikkoDao.updateTransaction(tx.copy(status = "Rejected"))
        
        // Return diamonds back to the user
        val currentUser = tikkoDao.getUserById(tx.userId)
        if (currentUser != null && tx.currency == "Diamonds") {
            // tx.amount is negative (e.g. -200 diamonds)
            val refundDiamonds = -tx.amount
            tikkoDao.updateUser(currentUser.copy(diamonds = currentUser.diamonds + refundDiamonds))
        }
    }

    // PK Battle scoring - interactive timer ticks simulated scores
    suspend fun simulatePkScores(roomId: String) = withContext(Dispatchers.IO) {
        val room = tikkoDao.getRoomById(roomId)
        if (room != null && room.pkStreamerId != null) {
            val updated = room.copy(
                pkScoreSelf = room.pkScoreSelf + (10..50).random(),
                pkScoreRival = room.pkScoreRival + (10..50).random()
            )
            tikkoDao.updateRoom(updated)
        }
    }

    // Simulate viewers and chat in active rooms for dynamic feeling
    suspend fun simulateViewerActivity(roomId: String) = withContext(Dispatchers.IO) {
        val room = tikkoDao.getRoomById(roomId) ?: return@withContext
        val viewerChange = (-5..8).random()
        val newViewerCount = (room.viewerCount + viewerChange).coerceAtLeast(10)
        tikkoDao.updateRoom(room.copy(viewerCount = newViewerCount))

        // Trigger a random user comment 30% of the time
        if ((1..10).random() > 7) {
            val randomUsers = listOf(
                Pair("Fahim", "🔥 This stream is awesome!"),
                Pair("Samantha", "Awesome vibes here 🎶🎻"),
                Pair("Rifa", "Can you sing dynamic tracks?"),
                Pair("Anik", "Let's level up!"),
                Pair("Shakib", "Tikko BD is going viral! 🚀🇧🇩")
            )
            val pick = randomUsers.random()
            tikkoDao.insertMessage(
                ChatMessage(
                    roomId = roomId,
                    senderId = "system_user",
                    senderName = pick.first,
                    senderAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200",
                    senderVip = "None",
                    message = pick.second
                )
            )
        }
    }
}
