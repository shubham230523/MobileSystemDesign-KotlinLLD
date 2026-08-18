import java.time.Instant 
import java.util.UUID 

class PostgresAuctionRepository : AuctionRepository {
    private val store = mutableMapOf<UUID, AuctionSession>()

    fun seed(auction: AuctionSession) {
        store[auction.id] = auction
    }

    override fun findByIdWithLock(id: UUID) : AuctionSession? {
        // In production, this executes: SELECT * from auction where id = ? FOR UPDATE 
        println("[Database] Row locked for Auction ID: $id")
        return store[id]?.copy(bids=store[id]!!.bids.toMutableList())
    }

    override fun save(auction: AuctionSession){
        store[auction.id] = auction
        println("[Database] Auction state saved successfully. Lock release")
    }
}

class SmsNotificationClient: NotificationClient {
    override fun send(userId: UUID, message : String){
        println("[SMS Gateway] Sending alert to user $userId -> \"$message"")
    }
}

class LiveDashboardPublisher: BidPlacedListener {
    override fun onBidPlaced(event: BidPlacedEvent) {
        println("[Websocket Engine] Broadcasting live to all viewers: New highest bid is \$${event.amount}")
    }
}

fun main() {
    println("=== Initializing Online Auction Subsystem ===")

    // 1. Setup Infrastructure Dependencies
    val repository = PostgresAuctionRepository()
    val notificationClient = SmsNotificationClient()

    // 2. Setup Observers (Open/Closed Principle)
    val dashboardPublisher = LiveDashboardPublisher()
    val outbidEngine = OutbidNotificationEngine(notificationClient)
    val listeners = listOf(dashboardPublisher, outbidEngine)

    // 3. Inject Dependencies into Application Layer
    val auctionService = AuctionService(repository, listeners)
    val auctionController = AuctionController(auctionService)

    // 4. Seed an Active Auction Session into our DB
    val auctionId = UUID.randomUUID()
    val sellerId = UUID.randomUUID()
    val itemId = UUID.randomUUID()
    
    val activeAuction = AuctionSession(
        id = auctionId,
        itemId = itemId,
        ownerId = sellerId,
        reservePrice = 100.0,
        startTime = Instant.now().minusSeconds(3600), // Started 1 hour ago
        endTime = Instant.now().plusSeconds(3600),   // Ends in 1 hour
        state = AuctionState.ACTIVE
    )
    repository.seed(activeAuction)

    // 5. Generate Mock Competitors
    val bidderAlice = UUID.randomUUID().toString()
    val bidderBob = UUID.randomUUID().toString()

    println("\n--- Round 1: Alice places an initial valid bid of \$150 ---")
    val response1 = auctionController.postBid(auctionId.toString(), PlaceBidRequest(bidderAlice, 150.0))
    println("Controller Response: Success = ${response1.success}, Message = ${response1.message}")

    println("\n--- Round 2: Bob tries to lowball with a bid of \$140 ---")
    val response2 = auctionController.postBid(auctionId.toString(), PlaceBidRequest(bidderBob, 140.0))
    println("Controller Response: Success = ${response2.success}, Message = ${response2.message}")

    println("\n--- Round 3: Bob outbids Alice with a valid bid of \$200 ---")
    val response3 = auctionController.postBid(auctionId.toString(), PlaceBidRequest(bidderBob, 200.0))
    println("Controller Response: Success = ${response3.success}, Message = ${response3.message}")
}