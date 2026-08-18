data class Flight(
    val flightNumber: String, 
    val source: String, 
    val destination: String, 
    val fare: String, 
    val startTime: LocalDateTime, 
    val endTime: LocalDateTime, 
    val passengers: List<Passenger> = mutableListOf()
)