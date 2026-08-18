import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit 

fun main() {
    println("=== 1. SETTING UP ASYNC FRAMEWORK ===")
    // Initialize our output observers 
    val consoleOutput = ConsoleAppender()
    val asyncEngine = AsyncAppender(listOf(consoleOutput))

    // Configure global logging properties 
    LogManager.globalLogLevel = LogLevel.DEBUG

    // Create a logger instance using a JSON strategy 
    val orderLogger = ConcreteLogger(
        name = "OrderService",
        formatter = JsonLogFormatter,
        asyncAppender = asyncEngine
    )

    println("=== 2. RUNNING MULTI-THREADED SIMULATION ===")
    val threadPool = Executors.newFixedThreadPool(5)

    // Simulate Thread 1: User 42 checking out 
    threadPool.submit {
        MDC.put("userId", "42")
        MDC.put("transactionId", "tx_abc123")

        orderLogger.info("Initiating checkout sequence.")
        Thread.sleep(50) // Simulating business logic 
        orderLogger.debug("Inventory reservation successful.")
        
        MDC.clear() // Prevent pool data leaks!
    }

    // Simulate thread 2: User 99 checking out concurrently 
    threadPool.submit {
        MDC.put("userId", "99")
        MDC.put("transactionId", "tx")
        orderLogger.info("initializing checkout sequence.")
        try {
            throw IllegalStateException("Payment gateway timeout")
        } catch(e: Exception) {
            orderLogger.error("Checkout transaction failed.", e)
        }
        MDC.clear() // Prevent pool data leaks!
    }

    // gracefully shut down our pool
    threadPool.shutdown()
    threadPool.awaitTermination(1, TimeUnit.SECONDS)

    // Allow a brief moment for the background logging worker daemon to flush the queue 
    Thread.sleep(200)
    println("=== SIMULATION COMPLETE ===")
}