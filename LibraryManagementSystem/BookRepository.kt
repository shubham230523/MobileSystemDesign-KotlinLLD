interface BookRepository {
    fun findByBarcode(barcode: String): BookItem?
    fun save(bookItem: BookItem)
    fun search(query: String, strategy: SearchStrategy): List<BookItem>
}

interface MemberRepository {
    fun findBy(memberId: String): Member?
    fun save(member: Member)
}

class InMemoryBookRepository: BookRepository {
    private val items = mutableMapOf<String, BookItem>()

    override fun findByBarcode(barcode: String): BookItem? = items[barcode]

    override fun save(booItem: BookItem){ 
        items[bookItem.barcode] = bookItem
    }

    override fun search(query: String, strategy: SearchStrategy): List<BookItem> {
        return strategy.search(query, items.values.toList())
    }
}

class InMemoryMemberRepository: MemberRepository {
    private val members = mutableMapOf<String, Member>()
    override fun findById(memberId: String): Member? = members[memberId]

    override fun save(member: Member){
        members[member.id] = member
    }
}