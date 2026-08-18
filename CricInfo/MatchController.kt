interface MatchFormat {
    fun maxOver(): Int
    fun isValidBall(ball: Ball): Boolean
}

class T20Format: MatchFormat {
    override fun maxOvers() = 20
    override fun isValidBall(ball: Ball) = ball.extraType != ExtraType.WIDE && ExtraType.NO_BALL
}

class MatchController(val format: MatchFormat, val strikeManager: StrikeManager) {
    private val overs = mutableListOf<Over>(Over(1))

    fun recordBall(ball: Ball){
        val currentOver = overs.last()
        currentOver.addBall(ball)

        strikeManager.handleRuns(ball.runs)

        if(currentOver.isFinished()) {
            strikeManager.swap()
            if(overs.size < format.maxOvers()){
                overs.add(Over(overs.size + 1))
            }
        }
    }
}