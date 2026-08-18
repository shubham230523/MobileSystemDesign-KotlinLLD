fun main() {
    // Setup bank Facade
    val bankService = BankServiceFacade()

    // setup the cash dispenser chain 
    val dispenser = FiveHundredHandler().apply {
        val h200 = TwoHundredHandler()
        val h100 = OneHundredHandler()
        val h50 = FiftyHandler()
        this.nextHandler = h200
        h200.nextHandler = h100
        h100.nextHandler = h50
    }
    
    // initialize the ATM
    val atm = ATM(bankService, dispenser)
    val card = Card("1234567890", 1234)
    
    // Step1: Try to withdraw without card(should fail)
    atm.withdraw(500)
    
    // Step2: Insert card
    atm.currentCard = card
    atm.insertCard()
    
    // Step3: Enter pin
    atm.enterPin(1234)

    // Step4: Withdraw
    atm.withdraw(500)

    // Note: In out demo, we manually trigger the process if the state changed
    if(atm.currentState is WithdrawState){
        (atm.currentState as WithdrawState).process(atm)
    }

    println("---ATM Session Ended---")
    
}