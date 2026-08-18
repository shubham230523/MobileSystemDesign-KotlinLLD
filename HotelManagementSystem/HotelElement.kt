interface HotelElement {
    fun accept(visitor: HotelVisitor)
}

interface HotelVisitor {
    fun visit(room: Room)
    fun visit(booking: Booking)
}

// Concrete visitor for revenue 
class RevenueReportVisitor: HotelVisitor {
    var totalRevenue = 0.0

    override fun visit(room: Room) {
        // Rooms themselves don't have revenue until Booked. 
        // but we might track maintenance costs here
    }

    override fun visit(booking: Booking) {
        if(booking.status == BookingStatus.COMPLETED) {
            totalRevenue += booking.room.type.basePrice
        }
    }
}