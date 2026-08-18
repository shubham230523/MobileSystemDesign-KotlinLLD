interface VehicleObserver {
    fun onStatusUpdate(vehicle: Vehicle, newState: VehicleState)
}

abstract class  BaseVehicle: Vehicle {
    private val observers = mutableListOf<VehicleObserver>()

    // Override the setter to trigger notification
    override var state: VehicleState = AvailableState()
        set(value){
            field = value
            notifyObservers(value)
        }

    fun addObserver(observer: VehicleObserver){
        observers.add(observer)
    }

    fun removeObserver(observer: VehicleObserver){
        observers.remove(observer)
    }

    private fun notifyObservers(newState: VehicleState){
        observers.forEach { it.onStatusUpdate(this, newState)}
    }
}