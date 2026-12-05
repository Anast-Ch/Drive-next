package com.example.myproject.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myproject.data.local.entity.BookingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings WHERE ownerId = :owner ORDER BY CASE WHEN status = 'ACTIVE' THEN 0 ELSE 1 END, startAt DESC, id DESC")
    fun observeAll(owner: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE ownerId = :owner AND id = :id LIMIT 1")
    fun observeById(owner: String, id: Long): Flow<BookingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(bookings: List<BookingEntity>)

    @Query("DELETE FROM bookings WHERE ownerId = :owner")
    suspend fun clear(owner: String)

    @Transaction
    suspend fun replaceAll(owner: String, bookings: List<BookingEntity>) {
        require(bookings.all { it.ownerId == owner })

        clear(owner)
        upsertAll(bookings)
    }
}
