interface PricingStrategy {
    fun calculateTotal(baseRate: Double, days: Int): Double 
}

class StandardPricing: PricingStrategy {
    override fun calculateTotal(baseRate: Double, days: Int): Double {
        return baseRate * days
    }
}

// 10% discount if renting is more than 7 days 
class DiscountPricing: PricingStrategy {
    override fun calculateTotal(baseRate: Double, days: Int): Double {
        val total = baseRate * days
        return if (days > 7) total * 0.9 else total
    }
}