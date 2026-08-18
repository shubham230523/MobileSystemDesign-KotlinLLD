interface SeatRepository {
    fun findById(seatId: String): ShowSeat?

    /**
    * @throws ConcurrentModificationException if the version matches no rows 
    */
    fun updateSeatState(seatId: String, oldVersion: Long, newState: SeatState): ShowSeat
}