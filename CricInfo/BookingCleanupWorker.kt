class BookingCleanupWorker(private val repository: BookingRepository){
    private val EXPIRATION_THRESHOLD_MS = 10*60*1000

    fun cleanupExpiredBookings() {
        val now = System.currentTimeMillis()
        val expiredBookings = repository.findPendingBookingsCreatedBefore(now - EXPIRATION_THRESHOLD_MS)
        
        expiredBookings.forEach { booking ->
            // Atomic operation: Set status to EXPIRED and release seats
            repository.releaseSeatsAndExpire(booking)
            println("Released seats for expired booking: ${booking.bookingId}")
        }
    }
}