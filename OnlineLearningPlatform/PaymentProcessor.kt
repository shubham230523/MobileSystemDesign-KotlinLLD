import java.util.UUID
import java.time.Instant 

data class Enrollment(
    val id: UUID = UUID.randomeUUID(),
    val userId: UUID,
    val courseId: UUID, 
    val enrolledAt: Instant = Instant.now()
)

interface PaymentProcessor {
    fun processPayment(amount: Double): Boolean
}

class CreditCardProcessor: PaymentProcessor {
    override fun processPayment(amount: Double): Boolean {
        println("[Stripe] Charging \$$amount via credit card...")
        return true 
    }
}

class PaypalProcessor: PaymentProcessor {
    override fun processPayment(amount: Double): Boolean {
        println("[Paypal] Redirecting user and charging \$$amount...")
        return true
    }
}