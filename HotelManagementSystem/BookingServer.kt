interface BookingObserver {
    fun onBookingEnded(booking: Booking)
}

class CleaningService: BookingObserver {
    override fun onBookingEnded(booking: Booking) {
        println("Cleaning crew notified for Room: ${booking.room.roomNumber}")
        booking.room.status = RoomStatus.BEING_CLEANED
    }
}

class NotficationService: BookingObserver {
    override fun onBookingEnded(booking: Booking) {
        println("Sending 'Thank you' email to ${booking.guest.name}")
    }
}