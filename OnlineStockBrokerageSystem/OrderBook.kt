import java.util.UUID

data class LimitOrder(
    val id: UUID = UUID.randomeUUID(), 
    val portfolio: Portfolio, 
    val stock: Stock, 
    val quantity: Int, 
    val limitPrice: Double 
)

class OrderBook: MarketDataListener {
    private val pendingLimitOrders = mutableListOf<LimitOrder>()

    fun addLimitOrder(order: LimitOrder) {
        pendingLimitOrders.add(order)
        println("📝 Limit Order registered for ${order.quantity} shares of ${order.stock.ticker} at \$$ {order.limitPrice}")
    }

    override fun onPriceUpdate(ticker: String, newPrice: Double){
        println("\n⚡ [Order Book] Processing price update for $ticker: \$$newPrice")

        // Find orders that meet the execution criteria 
        val executableOrders = pendingLimitOrders.filter { order -> 
            order.stock.ticker == ticker && order.stock.currentPrice <= order.limitPrice
        }

        if(executableOrders.isNotEmpty()) {
            val strategy = OrderExecutionFactory.getStrategy(OrderType.LIMIT)
            executableOrders.forEach { order -> 
                val success = strategy.execute(order.portfolio, order.stock, order.quantity, order.limitPrice)
                if(success) {
                    pendingLimitOrders.remove(order)
                }
            }
        } else {
            println("No pending limit orders matched the price condition. ")
        }
    }
}