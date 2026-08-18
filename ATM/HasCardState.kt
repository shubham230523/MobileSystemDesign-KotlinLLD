class HasCardState : ATMState {
    override fun insertCard(atm: ATM) = println("Card already inserted.")

    override fun authenticatePin(atm: ATM, pin: Int) {
        // We use the Facade to check the PIN
        val isValid = atm.bankService.authenticate(atm.currentCard!!.number, pin)
        
        if (isValid) {
            println("PIN Verified. Please select a transaction.")
            atm.changeState(SelectionState())
        } else {
            println("Invalid PIN. Ejecting card.")
            ejectCard(atm)
        }
    }

    override fun withdrawCash(atm: ATM, amount: Int) = println("Please enter PIN first.")
    
    override fun ejectCard(atm: ATM) {
        println("Card ejected.")
        atm.currentCard = null
        atm.changeState(IdleState())
    }
}