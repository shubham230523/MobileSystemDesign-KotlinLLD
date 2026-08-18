/**
* Strategy interface for different types of payment provider
*/
interface PaymentStrategy {
    fun processPayment(amount: Double, currency: String): PaymentResponse
}

data class PaymentResponse(val isSuccess: Boolean, val transactionId: String?, val errorMessage: String? = null)

class StripePaymentStrategy: PaymentStrategy {
    override fun processPayment(amount: Double, currency: String): PaymentResponse {
        // Stripe specific logic: Tokenization, API Call to stripe 
        return PaymentResponse(true, "stripe_tx_123")
    }
}

class UPIPaymentStrategy: PaymentStrategy {
    override fun processPayment(amount: Double, currency:String): PaymentResponse {
        return PaymentResponse(true, "upi_tx_123")
    }
}