class SelectionState : ATMState {
    override fun insertCard(atm: ATM) = println("Card already inserted.")
    override fun authenticatePin(atm: ATM, pin: Int) = println("Already authenticated.")

    override fun withdrawCash(atm: ATM, amount: Int) {
        if (amount > atm.internalCashBalance) {
            println("ATM out of cash. Try a smaller amount.")
            return
        }
        // Transition to the actual withdrawal process
        atm.changeState(WithdrawState(amount))
        atm.withdraw(amount) 
    }

    override fun ejectCard(atm: ATM) {
        println("Card ejected.")
        atm.changeState(IdleState())
    }
}