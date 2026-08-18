class FlightService {
    // key is Pair(source, destination)
    private val routeMap = mutableMapOf<Pair<String, String>, MutableListOf<Flight>>()
    private val flightNumberMap = mutableMapOf<String, Flight>()

    fun addFlight(flight: Flight){
        val route = Pair(flight.source, flight.destination)
        routeMap.computeIfAbsent(route) { mutableListOf()}.add(flight)
        flightNumberMap[flight.flightNumber] = flight
    }

    fun searchFlights(source: String, destination): List<Flight>{
        return routeMap[Pair(source, destination)] ?: emptyList()
    }
    
    fun getFlightByNumber(flightNumber: String): Flight? {
        return flightNumberMap[flightNumber]
    }
}