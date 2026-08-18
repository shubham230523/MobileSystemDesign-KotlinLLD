data class LeagueTeamStats(
    val teamId: String, 
    var matchesPlayed: Int = 0, 
    var won: Int = 0, 
    var lost: Int = 0, 
    var points: Int = 0, 
    var totalRunsScored: Int = 0, 
    var totalOversFaced: Double = 0.0, 
    var totalRunsConceded: Int = 0, 
    var totalOversBowled: Double = 0.0
) {
    // Net run rate = (Runs scored / Overs faced) - (Runs Conceded / Overs Bowled)
    fun calculateNRR(): Double {
        val battingAvg = if(totalOversFaced > 0) totalRunsScored / totalOversFaced else 0.0
        val bowlingAvg = if(totalOversBowled > 0) totalRunsConceded / totalOversBowled else 0.0
        return battingAvg - bowlingAvg
    }
}