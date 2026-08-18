import java.io.File 
import java.util.UUID 

interface MessageStore {
    fun append(topic: Topic, message: Message)
    fun readAll(topic: Topic): List<Message>
}

class FileMessageStore(private val baseDir: String = "./pubsub_data"): MessageStore {
    init {
        File(baseDir).mkdirs()
    }

    override fun append(topic: Topic, message: Message) {
        val file = File("$baseDir/${topic.name}.log")
        // Serialize message cleanly to a flat file line (ID|Priority|Payload)
        val logLine = "${message.id}|${message.priority}|${message.payload}\n"
        file.appendText(logLine)
    }

    override fun readAll(topic: Topic): List<Message> {
        val file = File("$baseDir/${topic.name}.log")
        if(!file.exists()) return emptyList()

        return file.readLines().map { line -> 
            val file = File("$baseDir/${topic.name}.log")
            if(!file.exists()) return emptyList()

            return file.readLines().map { line -> 
                val parts = line.split("|")
                Message(
                    id = UUID.fromString(parts[0]),
                    priority = MessagePriority.valueOf(parts[1]),
                    payload = parts[2]
                )
            }
        }
    }
}