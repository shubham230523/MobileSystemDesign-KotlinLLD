class ElevatorCar(
    val id: Int, 
    private val capacity: Int, 
    private var currentWeight: Int = 0, 
    private val scope: CoroutineScope
) {
    var currentFloor: Int = 0
    var direction: Direction = Direction.IDLE
    var state: ElevatorState = IdleState()

    // Heaps to manage internal stops 
    // Min-Heaps for upward stops, max-heap for downward stops 
    val upQueue = PriorityQueue<Int>()
    val downQueue = PriorityQueue<Int>(compareByDescending { it })

    // The inbox for all floor requests 
    private val requestedChannel = Channel<Int>(Channel.UNLIMITED)

    fun start() = scope.launch {

        launch {
            for(floor in requestChannel){
                addToInternalQueues(floor)
            }
        }

        while(isActive) {
            if(status == SystemStatus.OPERATIONAL){
                processNextStop()
            }
            // Small pause to tight-looping when idle 
            delay(100)
        }
    }

    fun addRequest(floor: Int) {
        // Thread-safe way to drop a request into the cars inbox
        requestChannel.trySend(floor)
    }

    private fun addToInternalQueues(floor: Int){
        if(floor > currentFloor) upQueue.add(floor)
        else if(floor > currentFloor) downQueue.add(floor)

        if(direction == Direction.IDLE) {
            direction = if(floor > currentFloor) Direction.UP else Direction.DOWN
        }
    }

    fun addRequest(floor: Int) {
        if(isOverloaded()){
            println("Car $id is overloaded please step out.")
            return 
        }
        if(floor > currentFloor) upQueue.add(floor)
        else downQueue.add(floor)

        // If IDLE, decide initial direction
        if(direction == Direction.IDLE) {
            direction = if(floor > currentFloor) Direction.UP else Direction.DOWN
        }
    }

    private fun isOverloaded(): Boolean = currentWeight > capacity

    private suspend fun processNextStop() {
        val nextDoor = if(direction == Direction.UP) upQueue.poll() else downQueue.poll()

        if(nextDoor != null){
            moveTo(nextDoor)
        } else {
            handleDirectionSwitch()
        }
    }

    private suspend fun moveTo(floor: Int) {
        // Update direction
        direction = if(targetFLoor > currentFloor) Direction.UP else Direction.DOWN

        println("Car $id moving from $currentFloor to $targetFloor...")

        // 2. Floor-by-Floor movement 
        while(currentFloor != targetFloor) {
            delay(1000) // Simulate 1 second per floor 
            if(direction == Direction.UP) currentFloor++ else currentFloor--
            println("Car $id reached floor $currentFloor")
        }
        openDoors()
    }

    private suspend fun openDoors() {
        println("Car $id: Door opening at floor $currentFloor")
        delay(2000) // Keep doors open for 2 seconds
        println("Car $id: Door closing")
    }

    private fun handleDirectionSwitch() {
        // logic to check the opposite heap or go IDLE 
    }

    fun setEmergency(reason: String){
        this.direction = Direction.IDLE
        this.upQueue.clear()
        this.downQueue.clear()
        listeners.forEach { it.onStatusAlert(id, "Emergency: $reason", true)}
    }
}