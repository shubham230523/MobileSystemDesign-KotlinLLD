class LendingService(
    private val bookRepository: BookRepository, 
    private val memberRepository: MemberRepository 
) {
    // ConcurrentHashMap provides thread-safe access to the locks themselves
    private val locks = ConcurrentHashMap<String, Any>()

    fun checkoutBook(memberId: String, barcode: String): BookLending {
        // 1. Get or create a unique lock object for this specific barcode
        val bookLock = locks.computeIfAbsent(barcode) { Any() }

        // 2. Synchronize on the specific book to prevent race conditions for the same item
        synchronized(bookLock) {
            val member = memberRepository.findById(memberId) ?: throw Exception("Member not found")
            val bookItem = bookRepository.findByBarcode(barcode) ?: throw Exception("Book not found")

            // --- CRITICAL SECTION START ---
            // All checks and updates must happen here to be atomic
            
            // Validation Logic 
            if (member.totalBooksCheckedOut >= MAX_BOOKS_LIMIT) {
                throw Exception("Member has reached the limit")
            }

            if (bookItem.status != BookStatus.AVAILABLE) {
                throw Exception("Book is not available for lending")
            }

            // State updates 
            bookItem.status = BookStatus.LOANED
            member.totalBooksCheckedOut++

            // Persistence
            bookRepository.save(bookItem)
            memberRepository.save(member)
            // --- CRITICAL SECTION END ---

            // 3. Create and return the record (can happen outside or inside)
            return BookLending(
                creationDate = LocalDateTime.now(), 
                dueDate = LocalDateTime.now().plusDays(14), 
                bookItem = bookItem, 
                memberId = memberId
            )
        }
    }
}