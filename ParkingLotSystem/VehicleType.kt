import java.util.UUID
import java.time.Instant 

enum class VehicleType { ELECTRIC, COMPACT, LARGE }
enum class SpotStatus { VACANT, OCCUPIED }

abstract class Vehicle(
    val licensePlate: String, 
    val type: VehicleType
)

class ElectricCar(licensePlate: String): Vehicle(licensePlate, VehicleType.ELECTRIC)
class CompactCar(licensePlate: String): Vehicle(licensePlate, VehicleType.COMPACT)
class LargeTruck(licensePlate: String): Vehicle(licensePlate, VehicleType.LARGE)

class ParkingSpot(
    val id: String, 
    val supportedType: VehicleType, 
    var status: SpotStatus = SpotStatus.VACANT
) {
    fun assignVehicle() { status = SpotStatus.OCCUPIED }
    fun releaseSpot() { status = SpotStatus.VACANT }
}

class ParkingLevel(val levelNumber: Int, val spots: List<ParkingSpot>) {
    // find the first vacant spot matching the exact vehicle type 
    fun findAvailableSpot(type: VehicleType): ParkingSpot? {
        return spots.firstOrNull { it.supportedType == type && it.status == SpotStatus.VACANT }
    }
}