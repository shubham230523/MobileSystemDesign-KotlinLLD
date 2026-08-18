import java.time.LocalDateTime

data class BookingRecord(
    val bookingId: String, 
    val passenger: Passenger, 
    val flight: Flight, 
    val finalPrice: Double, 
    val bookingTime: LocalDateTime = LocalDateTime.now()
)

class BookingRepository {
    private val bookings = mutableMapOf<String, BookingRecord>()

    fun save(record: BookingRecord){
        bookings[record.bookingId] = record
    }

    fun get(bookingId: String): BookingRecord? = bookings[bookingId]

    fun remove(bookingId: String){
        bookings.remove(bookingId)
    }
}