interface MatchRulesStrategy {
    fun getMaxOvers(): Int
    fun isPowerplay(currentOver: Int): Boolean
    fun canDeclare(): Boolean
}

class T20Rules: MatchRulesStrategy {
    override fun getMaxOvers() = 20
    override fun isPowerplay(currentOver: Int) = currentOver <= 6
    override fun canDeclare() = false
}