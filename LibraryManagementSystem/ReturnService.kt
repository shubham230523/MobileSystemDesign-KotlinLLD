class ReturnService(
    private val bookRepo: BookRepository, 
    private val memberRepo: MemberRepository, 
    private val fineService: FineService
) {
    // List of observers to notify 
    private val observers = mutableListOf<BookStatusObserver>()

    fun subscribe(observer: BookStatusObserver) {
        observers.add(observer)
    }

    fun processReturn(barcode: String): Double { 
        val bookItem = bookRepo.findByBarcode(barcode)?: throw Exception("Book not found")
        val memberId = bookItem.borrowedBy ?: throw Exception("Book wasn't borrowed")
        val member = memberRepo.findById(memberId)?: throw Exception("Member not found")

        // 1. Calculates fine 
        val daysLate = calculateDaysLate(bookItem.dueDate)
        val fine = if(daysLate > 0) fineService.calculateFine(daysLate) else 0.0

        // 2. Update States 
        bookItem.status = BookStatus.AVAILABLE 
        bookItem.borrowedBy = null
        member.totalBooksCheckedOut--

        bookRepo.save(bookItem)
        memberRepo.save(member)

        // 3. Notify observers (The "subject" part of the observer pattern)
        observers.forEach { it.onBookReturned(bookItem) }

        return fine
    }
}