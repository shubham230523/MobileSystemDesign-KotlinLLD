sealed class VehicleState {
    abstract fun reserve(vehicle: Vehicle)
    abstract fun startMaintenance(vehicle: Vehicle)
    abstract fun finishMaintenance(vehicle: Vehicle)
}

class AvailableState: VehicleState() {
    override fun reserve(vehicle: Vehicle) {
        println("Vehicle reserved successfully")
        vehicle.state = BookedState()
    }
    
    override fun startMaintenance(vehicle: Vehicle) {
        println("Vehicle started maintenance")
        vehicle.state = UnderMaintenanceState()
    }
    
    override fun finishMaintenance(vehicle: Vehicle) {
        println("Vehicle alread in top shape")
    }
}

class UnderMaintenanceState: VehicleState() {
    override fun reserve(vehicle: Vehicle) {
        println("Cannot reserve card: Car is under maintenance")
    }
    
    override fun startMaintenance(vehicle: Vehicle) {
        println("Vehicle is already under maintenance")
    }
    
    override fun finishMaintenance(vehicle: Vehicle) {
        println("Vehicle maintenance complete. It is now available")
        vehicle.state = AvailableState()
    }
}