class OutbidNotificationEngine(private val notificationClient: NotificationClient): BidPlacedListener {
    override fun onBidPlaced(event: BidPlacedEvent){
        // If there is a valid previous bidder who was outbid, notify them
        event.previousHighestBidderId?.let { outbidUserId -> 
            notificationClient.send(
                userId = outbidUserId, 
                message = "You have been outbid on auction ${event.auctionId}! New Highest bid is \$${event.amount}"
            )
        }
    }
}

interface NotificationClient {
    fun send(userId: UUID, message: String)
}