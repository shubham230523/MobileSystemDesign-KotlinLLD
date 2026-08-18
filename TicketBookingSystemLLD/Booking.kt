import java.time.Instant 

sealed class BookingStatus {
    object Created : BookingStatus()
    data class PaymentPending(val invoiceId: String, val expiresAt: Instant): BookingStatus()
    data class Confirmed(val ticketReference: String, val confirmedAt: Instant): BookingStatus()
    data class Cancelled(val reason: String, val cancelledAt: Instant): BookingStatus() 
}

data class Booking(
    val id: String, 
    val userId: String, 
    val showId: String, 
    val seats: List<ShowSeat>,
    val baseAmount: Double,
    val finalTaxedAmount: Double,
    val status: BookingStatus, 
    val createdAt: Instant = Instant.now()
)