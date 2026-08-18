object RentalSystem {
    private val vehicles = mutableListOf<Vehicle>()
    private val reservations = mutableListOf<Reservation>()
    private val users = mutableListOf<User>()

    // Fleet management 
    fun addVehicle(vehicle: Vehicle) = vehicles.add(vehicle)

    fun getAvailableVehicles(): List<Vehicle> {
        return vehicles.filter { it.state is AvailableState }
    }

    // The core workflow search and book
    fun makeReservation(user: User, vehicle: Vehicle, days: Int): Reservation {
        // 1. Check if vehicle is available 
        if(vehicle.state !is AvailableState){
            throw IllegalStateException("Vehicle is not available for rent")
        }

        // 2. Decide pricing strategy (Logic could be more complex)
        val strategy = if(days > 7) LongTermDiscountPricing() else StandardPricing()

        // 3. Create the reservation 
        val reservation = Reservation(vehicle, days, strategy)

        // 4. Update vehicle state (State pattern handles transitions)
        vehicle.state.reserve(vehicle)
        reservations.add(reservation)
        return reservation
    }

    fun processBooking(reservation: Reservation, paymentMethod: PaymentStrategy){
        val totalAmount = reservation.getTotalPrice()
        val success = paymentMethod.processPayment(totalAmount)

        if(success) {
            println("Booking confirmed for ${reservation.vehicle.model}")
        } else {
            println("Payment failed. Booking cancelled")
            reservation.vehicle.state = AvailableState()
        }
    }
}