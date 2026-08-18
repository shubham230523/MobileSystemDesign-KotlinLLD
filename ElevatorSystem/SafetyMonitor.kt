class SafetyMonitory(private val car: ElevatorCar) {
    fun triggerEmergency(reason: String) {
        car.setEmergency(reason)
    }
}