interface ATMState {
    fun insertCard(atm: ATM)
    fun authenticatePin(atm: ATM, pin: Int)
    fun withdrawCash(atm: ATM, amount: Int)
    fun ejectCard(atm: ATM)
}