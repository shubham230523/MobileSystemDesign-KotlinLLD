interface FareStrategy {
    fun calculate(baseFare: Double): Double
}

class ChildFareStrategy : FareStrategy {
    override fun calculate(baseFare: Double): Double {
        return baseFare * 0.5
    }
}

class SeniorFareStrategy : FareStrategy {
    override fun calculate(baseFare: Double): Double {
        return baseFare * 0.8
    }
}

class DefaultFareStrategy : FareStrategy {
    override fun calculate(baseFare: Double): Double {
        return baseFare
    }
}

// Define the factories to manage strategies 
object FareStrategyFactory {
    private val strategies = mapOf(
        UserType.CHILD to ChildFareStrategy(), 
        UserType.SENIOR_CITIZEN to SeniorFareStrategy(), 
        UserType.ADULT to DefaultFareStrategy()
    )

    fun getStrategy(userType: UserType): FareStrategy {
        return strategies[userType] ?: DefaultFareStrategy()
    }
}