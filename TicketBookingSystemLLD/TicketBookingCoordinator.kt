import java.time.Instant 
import java.util.UUID

// Type aliases to make code expressive and cleanly documented 
typealias BookingId = String 
typealias UserId = String
typealias ShowId = String

class BookingWorkflowException(message: String, cause: Throwable? = null): RuntimeException(message, cause)

/**
* Core Facade class orchestrating the entire lifecycle of the ticketing system. 
* This class coordinates between domain processors, repositories, and notification buses. 
*/
data TicketBookingCoordinator(
    private val bookingProcessor: BookingProcessor, 
    private val seatRepository: SeatRepository, 
    private val eventPublisher: SeatEventPublisher 
) {
    /**
    * Workflow 1: Initiate reservation
    * Secures the seats atomically, calculates runtime processing, and generates a pending invoice ledger.
    */
    fun initiateBookingWorkflow(
        userId: UserId, 
        showId: ShowId, 
        seatIds: List<String>, 
        pricingStrategy: PricingStrategy 
    ): Booking {
        return try {
            // 1. Delegate core domain state creation to the processor 
            val pendingBooking = bookingProcessor.createReservation(userId, showId, seatIds, pricingStrategy)

            // 2. Asynchronously notify the member-cache layer that these seats are now LOCKED 
            pendingBooking.seats.forEach { lockedSeat -> 
                eventPublisher.broadcastChange(lockedSeat.id, lockedSeat.state)
            }
            pendingBooking
        } catch (ex: Exception) {
            // Intercept downstream exceptions (e.g., SeatLockingException) and wrap into a cohesive workflow boundary 
            throw BookingWorkflowException("Failed to initiate booking workflow for user $userId on show $showId", ex)
        }
    }

    /**
    * Workflow 2: Process webhook payment sucess 
    * Trigger by an external payment service provider callback to seal and finalize the tickets 
    */
    fun completePaymentWorkflow(pendingBooking: Booking): Booking {
        return try {
            // 1. Transition seat states from Locked to Booked and generate secure tickets token 
            val confirmedBooking = bookingProcessor.confirmReservation(pendingBooking)

            // 2. Broadcast the absolute state change to clear near-instant caching layout globally 
            confirmedBooking.seats.forEach { bookedSeat -> 
                eventPublisher.broadcastChange(bookedSeat.id, bookedSeat.state)
            }

            // 3. Emit asynchronous events for transactional tracking (e.g., triggering SMS/Email confirmation handlers)
            println("Successfully completed booking ${confirmedBooking.id}. Emitting confirmation notifications...")

            confirmedBooking
        } catch (ex: Exception) {
            throw BookingWorkflowException("failed to complete payent workflow for booking ${pendingBooking.id}", ex)
        }
    }

    /**
    * Workflow 3: Handle Expiry / Abandonment (Saga Compensating Transaction)
    * Reverts changes if a payment is un-settled or abandoned before the TTL countdown hits zero. 
    */
    fun compensateExpiredBookingWorkflow(pendingBooking: Booking, reason: String){
        if(pendingBooking.status !is BookingStatus.PaymentPending) return 
        println("Compensating transaction initiated for booking ${pendingBooking.id}. Reason: $reason")
        pendingBooking.seats.forEach { lockedSeats -> 
            try {
                // Safely read current state to gurantee we do not overwrite a freshly confirmed purchase 
                val currentSeat = seatRepository.findById(lockedSeat.id)
                if(currentSeat?.state is Locked && (currentSeat.state as Locked).lockedByUserId == pendingBooking.userId){

                    // Reset database state back to available using the current version identifier
                    seatRepository.updateSeatState(
                        seatId = lockedSeat.id,
                        oldVersion = currentSeat.version,
                        newState = Available
                    )

                    // Synchronize cache clusters asynchronously 
                    eventPublisher.broadcastChange(lockedSeat.id, Available)
                } catch (ex: ConcurrentModificationException){
                    // If version mismatches here, another process (like a late payment success) already updated the seat. 
                    println("Optimistic lock skipped during compensation for seat ${lockedSeat.id}. State already mutated.")
                }
            }
        }
    }
}