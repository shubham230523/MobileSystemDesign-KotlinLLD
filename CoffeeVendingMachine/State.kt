// State interface possible actions in vending machine 
interface State {
    fun selectDrink(machine: VendingMachine, drink: Drink)
    fun insertMoney(machine: VendingMachine, amount: Double)
    fun brew(machine: VendingMachine)
}

// concrete Implementation
class IdleState: State {
    override fun selectDrink(machine: VendingMachine, drink: Drink) {
        if(InventoryManager.hasIngredients(drink.recipe)) {
            machine.setSelection(drink)
            machine.setState(WaitingForMoneyState())
            println("Selected ${drink.name}. Please enter \$${drink.price}")
        } else {
            println("Sorry: ${drink.name} is out of stock")
        }
    }
    
    override fun insertMoney(machine: VendingMachine, amount: Double) {
        println("Please select a drink first")
    }
    
    override fun brew(machine: VendingMachine) {
        println("Select a drink and pay first")
    }
}

class WaitingForMoneyState: State {
    override fun selectDrink(machine: VendingMachine, drink: Drink) {
        println("Transaction in progress")
    }
    
    override fun insertMoney(machine: VendingMachine, amount: Double) {
        machine.addBalance(amount) 
        val selection = machine.getSelection()!!
        if(machine.getBalance() >= selection.price){
            machine.setState(BrewingState())
        } else {
            println("Current balance: \$${machine.getBalance()}. Need \$${selection.price - machine.getBalance()} more")
        }
    }
    
    override fun brew(machine: VendingMachine) {
        println("Payment pending.")
    }
}

class BrewingState: State {
    override fun selectDrink(machine: VendingMachine, drink: Drink) {
        println("Machine busy brewing")
    }
    
    override fun insertMoney(machine: VendingMachine, amount: Double) {
        println("Machine busy brewing")
    }
    
    override fun brew(machine: VendingMachine) {
        val drink = machine.getSelection()!!
        println("Brewing ${drink.name}")
        InventoryManager.deductIngredients(drink.recipe)
        println("Enjoy your coffee")
        machine.reset()
    }
}