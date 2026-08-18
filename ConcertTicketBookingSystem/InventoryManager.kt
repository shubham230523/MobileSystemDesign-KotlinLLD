import java.util.concurrent.ConcurrentHashMap

/**
* Singletone-like manager for seat inventory and status
*/
object InventoryManager {
    // Key: SeatID, value: Seat Object 
    private val inventory = ConcurrentHashMap<String, Seat>()

    fun initializeInventory(seats: List<Seat>) {
        seats.forEach { inventory[it.id] = it }
    }

    /**
    * Automatically attempts to lock as set of seats for a specific show
    * Throw an exception if any seat is not available 
    */
    @Synchronized
    fun lockSeats(showId: String, seatIds: List<String>): List<Seat> {
        val requestedSeats = seatIds.mapNotNull { inventory[it] }

        // Validation: Ensure all seats belong to the show and are available 
        val allAvailable = requestedSeats.all { it.showId == showId && it.status == SeatStatus.AVAILABLE}

        if(allAvailable && requestedSeats.size == seatIds.size){
            requestedSeats.forEach { it.status == SeatStatus.LOCKED }
            return requestedSeats
        } else {
            throw IllegalStateException("One or more seats are no longer available or invalid")
        }
    }

    @Synchronized
    fun releaseSeats(seats: List<Seat>){
        seats.forEach { seat -> 
            if(inventory[seat.id]?.status == SeatStatus.LOCKED){
                inventory[seat.id]?.status = SeatStatus.AVAILABLE
            }
        }
    }

    @Synchronized
    fun markAsSold(seats: List<Seat>){
        seats.forEach { inventory[it.id]?.status = SeatStatus.SOLD }
    }
}