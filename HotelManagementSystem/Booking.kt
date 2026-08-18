data class Booking(
    val id: String, 
    val guest: Guest, 
    val room: Room, 
    val startTime: Instant, 
    val endTime: Instant, 
    val status: BookingStatus = BookingStatus.CONFIRMED
)