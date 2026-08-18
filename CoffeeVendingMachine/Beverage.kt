interface Beverage {
    fun getDescription(): String 
    fun getPrice(): Double 
    fun getIngredients(): Map<String, Int>
}

class Espresso: Beverage {
    override fun getDescription(): String {
        return "Espresso"
    }
    
    override fun getPrice(): Double {
        return 2.0
    }
    
    override fun getIngredients(): Map<String, Int> {
        return mapOf("Water" to 1, "Beans" to 1)
    }
}