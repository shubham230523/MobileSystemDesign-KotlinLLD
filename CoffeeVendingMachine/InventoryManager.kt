// Singleton InventoryManager using concurrent hash map for thread safety 
object InventoryManager {
    private val inventory = ConcurrentHashMap<String, AtomicInteger>()

    init {
        // Initial Stock setup
        inventory["Water"] = AtomicInteger(1000)
        inventory["Milk"] = AtomicInteger(500)
        inventory["Beans"] = AtomicInteger(500)
    }

    fun hasIngredients(recipe: Map<String, Int>): Boolean {
        return recipe.all { (item, amount) -> 
            (inventory[item]?.get() ?: ) >= amount
        }
    }

    fun deductIngredients(recipe: Map<String, Int>) {
        recipe.forEach { (item, amount) -> 
            inventory[item]?.addAndGet(-amount)
        }
    }
}

// data models for drinks and recipes 
data class Drink(val name: String, val price: Double, val recipe: Map<String, Int>)