package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.TikkoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TikkoViewModel(private val repository: TikkoRepository) : ViewModel() {

    // Main Flows
    val allUsers: StateFlow<List<User>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeRooms: StateFlow<List<LiveRoom>> = repository.activeRoomsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<WalletTransaction>> = repository.allTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGifts: StateFlow<List<Gift>> = repository.allGiftsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<User?> = repository.getCurrentUserFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current State inside active room
    private val _currentRoomId = MutableStateFlow<String?>(null)
    val currentRoomId: StateFlow<String?> = _currentRoomId.asStateFlow()

    val currentRoom: StateFlow<LiveRoom?> = _currentRoomId
        .flatMapLatest { id ->
            if (id != null) repository.getRoomByIdFlow(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentRoomGuests: StateFlow<List<RoomGuest>> = _currentRoomId
        .flatMapLatest { id ->
            if (id != null) repository.getGuestsForRoomFlow(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentRoomMessages: StateFlow<List<ChatMessage>> = _currentRoomId
        .flatMapLatest { id ->
            if (id != null) repository.getMessagesForRoomFlow(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Private Direct Message State
    private val _selectedChatUserId = MutableStateFlow<String?>(null)
    val selectedChatUserId: StateFlow<String?> = _selectedChatUserId.asStateFlow()

    val privateMessages: StateFlow<List<ChatMessage>> = combine(_selectedChatUserId, currentUser) { otherId, current ->
        if (otherId != null && current != null) {
            Pair(current.id, otherId)
        } else {
            null
        }
    }.flatMapLatest { pair ->
        if (pair != null) {
            repository.getPrivateMessagesFlow(pair.first, pair.second)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // Simulation Jobs inside active streams to make them feel deeply interactive
    private var simulationJob: Job? = null

    init {
        // Initial database seed
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
        }
    }

    // Join and Leave Room Controls
    fun joinRoom(roomId: String) {
        _currentRoomId.value = roomId
        startSimulation(roomId)
    }

    fun leaveRoom() {
        stopSimulation()
        _currentRoomId.value = null
    }

    // Start live simulation ticks
    private fun startSimulation(roomId: String) {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (true) {
                delay(4000)
                // Simulate active streamer viewer count and comment additions
                repository.simulateViewerActivity(roomId)
                // Simulate relative PK balance scores in real-time
                repository.simulatePkScores(roomId)
            }
        }
    }

    private fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
    }

    fun loginWithEmail(email: String, passwordKey: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = repository.loginWithEmail(email, passwordKey)
            if (user != null) {
                onResult(true, "Successfully logged in as ${user.name} 🚀")
            } else {
                onResult(false, "Invalid credentials or user offline!")
            }
        }
    }

    fun registerUser(email: String, passwordKey: String, name: String, gender: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val newUser = repository.registerUser(email, passwordKey, name, gender)
                onResult(true, "Successfully registered ${newUser.name}! Welcome to Tikko 🇧🇩")
            } catch (e: Exception) {
                onResult(false, "Registration Failed: ${e.localizedMessage}")
            }
        }
    }

    fun logoutCurrentUser() {
        viewModelScope.launch {
            repository.logoutCurrentUser()
        }
    }

    // Send a message inside room chat
    fun sendRoomMessage(text: String) {
        val rId = _currentRoomId.value ?: return
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.postChatMessage(
                roomId = rId,
                senderId = user.id,
                senderName = user.name,
                senderAvatar = user.avatar,
                senderVip = user.vipBadge,
                text = text
            )
        }
    }

    // Send Private Message
    fun sendPrivateMessage(receiverId: String, text: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.postPrivateMessage(
                senderId = user.id,
                receiverId = receiverId,
                senderName = user.name,
                senderAvatar = user.avatar,
                senderVip = user.vipBadge,
                messageText = text
            )
        }
    }

    fun selectChatUser(userId: String?) {
        _selectedChatUserId.value = userId
    }

    // Gifting Mechanics
    fun sendGift(giftId: String, targetUserId: String, onCompleted: (Boolean) -> Unit) {
        val rId = _currentRoomId.value ?: return
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val success = repository.sendGift(rId, giftId, user.id, targetUserId)
            onCompleted(success)
        }
    }

    // Mic claims inside Voice Chat rooms
    fun claimGuestMicSeat(slotIndex: Int) {
        val rId = _currentRoomId.value ?: return
        val user = currentUser.value ?: return
        // Ensure user is not already seated on another slot
        viewModelScope.launch {
            val currentGuests = currentRoomGuests.value
            val isAlreadySeated = currentGuests.any { it.userId == user.id }
            if (!isAlreadySeated) {
                repository.joinGuestSeat(rId, slotIndex, user)
            }
        }
    }

    fun leaveGuestMicSeat(slotIndex: Int) {
        val rId = _currentRoomId.value ?: return
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.leaveGuestSeat(rId, slotIndex, user.name)
        }
    }

    fun toggleMicMute(slotIndex: Int, isMuted: Boolean) {
        val rId = _currentRoomId.value ?: return
        viewModelScope.launch {
            repository.toggleGuestMute(rId, slotIndex, isMuted)
        }
    }

    // Wallet recharge
    fun rechargeCoins(amount: Int, costBdt: Double, gateway: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.purchaseCoins(user.id, amount, costBdt, gateway)
        }
    }

    // Buy VIP Status
    fun buyVip(tier: String, priceInCoins: Int, onCompleted: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val success = repository.purchaseVip(user.id, tier, priceInCoins)
            onCompleted(success)
        }
    }

    // Spend user coins
    fun spendCoins(costCoins: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(coins = (user.coins - costCoins).coerceAtLeast(0))
            repository.insertUserAdmin(updatedUser)
        }
    }

    // Spend user diamonds
    fun spendDiamonds(costDiamonds: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(diamonds = (user.diamonds - costDiamonds).coerceAtLeast(0))
            repository.insertUserAdmin(updatedUser)
        }
    }

    // Place withdrawal request (Diamonds -> Cash BDT)
    fun requestWithdraw(diamonds: Int, payoutGateway: String, mobileAccountNo: String, onCompleted: (Boolean) -> Unit) {
        val user = currentUser.value ?: return
        val estimatedBdt = diamonds * 0.5
        viewModelScope.launch {
            val success = repository.requestWithdrawal(
                userId = user.id,
                diamondsToRedeem = diamonds,
                amountBdt = estimatedBdt,
                gatewayName = payoutGateway,
                accountNo = mobileAccountNo
            )
            onCompleted(success)
        }
    }

    // Start Live Stream/Voice Chat hosted by me!
    fun startNewStream(title: String, type: String, passwordEntered: String, onCreated: (String) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val newRoomId = repository.createRoom(
                title = title,
                ownerId = user.id,
                ownerName = user.name,
                ownerAvatar = user.avatar,
                type = type,
                password = passwordEntered
            )
            onCreated(newRoomId)
        }
    }

    // Profile Updates
    fun updateProfile(name: String, bio: String, gender: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.insertUserAdmin(
                user.copy(
                    name = name,
                    bio = bio,
                    gender = gender
                )
            )
        }
    }

    fun updateProfileAvatar(avatarUrl: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.insertUserAdmin(
                user.copy(avatar = avatarUrl)
            )
        }
    }

    override fun onCleared() {
        stopSimulation()
        super.onCleared()
    }
}
