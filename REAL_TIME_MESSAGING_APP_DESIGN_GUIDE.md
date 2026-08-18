# Mobile System Design Interview Guide: Real-Time Messaging App (WhatsApp/Telegram)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 1. PROBLEM STATEMENT
We are building a real-time messaging application that allows users to send and receive text messages and media (images/videos) individually or in groups.

- **Users:** Global audience, varying network conditions.
- **Primary Journey:** Open app → View chat list → Select contact → Send/Receive message → See delivery status.
- **Challenges:** Real-time delivery (low latency), offline support (local storage), synchronization across multiple devices, and handling massive scale (millions of concurrent users).

---

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Number of Users?** | Dictates scale (RPS, DB sharding). | 100M DAU. |
| **Real-time?** | WebSockets vs. HTTP Polling. | Yes, low latency required (<500ms). |
| **Offline support?** | Local DB requirement. | Yes, full offline read/draft support. |
| **E2E Encryption?** | Complexity in backend vs. client. | High-level mention (Signal Protocol). |
| **Group Chats?** | Fan-out logic complexity. | Yes, up to 500 members. |
| **Multi-device sync?** | Message status (read/delivered) sync. | Yes, primary phone + desktop. |
| **Media types?** | Object storage (S3/CDN). | Text, Images, Videos. |
| **Last Seen/Status?** | Presence service. | Yes. |

---

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- 1-on-1 and Group Chat.
- Message status (Sent, Delivered, Read).
- Push notifications for background messages.
- Media sharing (Images/Videos).
- Offline message drafting and local caching.

### NICE TO HAVE
- Last seen / Online status.
- End-to-end encryption.
- Search within chats.

### OUT OF SCOPE
- VoIP / Video calls.
- Stories/Status updates.
- Payment integration.

---

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Latency:** < 200ms for message delivery under good network.
- **Availability:** 99.9% uptime (highly critical for a comms app).
- **Consistency:** Eventual consistency for message status, but strict ordering (Sequence ID) within a chat.
- **Offline Behavior:** App must be usable without network; sync happens in background.
- **Mobile Specifics:**
    - **Battery:** Avoid constant radio wake-ups; use push notifications for background.
    - **Memory:** Efficient lazy-loading of chat history.
    - **Cold Start:** Rapid UI rendering of cached chats.

---

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 100M DAU.
- Average 50 messages/user/day.
- Peak Load = 5x Average.

**Calculation:**
1. **Total Messages/Day:** 100M * 50 = 5 Billion msgs/day.
2. **Average RPS:** 5,000,000,000 / 86,400 ≈ 58,000 msg/sec.
3. **Peak RPS:** 58k * 5 ≈ 290,000 msg/sec.
4. **Storage:**
   - 100 bytes per text msg.
   - 5B * 100 bytes = 500 GB/day.
   - 180 TB per year (text only).
5. **Bandwidth:**
   - 58k * 100 bytes ≈ 5.8 MB/sec (incoming text).
   - Media (Images) will dominate bandwidth (assume 1 image/10 messages @ 200KB).

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[WebSocket Service / Presence]
    B --> D[Message Service]
    B --> E[User/Profile Service]
    B --> F[Media Service]

    C <--> G[(Redis - Presence/Session)]
    D --> H[(NoSQL - Message Store)]
    D --> I[Push Notification Service]
    I --> J[FCM / APNs]
    F --> K[Object Storage - S3]
    K --> L[CDN]
