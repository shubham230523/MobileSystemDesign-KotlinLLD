import java.time.Instant 
import java.util.UUID 

enum class ReservationStatus { ACTIVE, HONORED, EXPIRED, CANCELLED }

data class Reservation(
    val id: UUID = UUID.randomUUID(), 
    val licensePlate: String, 
    val vehicleType: VehicleType, 
    val startTime: Instant, 
    val endTime: Instant, 
    val status: ReservationStatus = ReservationStatus.ACTIVE
)

class ReservationLedger {
    private val reservations = mutableMapOf<UUID, Reservation>()

    fun createReservation(reservation: Reservation) {
        reservations[reservation.id] = reservation
    }

    fun getActiveReservation(licensePlate: String): Reservation? {
        return reservations.values.firstOrNull { 
            it.licensePlate == licensePlate && it.status == ReservationStatus.ACTIVE
        }
    }
}