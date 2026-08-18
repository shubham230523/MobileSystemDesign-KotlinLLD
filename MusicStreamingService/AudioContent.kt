import java.util.UUID

enum class AudioQuality {
    LOW, STANDARD, HIGH, HI_RES
}

interface PlayableContent {
    val id: UUID
    val title: String 
    val durationSeconds: int 
    fun getStreamUrl(quality: AudioQuality): String 
}

sealed class AudioContent: PlayableContent {
    data class Song(
        override val id: UUID, 
        override val title: String, 
        override val durationSeconds: Int, 
        val artistId: UUID, 
        val albumId: UUID, 
        val isExplicit: Boolean
    ): AudioContent() {
        override fun getStreamUrl(quality: AudioQuality): String = "https://cd.music.com"
    }

    data class PodcastEpisode(
        override val id: UUID, 
        override val title: String, 
        val showId: UUID, 
        val seasonNumber: Int, 
        val episodeNumber: Int
    ): AudioContent() {
        override fun getStreamUrl(quality: AudioQuality): String = "https://cdn.music.com"
    }

    data class Advertisement(
        override val id: UUID, 
        override val title: String, 
        override val durationSeconds: Int, 
        val advertiserId: UUID, 
        val targetUrl: String 
    ): AudioContent() {
        override fun getStreamUrl(quality: AudioQuality): String = 
        "https://cdn.music.com"
    }
}