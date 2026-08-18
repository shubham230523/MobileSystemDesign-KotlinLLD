import java.time.Instant 
import java.util.UUID

// Command object containing all necessary input data 
data class PlaceBidCommand(
    val auctionId: UUID, 
    val bidderId: UUID, 
    val amount: Double 
)

interface AuctionRepository {
    // Fetches the auction and locks the row to prevent concurrent modifications 
    fun findByIdWithLock(id: UUID): AuctionSession?
    fun save(auction: AuctionSession)
}

class AuctionService(
    private val auctionRepository: AuctionRepository, 
    private val listeners: List<BidPlacedListener> = mutableListOf()
) {
    fun handlePlaceBid(command: PlaceBidCommand){
        // Step 1: Fetch and lock the auction session
        val auction = auctionRepository.findByIdWithLock(command.auctionId)
            ?: throw IllegalArgumentException("Auction not found")

        // Step 2: Create a domain bid entity 
        val newBid = Bid(
            bidderId = command.bidderId, 
            amount = command.amount, 
            timestamp = Instant.now()
        )

        // Step 3: Execute domain business logic 
        auction.placeBid(newBid, Instant.now())

        // Step 4: Persist the updated state and release the lock 
        auctionRepository.save(auction)

        // Publish the event to all registered observers
        val event = BidPlacedEvent(
            auctionId = auction.id, 
            bidderId = newBid.bidderId, 
            amount = newBid.amount, 
            timestamp = newBid.timestamp, 
            previousHighestBidderId = previousHighestBidder 
        )
        listeners.forEach { it.onBidPlaced(event) }
    }
}