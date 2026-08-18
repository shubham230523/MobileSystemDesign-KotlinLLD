interface PaymentProcessor {
    fun process(amount: Double): PaymentResult
}

sealed class PaymentResult {
    data class Success(val transactionId: String): PaymentResult 
    data class Failure(val reason: String): PaymentResult
}

sealed class PaymentStatus {
    data class Success(val transactionId: String): PaymentStatus
    data class UnknownError(val message: String): PaymentStatus
    object Timeout: PaymentStatus
    object Cancelled: PaymentStatus
    object InsufficientFunds: PaymentStatus
}