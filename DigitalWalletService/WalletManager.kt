class WalletManager(
    private val walletRepository: WalletRepository, 
    private val ledgerRepository: LedgerRepository, 
    private val idempotencyRepository: idempotencyRepository
){
    // In a real app, these would be injected repositories/DAOs
    private val wallets = mutableMapOf<UUID, Wallet>()

    /**
    * Executes a transfer with Atomicity and Optimistic locking
    */
    suspend fun transfer(
        fromId: UUID, 
        toId: UUID, 
        amount: Money, 
        strategy: PaymentStrategy
    ): TransactionStatus  = withContext(Dispatchers.IO){
        try {

            // 1. Check if we've seen this key before 
            idempotencyRepository.findByKey(idempotencyKey)?.let {
                reurn@withContext it.response
            }

            // in a real system this would be wrapped in a @Transactional block
            // and include a retry loop for OptimisticLockingException

            val from = walletRepository.findById(fromId)?: return@withContext TransactionStatus.Failed("Source not found")
            val to = walletRepository.findById(toId)?: return@withContext TransactionStatus.Failed("Destination not found")

            if(from.balance.amount < amount.amount) {
                return@withContext TransactionStatus.Failed("InSufficient funds")
            }

            val result = strategy.execute(from, to, amount)
            if(result is TransactionStatus.Success){
                // Update both wallets in the DB using the version check: 
                // UPDATE wallets SET balance = ?, version = version + 1 WHERE id = ? AND version = ?
                walletRepository.saveAll(listOf(
                    from.copy(balance = from.balance - amount), 
                    to.copy(balance = to.balance + amount)
                ))
                ledgerRepository.save(LedgerEntry(
                    transactionId = transactionId, 
                    fromId = fromId, 
                    toId = toId, 
                    amount = amount
                ))
            }

            // save the result so future queries are ignored 
            idempotencyRepository.save(IdempotentRecord(
                idempotencyKey, result
            ))

            result
        } catch (e: Exception){
            TransactionStatus.Failed("System error: ${e.message}")
        }
    }
}

data class IdempotentRecord(
    val key: String, 
    val response: TransactionStatus, 
    val createdAt: Instant = Instant.now()
)