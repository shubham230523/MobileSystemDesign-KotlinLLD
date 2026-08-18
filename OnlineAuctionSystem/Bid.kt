import java.time.Instant 
import java.util.UUID

data class User(val id: UUID, val name: String, val email: String)

data class Bid(
    val id: UUID = UUID.randomUUID(),
    val bidderId: UUID,
    val amount: Double, 
    val timestamp: Instant = Instant.now()
)

enum class AuctionState {
    DRAFT, ACTIVE, ENDED
}

data class AuctionSession(
    val id: UUID = UUID.randomUUID(), 
    val itemId: UUID, 
    val ownerId: UUID, 
    val reservePrice: Double, 
    val startTime: Instant, 
    val endTime: Instant, 
    val bids: MutableList<Bid> = mutableListOf()
) {
    val highestBid: Bid? 
        get() = bids.maxByOrNull { it.amount }


    fun placeBid(newBid: Bid, currentTime: Instant){
        // Validation Rule 1: Is the auction active?
        if(state!=AuctionState.ACTIVE || currentTime.isAfter(endTime) || currentTime.isBefore(startTime)) {
            throw IllegalStateException("Bids can only be placed on active auctions.")
        }

        // Validation Rule 2: Is the bid high enough?
        val currentHighest = highestBid?.amount ?: reservePrice 
        if(newBid.amount <= currentHighest) {
            throw IllegalStateException("Bid amount must be higher than the current highest bid of $currentHighest.")
        }

        bids.add(newBid)
    }
}