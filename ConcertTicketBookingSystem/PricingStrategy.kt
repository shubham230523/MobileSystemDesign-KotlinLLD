interface PricingStrategy {
    fun calculatePrice(baseAmount: Double): Double
}

class EarlyBirdStrategy(private val discountPercent: Double): PricingStrategy {
    override fun calculatePricing(baseAmount: Double): Double {
        return baseAmount * (1 - discountPercent / 100)
    }
}

class MemberOnlyStrategy(private val tier: MemberTier): PricingStrategy {
    override fun calculatePricing(baseAmount: Double): Double {
        val discount = when(tier){
            MemberTier.GOLD -> 20.0
            MemberTier.SILVER -> 15.0
            else -> 0.0
        }
        return baseAmount * (1 - discount / 100)
    }
}