interface PaymentMethod {
    fun process(amount: Double): Boolean 
}

class CreditCardPayment(
    private val cardNumber: String, 
    private val cvv: String 
): PaymentMethod {
    override fun process(amount: Double): Boolean {
        println("Processing Credit Card payment of \$${amount}")
        // Logic to process credit card payment 
        return true
    }
}

class UPIPayment(private val upiId: String): PaymentMethod {
    override fun process(amount: Double): Boolean {
        println("Processing UPI Payment of \$$amount for ID $upiId..")
        // Logic to trigger UPI payment or QR 
        return true
    }
}