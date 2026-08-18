interface PricingStrategy {
    fun calculatePrice(basePrice: Double): Double
}

class RegularPricingStrategy: PricingStrategy {
    override fun calculatePrice(basePrice: Double): Double = basePrice 
}

class HolidaySurgePricingStrategy(private val surgeMultiplier: Double = 1.25): PricingStrategy {
    override fun calculatePrice(basePrice: Double): Double = basePrice  * surgeMultiplier
}

class MatineeDiscountPricingStrategy(private val discountAmount: Double = 50.0): PricingStrategy {
    override fun calculatePrice(basePrice: Double): Double = (basePrice - discountAmount).coerceAtLeast(0.0)
}