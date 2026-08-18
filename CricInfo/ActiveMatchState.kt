data class ActiveMatchState(
    val matchId: String, 
    var totalRuns: Int = 0, 
    var tickets: Int = 0, 
    var currentOver: Int = 0, 
    var ballsInOver: Int = 0, 
    var onStrikeBatterId: String, 
    val nonStrikeBatterId: String, 
    val currentBowlerId: String, 
    val ballHistory: MutableList<MatchEvent> = mutableListOf()
) {
    // logic to swap strikers
    fun swapStriker() {
        val temp = onStrikeBatterId
        onStrikeBatterId = nonStrikeBatterId
        nonStrikeBatterId = temp
    }
}