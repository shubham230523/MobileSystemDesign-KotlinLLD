abstract class Account(
    val id: String, 
    val status: AccountStatus,
    val person: Person 
)

data class Person(
    val name: String, 
    val email: String, 
    val phoneNo: String 
)

class Member(id: String, status: AccountStatus, person: Person): Account(id, status, person) {
    var totalBooksCheckedOut: Int = 0
}

class Librarian(id: String, status: AccountStatus, person: Person): Account(id, status, person) {
    fun addBookItem(bookItem: BookItem) { /* Logic to add to inventory */ }
}