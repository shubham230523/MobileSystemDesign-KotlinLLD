// The abstract decorator following the IProfile interface 
abstract class ProfileDecorator(protected val decoratedProfie: IProfile): IProfile {
    override fun getSummary() = decoratedProfile.getSummary()
    override fun getExperiences() = decoratedProfile.getExperiences()
    override fun getSkills() = decoratedProfile.getSkills()
}

// A concrete implementation for 3rd degree connections 
class ThirdDegreePrivacyDecorator(decoratedProfile: IProfile): ProfileDecorator(decoratedProfie) {
    override fun getSummary(): String {
        return "Connect to see the full summary"
    }
    override fun getExperiences(): List<Experience> {
        // Example: Only show the company name, mask the specific title 
        return decoratedProfile.getExperiences().map {
            it.copy(title = "Privacy Title")
        }
    }
}