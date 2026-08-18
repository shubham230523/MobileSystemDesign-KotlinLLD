class PaymentProcessor {
    private val currentCredit: Double = 0.0

    fun acceptPayment(amount: Double){
        currentCredit += amount
    }

    fun hasSufficientFunds(target: Double): Boolean = currentCredit >= target

    fun dispenseChange(target: Double): Double {
        val change = currentCredit - target
        currentCredit = 0.0
        return if(change > 0) change else 0.0
    }

    fun refund(): Double {
        val amount = currentCredit
        currentCredit = 0.0
        return amount 
    }
}