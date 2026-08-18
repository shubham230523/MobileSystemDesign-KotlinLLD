import java.util.UUID

/**
* The coordinator for the ticket booking system 
*/
class BookingSystem(
    private val bookingService: BookingService,
    private val inventoryManager: InventoryManager, 
    private val bookingRepository: BookingRepository
) {
    /**
    * Orchestrates the end-to-end flow from selection to confirmation
    */
    fun bookTickets(user: User, show: Show, seatIds: List<String>, paymentMethod: PaymentMethod) {
        try {
            println("--- Starting Booking for ${user.email} ---")

            // 1. Create the booking and lock steat 
            val booking = bookingService.createBooking(user, show.id, seatIds)
            bookingRepository.save(booking)
            println("Booking created with ID: ${booking.id}. Seats locked for 10 minutes.")

            // 2. Process payment and finalize 
            bookingService.payAndConfirm(booking.id, paymentMethod)
        } catch (e: Exception){
            println("Booking failed: ${e.message}")
        }
    }
}