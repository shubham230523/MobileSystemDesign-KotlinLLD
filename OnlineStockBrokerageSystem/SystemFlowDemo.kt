fun main() {
    println("=== 🏢 Bootstrapping Zerodha-Scale Core Platform Engine ===\n")

    // 1. Initialize Infrastructure & Event Routing
    val coordinator = CentralOrderCoordinator()
    val rmsJob = MarginSquareOffJob()
    val corporateActionJob = DividendDistributionJob()
    val cronScheduler = PlatformCronScheduler(listOf(rmsJob, corporateActionJob))

    val platform = ZerodhaPlatformEngine(coordinator, cronScheduler)

    // 2. Register Pluggable Asset Processors (Open/Closed Principle)
    platform.registerProcessor(AssetClass.FUTURE, FuturesOrderProcessor())
    platform.registerProcessor(AssetClass.MUTUAL_FUND, MutualFundProcessor())
    platform.registerProcessor(AssetClass.CRYPTO, CryptoOrderProcessor(coordinator))
    platform.registerProcessor(AssetClass.GOLD_BOND, SovereignGoldBondProcessor(coordinator))

    // 3. Simulate Active Trading Session
    val clientUserId = UUID.randomUUID()
    println("--- Step 1: Executing Active Multi-Asset Trades ---")
    
    // Futures Trade (Margin-restricted, synchronous validation)
    platform.executeTrade(clientUserId, AssetClass.FUTURE, "NIFTY-JUNE-FUT", 50.0, 22500.0)

    // Crypto Trade (Instant settlement, updates portfolio via event broker)
    platform.executeTrade(clientUserId, AssetClass.CRYPTO, "BTC", 0.5, 65000.0)

    // Sovereign Gold Bond Trade (Updates portfolio via event broker)
    platform.executeTrade(clientUserId, AssetClass.GOLD_BOND, "SGB2026IV", 5.0, 7200.0)

    // 4. View Stock Analytics & Financial Insight Display
    println("\n--- Step 2: Fetching Market Analytics & Fundamental Data ---")
    val stockMetrics = CompanyFinancials(
        peRatio = 24.5,
        debtToEquityRatio = 0.35, // Low debt, financially healthy
        currentRatio = 2.1,
        dividendYield = 0.012,
        cashFlowFromOperations = 450_000_000L
    )
    println("📊 Market Analysis Loaded | P/E Ratio: ${stockMetrics.peRatio} | Debt-to-Equity: ${stockMetrics.debtToEquityRatio}")
    println("📈 Rendering Candlestick charting vectors for market interface visualization...")

    // 5. Verify Portfolio Holdings state before EOD
    println("\n--- Step 3: Verifying Active Portfolio Balance ---")
    val userPortfolio = platform.coordinator.getOrCreatePortfolio(clientUserId)
    userPortfolio.holdings.forEach { (ticker, item) ->
        println("💼 Holding: $ticker | Qty: ${item.quantity} | Avg Price: \$${item.averageBuyPrice}")
    }

    // 6. Trigger End of Day Batch Jobs
    platform.cronScheduler.runEndOfDayProcess()
}