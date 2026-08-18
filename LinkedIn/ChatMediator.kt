// The Mediator interface 
interface ChatMediator {
    fun sendMessage(msg: String, sender: Member, recipientId: String)
    fun addMember(member: Member)
}

// Concrete Mediator: Managing the flow between members 
class MessageHub: ChatMediator {
    private val members = mutableMapOf<String, Member>()
    private val observers = mutableListOf<NotificationObserver>()

    fun attach(observer: NotificationObserver){
        observers.add(observer)
    }

    override fun addMember(member: Member){
        members[member.id] = member 
    }

    override fun sendMessage(msg: String, sender: Member, recipientId: String){
        val recipient = members[recipientId]
        if(recipient!=null){
            // Logic to deliver message and perhaps trigger a Notification service 
            recipient.receiveMessage(msg, sender.name)
            // Notify observers
            observers.forEach { it.update(msg, sender.name) }
        } else {
            println("User $recipentId is offline. Saving to database...")
        }
    }

    override fun addMember(member: Member){
        members[member.id] = member 
    }
}