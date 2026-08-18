class File(name: String, private var size: Long): FileSystemComponent(name) {
    override fun getSize(): Long = size
    override fun delete() {
        println("Deleting file: ${getPath()}")
        parent?.removeComponent(this)
    }

    fun updateSize(newSize: Long) {
        this.size = newSize
    }
}