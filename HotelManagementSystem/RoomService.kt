class RoomService(val roomNumber: String) {
    private val requestHistory = mutableListOf<OrderCommand>()
    var totalServiceCharge = 0.0

    fun placeRequest(command: OrderCommand) {
        val cost = command.execute()
        totalServiceCharge+=cost
        requestHistory.add(command)
    }
}