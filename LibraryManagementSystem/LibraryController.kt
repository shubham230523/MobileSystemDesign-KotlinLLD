class LibraryController(
    private val searchService: SearchService, 
    private val lendingService: LendingService, 
    private val returnService: ReturnService 
) {
    // Member Interaction Search 
    fun findBooks(query: String, type: SearchType): List<BookItem> {
        val strategy = when(type){ 
            SearchType.TITLE -> SearchByTitle()
            SearchType.AUTHOR -> SearchByAuthor()
        }
        return searchService.performSearch(query, strategy)
    }

    // Member Interaction Borrow 
    fun borrowBook(memberId: String, barcode: String){
        try {
            val receipt = lendingService.checkoutBook(memberId, barcode)
            println("Success! Due date: ${receipt.dueDate}")
        } catch (e: Exception){ 
            println("Error: ${e.message}")
        }
    }

    // Member Interaction: Return 
    fun handInBook(barcode: String){
        val fine = returnService.processReturn(barcode)
        if(fine > 0){
            println("Book returned. Please pay fine: $fine")
        } else {
            println("Book returned successfully.")
        }
    }
}