import java.time.Instant 
import java.util.UUID 

// The event payload containing details of what happened 
data class BidPlacedEvent(
    val auctionId: UUID, 
    val bidderId: UUID, 
    val amount: Double, 
    val timestamp: Instant, 
    val previousHighestBidderId: UUID?
)

// The observer interface 
interface BidPlacedListener {
    fun onBidPlaced(event: BidPlacedEvent)
}