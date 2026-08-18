enum class PaymentMethod {
    CREDIT_CARD, PAYPAL
}

object PaymentProcessorFactory {
    fun getProcessor(method: PaymentMethod): PaymentProcessor {
        return when(method){
            PaymentMethod.CREDIT_CARD -> CreditCardProcessor()
            PaymentMethod.PAYPAL -> PaypalProcessor()
        }
    }
}