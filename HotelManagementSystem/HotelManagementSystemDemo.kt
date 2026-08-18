import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

fun main() {
    // 1. Setup the Infrastructure
    val repository = InMemoryBookingRepository()
    val cleaningService = CleaningService()
    val notificationService = NotificationService()

    val bookingService = HotelBookingService(repository)
    bookingService.addObserver(cleaningService)
    bookingService.addObserver(notificationService)

    val hotelSystem = HotelSystem(bookingService, repository)

    // 2. The guest action
    val guest = Guest("G-001", "Alice Smith", "alice@example.com")
    val suiteRoom = Room("301", RoomType.Suite)

    println("--- Step 1: Reservation ---")
    val start = Instant.now()
    val end = start.plus(3, ChronoUnit.DAYS)

    val booking = hotelSystem.reserveRoom(guest, suiteRoom, start, end)

    if(booking!=null){
        println("Success! Booking ID: ${booking.id} confirmed for room ${suiteRoom.roomNumber}")

        // 3. During the stay room service 
        println("--- Step 2: Room Service ---")
        hotelSystem.requestService(booking.id, FoodOrder("Pepperoni Pizza", 25.0))
        hotelSystem.requestService(booking.id, CleaningRequest())
        hotelSystem.requestService(booking.id, FoodOrder("Iced Latte", 5.0))

        // 4. Checkout and payment 
        println("--- Step 3: Checkout ---")
        val myCard = CreditCardPayment("1234-5678-9012-3456")
        hotelSystem.checkout(booking.id, myCard)

        // 5. Post-checkout State
        println("Final Room Status: ${suiteRoom.status}")
    }
}