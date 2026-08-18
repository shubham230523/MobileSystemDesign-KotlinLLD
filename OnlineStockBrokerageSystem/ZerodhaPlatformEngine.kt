class ZerodhaPlatformEngine(
    val coordinator: CentralOrderCoordinator,
    val cronScheduler: PlatformCronScheduler
) {
    private val processors = mutableMapOf<AssetClass, AssetOrderProcessor>()

    fun registerProcessor(assetClass: AssetClass, processor: AssetOrderProcessor) {
        processors[assetClass] = processor
    }

    fun executeTrade(userId: UUID, assetClass: AssetClass, symbol: String, qty: Double, price: Double) {
        val processor = processors[assetClass] 
            ?: throw IllegalArgumentException("No processor registered for asset class: $assetClass")
        processor.processOrder(userId, symbol, qty, price)
    }
}