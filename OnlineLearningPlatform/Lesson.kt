import java.util.UUID

sealed interface Lesson {
    val id: UUID
    val title: String 
}

data class VideoLesson(
    override val id: UUID = UUID.randomeUUID(), 
    override val title: String, 
    val videoUrl: String, 
    val durationInSeconds: Int 
)

data class QuizLesson(
    override val id: UUID = UUID.randomUUID(),
    override val title: String, 
    val questions: List<Question>,
    val passingScore: Int 
): Lesson 

data class Question(
    val id: UUID = UUID.randomUUID(),
    val text: String, 
    val options: List<String>, 
    val correctAnswerIndex: Int 
)