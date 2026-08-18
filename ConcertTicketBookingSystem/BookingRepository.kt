class BookingRepository {
    private val bookings = ConcurrentHashMap<String, Booking>()

    fun save(booking: Booking) {
        bookings[booking.id] = booking
    }

    fun findById(id: String): Booking? = bookings[id]

    /*
    * Used by the background worker to find pending bookings that exceeded their TTL 
    */
    fun findExpiredBookings(now: java.time.Instant): List<Booking> {
        return bookings.values.filter {
            it.status == BookingStatus.PENDING && it.expiresAt.isBefore(now)
        }
    }
}