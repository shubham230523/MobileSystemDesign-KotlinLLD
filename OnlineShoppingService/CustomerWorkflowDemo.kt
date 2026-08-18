fun main() {
    println("=== Bootstrapping Online Shopping Service ===\n")
    
    // Wire infrastructures
    val notifier = EmailNotificationEngine()
    val orderService = OrderService(listOf(notifier))
    
    // Seed sample product inventory
    val laptop = Product(name = "Developer Laptop Pro", basePrice = 1000.0, availableStock = 5)
    val customerId = UUID.randomUUID()
    
    // Build User Cart
    val cart = Cart(userId = customerId)
    cart.addProduct(laptop, 1)
    
    println("🛒 Initial Stock Level: ${laptop.availableStock}")
    
    // Execute Lifecycle Workflow
    println("\n--- Step 1: User Checks out with Coupon Code ---")
    val currentOrder = orderService.checkout(customerId, cart, "SUMMER25")
    println("Order Total calculated: \$${currentOrder.finalAmount} (Status: ${currentOrder.getStatus()})")
    println("Stock level after checkout reservation: ${laptop.availableStock}")
    
    println("\n--- Step 2: Customer executes payment ---")
    currentOrder.triggerPayment()
    
    println("\n--- Step 3: Warehouse ships package ---")
    currentOrder.triggerShipping()
}