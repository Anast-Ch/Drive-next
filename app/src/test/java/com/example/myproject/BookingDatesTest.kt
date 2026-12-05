package com.example.myproject

import com.example.myproject.data.remote.BookingDates
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class BookingDatesTest {
    @Test
    fun convertsMoscowTimeToServerAndBack() {
        val local = LocalDateTime.parse("2030-01-02T08:00:00")

        assertEquals("2030-01-02T08:00+03:00", BookingDates.toServer(local))
        assertEquals(local, LocalDateTime.parse(BookingDates.fromServer("2030-01-02T05:00:00Z")))
        assertEquals(local, LocalDateTime.parse(BookingDates.fromServer("2030-01-02T05:00:00+00:00")))
    }
}
