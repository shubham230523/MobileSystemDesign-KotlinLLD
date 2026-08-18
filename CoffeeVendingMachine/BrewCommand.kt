class BrewCommand(
    private val beverage: Beverage, 
    private val paymentProcessor: PaymentProcessor
) {
    fun execute() {
        if(InventoryManager.hasIngredients(beverage.getIngredients())) {
            InventoryManager.deductIngredients(beverage.getIngredients())
            println("Dispensing: ${beverage.getDescription()}")
            val change = paymentProcessor.dispenseChange(beverage.getPrice())
            if(change > 0.0) println("Dispensing change: \$${change}")
        }
    }
}