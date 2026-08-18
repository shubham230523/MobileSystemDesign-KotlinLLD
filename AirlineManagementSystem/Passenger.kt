enum class UserType {
    ADULT, CHILD, SENIOR_CITIZEN, INFANT
}

data class Passenger(
    val userId: String, 
    val name: String, 
    val userType: UserType, 
    val bookingId: String? = null
)