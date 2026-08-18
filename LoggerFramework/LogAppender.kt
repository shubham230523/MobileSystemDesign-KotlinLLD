// The Observer interface for log destinations 
interface LogAppender {
    fun append(formattedMessage: String)
}

// Concrete Observer 1: Console 
class ConsoleAppender : LogAppender {
    override fun append(formattedMessage: String){
        println(formattedMessage)
    }
}

// The subject: Manages the queue and broadcasts to all registered appenders 
class AsyncAppender(private val appenders: List<LogAppender>) {
    private val queue = java.util.concurrent.LinkedBlockingQueue<String>(10000) // Bounded Capacity 
    private val workerThread: Thread

    init {
        workerThread = Thread {
            try {
                while(!Thread.currentThread().isInterrupted) {
                    // Take blocks naturally until a log message arrives 
                    val message = queue.take()
                    // Broadcast to all observers 
                    appenders.forEach { it.append(message) }
                }
            } catch(e: InterruptedException) {
                // Allow thread to exit gracefully 
            }
        }.apply {
            name = "Logger-Async-Worker"
            isDaemon = true // Doesn't prevent JVM from shutting down 
            start() 
        }
    }

    fun enqueue(message: String){
        // offer() returns false if queue is full
        if (!queue.offer(message)) {
            System.err.println("Log queue full, dropping message: $message")
        }
    }
}