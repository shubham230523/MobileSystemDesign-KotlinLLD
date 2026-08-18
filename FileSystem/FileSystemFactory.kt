object FileSystemFactory {
    fun createFile(
        name: String, 
        size: Long, 
        user: User, 
        parent: Directory? = null
    ): FileSystemComponent {
        val file = File(name, size)
        parent?.addComponent(file)
        // wrap in a proxy to ensure every access is checked
        return FileSystemProxy(file, user)
    }

    fun createDirectory(
        name: String, 
        user: User, 
        parent: Directory? = null
    ): FileSystemComponent {
        val dir = Directory(name)
        parent?.addComponent(dir)
        return FileSystemProxy(dir, user)
    }
}