```

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Repository** acts as the single source of truth. When a user sends a message, it's first saved to the **Local DB** with a 'Pending' status. A background worker or the WebSocket client then attempts to send it. When the UI loads, it observes the Local DB via a Stream (StateFlow/AsyncSequence), ensuring immediate UI updates regardless of network state."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + LazyColumn.
- **State:** ViewModel + StateFlow.
- **Local DB:** Room (SQL-based for relational chat data).
- **Network:** Retrofit (for HTTP) + OkHttp WebSockets.

**iOS (Swift):**
- **UI:** SwiftUI + List.
- **State:** ObservableObject + `@Published`.
- **Local DB:** SwiftData or Core Data.
- **Network:** URLSession + WebSocketTask.

---

## 8. SPECIFIC IMPLEMENTATION: PAGINATION (CURSOR-BASED)

### WHAT TO DRAW
UI (Scroll Up) → Repository → Local DB (Check) → API (with `last_msg_id`) → Backend → Response → Local DB (Insert) → UI (Update).

### WHAT TO SAY
"We use **Cursor Pagination** instead of Offset. Offset pagination is slow for large datasets and breaks when new messages arrive (causing duplicates or gaps). A cursor (usually the message timestamp or ID) ensures stable, performant fetching."

### IMPLEMENTATION (Android Paging 3)
```kotlin
// RemoteMediator handles syncing network data into Local DB
class ChatRemoteMediator(
    private val chatId: String,
    private val api: ChatApi,
    private val db: ChatDatabase
) : RemoteMediator<Int, MessageEntity>() {
    override suspend fun load(loadType: LoadType, state: PagingState<Int, MessageEntity>): MediatorResult {
        val cursor = when (loadType) {
            LoadType.APPEND -> state.lastItemOrNull()?.timestamp
            else -> null
        }
        val response = api.getMessages(chatId, cursor)
        db.messageDao().insertAll(response)
        return MediatorResult.Success(endOfPaginationReached = response.isEmpty())
    }
}
```

---

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: SENDING A MESSAGE
1. **User Action:** Types "Hello" and hits Send.
2. **Local DB:** Message inserted with `status = PENDING`.
3. **UI:** Observes DB, shows "Hello" with a 🕓 icon.
4. **Sync Service:**
   - If WebSocket is connected: Send via socket.
   - If not: Retry when connection is restored (via WorkManager/BackgroundTasks).
5. **Ack:** Server receives, returns `status = SENT` + `server_id`.
6. **Local DB:** Update message status and ID. UI automatically reflects the checkmark.

---

## 10. API DESIGN

### 1. Send Message (WebSocket)
**Event:** `send_message`
```json
{
  "temp_id": "uuid-123",
  "receiver_id": "user_456",
  "text": "Hey!",
  "type": "TEXT"
}
```

### 2. Fetch Chat List (REST)
**GET** `/v1/chats?cursor={cursor}&limit=20`
**Response:**
```json
{
  "chats": [
    {
      "id": "chat_789",
      "last_message": "Hey!",
      "unread_count": 2,
      "updated_at": "2023-10-27T10:00:00Z"
    }
  ],
  "next_cursor": "..."
}
```

---

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Message Entity
- `chat_id` (Partition Key)
- `timestamp` (Sort Key)
- `message_id`
- `sender_id`
- `content` (JSON for text/media metadata)
- `status` (SENT, DELIVERED, READ)

**Why NoSQL?**
High write throughput and easy horizontal scaling. Relational joins aren't needed for simple message retrieval by `chat_id`.

---

## 12. RELIABILITY & PERFORMANCE (MOBILE)

- **Retry with Exponential Backoff:** If the WebSocket send fails, retry in 2s, 4s, 8s...
- **Idempotency:** Every message has a `client_id` (UUID). If the server receives the same `client_id` twice, it ignores the second one but returns success. This prevents duplicate messages on retry.
- **Image Optimization:**
    - Client compresses image before upload.
    - Server generates thumbnails.
    - Mobile uses library (Glide/Coil/Kingfisher) for memory caching and downsampling.

---

## 13. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Message Delivered" status for millions of users?**
*A:* When a client receives a message via WebSocket, it sends an `ack` back to the server. The server updates the DB and pushes a `delivered` event to the sender's device. For groups, we use a separate `status` table to track who has received it.

**Q: Why WebSockets over HTTP Long Polling?**
*A:* WebSockets provide full-duplex communication with much lower overhead (no headers on every message), which is critical for real-time feel and battery efficiency.

**Q: How do you handle "Last Seen"?**
*A:* A **Presence Service**. When a user connects to a WebSocket, they are marked "Online" in Redis with a TTL (Time-to-live). If the socket closes or the heartbeat fails, they become "Offline".

---

## 14. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale? Group chats? Offline?).
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-level Arch & Mobile Repository Pattern.
- **25-35m:** Deep dive: Real-time sync, Offline DB, Pagination.
- **35-45m:** Security (Auth/TLS), Performance, and Trade-offs (SQL vs NoSQL).

---

## 15. CHEAT SHEET: SENIOR SIGNALS
- ✅ Mentions **Idempotency** to avoid duplicates.
- ✅ Chooses **Cursor Pagination** over Offset.
- ✅ Explains **Process Death** handling (saving drafts to DB, not just memory).
- ✅ Discusses **WorkManager/BackgroundTasks** for reliable syncing.
- ✅ Prioritizes **Local-first** for perceived latency.
