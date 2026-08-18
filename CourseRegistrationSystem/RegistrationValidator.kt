interface RegistrationValidator {
    fun validate(student: Student, course: Course)
}

class CapacityValidator: RegistrationValidator {
    override fun validate(student: Student, course: Course){
        if(course.currentEnrollment>=course.maxCapacity){
            throw CourseFullException(courseId = course.id)
        }
    }
}

class MajorValidator: RegistrationValidator {
    override fun validate(student: Student, course: Course){
        // Logic to check if student.major matches course requirements 
    }
}

class PrerequisiteValidator(private val studentHistory: StudentHistoryRepo): RegistrationValidator {
    override fun validate(student: Student, course: Course){
        // Check if student has passed required courses
    }
}