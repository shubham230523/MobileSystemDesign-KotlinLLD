enum class ChartType { CANDLESTICK, LINE, BAR }

data class Candle(
    val timestamp: Long, 
    val open: Double, 
    val high: Double, 
    val low: Double, 
    val close: Double, 
    val volume: Long 
)

data class CompanyFinancials(
    val peRatio: Double, 
    val debtToEquityRatio: Double,  
    val currentRatio: Double, 
    val dividentYield: Double, 
    val cashFlowFromOperations: Long 
)

