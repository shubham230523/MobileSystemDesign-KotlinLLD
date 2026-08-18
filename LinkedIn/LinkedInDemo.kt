fun main() {
    println("=== 1. INITIALIZING LINKEDIN SYSTEM ===")
    val repo = MemberRepository()
    val linkedin = LinkedInSystem(repo)

    // Seed  data for a heavy profile in the database 
    val AliceProfile = Profile(
        summary = "Senior Software Engineer specialized in kotlin.", 
        experiences = mutableListOf(Experience("Staff Dev", "Jetbrains", 190000000))
        skills = mutableListOf(Skill("kotlin", 42, true), Skill("Software Architecture", 18))
    )
    repo.seedProfile("user_alice", AliceProfile)

    // Create system members 
    val bob  = Member("user_bob", "Bob Smith", "bob@email.com", Profile("Product Manager"))
    linkedin.registerMember(bob)

    println("=== 2. PROXY PATTERN (Lazy Loading) ==")
    // Bob views his network. He has a lightweight proxy references to Alice 
    val aliceProxy: IMember = MemberProxy("user_alice", "Alice Developer", repo)
    println("Proxy initialized. No DB query triggered Yet.")
    // Triggering the proxy to hydrate data from the repository 
    val fetchedProfile = aliceProxy.getFullProfile()

    println("=== 3. DECORATED PATTERN (Privacy Layers) ===")
    // A 3rd-degree connection views Alice's profile interface 
    val publicView: IProfile = ThirdDegreePrivacyDecorator(fetchedProfile)
    println("Public Summary: ${publicView.getSummary()}")
    println("Public Experiences: ${publicView.getExperiences().map { it.title }}")

    println("=== 4. FACTORY & STRATEGY PATTERNS (Feed System) === ")
    // Generate diverse content via the Factory 
    val post1 = PostFactory.createPost("text", mapOf("id" to "p1", "authorId" to "user_alice", "content" to "Hello Kotlin World!"))
    val post2 = PostFactory.createPost("video", mapOf("id" to "p2", "authorId" to "user_bob", "url" to "https://video.com/1", "thumb" to "thumb.png"))
    val rawFeed = listOf(post1, post2)

    // Evaluate feed via recent first strategy 
    val recentFeed = linkedIn.feedService.generateFeed(rawFeed, bob)
    println("Ranked feed contains ${recentFeed.size} posts arranged by default strategy.")

    println("=== 5. MEDIATOR & OBSERVER PATTERNS (Messaging & Notifications) ===")
    // Bob sends a message to Alice through the central system hub 
    linkedin.messageHub.sendMessage("Hey Alice, loved your recent post!", sender = bob, recipientId = "user_alice")

    println("=== 6. COMPOSITE PATTERN (Unified Search Results) === ")
    // Build a structured search layout 
    val globalSearchContainer = SearchGroupComposite("root, "Global Search Results")
    val peopleCategory = SearchGroupComposite("cat_people", "People Results")
    val jobsCategory = SearchGroupComposite("cat_jobs", "Job Postings")

    peopleCategory.add(MemberLeaf("user_alice", "Alice Developer", "Staff Dev"))
    jobsCategory.add(JobLeaf("job_99", "Android Engineer", "Google"))

    globalSearchContainer.add(peopleCategory)
    globalSearchContainer.add(jobsCategory)

    // Display the entire tree uniformly 
    globalSearchContainer.displayDetails()
}