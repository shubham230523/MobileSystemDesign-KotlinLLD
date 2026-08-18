class OrderService(private val listeners: List<OrderStatusListener>) {
    fun checkout(userId: UUID, cart: Cart, couponCode: String?): Order {
        // 1. Wrap pricing dynamically using decorators
        var pricingStrategy: Priceable = BaseOrderPrice(cart.items)
        if(couponCode == "SUMMER25") {
            pricingStrategy = CouponDecorator(pricingStrategy, 0.25)
        }
        val totalCost = pricingStrategy.calculateTotal()

        // 2. Create the order object tracking states and injection dependencies 
        val order = Order(
            userId = userId, 
            cartItems = cart.items.toList(), 
            finalAmount = totalCost, 
            listeners = listeners
        )

        // 3. Secure inventory reservations upfront 
        order.reserveInventory()
        cart.clear()

        return order 
    }
}