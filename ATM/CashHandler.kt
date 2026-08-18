abstract class CashHandler(val noteValue: Int){
    private var nextHandler: CashHandler? = null

    fun setNext(handler: CashHandler){
        nextHandler = handler
    }

    fun handle(amount: Int){
        if(amount<=0) return 
        val numNotes = amount / noteValue
        val remainder = amount % noteValue
        if(numNotes > 0) {
            println("Dispensing $numNotes notes of $noteValue")
        }
        if(remainder > 0 && nextHandler != null){
            nextHandler!!.handle(remainder)
        }
        if(remainder > 0){
            println("Cannot dispense $remainder")
        }
    }
}