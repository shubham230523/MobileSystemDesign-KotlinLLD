class HotelSystem(
    private val bookingService: HotelBookingService, 
    private val repository: BookingRepository
) {
    // Maps active booking IDs to their specific RoomService instances
    private val activeRoomServices = mutableMapOf<String, RoomService>()

    fun reserveRoom(guest: Guest, room: Room, start: Instant, end: Instant): Booking? {
        return bookingService.createBooking(guest, room, start, end)
    }

    fun requestService(bookingId: String, command: OrderCommand) {
        val booking = repository.findById(bookingId)
        if(booking!=null && booking.status == BookingStatus.CONFIRMED){
            // Get or create the RoomService for this specific room 
            val service = activeRoomServices.getOrPut(bookingId) {
                RoomService(booking.room.roomNumber)
            }
            service.placeRequest(command)
        } else {
            println("Invalid booking as guest has already checked out")
        }
    }

    fun checkOut(bookingId: String, paymentMethod: PaymentStrategy) {
        val booking = repository.findById(bookingId)?: return 

        // Calculate total: Base Price + Room Service Charges 
        val roomServiceCharge = activeRoomServices[bookingId]?.totalServiceCharge ?: 0.0
        val totalAmount = booking.room.type.basePrice + roomServiceCharge

        if(paymentMethod.processPayment(totalAmount)){
            bookingService.checkout(booking) // Triggers Observers (Cleaning, Email)
            activeRoomServices.remove(bookingId)
            println("Checkout complete for ${booking.guest.name}. Total Paid: $totalAmount")
        }
    }
}