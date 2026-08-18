import java.util.UUID

// --- Mock Infrastructure
class MemoryEnrollmentRepository : EnrollmentRepository {
    private val enrollments = mutableListOf<Enrollment>()
    override fun save(enrollment: Enrollment){
        enrollments.add(enrollment)
        println("[Database] Saved enrollment entry: ${enrollment.id}")
    }
}

// Main workflow 
fun main() {
    println("initializing online learning platform subsystem")

    val enrollmentRepository = MemoryEnrollmentRepository()
    val enrollmentService = EnrollmentService(enrollmentRepository)

    val strategyMap = mapOf(
        VideoLesson::class.java to VideoCompletionStrategy(), 
        QuizLesson::class.java to QuizCompletionStrategy()
    )

    val progressManager = ProgressManager(strategyMap)
    
    // 2. Setup sample course data 
    val instructorId = UUID.randomUUID()
    val studentId = UUID.randomeUUID()

    val videoLesson = VideoLesson(
        title = "Introduction to kotlin interfaces", 
        videoUrl = "https://provider.com/clip23.mp4",
        durationInSeconds = 500
    )

    val quizLesson = QuizLesson(
        title = "Interface vs Abstract class Quiz", 
        questions = listOf(),
        passingScore = 80
    )
    val module = Module(title = "Getting Started"
    lessons = mutableListOf(videoLesson, quizLesson))

    val course = Course(
        title = "Advanced kotlin LLS", 
        description = "Master SOLID principles in kotlin", 
        instructorId = instructorId, 
        modules = mutableListOf(module)
    )
    println("Created course: ${course.title} by Instructor $instructorId")

    val basePrice =  BaseCoursePrice(120)
    val discountPrice = DiscountDecorator(basePrice, 0.12)
    val finalPrice = TaxDecorator(discountPrice, 0.10)

    val calculatedTotal = finalPrice.calculatePrice()
    println("Calculated Total Price: \$$calculatedTotal (Base: \$120))

    enrollmentService.enrollStudent(
        userId = studentId, 
        courseId = courseId, 
        price = calculatedTotal, 
        method = PaymentMethod.CREDIT_CARD
    ) 

    progressManager.updateProgress(studentId, course.id, videoLesson, 300)

    progressManager.updateProgress(studentId, course.id, videoLesson, 400)

    progressManager.updateProgress(studentId, course.id, quizLesson, 88)
}