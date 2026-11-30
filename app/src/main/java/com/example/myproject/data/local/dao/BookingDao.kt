package com.example.myproject.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myproject.data.local.entity.BookingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE ownerEmail = :email ORDER BY CASE WHEN status = 'ACTIVE' THEN 0 ELSE 1 END, startAt DESC, id DESC")
    fun observeAll(email: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE ownerEmail = :email AND id = :id LIMIT 1")
    fun observeById(email: String, id: Long): Flow<BookingEntity?>

    @Insert
    suspend fun insert(booking: BookingEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSeeds(bookings: List<BookingEntity>): List<Long>

    @Query("UPDATE bookings SET status = 'COMPLETED' WHERE ownerEmail = :email AND status = 'ACTIVE' AND endAt <= :now")
    suspend fun completeExpired(email: String, now: String): Int

    @Query("UPDATE bookings SET status = 'CANCELLED', cancelledAt = :now WHERE ownerEmail = :email AND id = :id AND status = 'ACTIVE' AND endAt > :now")
    suspend fun cancel(email: String, id: Long, now: String): Int
}
