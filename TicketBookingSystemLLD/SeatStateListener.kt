interface SeatStateListener {
    fun onSeatStateChanged(seatId: String, newState: SeatState)
}

// Thread-safe in-memory cache wrapper mimicking a fast local database cache 
class InMemorySeatCache : SeatStateListener {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, SeatState>()

    override fun onSeatStateChanged(seatId: String, newState: SeatState) {
        cache[seatId] = newState
    }

    fun getSeatState(seatId: String): SeatState = cache.getOrDefault(seatId, Available)
}

// Concrete publisher that broadcasts changes to our registered data sinks 
class SeatEventPublisher {
    private val listeners = java.util.concurrent.CopyOnWriteArrayList<SeatStateListener>()

    fun registerListener(listener: SeatStateListener) {
        listeners.add(listener)
    }

    fun broadcastChange(seatId: String, newState: SeatState){
        listeners.forEach { it.onSeatStateChanged(seatId, newState)}
    }
}