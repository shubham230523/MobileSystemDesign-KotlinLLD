// The observer interface 
interface ParkingSpotListener {
    fun onSpotStatusChanged(spotId: String, newStatus: SpotStatus)
}

// The subject (ParkingSpot) updates its observers on state changes
class ObservableParkingSpot(
    val id: String, 
    val supportedType: VehicleType, 
    initialStatus: SpotStatus = SpotStatus.VACANT
) {
    private val listeners = mutableListOf<ParkingSpotListener>()

    var status: SpotStatus = initialStatus
        private set 

    fun registerListener(listener: ParkingSpotListener) {
        listeners.add(listener)
    }

    fun assignVehicle() {
        status = SpotStatus.OCCUPIED
        notifyListeners()
    }

    fun releaseSpot() {
        status = SpotStatus.VACANT 
        notifyLsteners()
    }

    private fun notifyListeners() {
        listeners.forEach { it.onSpotStatusChanged(id, status)}
    }
}