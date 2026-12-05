package com.example.myproject

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myproject.data.local.AppDatabase
import com.example.myproject.data.local.AuthPreferences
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
    fun profileCacheIsAccountScoped() {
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
    }

    @Test
    fun bookingCacheIsAccountScopedAndRefreshReplacesOnlyOwner() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.bookingDao()
            val booking = BookingEntity(
                id = 1, ownerId = "a", carId = 1,
                startAt = "2030-01-01T08:00:00", endAt = "2030-01-02T08:00:00",
                driverName = "Test", licenseNumber = "1234567890",
                pricePerDay = 2500, totalPrice = 2800
            )
            dao.upsert(booking)
            dao.upsert(booking.copy(id = 2, ownerId = "b"))
            dao.replaceAll("a", listOf(booking.copy(status = BookingStatus.COMPLETED)))

            assertEquals(BookingStatus.COMPLETED, dao.observeById("a", 1).first()!!.status)
            assertNull(dao.observeById("b", 1).first())
            assertEquals(1, dao.observeAll("b").first().size)

            dao.replaceAll("a", emptyList())
            assertTrue(dao.observeAll("a").first().isEmpty())
            assertEquals(1, dao.observeAll("b").first().size)
        } finally {
            db.close()
        }
    }
}
