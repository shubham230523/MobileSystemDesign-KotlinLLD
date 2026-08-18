interface MatchUpdateListener {
    fun onEvent(event: MatchEvent, newState: ActiveMatchState)
}

class ScorecardService: MatchUpdateListener {
    override onEvent(event: MatchEvent, newState: ActiveMatchState){
        println("Updating scorecard: ${newState.totalRuns}/${newState.wickets}")
    }
}