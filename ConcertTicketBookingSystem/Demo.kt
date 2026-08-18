fun main() {
    // --- setup data --
    val concert = Concert("c1", "The Eras Tour", "Taylor Swift", "A global phenomenon.")
    val show = Show("s1", concert.id, "v1", java.time.Instant.now().plusDays(10), java.time.Instant.now().plusDays(10))

    val seat1 = Seat("seat-01", "s1", SeatPosition("A", "1", 1), SeatTier("VIP", 500.0))
    val seat2 = Seat("seat-02", "s1", SeatPosition("A", "1", 2), SeatTier("VIP", 500.0))

    InventoryManager.initializeInventory(listOf(seat1, seat2))

    // --- setup Infrastructure ----
    val bookingRepo = BookingRepository()
    val transRepo = TransactionRepository()
    val paymentProcessor = PaymentProcessor(transRepo)

    // Using a 10% Early Bird discount strategy 
    val pricing = EarlyBirdStrategy(10.0)

    val bookingService = BookingService(InventoryManager, bookingRepo, paymentProcessor, pricing)
    val system = BookingSystem(bookingService, InventoryManager, bookingRepo)

    // User flow 
    val user = User("u1", "dev@example.com", "555-0199", MemberTier.GOLD)
    val payment = CreditCardPayment("4111-2222-3333-4444", "123")
    system.bookTickets(user, show, listOf("seat-01", "seat-02"), payment)
}