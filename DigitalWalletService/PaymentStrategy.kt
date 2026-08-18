interface PaymentStrategy {
    fun execute(from: Wallet, to: Wallet, amount: Money): TransactionStatus
}

class InternalTransferStrategy: PaymentStrategy {
    override fun execute(from: Wallet, to: Wallet, amount: Money): TransactionStatus {
        // Implementation logic for internal transfer
        return TransactionStatus.Success
    }
}

/**
* Concrete strategy for credit card payment 
*/
class CreditCardStrategy(private val providerApi: String): PaymentStrategy {
    override fun execute(from: Wallet, to: Wallet, amount: Money): TransactionStatus {
        // Logic: Call payment gateway, check cvv, etc. 
        println("Processing Credit Card via $providerApi")
        return TransactionStatus.Success
    }
}

/**
* Concrete strategy for UPI Payment 
*/
class UpiStrategy(private val upiId: String): PaymentStrategy {
    override fun execute(from: Wallet, to: Wallet, amount: Money): TransactionStatus {
        // Logic: Validate VPA, trigger mobile intent 
        return TransactionStatus.Success
    }
}