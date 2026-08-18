// The abstract Decorator implements the same strategy interface 
abstract class FeeDecorator(
    protected val wrappedStrategy: ParkingFeeStrategy
): ParkingFeeStrategy 

// A concrete decorator that applies a percentage discount 
class DiscountFeeDecorator(
    wrappedStrategy: ParkingFeeStrategy, 
    private val discountPercentage: Double
): FeeDecorator(wrappedStrategy) {
    override fun calculateFee(hoursParked: Long): Double {
        // 1. Delegate the base calculation to the wrapped strategy
        val baseFee = wrappedStrategy.calculateFee(hoursParked)

        // 2. Apply the decorator's custom modification logic 
        val discountAmount = baseFee * discountPercentage 
        return baseFee - discountAmount 
    }
}