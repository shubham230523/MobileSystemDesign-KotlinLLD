interface CourseRepository {
    fun findById(id: String): Course?
    fun save(course: Course)
}

class CourseFullException(courseId: String): Exception("Course $courseId is at maximum capacity.")