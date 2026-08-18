enum class SeatType { SILVER, GOLD, PLATINUM }

// Represents the physical asset in a Cinema Hall
data class PhysicalSeat(
    val id: String, 
    val row: String, 
    val number: Int, 
    val type: SeatType
)

// Bridges a physical seat to a specific show with its current live state 
data class ShowSeat(
    val physicalSeat: PhysicalSeat, 
    val showId: String, 
    val state: SeatState,
    val version: Long 
)