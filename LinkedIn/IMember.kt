// The common interface 
interface IMember {
    val id: String, 
    val name: String, 
    fun getFullProfile(): Profile 
}

// The "Heavy" object 
class RealMember(
    override val id: String, 
    override val name: String, 
    private val profileData: Profile 
): IMember { 
    override fun getFullProfile(): Profile = profileData 
}

// The "Lightweight" proxy 
class MemberProxy(
    override val id: String, 
    override val name: String, 
    private val database: MemberRepository // Dependency Injection
): IMember {
    private val realMember: RealMember? = null

    override fun getFullProfile(): Profile {
        // Lazy loading: Only load from DB when explicitly asked 
        if(realMember == null) {
            println("Fetching full profile for $id from Database...")
            realMember = database.fetchById(id)
        }
        return realMember!!.getFullProfile()
    }
}