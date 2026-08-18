data class Student(
    val id: String, 
    val name: String, 
    val email: String, 
    val major: String 
)

data class Course(
    val id: String, 
    val title: String, 
    val credits: String, 
    val maxCapacity: Int, 
    val currentEnrollment: Int
)

data class Registration(
    val id: String, 
    val studentId: String, 
    val courseId: String, 
    val registrationDate: java.time.Instant, 
    val status: RegistrationStatus
)

enum class RegistrationStatus { PENDING, CONFIRMED, CANCELLED, WAITLISTED }
enum class CourseStatus { 
    object Planned: CourseStatus()
    data class Open(val currentEnrollment: Int): CourseStatus()
    object closed: CourseStatus()
    object cancelled: CourseStatus()
}