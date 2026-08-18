interface OrderPricing {
    fun getCost(): Double
}

class BaseOrderPricing(val itemCost: Double): OrderPricing {
    override fun getCost() = itemCost
}