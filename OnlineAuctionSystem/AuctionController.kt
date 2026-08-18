import java.util.UUID

// A simple request DTO (Data transfer object) representing the incoming JSON payload 
data class PlaceBidRequest(
    val bidderId: String, 
    val amount: Double 
)

// A simple response DTO to return to the client 
data class ApiResponse(
    val success: Boolean, 
    val message: String
)

class AuctionController(
    private val auctionService: AuctionService
) {
    /**
    * Simulates an HTTP POST endpoint: /api/auctions/{auctionId}/bids 
    */
    fun postBid(auctionIdStr: String, request: PlaceBidRequest): ApiResponse {
        return try {
            // 1. Validate and parse incoming string ids to strongly-typed UUIDs
            val auctionId = UUID.fromString(auctionIdStr)
            val bidder = UUID.fromString(request.bidderId)

            // 2. Map the request DTO to our internal application command 
            val command = PlaceBidCommand(
                auctionId = auctionId, 
                bidderId = bidderId,
                amount = request.amount 
            )

            // 3. Delegate execution to the application service 
            auctionService.handlePlaceBid(command)

            ApiResponse(success = true, message = "Bid please successfully.")
        } catch (e: IllegalArgumentException) {
            // Catches bad UUID formats or invalid domain logic rules (e.g., bid too low)
            ApiResponse(success = false, message = "Bad Request: ${e.message}")
        } catch (e: IllegalStateException) {
            // Catches state violations (e.g., auction not active)
            ApiResponse(success = false, message = "Conflict: ${e.message}")
        } catch (e: Exception) {
            // Catches unexpected system errors
            ApiResponse(success = false, message = "Internal Server Error.")
        }
    }
}