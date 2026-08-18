class ATM {
    var currentState: ATMState = IdleState()
    var internalCashBalance: Int = 10000 // Total Cash in internalCashBalance
    var currentCard: Card? = null

    fun changeState(state: ATMState){
        this.currentState = state
    }

    // Delegates to current state
    fun insertCard() = currentState.insertCard(this)
    fun enterPin(pin: Int) = currentState.authenticatePin(this, pin)
    fun withdraw(amount: Int) = currentState.withdrawCash(this, amount)
}