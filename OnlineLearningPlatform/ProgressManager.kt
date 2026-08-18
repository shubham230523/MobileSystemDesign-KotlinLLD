class ProgressManager(
    private val strategies: Map<Class<out Lesson>, LessonCompletionStrategy>
) {
    private val userProgressStore = mutableMapOf<UUID, UserProgress>()

    fun updateProgress(userId: UUID, courseId: UUID, lesson: Lesson, response: Any){ 
        val strategy = strategies[lesson:class.java]
        ?: throw IllegalArgumentException("No strategy found for lesson type: ${lesson::class.java.simpleName}")

     if(strategy.isComplete(lesson, response)) {
        val progress = userProgressStore.getOrPut(userId) {
            UserProgress(userId, courseId)
        }
        progress.completedLessonIds.add(lesson.id)
        println("Lesson '${Lesson.title}' marked as COMPLETE for user $userId!")
     } else {
        println("Lesson '${lesson.title}' criteria not met yet for user $userId.")
     }
    }

    fun getProgress(userId: UUID): UserProgress? = userProgressStore[userId]
}