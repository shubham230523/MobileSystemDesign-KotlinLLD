class WithdrawState(private val amount: Int) : ATMState {
    override fun insertCard(atm: ATM) = println("Transaction in progress.")
    override fun authenticatePin(atm: ATM, pin: Int) = println("Already authenticated.")

    override fun withdrawCash(atm: ATM, amount: Int) = println("Already processing a withdrawal.")

    fun process(atm: ATM) {
        println("Requesting ₹$amount from the bank...")
        
        // 1. Talk to the Facade
        val success = atm.bankService.processWithdrawal(atm.currentCard!!.number, amount)

        if (success) {
            // 2. Trigger the Chain of Responsibility
            println("Payment authorized. Dispensing cash...")
            atm.dispenserChain.handle(amount)
            
            // 3. Update internal state
            atm.internalCashBalance -= amount
            println("Please collect your cash. Transaction complete.")
        } else {
            println("Bank declined the transaction. Check your balance.")
        }

        // Always return to idle/selection or eject card after withdrawal
        ejectCard(atm)
    }

    override fun ejectCard(atm: ATM) {
        println("Ejecting card. Thank you!")
        atm.currentCard = null
        atm.changeState(IdleState())
    }
}