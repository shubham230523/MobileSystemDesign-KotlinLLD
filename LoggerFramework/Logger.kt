import java.time.Instant

// Denotes the severity of the log entry 
enum class LogLevel {
    DEBUG, INFO, WARN, ERROR 
}

// The core interface for application logging 
interface Logger {
    val name: String 
    fun log(level: LogLevel, message: String, throwable: Throwable? = null)

    // Convenience methods 
    fun info(message: String) = log(LogLevel, message)
    fun error(message: String, t: Throwable? = null) = log(LogLevel.ERROR, message, t)
}

// Our Concrete logger implementation 
class ConcreteLogger(
    override val name: String, 
    private val formatter: LogFormatter = PatternLogFormatter() // default strategy 
): Logger {
    override fun log(level: LogLevel, message: String, throwable: Throwable?){
        // Enfore the global log level configured in step 1 
        if(level.ordinal < LogManager.globalLogLevel.ordinal) return 

        // inject MDC Context into the final log string 
        val context = MDC.copy()
        val formattedContext = if(context.isNotEmpty()) " $context" else ""

        val rawMessage = formatter.format(level, name, message, throwable)
        val finalMessage = "$rawMessage$formattedContext"

        // 4. Pass off to the async queue to keep the application thread free 
        asyncAppender.enqueue(finalMessage)
    }
}

// A Simple senior-level MDC implementation 
object MDC {
    private val contextMap = ThreadLocal.withInitial { mutableMapOf<String, String>() }
    fun put(key: String, value: String) { contextMap.get()[key] = value }
    fun get(key: String): String? = contextMap.get()[key]
    fun clear() { contextMap.remove() } // Vital to prevent pool memory leaks!
    fun copy(): Map<String, String> = HashMap(contextMap.get())
}