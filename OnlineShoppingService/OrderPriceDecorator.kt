// --- Pricing component (Decorator Pattern) ---
interface Priceable {
    fun calculateTotal(): Double 
}

class BaseOrderPrice(private val items: Collection<CartItem>): Priceable {
    override fun calculateTotal(): Double = items.sumOf { it.product.basePrice * it.quantity}
}

abstract class OrderPriceDecorator(protected val wrappedPrice: Priceable): Priceable

class CouponDecorator(wrappedPrice: Priceable, private val discountPercentage: Double): OrderPriceDecorator(wrappedPrice) {
    override fun calculateTotal(): Double = wrappedPrice.calculateTotal() * (1.0 - discountPercentage)
}

// --- Order Event Observers (Observer pattern) ---
interface OrderStatusListener {
    fun onStatusChanged(orderId: UUID, newStatus: OrderStatus)
}

class EmailNotificationEngine: OrderStatusListener {
    override fun onStatusChanged(orderId: UUID, newStatus: OrderStatus) {
        println("[Email System] Alert Sent: Order $orderId is now $newStatus")
    }
}