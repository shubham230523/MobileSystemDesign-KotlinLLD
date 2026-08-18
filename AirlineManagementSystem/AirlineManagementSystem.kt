class AirlineManagementSystem(
    private val flightService: FlightService, 
    private val bookingService: BookingService
) {
    fun findAndBook(passenger: Passenger, source: String, destination: String){
        val availableFlights = flightService.searchFlights(source, destination)

        if(availableFlights.isEmpty()) {
            return BookingResult.Failure("No Flights available for this route")
        }

        // for this lld, we will just book the first available flight 
        return bookingService.bookFlight(passenger, availableFlights.first())
    }

    
}