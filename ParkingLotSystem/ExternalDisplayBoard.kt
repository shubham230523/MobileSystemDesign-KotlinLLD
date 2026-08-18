class EntranceDisplayBoard(
    privaate val availableCount: Int
): ParkingSpotListener {
    override fun onSpotStatusChanged(
        spotId: String, newStatus: SpotStatus
    ) {
        if(newStatus == SpotStatus.OCCUPIED) {
            availableCount--
        } else {
            availableCount++
        }
        display() 
    }

    fun display() {
        
    }
}