class HappyHourDiscountVisitor(val discountFactor: Double): MenuVisitor {
    override fun visitDish(dish: Dish) {
        dish.price *= (1-discountFactor)
    }
    
    override fun visitCombo(combo: Combo) {
        println("Applying happy hour discount to combo components...")
    }
}