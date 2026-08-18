data class Commentary(
    val matchId: String, 
    val eventId: String, // Links to the match event/ball
    val shortText: String, // "4 Runs"
    val detailedDescription: String?, // Beautiful cover by virak kohli
    val isHighlight: Boolean = false, 
    val commentatorId: String? = null // Null if auto-generated
)

class CommentaryService {
    private val commentaryLog = mutableListOf<Commentary>()

    fun addCommentary(commentary: Commentary) {
        commentaryLog.add(commentary)
        // Notify subscribers (UI, Websockets, etc)
    }
}