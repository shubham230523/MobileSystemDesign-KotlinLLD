class ElevatorController(val elevators: List<ElevatorCar>) {
    private var strategy: DispatchStrategy = SmartDispatchStrategy()

    fun handleExternalRequests(floor: Int, direction: Direction) {
        // Use the strategy to pick the best car from the list 
        val bestCar = strategy.selectElevator(elevators, floor, direction)
        bestCar.addRequest(floor)
    }
}

enum class Direction { UP, DOWN, IDLE }