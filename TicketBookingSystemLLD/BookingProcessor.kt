class BookingProcessor(
    private val bookingService: TicketBookingService, 
    private val paymentGateway: PaymentGateway, 
    private val tokenGenerator: TicketTokenGenerator, 
    private val seatRepository: SeatRepository
) {
    /**
    * Orchestrates the seat reservation and payment initialization sequence.
    */
    fun createReservation(userId: String, showId: String, seatIds: List<String>, pricingStrategy: PricingStrategy): Booking {
        // 1. Attempt to automatically lock all targeted seats via our retry pipeline 
        val lockedSeats = seatIds.map { seatId -> 
            val command = LockSeatCommand(seatId = seatId, userId = userId)
            bookingService.executeLockSeat(command)
        }

        // 2. Compute aggregate financials via the strategy pattern 
        val rawSum = lockedSteats.sumOf {
            when(it.physicalSeat.type) {
                SeatType.SILVER -> 200.0
                SeatType.GOLD -> 350.0
                SeatType.PLATINUM -> 500.0
            }
        }
        val strategizedAmount = pricingStrategy.calculatePrice(rawSum)
        val finalAmountWithTax = strategizedAmount * 1.18 // 18% Service Tax 

        // 3. Request an external invoice token from our payment system 
        val bookingId = UUID.randomUUID().toString()
        val invoiceToken = paymentGateway.initiatePayment(bookingId, finalAmountWithTax)

        // 4. Construct the initial pending ledger entry 
        return Booking(
            id = bookingId, 
            userid = userId, 
            showId = showId, 
            baseAmount = rawSum, 
            finalTaxedAmount = finalAmountWithTax, 
            status = BookingStatus.PaymentPending(invoiceToken, Instant.now().plusSeconds(600)) // 10 Min Expiry 
        )
    }

    /**
    * Confirms the booking once a successful payment webhook callback confirms the settlement 
    */
    fun confirmReservation(booking: Booking): Booking {
        if(booking.status !is BookingStatus.PaymentPending) {
            throw IllegalStateException("Booking ${booking.id} cannot be confirmed from its current status.")
        }

        // Move all seats from 'locked' to permanently 'Booked' status in the database 
        booking.seats.forEach { seat -> 
            seatRepository.updateSeatState(
                seatId = seat.id,
                oldVersion = seat.version, 
                newState = Booked(
                    bookingId = booking.id,
                    confirmedAt = Instant.now()
                )
            )
        }

        val securityToken = tokenGenerator.generateSecureToken(booking.id)
        return booking.copy(
            status = BookingStatus.Confirmed(
                securityToken, 
                Instant.now()
            )
        )
    }
}