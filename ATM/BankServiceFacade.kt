interface BankService {
    fun authenticate(cardNumber: String, pin: Int): Boolean
    fun processWithdrawal(cardNumber: String, amount: Int): Boolean
}

class BankServiceFacade: BankService {
    // These would be actual external API clients 
    private val hdfcSystem = HDFCBankAPI()
    private val iciciSystem = ICICIBankAPI()

    override fun authenticate(cardNumber: String, pin: Int): Boolean {
        // Logic to authenticate with HDFC or ICICI
        val bank = identifyBank(cardNumber)
        return when(bank) {
            "HDFC" -> hdfcSystem.authenticate(cardNumber, pin)
            "ICICI" -> iciciSystem.authenticate(cardNumber, pin)
            else -> false
        }
    }

    override fun processWithdrawal(cardNumber: String, amount: Int): Boolean {
        // Logic to process withdrawal with HDFC or ICICI
        return true
    }

    private fun identifyBank(cardNumber: String): String {
        // Logic to identify bank from card number
        return "HDFC"
    }
}