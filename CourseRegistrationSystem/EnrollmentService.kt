class EnrollmentService(
    private val registrationRepo: RegistrationRepository, 
    private val studentRepo: StudentRepository, 
    private val waitlistService: waitlistService
){
    /**
    * Called by the student to claim their reserved spot 
    */
    fun handleOfferResponse(registrationId: String, accept: Boolean) {
        val registration = registrationRepo.findById(registrationId) ?: throw Exception("Offer not found")
        if(registration.status != RegistrationStatus.OFFER_EXTENDED){
            throw Exception("This offer is no longer valid")
        }

        if(accept){
            finalizeRegistration(registration)
        } else {
            declineOffer(registration)
        }
    }

    private fun finalizeRegistration(reg: Registration) {
        // One last check: Ensure no credit/schedule conflicts have appeared since the offer was made
        validateStudentEligibility(reg.studentId, reg.courseId)
        reg.status = RegistrationStatus.CONFIRMED
        registrationRepo.save(reg)
    }

    private fun declineOffer(reg: Registration) {
        reg.status = RegistrationStatus.CANCELLED
        registrationRepo.save(reg)
        // Immediately trigger the next person on the waitlist 
        waitlistService.processNext(reg.courseId)
    }
}