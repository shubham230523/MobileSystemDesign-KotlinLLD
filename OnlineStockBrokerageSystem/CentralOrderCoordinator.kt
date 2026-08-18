import java.util.UUID

data class AssetTransactionEvent(
    val userId: UUID, 
    val assetSymbol: String, 
    val quantity: Double, 
    val price: Double, 
    val AssetClass: AssetClass
)

interface TransactionListener {
    fun onTransactionSuccess(event: AssetTransactionEvent)
}

class CentralOrderCoordinator: TransactionListener {
    private val userPortfolios = mutableMapOf<UUID, Portfolio>()    
    
    fun getOrCreatePorfolio(userId: UUID): Portfolio {
        return userPortfolios.getOrPut(userId) { Portfolio(userId) }
    }
    
    override fun onTransactionSuccess(event: AssetTransactionEvent) {
        println("🔔 [Coordinator] Transaction event received for User ${event.userId}")
        val portfolio = getOrCreatePortfolio(event.userId)
        
        // Update portfolio holdings dynamically based on asset class rules
        portfolio.addShares(event.assetSymbol, event.quantity.toInt(), event.price)
        println("💼 Portfolio updated seamlessly via Event Broker.")
    }
}

