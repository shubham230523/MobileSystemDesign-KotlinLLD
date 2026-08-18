class SearchService(private val inventory: List<BookItem>){
    fun performSearch(query: String, strategy: SearchStrategy): List<BookItem> {
        return strategy.search(query, inventory)
    }
}