import java.util.UUID

// The base component contract 
interface Priceable {
    fun calculatePrice(): Double 
}

// The concrete component (Base Course Price)
class BaseCoursePrice(private val basePrice: Double): Priceable {
    override fun calculatePrice(): Double = basePrice
}

// The abstract decorated base class 
abstract class PriceModifierDecorator(
    protected val wrappedPrice: Priceable
): Priceable 

// Concrete Decorator 1: Percentage Discount (e.g., Coupon)
class DiscountDecorator(
    wrappedPrice: Priceable, 
    private val discountPercentage: Double 
): PriceModifierDecorator(wrappedPrice) {
    override fun calculatePrice(): Double {
        val currentPrice = wrappedPrice.calculatePrice()
        return currentPrice * (1 - discountPercentage)
    }
}

// Concrete decorator 2: Flat tax (e.g, Regional VAT)
class TaxDecorator(
    wrappedPrice: Priceable, 
    private val taxRate: Double
): PriceModifierDecorator(wrappedPrice){
    override fun calculatePrice(): Double {
        val currentPrice = wrappedPrice.calculatePrice()
        return currentPrice * (1.0 + taxRate)
    }
}