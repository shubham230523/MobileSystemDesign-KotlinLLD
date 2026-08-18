import java.time.Instant 
import java.util.UUID

// Command Pattern: Encapsulates the execution parameters for locking a seat 
data class LockSeatCommand(
    val seatId: String, 
    val userId: String, 
    val maxRetries: Int = 3,
    val initialDelayMillis: Long = 100
)

class SeatLockingException(message: String): RuntimeException(message)

class TicketBookingService(
    private val seatRepository: SeatRepository
) {
    /**
    * Attempts to lock a seat, automatically retrying if an optimistic locking version collision occurs.
    */
    fun executeLockSeat(command: LockSeatCommand): ShowSeat {
        var attempts = 0
        var currentDelay = command.initialDelayMillis 
        while(attempts < command.maxRetries){
            attempts++
            
            // 1. Fetch the absolute freshest state of the seat
            val currentSeat = seatRepository.findById(command.seatId)
            ?: throw IllegalStateException("Seat ID ${command.seatId} does not exist.")

            // 2. Business validation: Is the seat actually available to lock?
            if(currentSeat.state !is Available){
                // If it's already permanently booked or locked by someone else validly, abort immediately 
                if(currentSeat.state is Locked && !current.state.isExpired()) {
                    throw SeatLockingException("Seat is currently locked by another user.")
                }
                if(currentState.state is Booked){
                    throw SeatLockingException("Seat has already been permanently purchased.")
                }
            }

            // 3. Attempt the write using optimistic locking 
            try {
                val lockedState = Locked(lockedAt = Instant.now(), lockedByUserId = command.userId)
                // This will throw ConcurrentModificationException if the 'version' change in DB since step1 
                return seatRepository.updateSeatState(
                    seatId = currentSeat.id,
                    oldVersion = currentSeat.version, 
                    newState = lockedState
                )
            } catch (ex: ConcurrentModificationException){
                // Log the collision and wait before retrying 
                println("Optimistic lock collision on attempt $attempts for seat ${command.seatId}. Retrying...")
                if(attempts >= command.maxRetries) {
                    throw SeatLockingException("Failed to secure seat lock due to heavy traffic. please try again.")
                }
                Thread.sleep(currentDelay)
                currentDelay*=2 // Exponential backoff 
            }
        }
        throw SeatLockingException("Seat locking failed unexpectedly.")
    }
}