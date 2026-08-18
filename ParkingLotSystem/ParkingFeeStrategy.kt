interface ParkingFeeStrategy { 
    fun calculateFee(hoursParked: Long): Double 
}

class CompactFeeStrategy : ParkingFeeStrategy {
    override fun calculateFee(hoursParked: Long): Double = hoursParked * 10.0
}

class LargeVehicleFeeStrategy: ParkingFeeStrategy {
    override fun calculateFee(hoursParked: Long): Double = hoursParked * 15.0
}

// A ticket tracks entry, exit and the allocated spot 
data class ParkingTicket(
    val id: UUID = UUID.randomUUID(),
    val licensePlate: String, 
    val allocatedSpot: ParkingSpot, 
    val entryTime: Instant, 
    var exitTime: Instant? = null, 
    var finalFee: Double = 0.0
)