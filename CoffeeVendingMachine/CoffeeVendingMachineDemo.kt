fun main() {
    val machine = VendingMachine()

    println("--- Senario 1: Basic Espresso ---")
    machine.selectBase(Espresso())
    machine.confirmSelection()
    // Simulate user inserting $2.0
    machine.addBalance(2.0)
    machine.brew()

    println("\n--- Scenario 2: Custom Latte (Espresso + Milk + Sugar) ---")
    machine.reset()
    machine.selectBase(Espresso())

    // Applying decorators
    machine.addModifier { base -> MilkDecorator(base) }
    machine.addModifier { current -> SugarDecorator(current)}

    machine.confirmSelection()

    //Cost is 2.0(Espresso) + 0.5(Milk) + 0.2(Sugar) = 2.7
    println("Total to pay: ${machine.getSelectedBeverage()?.getPrice()}")
    machine.addBalance(3.0)
    machine.brew()
}