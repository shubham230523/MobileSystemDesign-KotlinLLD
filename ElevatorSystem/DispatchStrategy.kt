interface DispatchStrategy {
    fun selectBestCar(elevators: List<ElevatorCar>, targetFloor: Int, requestDir: Direction): ElevatorCar
}

class SmartDispatchStrategy: DispatchStrategy {
    override fun selectBestCar(elevators: List<ElevatorCar>, targetFloor: Int, requestDir: Direction): ElevatorCar {
        
    }

    private fun calculateCost(car: ElevatorCar, targetFloor: Int, requestDir: Direction): Int {
        val distance = Math.abs(car.currentFloor - targetFloor)

        return when {
            car.direction == Direction.IDLE -> distance 
            car.direction == requestDir && isEnRoute(car, targetFloor) -> distance 
            else distance+10 // "Penalty" for cars moving away or busy
        }
    }

    private fun isEnRoute(car: ElevatorCar, target: Int) = 
        if(car.direction == Direction.UP) target > car.currentFloor else target < car.currentFloor
}