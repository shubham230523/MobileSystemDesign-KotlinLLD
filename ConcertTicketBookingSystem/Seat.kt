// Represents the physical location and properties of a seat 
data class SeatPosition(
    val section: String, 
    val row: String, 
    val column: Int, 
    val xCoordinate: Double? = null, // For UI rendering 
    val yCoordinate: Double? = null
)

// The seat entity links the physical position to the inventory of a specific show
data class Seat(
    val id: String, 
    val showId: String, 
    val position: SeatPosition, 
    val tier: SeatTier, 
    val status: SeatStatus = SeatStatus.AVAILABLE
)

data class SeatStatus {
    AVAILABLE, 
    BOOKED, 
    RESERVED, 
    SOLD
}