data class UserProgress(
    val userId: UUID, 
    val courseId: UUID, 
    val completedLessonIds: MutableSet<UUID> = mutableSetOf()
)