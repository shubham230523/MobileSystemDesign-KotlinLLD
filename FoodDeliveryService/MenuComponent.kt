interface MenuComponent {
    fun getName(): String
    fun getPrice(): Double
    fun getDescription(): String
    fun accept(visitor: MenuVisitor)
}

// Leaf: A single dish 
class Dish(
    private val name: String, 
    private val price: Double, 
    private val description: String
): MenuComponent {
    override fun getName() = name
    override fun getPrice() = price
    override fun getDescription() = description
    override fun accept(visitor: MenuVisitor) {
        visitor.visitDish(this)
    }
}

// Composite: A bundle/combo of dishes 
class Combo(private val name: String): MenuComponent {
    private val children = mutableListOf<MenuComponent>()

    fun add(component: MenuComponent): children.add(component)

    override fun getName() = "$name (Combo)"
    override fun getPrice() = children.sumOf { it.getPrice() } * 0.9 // 10% discount
    override fun getDescription() = children.joinToString { it.getName() }
    override fun accept(visitor: MenuVisitor) {
        visitor.visitCombo(this)
        children.forEach { it.accept(visitor) }
    }
}