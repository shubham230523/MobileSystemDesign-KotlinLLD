data class Book(
    val isbn: String, 
    val title: String, 
    val subject: String, 
    val publisher: String, 
    val language: String, 
    val numberOfPages: Int, 
    val authors: List<Author>
)

data class BookItem(
    val barcode: String, 
    val isReferenceOnly: Boolean, 
    val borrowedDate: LocalDateTime?,
    val dueDate: LocalDateTime, 
    val price: Double, 
    val status: BookStatus, 
    val book: Book // Composition: phyiscal item belongs to a book metadata
)

enum class BookStatus { AVAILABLE, RESERVED, LOANED, LOST }
enum class AccountStatus { ACTIVE, CLOSED, CANCELLED, BLACKLISTED }