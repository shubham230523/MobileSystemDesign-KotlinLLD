import java.util.UUID 

enum class AssetClass { STOCK, CRYPTO, FUTURE, MUTUAL_FUND, GOLD_BOND }

interace AssetOrderProcessor {
    fun processOrder(
        userId: UUID, 
        assetSymbol: String, 
        quantity: Double,
        price: Double 
    ): Boolean
}

class FuturesOrderProcessor: AssetOrderProcessor {
    override fun processOrder(
        userId: UUID, 
        assetSymbol: String, 
        quantity: Double, 
        price: Double
    ) {
        println("Checking margin")
        println("Margin locked.")
        return true 
    }
}

class MutualFundProcessor: AssetOrderProcessor {
    override fun processOrder(userId: UUID, assetSymbol: String 
    , quantity: Double, price: Double): Boolean {
        return true 
    }
}

class CryptoOrderProcessor(private val eventListener: TransactionListener): AssetOrderProcessor {
    override fun processOrder(
        userId: UUID, 
        assetSymbol: String, 
        quantity: Double, 
        price: Double
    ): Boolean {
        eventListener.onTransactionSuccess(
            AlertTransactionEvent(userId, assetSymbol, quantity, price, AssetClass.CRYPTO)
        )
        return true 
    }
}

class SovereignGoldBondProcessor(private val eventListener: TransactionListener): AssetOrderProcessor {
    override fun processOrder(
        userId: UUID, 
        assetSymbol: String, 
        quantity: Double, 
        price: Double
    ): Boolean {
        eventListener.onTransactionSuccess(
            AlertTransactionEvent(userId, assetSymbol, quantity, price, AssetClass.GOLD_BOND)
        )
        return true 
    }
}