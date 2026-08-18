/**
* Value object representing Money to handle different currencies
*/
data class Money(
    val amount: BigDecimal, 
    val currency: String = "USD"
) {
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Currency mismatch" }
        return copy(amount = amount + other.amount)
    }

    operator fun minus(other: Money): Money {
        require(currency == other.currency) { "Currency mismatch"}
        return copy(amount = amount - other.amount)
    }
}

/**
* The core wallet entity 
*/
data class Wallet(
    val id: UUID = UUID.randomUUID(), 
    val userId: String, 
    val balance: Money, 
    val version: Long = 0 // Used for optimistic locking 
)

/**
* Sealed class for Transaction status - State pattern
*/
sealed class TransactionStatus {
    object Pending: TransactionStatus()
    object Success: TransactionStatus()
    data class Failed(val reason: String): TransactionStatus()
}