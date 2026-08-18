sealed class RoomType(val basePrice: Double) {
    object Single: RoomType(100.0)
    object Double: RoomType(180.0)
    object Suite: RoomType(350)
}

enum class RoomStatus {
    AVAILABLE, OCCUPIED, BEING_CLEANED, OUT_OF_ORDER
}

class Room(
    val roomNumber: String, 
    val type: RoomType, 
    var status: RoomStatus = RoomStatus.AVAILABLE
)