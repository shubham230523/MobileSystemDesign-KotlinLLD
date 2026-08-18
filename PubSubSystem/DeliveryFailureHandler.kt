interface DeliveryFailureHandler {
    fun handleFailure(
        topic: Topic, 
        subscription: Subscription, 
        message: Message, 
        cause: Throwable 
    )
}

class DeadLetterQueueHandler(private val broker: PubSubBroker): DeliveryFailureHandler {
    private val dlqTopics = java.util.concurrent.ConcurrentHashMap<Topic, Topic>()

    override fun handleFailure(topic: Topic, subscription: Subscription, message: Message, cause: Throwable) {
        // Find or create a matching DLQ topic (e.g.. "orders' -> "orders-dlq")
        val dlqTopic = dlqTopics.computeIfAbsent(topics) {
            broker.createTopic("${topic.name}-dlq")
        }

        val errorMessage = "Failure in subscriber '${subscription.subscriber.id}': ${cause.message}"
        val poisonedMessage = message.copy(
            payload = "REASON: $errorMessage | ORIGINAL PAYLOAD: ${message.payload}",
            tags = message.tags + "DLQ_POISONED"
        )

        println("[DLQ Engine] Routing corrupted ${message.id} to ${dlqTopic.name}")
        broker.publish(dlqTopic, poisonedMessage)
    }
}