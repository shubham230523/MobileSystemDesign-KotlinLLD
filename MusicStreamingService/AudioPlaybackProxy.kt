interface AudioPlaybackService {
    fun playContent(content: PlayableContent, user: MusicUser)
}

// The real subject that handles the actual mechanics of playbackQueue
class RealAudioPlaybackEngine(private val player: AudioPlayer): AudioPlaybackService {
    override fun playContent(content: PlayableContent, user: MusicUser) {
        player.currentContent = content 
        player.pressPlay()
    }
}

// The proxy that intercepts requests to enforce business and security rules 
class AudioPlaybackProxy(
    private val realEngine: RealAudioPlaybackEngine 
): AudioPlaybackService {
    override fun playContent(content: PlayableContent, user: MusicUser) {
        is MusicUser.PremiumUser -> {
            // Premium users get maxium quality automatially 
            println("Verifying Premium status for ${user.name}... Access Granted.")
            realEngine.playContent(content, user)
        }
        is MusicUser.FreeUser -> {
            // Free user cannot play explict tracks directly. or must inject an ad 
            if(content is AudioContent.Song && content.isExplicit){
                println("Access denied: Explicit content requires a Premium subscription")
            } else {
                println("Serving Free Tier Stream for ${user.name}. Inserting mandator ad tracing...")
                realEngine.playContent(content, user)
            }
        }
    }
}

// Sealed class representating over user domain 
sealed class MusicUser {
    abstract val id: UUID 
    abstract val name: String 

    data class FreeUser(override val id: UUID, override val name: String): MusicUser()
    data class PremiumUser(override val id: UUID, override val name: String): MusicUser()
}