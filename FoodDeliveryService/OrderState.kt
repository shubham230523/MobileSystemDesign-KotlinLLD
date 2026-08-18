// Define the contract for all states 
sealed interface OrderState {
    fun next(order: FoodOrder)
    fun cancel(order: FoodOrder)
    fun status(): String
}

// The Context class 
class FoodOrder(var id: String) {
    // Default initial state 
    var currentState: OrderState = OrderPlacedState()
    private val observers = mutableListOf<OrderObserver>()

    fun addObserver(observer: OrderObserver) = observers.add(observer)

    fun transition() {
        currentState.next(this)
        notifyObservers(OrderEvent.StatusChanged(id, currentState.status()))
    }

    fun cancelOrder()= currentState.cancel(this)

    private fun notifyObservers(event: OrderEvent){
        observers.forEach { it.onUpdate(event) }
    }
}

class OrderPlacedState: OrderState {
    override fun next(order: FoodOrder) {
        println("Order is being prepared by the restaurant")
        order.currentState = PreparingState()
    }
    
    override fun cancel(order: FoodOrder) {
        println("Order cancelled")
        order.currentState = CancelledState()
    }
    
    override fun status() = "OrderPlaced"
}

class PreparingState: OrderState {
    override fun next(order: FoodOrder) {
        println("Food is ready! Handing over to delivery partner")
        order.currentState = OutForDeliveryState()
    }

    override fun cancel(order: FoodOrder) {
        // In a real system, you might throw a CustomException here
        println("Cancellation failed: The kitchen has already started processing your meal!")
    }

    override fun status() = "Preparing"
}

class OutForDeliveryState: OrderState {
    override fun next(order: FoodOrder) {
        println("Order delivered!")
    }
    
    override fun cancel(order: FoodOrder) {
        println("Cannot cancel: Rider is on the way")
    }
    
    override fun status() = "OutForDelivery"
}

class ConnectionLostState(private val previousState: OrderState): OrderState {
    override fun next(order: FoodOrder) {
        // If rider pings back, return to where we were (e.g, OutForDelivery)
        order.currentState = previousState
    }

    override fun cancel(order: FoodOrder){
        println("Initiating emergency re-assignment for order ${order.id}")
    }

    override fun status() = "Rider Connection Lost"
}
