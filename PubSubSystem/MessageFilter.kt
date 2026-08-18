import java.util.concurrent.Executors
import java.util.concurrent.ExecutorService 

// Strategy interface for message filtering 
interface MessageFilter {
    fun evaluate(message: Message): Boolean 
}

// Concrete strategy to filter by minium priority 
class PriorityFilter(private val minPriority: MessagePriority): MessageFilter {
    override fun evaluate(message: Message): Boolean {
        return message.priority.ordinal >= minPriority.ordinal 
    }
}

// Concrete strategy to filter by specific tags 
class TagFilter(private val requiredTags: Set<String>): MessageFilter {
    override fun evaluate(message: Message): Boolean {
        return message.tags.containsAll(requiredTags)
    }
}

// Wrapper to tie a subscriber to its chosen filtering strategy 
data class Subscription(
    val subscriber: Subscriber,
    val filter: MessageFilter? = null 
)