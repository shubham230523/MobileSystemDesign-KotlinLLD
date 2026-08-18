// The observer interface 
interface NotificationObserver  {
    fun update(message: String, senderName: String)
}

// Concrete observer 1: PushNotification
class PushNotificationService: NotificationObserver {
    override fun update(message: String, senderName: String) {
        println("Push Notification: $senderName sent you a message: $message")
    }
}

// Concrete observer 2: Emali Notification 
class EmailNotificationService: NotificationObserver {
    override fun update(message: String, senderName: String) {
        println("Email: New message from $senderName: $message")
    }
}

