enum class BookingStatus { PENDING, CONFIRMED, FAILED, EXPIRED }

data class TicketBooking(
    val bookingId: String, 
    val userId: String, 
    val matchId: String, 
    val seatIds: List<String>, 
    var status: BookingStatus = BookingStatus.PENDING
)

interface PaymentGateway {
    fun process(amount: Double, currency: String): PaymentResult 
}

data class PaymentResult(val isSuccess: Boolean, val transactionId: String?)

class BookingService(private val paymentStrategy: PaymentStrategy){

    // Allows changing the payment method at runtime 
    fun setPaymentMethod(strategy: PaymentStrategy) {
        this.paymentStrategy = strategy
    }
    
    fun executeBooking(booking: TicketBooking, amount: Double){
        // 1. Lock the seats (In-memory lock or DB transactions)
        booking.status = BookingStatus.PENDING
        booking.createdAt = System.currentTimeMillis()

        // 2. Process Payment 
        val result = paymentStrategy.processPayment(amount, "INR")
        if(result.success){ 
            booking.status = BookingStatus.CONFIRMED
            booking.transactionId = response.transactionId
        } else {
            booking.status = BookingStatus.FAILED
        }
    }
}