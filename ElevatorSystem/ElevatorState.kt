interface ElevatorState {
    fun move(car: ElevatorCar)
    fun stop(car: ElevatorCar)
    fun openDoors(car: ElevatorCar)
}

class idleState: ElevatorState {
    override fun move(car: ElevatorCar){
        // Logic to move elevator
    }
    
    override fun stop(car: ElevatorCar){
        // Logic to stop elevator
    }
    
    override fun openDoors(car: ElevatorCar){
        // Logic to open doors
    }
}

class MovingState: ElevatorState {
    override fun move(car: ElevatorCar){
        // Logic to move elevator
    }
    
    override fun stop(car: ElevatorCar){
        // Logic to stop elevator
    }
    
    override fun openDoors(car: ElevatorCar){
        // Logic to open doors
    }
}

class DoorOpenState: ElevatorState {
     override fun move(car: ElevatorCar){
        // Logic to move elevator
    }
    
    override fun stop(car: ElevatorCar){
        // Logic to stop elevator
    }
    
    override fun openDoors(car: ElevatorCar){
        // Logic to open doors
    }
}