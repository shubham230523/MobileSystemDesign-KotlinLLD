class MatchManager(private val state: ActiveMatchState) {
    private val listeners = mutableListOf<MatchUpdateListener>()

    fun subscribe(listener: MatchUpdateListener) { listeners.add(listener) }

    fun processBall(event: MatchEvent){
        // 1. Update State Logic 
        updateState(event)

        // 2. Notify Observer 
        listeners.forEach { it.onEvent(event, state) }
    }

    private fun updateState(event: MatchEvent) {
        // Handle runs and striker swaps 
        if(event.outcome is BallOutcome.Runs) {
            state.totalRuns+=event.outcome.count 
            if(event.outcome.count % 2 != 0) state.swapStriker()
        }

        state.ballsInOver++
        if(state.ballsInOver == 6) {
            state.currentOver++
            state.ballsInOver = 0
            state.swapStriker() // Swap overs at the end of overs 
        }
    }
}