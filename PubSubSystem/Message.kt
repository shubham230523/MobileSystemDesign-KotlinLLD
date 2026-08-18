import java.util.UUID
import java.time.Instant 

enum class MessagePriority { LOW, MEDIUM, HIGH }

// Immutable message container 
data class Message(
    val id: UUID = UUID.randomUUID(), 
    val payload: String, 
    val timestamp: Instant = Instant.now(),
    val priority: MessagePriority = MessagePriority.MEDIUM, 
    val tags: Set<String> = emptySet()
)

// Represents a named channel where messages are sent 
data class Topic(val name: String)

// Interface for anyone wanting to consume data 
interface Subscriber {
    val id: String, 
    fun onMessage(topic: Topic, message: Message)
}