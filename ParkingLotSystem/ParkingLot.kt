import java.util.UUID 
import java.time.Instant 
import java.util.concurrent.ConcurrentHashMap

class ParkingLot(
    val id: String, 
    private val levels: List<ParkingLevel>, 
    private val feeStrategies: Map<VehicleType, ParkingFeeStrategy>
) {
    // Thread-safe collection to track active tickets in memory 
    private val activeTickets = ConcurrentHashMap<UUID, ParkingTicket>()

    // Syncronized entry function to prevent race conditions during spot alignment 
    @Synchronized 
    fun issueTicket(vehicle: Vehicle): ParkingTicket? {
        for(level in levels) {
            val spot = level.findAvailableSpot(vehicle.type)
            if(spot!=null){
                spot.assignVehicle()
                val ticket = ParkingTicket(
                    licensePlate = vehicle.licensePlate,
                    allocatedSpot = spot, 
                    entryTime = Instant.now()
                )
                activeTickets[ticket.id] = ticket 
                return ticket 
            }
        }
    }

    @Synchronized
    fun processExit(ticketId: UUID, hoursParked: Long): Double {
        val ticket = activeTickets[ticketId]?: throw IllegalArgumentException("Invalid ticket ID")

        // 1. Release the physical spot 
        ticket.allocatedSpot.releaseSpot()

        // 2. Calculate the base fee using the registered strategy 
        val baseStrategy = feeStrategies[ticket.allocatedSpot.supportedType]
        ?: throw IllegalStateException("No Fee strategy for this vehicle")

        val finalFee = baseStrategy.calculateFee(hoursParked)

        // 3. Finalize ticket state 
        ticket.exitTime = Instant.now()
        ticket.finalFee = finalFee 
        activeTickets.remove(ticketId)

        return finalFee
    }
}