class Directory(name: String): FileSystemComponent(name){
    private val children = mutableListOf<FileSystemComponent>()

    // This is the key: we provide access, through a proxy 
    fun getChildren(user: User): List<FileSystemComponent> {
        return children.map { FileSystemProxy(it, user)}
    }

    override fun getSize(): Long {
        // Recursively sum up the sizes of all children
        return children.sumOf { it.getSize()}
    }

    fun addObserver(observer: FileSystemObserver) = observers.add(observer)

    fun addComponent(component: FileSystemComponent){
        children.add(component)
        component.parent = this
        observers.forEach { it.onComponentAdded(this, component) }
    }

    fun removeComponent(component: FileSystemComponent){
        children.remove(component)
        component.parent = null
    }

    override fun delete() {
        println("Deleting a directory: ${getPath()}")
        // We make copy to avoid ConcurrentModificationException while deleting 
        val childrenCopy = ArrayList(children)
        childrenCopy.forEach { it.delete() }
        parent?.removeComponent(this)
    }

    fun move(component: FileSystemComponent, targetDirectory: Directory) {
        // 1. Remove from current parent
        component.parent?.removeComponent(component)

        // 2. Add to new parent (this updates the 'parent' reference)
        targetDirectory.addComponent(component)
    }

    // copy logic (requires a deep copy for Directories) 
    fun copy(component: FileSystemComponent, targetDirectory: Directory): FileSystemComponent {
        return when(component) {
            is File -> {
                val newFile = File("${component.name}_copy", component.size)
                targetDirectory.addComponent(newFile)
                newFile
            }
            is Directory -> {
                val newDir = Directory("${component.name}_copy")
                targetDirectory.addCommentary(newDir)
                // Recursively copy all children
                component.getChildrenDirec().forEach { child -> copy(child, newDir) }
                newDir
            } else {
                throw IllegalArgumentException("Unknown component type")
            }
        }
    }

}

interface FileSystemObserver {
    fun onComponentAdded(parent: Directory, component: FileSystemComponent)
    fun onComponentDeleted(component: FileSystemComponent)
}