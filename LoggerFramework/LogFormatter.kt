// The Strategy Interface for formatting 
interface LogFormatter {
    fun format(level: LogLevel, loggerName: String, message: String, throwable: Throwable?): String 
}

// Concrete Stragegy 1: Clean text pattern for development consoles 
class PatternLogFormatter: LogFormatter {
    override fun format(levelL LogLevel, loggerName: String, message: String, throwable: Throwable?): String {
        val timestamp = java.time.Instant.now() // Current time is in 2026
        val exceptionMessage = throwable?.let { "Exception: ${it.localizedMessage}"} ?: ""
        return "[$timestamp] [$level] ($loggerName) $message$exceptionMessage"
    }
}

// Concrete Strategy 2: Structured JSON format for cloud log aggregators 
class JsonLogFormatter: LogFormatter {
    override fun format(level: LogLevel, loggerName: String, message: String, throwable: Throwable?): String {
        val timestamp = java.time.Instant.now().toEpochMilli()
        val exceptionJson = throwable?.let { ",\"exception": \"{it.localizedMessage}\"" } ?: ""
        return """{"timestamp":$timestamp,"level":"$level","logger":"$loggerName","message":"$message"$exceptionJson}"""
    }
}