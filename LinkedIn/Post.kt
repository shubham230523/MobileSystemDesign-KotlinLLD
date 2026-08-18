// Sealed class ensures we have a strict hierarchy for post types 
sealed class Post(
    val id: String, 
    val authorId: String, 
    val timeStamp: Long 
)

class TextPost(id: String, authorId: String, timestamp: Long, val content: String): Post(id, authorId, timestamp)

class VideoPost(id: String, authorId: String, timestamp: Long, val videoUrl: String, val thumbnail: String): Post(id, authorId, timestamp)

class ImagePost(id: String, authorId: String, timestamp: Long, val imageUrls: List<String>): Post(id, authorId, timestamp)

// The factory following the Factory Method Pattern 
object PostFactory {
    fun createPost(type: String, metadata: Map<String, Any>): Post {
        val id = metadata["id"] as String 
        val authorId = metadata["authorId"] as String 
        val time = System.currentTimeMillis()

        return when(type.lowercase()) {
            "text" -> TextPost(id, authorId, time, metadata["content"] as String)
            "video" -> VideoPost(id, authorId, time, metadata["url"] as String, metadata["thumb"] as String)
            "image" -> ImagePost(id, authorId, time, metadata["images"] as List<String>)
            else -> throw IllegalArgumentException("Unknown post type: $type")
        }
    }
}