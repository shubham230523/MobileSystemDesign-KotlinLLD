import java.util.UUID

data class User(val id: UUID, val name: String, val email: String)

data class Product(
    val id: UUID = UUID.randomeUUID(),
    val name: String,
    val basePrice: Double, 
    var availableStock: Int 
) {
    fun reserveStock(quantity: Int){
        if(quantity <= 0) throw IllegalArgumentException("Quantity must be greater than zero.")
        if(availableStock < quantity){
            throw IllegalArgumentException("Insufficient stock for product: $name. Available: $availableStock")
        } 
        availableStock-=quantity 
    }

    fun releaseStock(quantity: Int){
        availableStock+=quantity
    }
}

data class CartItem(val product: Product, var quantity: Int)

class Cart(val userId: UUID) {
    private val _items = mutableMapOf<UUID, CartItem>()
    val items: Collection<CartItem> get() = _items.values 

    fun addProduct(product: Product, quantity: Int){
        val existing = _items[product.id]
        if(existing != null) {
            existing.quantity += quantity
        } else {
            _items[product.id] = CartItem(product, quantity)
        }
    }

    fun clear() = _items.clear()
}