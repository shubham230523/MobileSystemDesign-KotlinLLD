// Stub out a quick memory-based mock implementation of our data layers for execution testing
class MockSeatRepository : SeatRepository {
    private val db = mutableMapOf<String, ShowSeat>()
    
    fun seedSeat(seat: ShowSeat) { db[seat.id] = seat }

    override fun findById(seatId: String): ShowSeat? = db[seatId]

    override fun updateSeatState(seatId: String, oldVersion: Long, newState: SeatState): ShowSeat {
        val record = db[seatId] ?: throw IllegalArgumentException()
        if (record.version != oldVersion) throw ConcurrentModificationException()
        
        val updated = record.copy(state = newState, version = oldVersion + 1)
        db[seatId] = updated
        return updated
    }
}

fun main() {
    // ---- 1. SETUP & INJECT Sf nm,jo;'p[
    \ENDENCIES (Dependency Injection Design Pattern) ----
    val seatRepo = MockSeatRepository()
    val cacheEngine = InMemorySeatCache()
    val eventPublisher = SeatEventPublisher().apply { registerListener(cacheEngine) }
    
    val bookingService = TicketBookingService(seatRepo)
    val bookingProcessor = BookingProcessor(bookingService, StripePaymentGateway(), SecureTokenGenerator(), seatRepo)
    
    // Instantiate our coordinator facade
    val coordinator = TicketBookingCoordinator(bookingProcessor, seatRepo, eventPublisher)

    // ---- 2. SEED INFRASTRUCTURE DATA ----
    val physicalSeat1 = PhysicalSeat("S1", "A", 12, SeatType.PLATINUM)
    val physicalSeat2 = PhysicalSeat("S2", "A", 13, SeatType.PLATINUM)
    
    seatRepo.seedSeat(ShowSeat("S1", "SHOW-100", physicalSeat1, Available, version = 1L))
    seatRepo.seedSeat(ShowSeat("S2", "SHOW-100", physicalSeat2, Available, version = 1L))

    println("Initial Cache State for S1: ${cacheEngine.getSeatState("S1")}\n")

    // ---- 3. EXECUTE USER SELECTION WORKFLOW ----
    println("--- STEP 1: User requests to lock seats ---")
    val currentStrategy = HolidaySurgePricingStrategy()
    
    val pendingBooking = coordinator.initiateBookingWorkflow(
        userId = "USER-456",
        showId = "SHOW-100",
        seatIds = listOf("S1", "S2"),
        pricingStrategy = currentStrategy
    )
    
    println("Booking Status: ${pendingBooking.status}")
    println("Calculated Total (With Holiday Multiplier + Tax): ₹${pendingBooking.finalTaxedAmount}")
    println("Cache State post-lock for S1: ${cacheEngine.getSeatState("S1")}\n")

    // ---- 4. EXECUTE PAYMENT CALLBACK SUCCESS WORKFLOW ----
    println("--- STEP 2: Simulating Successful Payment Gate Webhook Receive ---")
    
    val finalizedTicket = coordinator.completePaymentWorkflow(pendingBooking)
    
    println("Final Workflow State: ${finalizedTicket.status}")
    println("Cache State post-purchase confirmation for S1: ${cacheEngine.getSeatState("S1")}")
}