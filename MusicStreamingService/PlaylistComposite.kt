interface PlayableComponent {
    val name: String 
    fun getDurationSeconds(): Int 
    fun getAllTracks(): List<AudioContent.Song>
}

// Leaft Node: Represents an individual song 
class TrackComponent(val song: AudioContent.Song): PlayableContent {
    override val name: String = song.title 
    override fun getDurationSeconds(): Int = song.durationSeconds 
    override fun getAllTracks(): List<AudioContent.Song> = listOf(song)
}

// composite node: Represents a playlist or album containing other components 
class PlaylistComposite(override val name: String): PlayableComponent {
    private val children = mutableListOf<PlayableComponent>()

    fun add(component: PlayableComponent){
        children.add(component)
    }

    fun remove(component: PlayableComponent) {
        children.remove(component)
    }
    override fun getDurationSeconds(): Int {
        return children.sumOf { it.getDurationSeconds() }
    }

    override fun getAllTracks(): List<AudioContent.Song> {
        return children.flatMap { it.getAllTracks() }
    }
}