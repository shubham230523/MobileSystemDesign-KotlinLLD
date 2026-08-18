import java.util.UUID
import java.time.Instant 

enum class SellerStatus { UNDER_REVIEW, ACTIVE, SUSPENDED}

data class Seller(
    val id: UUID = UUID.randomeUUID(), 
    val businessName: String, 
    val taxId: String, 
    val status: SellerStatus = SellerStatus.UNDER_REVIEW, 
    val warehouseAddresses: List<String>
)

// The complex Domain Entity 
data class SellerProduct private constructor(
    val id: UUID, 
    val sellerId: UUID, 
    val sku: String, 
    val description: String?,
    val title: String, 
    val price: Double, 
    val initialStock: Int, 
    val attributes: Map<String, String>, 
    val createdAt: Instant 
) {
    // Builder implementations to enfore validation rules at compilation/creation time 
    class Builder(private val sellerId: UUID, private val sku: String) {
        private val title: String = ""
        private var description: String? = null
        private var price: Double = 0.0
        private var stock: Int = 0
        private val attributes = mutableMapOf<String, String>()

        fun setTitle(title: String) = apply { this.title = title }
        fun setDescription(desc: String?) = apply { this.description = desc }
        fun setPrice(price: Double) = apply { this.price = price }
        fun setStock(stock: Int) = apply { this.stock = stock }
        fun addAttribute(key: String, value: String) = apply { this.attributes[key] = value }

        fun build(): SellerProduct {
            return SellerProduct(
                id = UUID.randomeUUID(), 
                sellerId = sellerId, 
                sku = sku, 
                title = title, 
                descripton = description, 
                price = price, 
                initialStock = stock, 
                attributes = attributes, 
                createdAt = Instant.now()
            )
        }
    }
}