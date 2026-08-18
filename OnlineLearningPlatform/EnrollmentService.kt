interface EnrollmentRepository {
    fun save(enrollment: Enrollment)
}

class EnrollmentService(private val repository: EnrollmentRepository){
    fun enrollStudent(userId: UUID, courseId: UUID, price: Double, method: PaymentMethod){
        // 1. Fetch the correct payment strategy using the factory 
        val processor = PaymentProcessorFactory.getProcessor(method)

        // 2. Process the financial transaction
        val paymentSuccessful = processor.processPayment(price)

        if(paymentSuccessful){
            // 3. If successful, create the enrollment record 
            val enrollment = Enrollment(userId = userId, courseId = courseId)
            repository.save(enrollment)
            println("User $userId successfully enrolled in course $courseId!")
        } else {
            throw IllegalArgumentException("Payment Failed. Enrollment aborted. ")
        }
    }
}