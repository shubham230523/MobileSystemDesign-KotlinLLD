sealed class OrderEvent {
    data class StatusChanged(val orderId: String, val newStatus: String): OrderEvent()
    data class RiderAssigned(val riderName: String, val riderPhone: String): OrderEvent()
}

interface OrderObserver {
    fun onUpdate(event: OrderEvent)
}