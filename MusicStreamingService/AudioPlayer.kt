class AudioPlayer(
    var currentContent: PlayableContent, 
    var currentQuality = mutableListOf<PlayableContent>()
) {
    // Start in paused/stopped state by default 
    var state: PlayerState = PausedState()
    val playbackQueue = mutableListOf<PlayableContent>()

    fun changeState(newState: PlayerState){
        this.state = newState
    }

    // Delegate core actions directly to the state class 
    fun pressPlay() = state.play(this)
    fun pressPause() = state.pause(this)
    fun pressNext() = state.next(this)
}