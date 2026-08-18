data class User(
    val id: UUID,
    val name: String, 
    val email: String, 
    val role: Role
)

enum class Role {
    STUDENT, INSTRUCTOR
}

data class Course(
    val id: UUID = UUID.ramdomUUID(),
    val title: String, 
    val description: String, 
    val instructorId: UUID, 
    val modules: MutableList<Module> = mutableListOf()
)

data class Module(
    val id: UUID = UUID.randomUUID()
    val title: String, 
    val lessons: MutableList<Lesson> = mutableListOf()
)