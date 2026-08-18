class LinkedInSystem(
    val memberRepository: MemberRepository
) {
    // Core services initialized with their required strategies/mediators 
    val messageHub = MessageHub()
    val feedService = FeedService(RecentFirstStrategy())

    init {
        // Attach default global observers to the message hub 
        messageHub.attach(PushNotificationService())
        messageHub.attach(EmailNotificationService())
    }

    fun registerMember(member: Member){
        messageHub.addMember(member)
    }
}

// Mock Repostiory required for the proxy pattern implementation 
class MemberRepository {
    private val databaseMock = mutableMapOf<String, Profile>()

    fun seedProfile(id: String, profile: Profile) {
        databaseMock[id] = profile
    }

    fun fetchById(id: String): RealMember {
        val profile = databaseMock[id] ?: Profile("Empty Profile")
        return RealMember(id, "Fetched Name", profile)
    }
}