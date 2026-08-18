import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue

class PubSubBroker(
    private val messageStore: MessageStore,
    private val maxBufferSize: Int = 100
) {
    private val topics = ConcurrentHashMap<Topic, CopyOnWriteArraySet<Subscription>>()
    private val deliveryEngine: ExecutorService = Executors.newFixedThreadPool(4)
    private val subscriberBuffers = ConcurrentHashMap<String, LinkedBlockingQueue<Message>>()

    fun createTopic(topicName: String): Topic {
        val topic = Topic(topicName)
        topics.putIfAbsent(topic, CopyOnWriteArraySet())
        return topic
    }

    fun subscribe(topic: Topic, subscriber: Subscriber, filter: MessageFilter? = null) {
        val subscriptions = topics[topic] ?: throw IllegalArgumentException("Topic does not exist")
        subscriptions.add(Subscription(subscriber, filter))
        subscriberBuffers.putIfAbsent(subscriber.id, LinkedBlockingQueue(maxBufferSize))
        println("📝 [Broker] Subscribed '${subscriber.id}' to topic '${topic.name}'")
    }

    fun publish(topic: Topic, message: Message) {
        // 1. Durability First: Write to the append-only log safely
        messageStore.append(topic, message)

        val subscriptions = topics[topic] ?: return
        routeToSubscribers(topic, message, subscriptions)
    }

    // 2. Crash Recovery: Replays all stored log history to a specific subscriber
    fun recoverSubscriber(topic: Topic, subscriberId: String) {
        val subscriptions = topics[topic] ?: return
        val sub = subscriptions.firstOrNull { it.subscriber.id == subscriberId } ?: return
        
        println("🔄 [Broker] Recovering state for '$subscriberId'. Replaying log...")
        val historicalMessages = messageStore.readAll(topic)
        
        historicalMessages.forEach { message ->
            if (sub.filter == null || sub.filter.evaluate(message)) {
                sub.subscriber.onMessage(topic, message)
            }
        }
    }

    private fun routeToSubscribers(topic: Topic, message: Message, subscriptions: Set<Subscription>) {
        for (sub in subscriptions) {
            if (sub.filter == null || sub.filter.evaluate(message)) {
                val buffer = subscriberBuffers[sub.subscriber.id] ?: continue
                
                if (!buffer.offer(message)) {
                    println("⚠️ [Backpressure] Buffer full for ${sub.subscriber.id}. Dropping oldest.")
                    buffer.poll()
                    buffer.offer(message)
                }

                deliveryEngine.submit {
                    val nextMessage = buffer.poll()
                    if (nextMessage != null) {
                        sub.subscriber.onMessage(topic, nextMessage)
                    }
                }
            }
        }
    }
}