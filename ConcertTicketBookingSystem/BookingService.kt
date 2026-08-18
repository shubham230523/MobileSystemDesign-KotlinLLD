class BookingService(
    private val inventoryManager: InventoryManager, 
    private val pricingStrategy: PricingStrategy, 
    private val paymentProcessor: PaymentProcessor
) {
    /**
    * Create a pending booking and lock seats.
    */
    fun createBooking(user: User, showId: String, seatIds: List<String>): Booking {
        // Atomic check and lock
        val seats = inventoryManager.lockSeats(showId, seatIds)

        val basePrice = seats.sumOf { it.tier.basePrice }
        val finalPrice = pricingStrategy.calculatePrice(basePrice)
        return Booking(
            id = UUID.randomUUID().toString(), 
            userId = user.id, 
            showId = showId, 
            seats = seats, 
            status = BookingStatus.PENDING, 
            expiresAt = Instant.now().plus(Duration.OfMinutes(10))
        )
    }

    /**
    * Finalize booking after payment 
    */
    fun confirmBooking(bookingId: String) {
        val booking = findBooking(bookingId)
        booking.status = BookingStatus.CONFIRMED
        inventoryManager.markAsSold(booking.seats)
    }

    fun payAndConfirm(bookingId: String, paymentMethod: PaymentMethod){
        val booking = bookingRepository.findById(bookingId)
            ?: throw IllegalArgumentException("Booking not found")
        
        if(booking.status!=BookingStatus.PENDING){
            throw IllegalStateException("Booking is not in a payable state")
        }

        val totalAmount = booking.seats.sumOf { it.tier.basePrice }
        val transaction = paymentProcessor.process(bookingId, totalAmount, paymentMethod)

        if(transaction.status == TransactionStatus.SUCCESS){
            booking.status = BookingStatus.CONFIRMED
            inventoryManager.markAsSold(booking.seats)
            println("Booking $bookingId confirmed")
        } else {
            println("Payment failed for $bookingId. Please try again before expiration ")
        }
    }
}