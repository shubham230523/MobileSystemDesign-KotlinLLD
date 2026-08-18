// Define the filter interface 
fun interface FileFilter {
    fun isSatisfiedBy(component: FileSystemComponent): Boolean
}

// Example filter: Search by extension
class ExtensionFilter(private val extension: String): FileFilter {
    override fun isSatisfiedBy(component: FileSystemComponent): Boolean {
        return component.name.endsWith(extension)
    }
}