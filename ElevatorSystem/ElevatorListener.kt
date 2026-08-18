interface ElevatorListener {
    fun onFloorChange(carId: Int, floor: Int, direction: Direction)
    fun onStatusChanged(carId: Int, status: SystemStatus, message: String)
}

enum class SystemStatus { OPERATIONAL, OVERLOADED, EMERGENCY_STOP }

class InternalDisplay: ElevatorListener {
    override fun onFloorChange(carId: Int, floor: Int, direction: Direction) {
        println("Car $carId: Floor $floor, Direction $direction")
    }
    
    fun onStatusChanged(carId: Int, status: SystemStatus, message: String){
        if(status == SystemStatus.EMERGENCY_STOP) {
            println("ALERT!: $message")
        }
    }
}

class VoiceAnnouncementSystem: ElevatorListener {
    override fun onFloorChange(carId: Int, floor: Int, direction: Direction){
        println("Audio: Now arriving at floor $floor")
    }
    override fun onStatusChanged(carId: Int, status: SystemStatus, message: String){
        if(status == SystemStatus.EMERGENCY_STOP) {
            println("Audio: Emergency! $message")
        }
    }
}