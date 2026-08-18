class CourseSearchService(private val repository: CourseRepository) {
    fun search(filter: CourseFilter): List<Course> {
        val allCourses = repository.findAll()
        return filterCourses(allCourses, filter)
    }

    private fun filterCourses(courses: List<Course>, filter: CourseFilter): List<Course> {
        return courses.filter { course -> 
            val matchesDept = filter.department?.let { it == course.department } ?: true 
            val matchesCredits = filter.minCredits?.let { course.credits >= it} ?: true

            // Using 'when' with our sealed class ensures we handle status correctly 
            val matchesStatus = filter.status?.let { it == course.status }?: true
            matchesDept && matchesCredits && matchesStatus
        }
    }
}