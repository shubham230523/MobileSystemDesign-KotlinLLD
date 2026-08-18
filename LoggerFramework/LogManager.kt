import java.util.concurrent.ConcurrentHashMap

// The Singleton LogManager managing our Logger Factory 
object LogManager {
    // Thread-safe cache matching logger name to instances
    private val loggers = ConcurrentHashMap<String, Logger>()

    // Global configuration (Single Responsibility: Config Managment)
    @Volatile 
    var globalLogLevel: LogLevel = LogLevel.INFO

    /**
    * Factory method to get or create a logger thread-safely 
    */
    fun getLogger(name: String): Logger {
        return loggers.computeIfAbsent(name) { ConcreteLogger(it) }
    }
}