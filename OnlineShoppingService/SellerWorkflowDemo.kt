fun main() {
    println("=== Bootstrapping Seller Domain Architecture ===\n")

    // 1. Setup a valid seller profile
    val sellerId = UUID.randomUUID()
    val activeSeller = Seller(
        id = sellerId,
        businessName = "TechGalaxy Electronics Ltd",
        taxId = "TXN-99881-A",
        status = SellerStatus.ACTIVE,
        warehouseAddresses = listOf("Warehouse Delta, Sector 4")
    )
    println("🏢 Active Seller Registered: ${activeSeller.businessName}")

    // 2. Build a highly specific product via the Builder Pattern
    println("\n--- Step 1: Ingesting Complex Product Data ---")
    val newProduct = SellerProduct.Builder(sellerId, "SKU-MACBOOK-2026")
        .setTitle("MacBook Pro M5 16\"")
        .setDescription("Next-gen computing power for professionals.")
        .setPrice(2499.99)
        .setStock(50)
        .addAttribute("RAM", "32GB")
        .addAttribute("Storage", "1TB SSD")
        .build()

    println("📦 Successfully cataloged item: ${newProduct.title} under SKU: ${newProduct.sku}")
    println("Item properties: ${newProduct.attributes}")

    // 3. Process an incoming fulfillment request
    println("\n--- Step 2: Processing Order Fulfillment Commands ---")
    val customerOrderId = UUID.randomUUID()
    val fulfillmentOrder = SellerFulfillmentOrder(
        orderId = customerOrderId,
        sellerId = sellerId,
        items = listOf(FulfillmentLineItem(newProduct.id, 1))
    )
    println("📥 New incoming fulfillment generated. Initial status: ${fulfillmentOrder.status}")

    // Execute packing command
    val warehouseStaffId = UUID.randomUUID()
    val packAction = PackOrderCommand(warehouseStaffId)
    packAction.execute(fulfillmentOrder)

    // Execute shipping logistics handover command
    val courierHandover = HandoverToLogisticsCommand("TRACK-FEDEX-882910")
    courierHandover.execute(fulfillmentOrder)
    println("Final Fulfillment Status: ${fulfillmentOrder.status}")

    // 4. Run Financial Payout Settlements (Strategy Pattern)
    println("\n--- Step 3: Financial Settlement Engine ---")
    val totalSalesRevenue = 2499.99
    
    // Assume electronics tier pricing strategy
    val commissionStrategy = StandardElectronicsFeeStrategy()
    val payoutProcessor = SellerPayoutCalculator(commissionStrategy)
    
    payoutProcessor.processPayout(sellerId, totalSalesRevenue)
}