import java.time.LocalDateTime

abstract class FileSystemComponent(val metadata: Metadata) {
    val parent: Directory? = null
    val createdAt: LocalDateTime = LocalDateTime.now()
    val name: String get()= metadata.name

    abstract fun getSize(): Long
    abstract fun delete()

    // Common functionality for all file items 
    fun getPath(): String {
        return parent?.let { "${it.getPath()}/${metadata.name}" } ?: metadata.name
    }

    fun rename(newName: String) {
        // In a real system, we'd check the parent for name collisions here
        metadata.name = newName
        metadata.updateModificationTime()
        println("Renamed to $newName")
    }
}