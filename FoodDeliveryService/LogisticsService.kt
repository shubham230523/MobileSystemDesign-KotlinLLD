class LogisticsService(private val availableRiders: MutableList<Rider>) {
    // A map to track if a rider is currently "busy"
    private val busyRiders = mutableSetOf<String>()

    fun assignRiderSafely(order: FoodOrder, restaurantLoc: Location, strategy: DeliveryAssignmentStrategy): Rider? {
        val potentialRider = strategy.findBestRider(availableRiders, restaurantLoc)

        return potentialRider?.let { rider -> 
            // we synchronize on the specific rider object 
            synchronized(rider) {
                if(!busyRiders.contains(rider.id)) {
                    busyRiders.add(rider.id)
                    println("Rider ${rider.name} sucessfully assigned to order ${order.id}")
                    rider
                } else {
                    println("Conflict detected: Rider ${rider.name} was just taken!")
                    null
                }
            }
        }
    }
}