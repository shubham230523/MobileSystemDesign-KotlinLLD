class BookingCleanupWorker(
    private val inventoryManager: InventoryManager, 
    private val bookingRepository: BookingRepository
) {
    fun cleanupExpiredBookings() {
        val expiredBookings = bookingRepository.findExpired(Instant.now())
        expiredBookings.forEach { booking -> 
            booking.status = BookingStatus.EXPIRED
            inventoryManager.releaseSeats(booking.seats)
            println("Release seats for expired booking: ${booking.id}")
        }
    }
}