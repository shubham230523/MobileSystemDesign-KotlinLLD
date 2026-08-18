import java.time.Instant 

sealed interface SeatState 

object Available : SeatState 

data class Locked(
    val lockedAt: Instant, 
    val lockedByUserId: String, 
    val ttlMinutes: Long = 10
): SeatState {
    fun isExpired(): Boolean = 
    Instant.now().isAfter(lockedAt.plusSeconds(ttlMinutes * 60))
}

data class Booked(
    val bookingId: String, 
    val confirmedAt: Instant
): SeatState 