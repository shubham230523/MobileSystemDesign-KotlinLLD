interface PaymentStrategy {
    fun processPayment(amount: Double): Boolean
}

class CreditCardPayment(val cardNumber: String): PaymentStrategy {
    override fun processPayment(amount: Double): Boolean {
        println("Processing credit card payment of $amount")
        return true
    }
}

class UPIPayment(val upiId: String): PaymentStrategy {
    override fun processPayment(amount: Double): Boolean {
        println("Processing UPI payment of $amount")
        return true
    }
}