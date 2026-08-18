import java.util.UUID

data class User(val id: UUID, val name: String, val email: String)

data class Stock(val ticker: String, val companyName: String, var currentPrice: Double)

data class PortfolioItem(
    val ticker: String, 
    var quantity: Int, 
    var averageBuyPrice: Double 
)

class Portfolio(val userId: UUID){
    private val _holdings = mutableMapOf<String, PortfolioItem>()
    val holdings: Map<String, PortfolioItem> get() = _holdings

    fun addShares(ticker: String, quantity: Int, price: Double) {
        val existing = _holdings[ticker]
        if(existing != null){
            val totalCost = (existing.quantity * existing.averageBuyPrice) + (quantity * price)
            existing.quantity += quantity
            existing.averageBuyPrice = totalCost / existing.quantity
        } else {
            _holdings[ticker] = PortfolioItem(ticker, quantity, price)
        }
    }
}