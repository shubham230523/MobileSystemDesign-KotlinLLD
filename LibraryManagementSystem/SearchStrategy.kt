interface SearchStrategy {
    fun search(query: String, inventory: List<BookItem>): List<BookItem> 
}

class SearchByTitle: SearchStrategy {
    override fun search(query: String, inventory: List<BookItem>): List<BookItem> = 
        inventory.filter { it.book.title.contains(query, ignoreCase = true)}
}

class SearchByAuthor: SearchStrategy {
    override fun search(query: String, inventory: List<BookItem>): List<BookItem> = 
        inventory.filter { it.book.authors.any { author -> author.name.contains(query, ignoreCase = true)}}
}