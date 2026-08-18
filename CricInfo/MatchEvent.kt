/**
* The core events class representing a single delivery or match event 
*/
data class MatchEvent(
    val eventId: String, 
    val matchId: String, 
    val inningsId: String,
    val overNumber: Int, 
    val ballNumber: Int, 
    val batterId: String, 
    val bowlerId: String, 
    val outcome: BallOutcome, // Runs, wickets, extras
    val timestamp: Long = System.currentTimeMillis()
)

sealed class BallOutcome {
    data class Runs(val count: Int, val isExtra: Boolean = false): BallOutcome()
    data class Wicket(val type: WicketType, val fielderId: String? = null): BallOutcome()
    object NoBall: BallOutcome()
    object Wide: BallOutcome()
}