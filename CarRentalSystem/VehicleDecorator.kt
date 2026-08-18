// 1. The abstract decorator
abstract class VehicleDecorator(protected val decoratedVehicle: Vehicle): Vehicle {
    // we delegate most calls to inner vehicle 
    override val id: String get() = decoratedVehicle.id
    override val model: String get() = decoratedVehicle.model
    override var state: VehicleState 
        get() = decoratedVehicle.state
        set(value) { decoratedVehicle.state = value }
    override val type: VehicleType get() = decoratedVehicle.type
}

//2. Concrete decorator: GPS
class GPSDecorator(vehicle: Vehicle): VehicleDecorator(vehicle) {
    override val dailyRate: Double get() = decoratedVehicle.dailyRate + 5.0 // Adding $5 for GPS 
}

//3. Concrete decorator: ChildSeatDecorator
class ChildSeatDecorator(vehicle: Vehicle): VehicleDecorator(vehicle) {
    init {
        if(vehicle.type != VehicleType.CAR) {
            throw IllegalArgumentException("Child seat can only be added to cars")
        }
    }
    override val dailyRate: Double get() = decoratedVehicle.dailyRate + 10.0 // Adding $10 for child seat
}
