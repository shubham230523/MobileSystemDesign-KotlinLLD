interface BookingRepository {
    fun save(booking: Booking): Booking
    fun findById(id: String): Booking?
    fun findByRoom(roomNumber: String): List<Booking>
    fun delete(id: String)
}

// Example for in-memory implementation for testing 
class InMemoryBookingRepository: BookingRepository {
    private val storage = mutableMapOf<String, Booking>()

    override fun save(booking: Booking): Booking {
        storage[booking.id] = booking
        return booking
    }

    override fun findById(id: String): Booking? {
        return storage[id]
    }

    override fun findByRoom(roomNumber: String): List<Booking> {
        return storage.values.filter { it.room.number == roomNumber }
    }

    override fun delete(id: String) {
        storage.remove(id)
    }
}