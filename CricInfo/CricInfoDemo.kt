fun main() {
    // A. SETUP MATCH
    val strikeManager = StrikeManager("Virat Kohli", "Rohit Sharma")
    val match = MatchController(T20Format(), strikeManager)

    println("--- Match Started ---")
    
    // B. SIMULATE LIVE COMMENTARY & SCORE UPDATES
    match.onBall(Ball("Bumrah", "Kohli", 1)) // Single: Swap
    match.onBall(Ball("Bumrah", "Sharma", 4)) // Four: No swap
    match.onBall(Ball("Bumrah", "Sharma", 0, extraType = ExtraType.WIDE)) // Wide: No ball counted
    match.onBall(Ball("Bumrah", "Sharma", 1)) // Single: Swap (End of over logic would swap again)

    // C. SIMULATE TICKET BUYING
    println("\n--- Ticket Booking ---")
    val paymentMethod: PaymentStrategy = UPIPayment()
    if (paymentMethod.pay(500.0)) {
        println("Ticket Confirmed for Seat A1!")
    }
}