class Reservation(
    val vehicle: Vehicle, 
    val days: Int, 
    private val pricingStrategy: PricingStrategy
){
    fun getTotalPrice(): Double {
        return pricingStrategy.calculateTotal(vehicle.dailyRate, days)
    }
}