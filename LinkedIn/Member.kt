// Simplified Core Entities 
data class Member(
    val id: String, 
    val name: String, 
    val email: String, 
    val profile: Profile 
)

class Profile(
    val summary: String, 
    val experiences: MutableList<Experience> = mutableListOf(), 
    val skills: MutableList<Skills> = mutableListOf()
)

data class Experience(
    val title: String, 
    val company: String, 
    val startDate: Long, 
    val endDate: Long? = null 
)

data class Skill(
    val name: String, 
    val endorsements: Int = 0, 
    val verified: Boolean = false
)