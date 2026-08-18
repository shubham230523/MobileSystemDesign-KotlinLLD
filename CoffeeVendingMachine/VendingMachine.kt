// context class that maintains current state 
class VendingMachine {
    private var currentState: State = IdleState()   
    private var balance: Double = 0.0
    private var currentBeverage: Beverage? = null
    private val paymentProcessor = PaymentProcessor()

    fun processTransaction() {
        val beverage = currentBeverage ?: return
        if(paymentProcessor.hasSufficientFunds(beverage.getPrice())) {
            val command = BrewCommand(beverage, paymentProcessor)
            command.execute()
        } else {
            println("Insufficient funds")
        }
    }

    fun setState(state: State){
        this.currentState = state
    }

    fun selectBase(beverage: Beverage) {
        if(InventoryManager.hasIngredients(beverage.getIngredients())) {
            currentBeverage = beverage
            println("Selected ${beverage.getDescription()}. Cost: ${beverage.getPrice()}")
        }
    }

    fun addModifier(modifier: (Beverage) -> Beverage) {
        val base = currentBeverage ?: return 
        val decorated = modifier(base)

        // Validation of entire decorator list before adding accepting the change
        if(InventoryManager.hasIngredients(decorated.getIngredients())) {
            currentBeverage = decorated
            println("Added modifier, New total: ${decorated.getDescription()} for ${decorated.getPrice()}")
        } else {
            println("Cannot add modifier: Out of stock")
        }
    }

    fun confirmSelection() {
        if(currentBeverage != null){
            setState(WaitingForMoneyState())
        }
    }


    fun getSelectedBeverage() = currentBeverage
    fun brew() = currentState.brew()

    // Helper methods for state transitions 
    fun addBalance(amount: Double) { balance += amount }
    fun getBalance() = balance 

    fun reset() {
        balance = 0.0
        currentBeverage = null
        setState(IdleState())
    }
}