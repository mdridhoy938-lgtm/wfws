package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val avatar: String,
    val bio: String,
    val gender: String,
    val country: String,
    val language: String,
    val coins: Int,
    val diamonds: Int,
    val vipBadge: String, // "None", "Bronze", "Silver", "Gold", "Diamond"
    val level: Int,
    val exp: Int,
    val followers: Int,
    val following: Int,
    val isSuspended: Boolean = false,
    val isVerified: Boolean = false,
    val isCurrentUser: Boolean = false,
    val email: String = "",
    val passwordKey: String = ""
) : Serializable

@Entity(tableName = "live_rooms")
data class LiveRoom(
    @PrimaryKey val id: String,
    val title: String,
    val ownerId: String,
    val ownerName: String,
    val ownerAvatar: String,
    val type: String, // "Audio Live", "Video Live", "Voice Chat"
    val password: String = "", // empty means public
    val viewerCount: Int = 0,
    val tag: String = "Chat", // "Trending", "Gaming", "Music", "Chat", "PK"
    val pkStreamerId: String? = null,
    val pkStreamerName: String? = null,
    val pkScoreSelf: Int = 0,
    val pkScoreRival: Int = 0,
    val isLive: Boolean = true
) : Serializable

@Entity(tableName = "room_guests")
data class RoomGuest(
    @PrimaryKey val id: String, // format: "${roomId}_${slotIndex}"
    val roomId: String,
    val slotIndex: Int, // Slot 1 to 15
    val userId: String?,
    val userName: String?,
    val userAvatar: String?,
    val isMuted: Boolean = false
) : Serializable

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: String?, // null for private chats or specific channels
    val senderId: String,
    val senderName: String,
    val senderAvatar: String,
    val senderVip: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSystemMessage: Boolean = false
) : Serializable

@Entity(tableName = "gifts")
data class Gift(
    @PrimaryKey val id: String,
    val name: String,
    val coinsPrice: Int,
    val emojiIcon: String,
    val animationType: String, // "Blast", "Float", "Sparkle", "Hearts"
    val category: String // "Regular", "Luxury", "Exclusive"
) : Serializable

@Entity(tableName = "wallet_transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val type: String, // "Buy Coins", "Gift Given", "Gift Received", "Withdraw Request", "VIP Purchase"
    val amount: Int,
    val currency: String, // "Coins", "Diamonds", "BDT"
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Completed" // "Completed", "Pending", "Approved", "Rejected"
) : Serializable
