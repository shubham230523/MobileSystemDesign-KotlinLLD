fun main() = runBLocking {
    val repo = MockWalletRepository() // assume this exists
    val ledgerRepo = MockLedgerRepository() // assume this exists 
    val idempotencyRepo = MockIdempotencyRepository() // assume this exists 

    val manager = WalletManager(repo, ledgerRepo, idempotencyRepo)

    // Setup initial state
    val aliceId = UUID.randomUUID()
    val bobId = UUID.randomUUID()
    repo.init(Wallet(id = aliceId, userId = "Alice", balance = Money(BigDecimal("100.00"))))
    repo.init(Wallet(id = bobId, userId = "Bob", balance = Money(BigDecimal("50.00"))))

    val amount = Money(BigDecimal("30.00"))
    val key = "unique-request-123"

    println("---Starting Transfer---")
    
    val result = manager.transfer(key, aliceId, bobId, amount, UpiStrategy("alice@upi"))
    println("Result 1: $result")

    // 2. Second attempt (Retry with same key): Idempotency in action
    val resultRetry = manager.transfer(key, aliceId, bobId, amount, UpiStrategy("alice@upi"))
    println("Result 2 (Retry): $resultRetry")
    
    val aliceFinal = repo.findById(aliceId)
    println("Alice Final Balance: ${aliceFinal?.balance?.amount}")  
}