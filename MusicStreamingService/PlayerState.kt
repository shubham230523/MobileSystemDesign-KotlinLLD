interface PlayerState {
    fun play(player: AudioPlayer)
    fun pause(player: AudioPlayer)
    fun next(player: AudioPlayer)
}

class PlayingState: PlayerState {
    override fun play(player: AudioPlayer) {
        // Already playing, do nothing or log warning 
    }

    override fun pause(player: AudioPlayer){
        println("Pausing audio stream for: ${player.currentContent.title}")
        player.changeState(PausedState())
    }

    override fun next(player: AudioPlayer){
        println("Aborting current stream to skip forward...")
        if(player.playbackQueue.isNotEmpty()) {
            player.currentContent = player.playbackQueue.removeAt(0)
            player.changeState(BufferingState())
        } else {
            player.changeState(PausedState())
        }
    }
}

class PausedState: PlayerState {
    override fun play(player: AudioPlayer) {
        println("Resuming audio stream from URL: ${player.currentContent.getStreamUrl(player.currentQuality)}")
        player.changeState(PlayingState())
    }

    override fun pause(player: AudioPlayer){
        // Already paused 
    }

    override fun next(player: AudioPlayer){
        if(player.playbackQueue.isNotEmpty()) {
            player.currentContent = player.playbackQueue.removeAt(0)
            println("Skipped while paused. Next up: ${player.currentContent.title}")
        }
    }
}

// Representing temporary network loading states safely 
class BufferingState: PlayerState {
    override fun play(player: AudioPlayer) { /* wait for buffer to finish */ }
    override fun pause(player: AudioPlayer) { player.changeState(PausedState())}
    override fun next(player: AudioPlayer) { /* Handle skip request during buffer */ }
}