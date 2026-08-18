interface OrderExecutionStrategy {
    fun execute(
        portfolio: Portfolio, 
        stock: Stock, 
        quantity: Int,
        limitPrice: Double? = null
    ): Boolean 
}

class MarketOrderStrategy: OrderExecutionStrategy {
    override fun execute(
        portfolio: Portfolio,
        stock: Stock,
        quantity: Int, 
        limitPrice: Double?
    ): Boolean {
interface OrderExecutionStrategy {
    fun execute(
        portfolio: Portfolio, 
        stock: Stock, 
        quantity: Int,
        limitPrice: Double? = null
    ): Boolean 
}

class MarketOrderStrategy: OrderExecutionStrategy {
    override fun execute(
        portfolio: Portfolio,
        stock: Stock,
        quantity: Int, 
        limitPrice: Double?
    ): Boolean {
        println("Executing market order: Buying $quantity ")
        portfolio.addShares(stock.ticker, quantity, stock.currentPrice)
        return true 
    }
}

class LimitOrderStrategy: OrderExecutionStrategy {
    override fun execute(portfolio: Portfolio, stock: Stock, quantity: Int, limitPrice: Double?): Boolean {
        requireNotNull(limitPrice) { "Limit price must be specified for a limit order." }
        if(stock.currentPrice <= limitPrice){
            println("Limit condition met! Buying $quantity shares of ${stock.ticker} at \$${stock.currentPrice} (Target: \$$limitPrice)")
            portfolio.addShares(stock.ticker, quantity, stock.currentPrice)
            return true 
        }
        return false 
    }
}

enum class OrderType { MARKET, LIMIT }

object OrderExecutionFactory { 
    fun getStrategy(type: OrderType): OrderExecutionStrategy {
        return when(type) {
            OrderType.MARKET -> MarketOrderStrategy()
            OrderType.LIMIT -> LimitOrderStrategy()
        }
    }
}