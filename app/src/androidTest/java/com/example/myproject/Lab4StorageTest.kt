package com.example.myproject

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myproject.data.local.AppDatabase
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.FavoritesPreferences
import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.model.BookingStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class Lab4StorageTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun profileAndFavoritesAreAccountScoped() {
        val prefix = UUID.randomUUID().toString()
        val a = "$prefix-a@example.com"
        val b = "$prefix-b@example.com"

        AuthPreferences(context, a).saveProfile("Alice", "Test", "Test")
        AuthPreferences(context, a).saveLicenseNumber("1234567890")
        AuthPreferences(context, b).saveProfile("Bob", "Test", "Test")

        assertEquals("Alice", AuthPreferences(context, " ${a.uppercase()} ").getFirstName())
        assertEquals("1234567890", AuthPreferences(context, a).getLicenseNumber())
        assertEquals("Bob", AuthPreferences(context, b).getFirstName())
        assertNull(AuthPreferences(context, b).getLicenseNumber())

        FavoritesPreferences(context, a).setFavorite(1, true)
        assertEquals(setOf(1), FavoritesPreferences(context, a).getIds())
        assertTrue(FavoritesPreferences(context, b).getIds().isEmpty())

        FavoritesPreferences(context, a).setFavorite(1, false)
        assertTrue(FavoritesPreferences(context, a).getIds().isEmpty())
    }

    @Test
    fun bookingsAreIsolatedAndSeedsDoNotDuplicate() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.bookingDao()
            val booking = BookingEntity(
                ownerEmail = "a@example.com", carId = 1,
                startAt = "2030-01-01T08:00:00", endAt = "2030-01-02T08:00:00",
                driverName = "Test", licenseNumber = "1234567890",
                pricePerDay = 2500, totalPrice = 2800, seedKey = "active"
            )

            val id = dao.insertSeeds(listOf(booking)).single()
            assertTrue(id > 0)
            assertEquals(-1L, dao.insertSeeds(listOf(booking)).single())
            assertEquals(1, dao.observeAll("a@example.com").first().size)
            assertTrue(dao.observeAll("b@example.com").first().isEmpty())

            assertEquals(0, dao.cancel("b@example.com", id, "2029-12-31T08:00:00"))
            assertEquals(1, dao.cancel("a@example.com", id, "2029-12-31T08:00:00"))
            assertEquals(0, dao.completeExpired("a@example.com", "2031-01-01T08:00:00"))

            val cancelled = dao.observeById("a@example.com", id).first()!!
            assertEquals(BookingStatus.CANCELLED, cancelled.status)
            assertEquals("2029-12-31T08:00:00", cancelled.cancelledAt)
            assertEquals(booking.endAt, cancelled.endAt)

            val otherId = dao.insert(booking.copy(seedKey = null))
            assertEquals(1, dao.completeExpired("a@example.com", "2030-01-02T08:00:00"))
            assertEquals(BookingStatus.COMPLETED, dao.observeById("a@example.com", otherId).first()!!.status)
        } finally {
            db.close()
        }
    }
}
