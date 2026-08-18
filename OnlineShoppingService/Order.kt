class Order(
    val id: UUID = UUID.randomeUUID(), 
    val userId: UUID, 
    val cartItems: List<CartItem>, 
    val finalAmount: Double,
    private val listeners: List<OrderStatusListener>
): OrderContext {
    private var currentState: OrderState = PendingState()

    fun getStatus(): OrderStatus = currentState.status()

    // Context triggers exposed to external services 
    fun triggerPayment() = currentState.pay(this)
    fun triggerShipping() = currentState.ship(this)
    fun triggerCancellation() = currentState.cancel(this)

    override fun changeState(state: OrderState){
        this.currentState = state
        listeners.forEach { it.onStatusChanged(id, currentState.status())}
    }

    override fun reserveInventory() {
        cartItems.forEach { it.product.reserveStock(it.quantity) }
    }
    override fun releaseInventory() {
        cartItems.forEach { it.product.releaseStock(it.quantity) }
    }
    override fun processRefund() {
        println("[Payment Gateway] Refunding \$$finalAmount back to customer account.")
    }
}