abstract class BeverageDecorator(protected val beverage: Beverage): Beverage 

class MilkDecorator(beverage: Beverage): BeverageDecorator(beverage) {
    override fun getDescription(): String {
        return beverage.getDescription() + " + Milk"
    }
    
    override fun getPrice(): Double {
        return beverage.getPrice() + 0.5
    }
    
    override fun getIngredients(): Map<String, Int> {
        val baseIngredients = beverage.getIngredients().toMutableMap()
        baseIngredients["Milk"] = baseIngredients.getOrDefault("Milk", 0) + 50
        return baseIngredients       
    }
}

class SugarDecorator(beverage: Beverage): BeverageDecorator(beverage) {
    override fun getDescription(): String {
        return beverage.getDescription() + " + Sugar"
    }
    
    override fun getPrice(): Double {
        return beverage.getPrice() + 0.2
    }
    
    override fun getIngredients(): Map<String, Int> {
        val baseIngredients = beverage.getIngredients().toMutableMap()
        baseIngredients["Sugar"] = baseIngredients.getOrDefault("Sugar", 0) + 10
        return baseIngredients       
    }
}