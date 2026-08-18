interface PaymentGateway {
    fun initiatePayment(bookingId: String, amount: Double): String // Returns invoiceId 
    fun refundPayment(invoiceId: String): Boolean
}

interface TicketTokenGenerator {
    fun generateSecureToken(bookingId: String): String 
}

// Concrete implementations utilizing basic frameworks or third-party SDKs
class StripePaymentGateway: PaymentGateway {
    override fun initiatePayment(bookingId: String, amount: Double): String = "inv_${UUID.randomUUID()}"
    override fun refundPayment(invoiceId: String): Boolean = true
}

class SecureTokenGenerator: TicketTokenGenerator {
    override fun generateSecureToken(bookingId: String): String = "TKT-${UUID.randomUUID().toString().take(8).uppercase()}"
}