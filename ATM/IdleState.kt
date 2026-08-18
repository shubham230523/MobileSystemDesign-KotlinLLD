class IdleState: ATMState {
    override fun insertCard(atm: ATM) {
        println("Card inserted. Please entry your PIN")
        atm.changeState(HasCardState())
    }
    
    override fun authenticatePin(atm: ATM, pin: Int) {
        println("Please insert card first")
    }
    
    override fun withdrawCash(atm: ATM, amount: Int) {
        println("Please insert card first")
    }
    
    override fun ejectCard(atm: ATM) {
        println("No card inserted")
    }
}