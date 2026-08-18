// The base decorator 
abstract class OrderPricingDecorator(protected val decoratedOrder: OrderPricing)

class TaxDecorator(
    decoratedOrder: OrderPricing, 
    private val gstPercentage: Double
) : OrderPricingDecorator(decoratedOrder) {
    override fun getCost(): Double {
        val baseCost = decoratedOrder.getCost()
        return baseCost + (baseCost * gstPercentage / 100.0)
    }
}

class DeliveryFeeDecorator(
    decoratedOrder: OrderPricing, 
    private val deliveryFee: Double
): OrderPricingDecorator(decoratedOrder) {
    override fun getCost(): Double {
        val currentCost = decoratedOrder.getCost()
        // Applying the business logic free delivery for orders >= 1000
        return if(currentCost < 1000.0){
            currentCost + deliveryFee
        } else {
            currentCost
        }
    }
}