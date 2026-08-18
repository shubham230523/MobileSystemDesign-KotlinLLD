import java.util.UUID 

enum class OrderStatus { PENDING, PAID, SHIPPED, CANCELLED }

interface OrderState {
    fun status(): OrderStatus 
    fun pay(order: OrderContext)
    fun ship(order: OrderContext)
    fun cancel(order: OrderContext)
}

interface OrderContext {
    fun changeState(state: OrderState)
    fun reserveInventory()
    fun releaseInventory()
    fun processRefund()
}

class PendingState: OrderState {
    override fun status(): OrderStatus = OrderStatus.PENDING

    override fun pay(order: OrderContext) {
        println("[State Change] Order paid successfully.")
        order.changeState(PaidState())
    }
    override fun ship(order: OrderContext) {
        throw IllegalStateException("Cannot ship an unpaid order.")
    }

    override fun cancel(order: OrderContext){
        println("[State Change] Order cancelled from pending.")
        order.releaseInventory()
        order.changeState(CancelledState())
    }
}

class PaidState: OrderState {
    override fun status(): OrderStatus = OrderStatus.PAID

    override fun pay(order: OrderContext) {
        throw IllegalArgumentException("Order is already paid.")
    }
    override fun ship(order: OrderContext) {
        println("[State Change] Order has been handed over to logistics")
        order.changeState(ShippedState())
    }

    override fun cancel(order: OrderContext){
        println("[State Change] Refunding payment and cancelling order.")
        order.processRefund()
        order.releaseInventory()
        order.changeState(CancelledState())
    }
}

// Stub implementations for terminal States 
class ShippedState: OrderState {
    override fun status(): OrderState = OrderStatus.SHIPPED
    override fun pay(order: OrderContext) = throw IllegalStateException("Already paid")
    override fun ship(order: OrderContext) = throw IllegalStateException("Already shipped.")
    override fun cancel(order: OrderContext) = throw IllegalStateException("Cannot cancel a shipped item")
}

class CancelledState: OrderState {
    override fun status(): OrderStatus = OrderStatus.CANCELLED
    override fun pay(order: OrderContext) = throw IllegalArgumentException("Order is Cancelled")
    override fun ship(order: OrderContext) = throw IllegalStateException("Order is cancelled")
    override fun cancel(order: OrderContext) = throw IllegalStateException("Already Cancelled")
}