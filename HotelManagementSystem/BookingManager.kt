interface BookingManager {
    fun createBooking(guest: Guest, room: Room, start: Instant, end: Instant): Booking?
}

class HotelBookingService(
    private val bookings: MutableList<Booking> = mutableListOf()
): BookingManager {
    private val observers = mutableListOf<BookingObserver>()
    @Synchronized
    override fun createBooking(guest: Guest, room: Room, start: Instant, end: Instant): Booking? {
        if(isRoomAvailable(room, start, end)) {
            val newBooking = Booking(
                id = UUID.randomUUID().toString(), 
                guest = guest, 
                room = room,
                startTime = start, 
                endTime = end
            )
            bookings.add(newBooking)
            room.status = RoomStatus.OCCUPIED
            return newBooking
        }
        return null
    }

    private fun isRoomAvailable(room: Room, start: Instant, end: Instant): Boolean {
        // Check if any existing booking for this room overlaps with the requested period 
        return bookings.filter { it.room.roomNumber == room.roomNumber }
                .none { existing -> 
                    start.isBefore(existing.endTime) && end.isAfter(existing.startTime)
                }
    }

    fun addObserver(observer: BookingObserver) {
        observers.add(observer)
    }

    fun checkout(booking: Booking) {
        booking.status = BookingStatus.COMPLETED
        observers.forEach { it.onBookingEnded(booking) }
    }
}