enum class FulfillmentStatus { UNFULFILLED, PACKED, COURIER_ASSIGNED, SHIPPED }

data class FulfillmentLineItem(val productId: UUID, val quantity: Int)

data class SellerFulfillmentOrder(
    val fulfillmentId: UUID = UUID.randomeUUID(), 
    val orderId: UUID, 
    val sellerId: UUID, 
    val items: List<FulfillmentLineItem>, 
    var status: FulfillmentStatus = FulfillmentStatus.UNFULFILLED, 
    var trackingNumber: String? = null
)

// Command Contract 
interface SellerFulfillmentCommand {
    fun execute(order: SellerFulfillmentOrder) 
}

// Concrete Command 1: Package the items 
class PackOrderCommand(private val operatorId: UUID): SellerFulfillmentCommand {
    override fun execute(order: SellerFulfillmentOrder) {
        if(order.status != FulfillmentStatus.UNFULFILLED) {
            throw IllegalStateException("Order cannot be packed from status: ${order.status}")
        }
        order.status = FulfillmentStatus.PACKED
        println("[Fulfillment] Order ${order.fulfillmentId} successfully packed by operator $operatorId")
    }
}

// Concrete Command 2: Hand over to logistics
class HandoverToLogisticsCommand(private val trackingNumber: String): SellerFulfillmentCommand {
    override fun execute(order: SellerFulfillmentOrder) {
        if(order.status != FulfillmentStatus.PACKED) {
            throw IllegalArgumentException("Cannot hand over an unpacked order.")
        }
        order.trackingNumber = trackingNumber 
        order.status = FulfillmentStatus.COURIER_ASSIGNED
    }
}