import java.util.UUID

interface LessonCompletionStrategy {
    fun isComplete(lesson: Lesson, response: Any): Boolean 
}

class VideoCompletionStrategy: LessonCompletionStrategy {
    override fun isComplete(lesson: Lesson, response: Any): Boolean {
        if(lesson !is VideoLesson) return false
        // The response represents the watched duration in seconds 
        val watchedSeconds = response as? Int ?: return false
        // Consider it complete if the student watched at least 90%
        return watchedSeconds >= (lesson.durationInSeconds * 0.9)
    }
}

class QuizCompletionStrategy: LessonCompletionStrategy {
    override fun isComplete(lesson: Lesson, response: Any): Boolean {
        if(lesson !is QuizLesson) return false 
        // The response represents the score achieved by the student 
        val score = response as? Int ?: return false
        return score >= lesson.passingScore
    }
}