import java.time.Instant

/**
* The high-level event (e.g., "The Eras Tour").
*/
data class Concert(
    val id: String, 
    val name: String, 
    val artist: String, 
    val description: String
)

/**
* A specific occurrence of a concert at a Venue
*/
data class Show(
    val id: String, 
    val concertId: String, 
    val venueId: String, 
    val startTime: Instant, 
    val gateOpenTime: Instant
)

/**
* The person interacting with the system 
*/
data class User(
    val id: String, 
    val email: String, 
    val phoneNumber: String, 
    val memberTier: MemberTier = MemberTier.REGULAR
)

enum class MemberTier { REGULAR, SILVER, GOLD }