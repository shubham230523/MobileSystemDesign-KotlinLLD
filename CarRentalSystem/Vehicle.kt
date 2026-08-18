interface Vehicle {
    val id: String, 
    val model: String, 
    var state: VehicleState, 
    val dailyRate: Double, 
    val type: VehicleType
}

enum class VehicleType {
    CAR, TRUCK, SUV, VAN
}

class Car(override val id: String, override val model: String): Vehicle  {
    override var state: VehicleState = AvailableState()
    override val dailyRate: Double = 50.0
    override val type: VehicleType = VehicleType.CAR
}

object VehicleFactory {
    fun createVehicle(type: VehicleType, id: String, model: String): Vehicle {
        return when(type){
            VehicleType.CAR -> Car(id, model)
            VehicleType.SUV -> Car(id, model)
            else -> throw IllegalArgumentException("Invalid vehicle type")
        }
    }
}