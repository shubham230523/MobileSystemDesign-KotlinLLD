interface PaymentStrategy {
    fun processPayment(amount: Double): Boolean
}

class CreditCardPayment(val cardNumber: String, val expiry: String): PaymentStrategy {
    override fun processPayment(amount: Double): Boolean {
        println("Processing credit card payment of $amount for card number $cardNumber...Success!")
        return true
    }
}

class UPIPayment(val upiId: String): PaymentStrategy {
    override fun processPayment(amount: Double): Boolean {
        println("Processing UPI payment of $amount for UPI ID $upiId...Success!")
        return true
    }
}
