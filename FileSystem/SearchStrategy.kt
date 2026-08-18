interface SearchStrategy {
    fun search(root: Directory, targetName: String): FileSystemComponent?
}

class BFSSearchStrategy: SearchStrategy {
    override fun search(root: Directory, targetName: String): FileSystemComponent? {
        val queue: java.util.Queue<FileSystemComponent> = java.util.LinkedList()
        queue.add(root)

        while(queue.isNotEmpty()){
            val current = queue.poll()
            if(current.name == targetName) return current
            if(current is Directory) {
                current.getChildren().forEach { queue.add(it) }
            }
        }
        return null
    }
}

class DFSSearchStrategy: SearchStrategy {
    override fun search(root: Directory, targetName: String): FileSystemComponent? {
        return performDFS(root, targetName)
    }

    private fun performDFS(current: FileSystemComponent, targetName: String): FileSystemComponent? {
        if(current.name == targetName) return current
        if(current is Directory) {
            for(child in current.getChildren()) {
                val result = performDFS(child, targetName)
                if(result!=null) return result
            }
        }
        return null
    }
}