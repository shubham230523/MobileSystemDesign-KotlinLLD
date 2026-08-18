/**
* Represents a single ball delivery 
*/
data class Ball(
    val ballNum: Int, 
    val runs: Int, 
    val isExtra: Boolean, 
    val extraType: ExtraType?, 
    val wicket: Wicket?
)

enum class ExtraType {
    WIDE, NO_BALL, BYE, LEGBYE
}

data class Wicket(val type: WicketType, val playerOutId: String)
data class WicketType { BOWLED, CAUGHT, RUN_OUT, LBW, STUMPED }

/**
* Tracks the status of active over 
*/
class Over(val overNumber: Int) {
    val balls = mutableListOf<Ball>()
    fun addBall(ball: Ball) = balls.add(ball)
    fun isFinished() = balls.count { !it.isExtra || it.extraType != ExtraType.WIDE && it.it.extraType != ExtraType.NO_BALL} == 6
}

class StrikeManager(val strikerId: String, var nonStrikerId: String) {
    fun swap() {
        val temp = strikerId
        strikerId = nonStrikerId
        nonStrikerId = temp
    }

    fun handleRuns(runs: Int) {
        if(runs%2 != 0) swap()
    }

    // New batter replaces the one who got out 
    fun handleWicket(newBatterId: String, wasStrikerOut: Boolean, didCross: Boolean) {
        if(wasStrikerOut){
            strikerId = newBatterId
        } else {
            nonStrikerId = newBatterId
        }

        // If they crossed before the wicket (e.g., caught), swap them
        if(didCross) swap()
    }
}