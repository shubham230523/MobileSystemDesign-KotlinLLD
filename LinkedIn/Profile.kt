// The interface for our profile behavior 
interface IProfile {
    fun getSummary(): String
    fun getExperiences(): List<Experience>
    fun getSkills(): List<Skill>
}

// Our base implementation (The "Concrete Component")
class BaseProfile(
    private val summary: String, 
    private val experience: List<Experience>, 
    private val skills: List<Skill>
): IProfile {
    override fun getSummary() = summary 
    override fun getExperience() = experiences 
    override fun getSkills() = skills 
}