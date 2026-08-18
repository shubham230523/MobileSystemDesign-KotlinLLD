fun main() {
    val system = RentalSystem()
    
    // 2. Add a vehicle using factory 
    val rav4 = VehicleFactory.createVehicle(VehicleType.SUV, "V1", "Toyotal Rav4")
    system.addVehicle(rav4)

    // 3. Setup a user and a observer
    val user = User("U1", "John Doe")
    (rav4 as BaseVehicle).addObserver(object: VehicleObserver{
        override fun onStatusUpdate(vehicle: Vehicle, newState: VehicleState) {
            println("Notification for ${user.name}: Vehicle ${vehicle.id} is now ${newState::class.simpleName}")
        }
    })

    // 4. Decorate the vehicle (GPS + childSeat)
    var selectedVehicle: Vehicle = rav4
    selectedVehicle = GPSDecorator(selectedVehicle)
    selectedVehicle = ChildSeatDecorator(selectedVehicle)

    // 5. Perform the reservation
    val myBooking = system.makeReservation(user, selectedVehicle, 10)

    // 6. User provides a payment method (Strategy for payment) 
    val cardDetails = CreditCardPayment("1234-5678-9012", "12/28")
    system.processBooking(myBooking, cardDetails)
    println("Sucess! Total cost for ${myBooking.days} days: ${myBooking.getTotalPrice()}")

}