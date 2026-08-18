interface NotificationChannel {
    fun send(message: String)
}

class PushNotificationService: MatchUpdateListener {
    override fun onEvent(event: MatchEvent, newState: ActiveMatchState) {
        if(event.outcome is BallOutcome.Wicket){
            val msg = "WICKET! ${event.batterId} is out!"
            // Send to external push provider (FCM/APNS)
        }
    }
}