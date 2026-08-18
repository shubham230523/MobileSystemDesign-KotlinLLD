/**
* Immutable record for auditing 
*/
data class LedgerEntry(
    val id: UUID = UUID.randomUUID(), 
    val transactionId: UUID, 
    val fromWalletId: UUID, 
    val toWalletId: UUID, 
    val amount: Money, 
    val timestamp: Instant = Instant.now()
)