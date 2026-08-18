interface DailyBatchJob {
    fun executeJob()
}

class MarginSquareOffJob: DailyBatchJob {
    override fun executeJob() {
        println("Executing margin square off job")
    }
}

class DividentDistributionJob: DailyBatchJob {
    override fun executeJob() {
        println("Executing divident distribution job")
    }
}

class PlatformCronScheduler(
    private val nightlyJobs: List<DailyBatchJob>
) {
    fun runEndOfDayProcess() {
        nightlyJobs.forEach { it.executeJob() }
    }
}