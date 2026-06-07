package com.example.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.User
import com.example.data.model.LiveRoom
import com.example.data.model.RoomGuest
import com.example.data.model.ChatMessage
import com.example.data.model.Gift
import com.example.data.model.WalletTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TikkoDao {

    // Users
    @Query("SELECT * FROM users ORDER BY level DESC")
    fun getAllUsersFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): Flow<User?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentUserFlow(): Flow<User?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUser(): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)


    // Live Rooms
    @Query("SELECT * FROM live_rooms WHERE isLive = 1")
    fun getActiveRoomsFlow(): Flow<List<LiveRoom>>

    @Query("SELECT * FROM live_rooms WHERE id = :roomId LIMIT 1")
    suspend fun getRoomById(roomId: String): LiveRoom?

    @Query("SELECT * FROM live_rooms WHERE id = :roomId LIMIT 1")
    fun getRoomByIdFlow(roomId: String): Flow<LiveRoom?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: LiveRoom)

    @Update
    suspend fun updateRoom(room: LiveRoom)

    @Query("DELETE FROM live_rooms WHERE id = :roomId")
    suspend fun deleteRoomById(roomId: String)

    @Query("DELETE FROM live_rooms")
    suspend fun clearAllRooms()


    // Room Guests Mics
    @Query("SELECT * FROM room_guests WHERE roomId = :roomId ORDER BY slotIndex ASC")
    fun getGuestsForRoomFlow(roomId: String): Flow<List<RoomGuest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuest(guest: RoomGuest)

    @Query("DELETE FROM room_guests WHERE roomId = :roomId AND slotIndex = :slotIndex")
    suspend fun removeGuestBySlot(roomId: String, slotIndex: Int)

    @Query("DELETE FROM room_guests WHERE roomId = :roomId")
    suspend fun clearGuestsForRoom(roomId: String)

    @Query("UPDATE room_guests SET isMuted = :isMuted WHERE roomId = :roomId AND slotIndex = :slotIndex")
    suspend fun setGuestMuted(roomId: String, slotIndex: Int, isMuted: Boolean)


    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun getMessagesForRoomFlow(roomId: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE roomId IS NULL AND ((senderId = :myId AND senderVip = :otherId) OR (senderId = :otherId AND senderVip = :myId)) ORDER BY timestamp ASC")
    fun getPrivateMessagesFlow(myId: String, otherId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Int)


    // Gifts
    @Query("SELECT * FROM gifts ORDER BY coinsPrice ASC")
    fun getAllGiftsFlow(): Flow<List<Gift>>

    @Query("SELECT * FROM gifts WHERE id = :giftId LIMIT 1")
    suspend fun getGiftById(giftId: String): Gift?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGift(gift: Gift)

    @Query("DELETE FROM gifts WHERE id = :giftId")
    suspend fun deleteGiftById(giftId: String)


    // Transactions
    @Query("SELECT * FROM wallet_transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<WalletTransaction>>

    @Query("SELECT * FROM wallet_transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactionsForUserFlow(userId: String): Flow<List<WalletTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransaction)

    @Update
    suspend fun updateTransaction(transaction: WalletTransaction)
}

@Database(
    entities = [
        User::class,
        LiveRoom::class,
        RoomGuest::class,
        ChatMessage::class,
        Gift::class,
        WalletTransaction::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tikkoDao(): TikkoDao
}
