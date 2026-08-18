interface OrderCommand {
    fun execute(): Double // Returns the cost to be added to the bill
}

class FoodOrder(val dishName: String, val price: Double): OrderCommand {
    override fun execute(): Double {
        println("Kitchen: Preparing $dishName)
        return price
    }
}

class CleaningRequest: OrderCommand {
    overring fun execute(): Double {
        println("HouseKeeping: Sending someone to the room")
        return 0.0
    }
}