// Extends our previous ParkingSpotListener
class DashboardService: ParkingSpotListener {
    private val gateDisplays = mutableListOf<EntranceDisplayBoard>()
    private var globalAvailableCount = 0

    fun registerDisplay(display: EntranceDisplayBoard) {
        gateDisplays.add(display)
    }

    fun setInitialCount(count: Int) {
        globalAvailableCount = count 
    }

    override fun onSpotStatusChanged(spotId: String, newStatus: SpotStatus) {
        if(newStatus == SpotStatus.OCCUPIED){
            globalAvailableCount--
        } else {
            globalAvailableCount++
        }
        // Broadcast the updated count to all registered gate displays 
        gateDisplays.forEach { it.updateCount(globalAvailableCount)}
    }
}