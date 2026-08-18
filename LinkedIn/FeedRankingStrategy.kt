// The Strategy Interface 
interface FeedRankingStrategy {
    fun rankPosts(posts: List<Post>, member: Member): List<Post>
}

// Concrete strategy: Recent first 
class RecentFirstStrategy: FeedRankingStrategy {
    override fun rankPosts(posts: List<Post>, member: Member): List<Post> {
        return posts.sortedByDescending { it.timestamp }
    }
}

// Concrete strategy: Relevance (ML-based)
class RelevanceRankingStrategy: FeedRankingStrategy {
    override fun rankPosts(posts: List<Post>, member: Member): List<Post> {
        // In a real system, this would call a ML Service 
        println("Applying ML relevance scoring for ${member.name}")
        return posts 
    }
}

// The context class that uses the strategy 
class FeedService(private val rankingStrategy: FeedRankingStrategy) {
    fun setStrategy(strategy: FeedRankingStrategy){
        this.rankingStrategy = strategy
    }

    fun generatedFeed(allPosts: List<Post>, user: Member): List<Post> {
        return rankingStrategy.rankPosts(allPosts, user)
    }
}