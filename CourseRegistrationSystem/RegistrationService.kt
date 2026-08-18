class RegistrationService(
    private val courseRepo: CourseRepository, 
    private val studentRepo: studentRepository,
    private val waitlistRepo: WaitListRepository, 
    private val validators: List<RegistrationValidator>
) {
    fun registerStudent(studentId: String, courseId: String) {
        val course = courseRepo.findById(courseId) ?: throw Exception("Course not found")

        // Run all rules 
        validators.forEach { it.validate(student, course) }

        //If we get here all rules passed 
        // we use synchronized to ensure thread safety for the capacity check
        synchronized(course) {
            if(course.currentEnrollment >= course.maxCapacity){
                addToWaitlist(studentId, courseId)
                return
            }

            // Logic to check major or prerequisites would go here...
            // Step 1: Increment Count 
            course.currentEnrollment++
            courseRepo.save(course)

            try {
                // Step 2: Create and save registrationDate
                val registration = Registration(
                    id = UUID.randomUUID().toString(), 
                    studentId = studentId, 
                    registrationDate = Instant.now(), 
                    status = RegistrationStatus.CONFIRMED
                )
                registration.save(registration)
            } catch (e: Exception){
                // step 3: COMPENSATE (Roll back the count)
                course.currentEnrollment--
                courseRepo.save(course)
                throw Exception("Registration failed, seat released.")
            }
        }
    }

    private fun addToWaitlist(studentId: String, courseId: String) {
        val waitListEntry = waitListEntry(
            id = UUID.randomUUID().toString(), 
            studentId = studentId, 
            courseId = courseId, 
            requestDate = Instant.now()
        )
        waitlistRepo.save(waitListEntry)
        // We can still throw an informative exception or return a status
        throw StudentWaitlistedException(courseId)
    }

    fun processWaitlist(courseId: String){
        val nextInLine = waitlistRepo.findFirstByCourseIdOrderByRequestDate(courseId)

        // create a registration with an expiration timestamp
        val registrationOffer = Registration(
            id = UUID.randomUUID().toString(), 
            studentId = nextInLine.studentId, 
            courseId = courseId, 
            status = RegistrationStatus.OFFER_EXTENDED, 
            expirationDate = Instant.now().plus(24, ChronoUnit.HOURS)
        )

        registrationRepo.save(registrationOffer)
        waitlistRepo.delete(nextInLine)

        // Trigger the notification system
        notificationService.sendOfferEmail(nextInLine.studentId, courseId)
    }

    fun acceptOffer(registrationId: String) {
        val registration = registrationRepo.findById(registrationId) ?: throw Exception("Offer not found")
        if(registration.status != RegistrationStatus.OFFER_EXTENDED) throw Exception("Invalid Status")
        if(Instant.now().isAfter(registration.expirationDate)) {
            registration.status = RegistrationStatus.EXPIRED
            // if expired, we should trigger processWaitlist again for the next person!
            processWaitlist(registration.courseId)
            return 
        }

        // Final validation: Credit limit check
        val student = studentRepo.findById(registration.studentId)!!
        if(student.currentCredits+3 > student.maxCredits){
            throw Exception("Accepting this course would exceed your credit limit")
        }
        registration.status = RegistrationStatus.CONFIRMED
        registrationRepo.save(registration)
    }
}

enum class RegistrationStatus { 
    PENDING, OFFER_EXTENDED, CONFIRMED, CANCELLED, EXPIRED
}