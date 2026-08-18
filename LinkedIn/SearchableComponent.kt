// The Component interface 
interface SearchableComponent {
    val id: String
    fun displayDetails(identation: String = "")
}

// Leaf 1: A Member result 
class MemberLeaf(
    override val id: String, 
    val name: String, 
    val title: String 
): SearchableComponent {
    override fun displayDetails(identation: String) {
        println("$identation- Member: $name ($title) [ID: $id]")
    }
}

// Leaf 2: A job result 
class JobLeaf(
    override val id: String, 
    val title: String, 
    val company: String 
): SearchableComponent {
    override fun displayDetails(identation: String) {
        println("$identation- Job: $title at $company [ID: $id]")
    }
}

// The composite: A collection or folder of search results 
class SearchGroupComposite(
    override val id: String, 
    val groupName: String 
): SearchableComponent {
    private val children = mutableListOf<SearchableComponent>()

    fun add(component: SearchableComponent){
        children.add(component)
    }

    fun remove(component: SearchableComponent){
        children.remove(component)
    }

    override fun displayDetails(identation: String) {
        println("$identation+ Group: $groupName")
        for(child in children){
            child.displayDetails("$identation ")
        }
    }
}