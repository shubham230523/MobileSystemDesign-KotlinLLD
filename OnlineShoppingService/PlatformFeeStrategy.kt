interface PlatformFeeStrategy {
    fun calculateNetPayout(grossAmount: Double): Double 
}

class StandardElectronicsFeeStrategy: PlatformFeeStrategy {
    override fun calculateNetPayout(grossAmount: Double): Double {
        val platformFee = grossAmount * 0.10
        return grossAmount - platformFee 
    }
}

class PremiumSellerVIPFreeStrategy: PlatformFeeStrategy {
    override fun calculateNetPayout(grossAmount: Double): Double {
        val platformFee = grossAmount * 0.04
        return grossAmount - platformFee
    }
}

class SellerPayoutCalculator(private val strategy: PlatformFeeStrategy) {
    fun processPayout(sellerId: UUID, grossSales: Double): Double {
        val netPayout = strategy.calculateNetPayout(grossSales)
        return netPayout 
    }
}