data class AssignmentContext(
    val restaurantLocation: Location, 
    val orderValue: Double, 
    val vehiclePreference: VehicleTypePreference
)

interface DeliveryAssignmentStrategy {
    // The strategy receives a list of potential riders and the context 
    fun findBestRider(availableRiders: List<Rider>, context: AssignmentContext): Rider?
}

class ProximityStrategy: DeliveryAssignmentStrategy {
    override fun findBestRider(availableRiders: List<Rider>, context: AssignmentContext): Rider? {
        return availableRiders.minByOrNull { rider -> 
            calculateDistance(rider.currentLocation, context.restaurantLocation)
        }
    }
}

data class Location(val lat: Double, val lng: Double)
data class Rider(val id: String, val name: String, var currentLocation: Location)