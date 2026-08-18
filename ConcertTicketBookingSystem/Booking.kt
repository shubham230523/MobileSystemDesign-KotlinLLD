data class Booking(
    val id: String, 
    val userId: String, 
    val showId: String, 
    val seat: List<Seat>, 
    val status: BookingStatus = BookingStatus.PENDING, 
    val createdAt: Instant = Instant.now()
    val expiresAt: Instant // Crucial for clearing tasks
)

data class Transaction(
    val id: String, 
    val bookingId: String, 
    val amount: Double, 
    val paymentGatewayRef: String, 
    val status: TransactionStatus, 
    val timestamp: Instant = Instant.now()
)

enum class BookingStatus { 
    PENDING, CONFIRMED, EXPIRED, CANCELLED
}

enum class TransactionStatus {
    SUCCESS, FAILED, REFUNDED
}