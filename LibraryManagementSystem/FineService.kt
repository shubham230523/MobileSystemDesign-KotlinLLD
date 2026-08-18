interface FineService {
    fun calculateFine(daysLate: Long): Double 
}

class StandardFineService: FineService {
    override fun calculateFine(daysLate: Long): Double = daysLate * 1.5 
}