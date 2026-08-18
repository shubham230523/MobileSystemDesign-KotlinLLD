// The "brain" that coordiates the entire flow 
class OrderOrchestrator(
    private val paymentService: PaymentService, 
    private val restaurantService: RestaurantService, 
    private val deliveryService: DeliveryService, 
    private val notifiationService: NotificationService 
) { 
    fun processOrder(order: FoodOrder, pricing: OrderPricing){
        // 1. Transaction flow (Simplified Saga)
        val paymentSuccessful = paymentService.charge(order.userId, pricing.getCost())

        if(paymentSuccessful){
            // 2. Alert Resstaurant
            restaurantService.sendOrder(order)

            // 3. Find Rider using our strategy
            val rider = deliveryService.findRider(order.restaurantLoc)

            if(rider!=null){
                order.assignRider(rider)
                notificationService.notifyUser(order.userId, "Rider ${rider.name} is on the way!")
            }
        } else {
            notificationService.notifyUser(order.userId, "Payment failed. Please try again")
        }
    }
}

// Representing the Financial Split (Company Logic)
data class Payout(
    val restaurantAmound: Double, 
    val riderAmount: Double, 
    val compnayComission: Double
)

class FinancialService {
    fun calculateSplit(total: Double, deliveryFee: Double): Payout {
        val commission = total * 0.20 //20% zomato cut 
        return Payout(
            restaurantAmount = total - commission, 
            riderAmount = deliveryFee, 
            companyComission = commission
        )
    }
}