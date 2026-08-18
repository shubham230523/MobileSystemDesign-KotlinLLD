object FileSystemManager {
    val root = Directory("root")
    private var strategy: SearchStrategy = BFSSearchStrategy()

    fun setStrategy(newStrategy: SearchStrategy){
        this.strategy = newStrategy
    }

    fun find(name: String): FileSystemComponent? {
        return strategy.search(root, name)
    }
}