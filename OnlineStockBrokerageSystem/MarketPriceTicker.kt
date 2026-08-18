interface MarketDataListener {
    fun onPriceUpdate(ticker: String, newPrice: Double)
}

class MarketPriceTicker {
    private val listeners = mutableListOf<MarketDataListener>()

    fun registerListener(listener: MarketDataListener) {
        listeners.add(listener)
    }

    fun updatePrice(stock: Stock, newPrice: Double) {
        stock.currentPrice = newPrice
        // Notify all registered observers asynchronously or sequentially 
        listeners.forEach { it.onPriceUpdate(stock.ticker, newPrice)}
    }
}