/**
* Orchestrates the payment attempt and records the transaction
*/
class PaymentProcessor(
    private val repository: TransactionRepository
) {
    fun process(bookingId: String, amount: Double, method: PaymentMethod): Transaction {
        println("Initializing transaction for booking: $bookingId")

        // Execute the strategy 
        val isSuccess = method.process(amount)

        val transaction = Transaction(
            id = UUID.randomUUID().toString(), 
            bookingId = bookingId, 
            amount = amount, 
            paymentGatewayRef = "REF-${System.currentTimeMillis()}"
            status = if(isSuccess) TransactionStatus.SUCCESS else TransactionStatus.FAILED 
        )

        repository.save(transaction)
        return transaction
    }
}

/**
* Simple in-memory store for Transactions
*/
class TransactionRepository {
    private val transactions: ConcurrentHashMap<String, Transaction>()
    fun save(transaction: Transaction) {
        transactions[transaction.id] = transaction
    }
}