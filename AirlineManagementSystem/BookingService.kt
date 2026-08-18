import java.time.LocalDateTime

sealed class BookingResult {
    data class Success(val bookingId: String, val finalFare: Double): BookingResult()
    data class Failure(val errorMessage: String): BookingResult()
}

class BookingService(private val repository: BookingRepository){

    @Synchronized
    fun bookFlight(passenger: Passenger, flight: Flight, paymentProcessor: PaymentProcessor): BookingResult {
        
        Synchronized(flight){
            // 1. Check if flight has already departed
            if(flight.startTime.isBefore(LocalDateTime.now())) {
                return BookingResult.Failure("Flight has already departed")
            } 

            // 2. Check if flight is full
            if(flight.passengers.size >= flight.capacity) {
                return BookingResult.Failure("Flight is full")
            }   
            // Temporarily add passenger to reserve the spot
            flight.passengers.add(passenger)
        }

        // 3. Apply Fare strategy 
        val strategy = FareStrategyFactory.getStrategy(passenger.userType)
        val finalFare = strategy.calculate(flight.fare)
        val paymentResult = paymentProcessor.process(finalFare)

        // Finalize (Synchronized)
        return when(paymentResult) {
            is PaymentResult.Success -> {
                val bookingId = "BK-${java.util.UUID.randomUUID()}"
                val record = BookingRecord(bookingId, passenger, flight, finalFare)
                passenger.bookingId = bookingId
                repository.save(record)
                BookingResult.Success(bookingId, finalFare)
            }
            else {
                // PaymentFailed - rollback the seat reservation
                synchronized(flight) {
                    flight.passenger.remove(passenger)
                }
                BookingResult.Failure("Payment Failed: ${paymentResult.javaClass.simpleName}")
            }
        }
    }

    @Synchronized
    fun cancelBooking(bookingId: String): Boolean {
        val record = repository.get(bookingId)?: return false
        
        // remove passenger from flight and remove the record from the repository 
        record.flight.passengers.remove(record.passenger)
        repository.remove(bookingId)
        return true
    }
}