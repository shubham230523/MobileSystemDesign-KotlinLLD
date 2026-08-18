# Mobile System Design Interview Guide: Push Notification System (1B Users)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (FCM for Android / APNs for iOS)

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway]
    B --> C[Token Management Service]
    B --> D[Notification Dispatcher]

    C <--> E[(NoSQL - User Tokens)]
    D --> F[Message Queue - Kafka/RabbitMQ]
    F --> G[Workers]

    G --> H[FCM - Android]
    G --> I[APNs - iOS]

    H --> A
    I --> A

    J[Event Producer - App Logic] --> D
    K[Third-party / Marketing Tool] --> D
```

**What to Say:**
"The system is designed with a **Fan-out** pattern. The **Token Management Service** stores the mapping between `user_id` and `device_tokens`. When an event occurs, the **Dispatcher** retrieves the tokens, pushes a message to a **Queue**, and **Workers** handle the actual delivery to FCM/APNs. This decoupling allows us to scale horizontally and handle bursts without crashing the API."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 7. MOBILE ARCHITECTURE (TOKEN LIFECYCLE)

### LEVEL 1: WHITEBOARD
UI/App → PushSDK → (Token Refresh) → Repository → API Gateway → Token DB

### LEVEL 2: EXPLANATION
"The mobile client's primary job is **Token Management**. When the app starts, the Push SDK (FCM/APNs) provides a token. We must register this token with our backend. If the token changes (refresh), we must update the backend immediately. We use a **Repository** to abstract this logic and ensure we don't send redundant registration calls."

### LEVEL 3: IMPLEMENTATION (Android Example)

**Kotlin (FCM Registration):**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 1. Store locally (EncryptedSharedPreferences)
        // 2. Upload to Backend with Retry Logic
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Handle foreground vs background
        if (message.data.isNotEmpty()) {
             handleDataPayload(message.data)
        }
        message.notification?.let {
             showSystemNotification(it)
        }
    }
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 8. SPECIFIC IMPLEMENTATION: TOKEN REFRESH & RETRY

### WHAT TO DRAW
FCM Service → `onNewToken` → Check Cache → Different? → API Call (Retry with Backoff) → Success → Update Cache.

### WHAT TO SAY
"Tokens can expire or be revoked. We need a robust **Retry Strategy** with **Exponential Backoff** to ensure the backend always has the latest token. We also track the `last_synced_token` locally to avoid unnecessary network calls during app launches."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 1. PROBLEM STATEMENT
We are building a massive-scale Push Notification System capable of delivering messages to **1 Billion users**. The system must handle marketing alerts, transactional updates (e.g., OTPs), and social interactions (e.g., likes/comments) with high reliability and low latency.

- **Users:** Global audience, multiple devices per user.
- **Primary Journey:** Backend triggers event → Notification Service identifies target devices → Dispatches to FCM/APNs → Mobile receives and shows notification.
- **Challenges:** Handling "thundering herds" (e.g., breaking news), managing stale device tokens at scale, ensuring delivery across diverse network conditions, and minimizing battery impact.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway]
    B --> C[Token Management Service]
    B --> D[Notification Dispatcher]

    C <--> E[(NoSQL - User Tokens)]
    D --> F[Message Queue - Kafka/RabbitMQ]
    F --> G[Workers]

    G --> H[FCM - Android]
    G --> I[APNs - iOS]

    H --> A
    I --> A

    J[Event Producer - App Logic] --> D
    K[Third-party / Marketing Tool] --> D
```

**What to Say:**
"The system is designed with a **Fan-out** pattern. The **Token Management Service** stores the mapping between `user_id` and `device_tokens`. When an event occurs, the **Dispatcher** retrieves the tokens, pushes a message to a **Queue**, and **Workers** handle the actual delivery to FCM/APNs. This decoupling allows us to scale horizontally and handle bursts without crashing the API."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 7. MOBILE ARCHITECTURE (TOKEN LIFECYCLE)

### LEVEL 1: WHITEBOARD
UI/App → PushSDK → (Token Refresh) → Repository → API Gateway → Token DB

### LEVEL 2: EXPLANATION
"The mobile client's primary job is **Token Management**. When the app starts, the Push SDK (FCM/APNs) provides a token. We must register this token with our backend. If the token changes (refresh), we must update the backend immediately. We use a **Repository** to abstract this logic and ensure we don't send redundant registration calls."

### LEVEL 3: IMPLEMENTATION (Android Example)

**Kotlin (FCM Registration):**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 1. Store locally (EncryptedSharedPreferences)
        // 2. Upload to Backend with Retry Logic
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Handle foreground vs background
        if (message.data.isNotEmpty()) {
             handleDataPayload(message.data)
        }
        message.notification?.let {
             showSystemNotification(it)
        }
    }
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 8. SPECIFIC IMPLEMENTATION: TOKEN REFRESH & RETRY

### WHAT TO DRAW
FCM Service → `onNewToken` → Check Cache → Different? → API Call (Retry with Backoff) → Success → Update Cache.

### WHAT TO SAY
"Tokens can expire or be revoked. We need a robust **Retry Strategy** with **Exponential Backoff** to ensure the backend always has the latest token. We also track the `last_synced_token` locally to avoid unnecessary network calls during app launches."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Delivery Latency?** | OTPs need < 2s; Marketing can take minutes. | OTPs/Transactional: High Priority (< 5s). Marketing: Best effort. |
| **Ordering?** | Do notifications need to arrive in order? | Generally no, but timestamp-based UI is better. |
| **Personalization?** | Impact on fan-out logic. | Highly personalized (names, specific content). |
| **Analytics?** | Delivered vs. Opened tracking. | Yes, crucial for business. |
| **Multiple Devices?** | One user, many tokens. | Yes, sync across phone, tablet, and web. |
| **Retry Logic?** | What if the device is offline? | FCM/APNs handle retries via TTL (Time to Live). |
| **Security?** | PII in notification payloads. | No sensitive data in payload; fetch via API if needed. |

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway]
    B --> C[Token Management Service]
    B --> D[Notification Dispatcher]

    C <--> E[(NoSQL - User Tokens)]
    D --> F[Message Queue - Kafka/RabbitMQ]
    F --> G[Workers]

    G --> H[FCM - Android]
    G --> I[APNs - iOS]

    H --> A
    I --> A

    J[Event Producer - App Logic] --> D
    K[Third-party / Marketing Tool] --> D
```

**What to Say:**
"The system is designed with a **Fan-out** pattern. The **Token Management Service** stores the mapping between `user_id` and `device_tokens`. When an event occurs, the **Dispatcher** retrieves the tokens, pushes a message to a **Queue**, and **Workers** handle the actual delivery to FCM/APNs. This decoupling allows us to scale horizontally and handle bursts without crashing the API."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 7. MOBILE ARCHITECTURE (TOKEN LIFECYCLE)

### LEVEL 1: WHITEBOARD
UI/App → PushSDK → (Token Refresh) → Repository → API Gateway → Token DB

### LEVEL 2: EXPLANATION
"The mobile client's primary job is **Token Management**. When the app starts, the Push SDK (FCM/APNs) provides a token. We must register this token with our backend. If the token changes (refresh), we must update the backend immediately. We use a **Repository** to abstract this logic and ensure we don't send redundant registration calls."

### LEVEL 3: IMPLEMENTATION (Android Example)

**Kotlin (FCM Registration):**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 1. Store locally (EncryptedSharedPreferences)
        // 2. Upload to Backend with Retry Logic
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Handle foreground vs background
        if (message.data.isNotEmpty()) {
             handleDataPayload(message.data)
        }
        message.notification?.let {
             showSystemNotification(it)
        }
    }
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 8. SPECIFIC IMPLEMENTATION: TOKEN REFRESH & RETRY

### WHAT TO DRAW
FCM Service → `onNewToken` → Check Cache → Different? → API Call (Retry with Backoff) → Success → Update Cache.

### WHAT TO SAY
"Tokens can expire or be revoked. We need a robust **Retry Strategy** with **Exponential Backoff** to ensure the backend always has the latest token. We also track the `last_synced_token` locally to avoid unnecessary network calls during app launches."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Device Token Registration & Refresh.
- Targeted Delivery (1-on-1 and Broadcast).
- Support for Deep Links.
- Notification categorization (Transactional vs. Marketing).
- Handling app states (Foreground, Background, Killed).

### NICE TO HAVE
- Silent Notifications (Background data sync).
- Rich Media (Images/Actions).
- Notification Grouping/Stacking.
- Localization (Server-side vs. Client-side).

### OUT OF SCOPE
- In-app messaging (UI overlays).
- Email/SMS delivery (focus on Push).

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway]
    B --> C[Token Management Service]
    B --> D[Notification Dispatcher]

    C <--> E[(NoSQL - User Tokens)]
    D --> F[Message Queue - Kafka/RabbitMQ]
    F --> G[Workers]

    G --> H[FCM - Android]
    G --> I[APNs - iOS]

    H --> A
    I --> A

    J[Event Producer - App Logic] --> D
    K[Third-party / Marketing Tool] --> D
```

**What to Say:**
"The system is designed with a **Fan-out** pattern. The **Token Management Service** stores the mapping between `user_id` and `device_tokens`. When an event occurs, the **Dispatcher** retrieves the tokens, pushes a message to a **Queue**, and **Workers** handle the actual delivery to FCM/APNs. This decoupling allows us to scale horizontally and handle bursts without crashing the API."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 7. MOBILE ARCHITECTURE (TOKEN LIFECYCLE)

### LEVEL 1: WHITEBOARD
UI/App → PushSDK → (Token Refresh) → Repository → API Gateway → Token DB

### LEVEL 2: EXPLANATION
"The mobile client's primary job is **Token Management**. When the app starts, the Push SDK (FCM/APNs) provides a token. We must register this token with our backend. If the token changes (refresh), we must update the backend immediately. We use a **Repository** to abstract this logic and ensure we don't send redundant registration calls."

### LEVEL 3: IMPLEMENTATION (Android Example)

**Kotlin (FCM Registration):**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 1. Store locally (EncryptedSharedPreferences)
        // 2. Upload to Backend with Retry Logic
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Handle foreground vs background
        if (message.data.isNotEmpty()) {
             handleDataPayload(message.data)
        }
        message.notification?.let {
             showSystemNotification(it)
        }
    }
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 8. SPECIFIC IMPLEMENTATION: TOKEN REFRESH & RETRY

### WHAT TO DRAW
FCM Service → `onNewToken` → Check Cache → Different? → API Call (Retry with Backoff) → Success → Update Cache.

### WHAT TO SAY
"Tokens can expire or be revoked. We need a robust **Retry Strategy** with **Exponential Backoff** to ensure the backend always has the latest token. We also track the `last_synced_token` locally to avoid unnecessary network calls during app launches."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Scalability:** Support 1 Billion registered devices.
- **Availability:** 99.99% (Missing a transaction notification is a bad UX).
- **Latency:** Dispatch to FCM/APNs in < 1s for transactional alerts.
- **Reliability:** At-least-once delivery.
- **Mobile Specifics:**
    - **Battery:** Avoid frequent background wake-ups.
    - **Network:** Handle patchy connectivity and token refresh logic.
    - **Security:** Secure storage of push tokens.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway]
    B --> C[Token Management Service]
    B --> D[Notification Dispatcher]

    C <--> E[(NoSQL - User Tokens)]
    D --> F[Message Queue - Kafka/RabbitMQ]
    F --> G[Workers]

    G --> H[FCM - Android]
    G --> I[APNs - iOS]

    H --> A
    I --> A

    J[Event Producer - App Logic] --> D
    K[Third-party / Marketing Tool] --> D
```

**What to Say:**
"The system is designed with a **Fan-out** pattern. The **Token Management Service** stores the mapping between `user_id` and `device_tokens`. When an event occurs, the **Dispatcher** retrieves the tokens, pushes a message to a **Queue**, and **Workers** handle the actual delivery to FCM/APNs. This decoupling allows us to scale horizontally and handle bursts without crashing the API."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 7. MOBILE ARCHITECTURE (TOKEN LIFECYCLE)

### LEVEL 1: WHITEBOARD
UI/App → PushSDK → (Token Refresh) → Repository → API Gateway → Token DB

### LEVEL 2: EXPLANATION
"The mobile client's primary job is **Token Management**. When the app starts, the Push SDK (FCM/APNs) provides a token. We must register this token with our backend. If the token changes (refresh), we must update the backend immediately. We use a **Repository** to abstract this logic and ensure we don't send redundant registration calls."

### LEVEL 3: IMPLEMENTATION (Android Example)

**Kotlin (FCM Registration):**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 1. Store locally (EncryptedSharedPreferences)
        // 2. Upload to Backend with Retry Logic
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Handle foreground vs background
        if (message.data.isNotEmpty()) {
             handleDataPayload(message.data)
        }
        message.notification?.let {
             showSystemNotification(it)
        }
    }
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 8. SPECIFIC IMPLEMENTATION: TOKEN REFRESH & RETRY

### WHAT TO DRAW
FCM Service → `onNewToken` → Check Cache → Different? → API Call (Retry with Backoff) → Success → Update Cache.

### WHAT TO SAY
"Tokens can expire or be revoked. We need a robust **Retry Strategy** with **Exponential Backoff** to ensure the backend always has the latest token. We also track the `last_synced_token` locally to avoid unnecessary network calls during app launches."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 5. CAPACITY ESTIMATION (1B USERS)

**Assumptions:**
- 1 Billion total registered devices.
- 100 Million DAU.
- Average 10 notifications per user per day.
- Peak Load = 10x Average (e.g., World Cup goal or Breaking News).

**Calculation:**
1. **Total Notifications/Day:** 100M * 10 = 1 Billion notifications/day.
2. **Average RPS:** 1B / 86,400 ≈ 11,500 RPS.
3. **Peak RPS:** 115,000 RPS.
4. **Storage (Tokens):**
   - 1B tokens * 256 bytes (token + metadata) ≈ 256 GB.
   - Use a distributed DB (Cassandra/DynamoDB) for fast lookups by `user_id`.
5. **Bandwidth:**
   - 115k peak RPS * 1KB payload ≈ 115 MB/s (Outbound to FCM/APNs).

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway]
    B --> C[Token Management Service]
    B --> D[Notification Dispatcher]

    C <--> E[(NoSQL - User Tokens)]
    D --> F[Message Queue - Kafka/RabbitMQ]
    F --> G[Workers]

    G --> H[FCM - Android]
    G --> I[APNs - iOS]

    H --> A
    I --> A

    J[Event Producer - App Logic] --> D
    K[Third-party / Marketing Tool] --> D
```

**What to Say:**
"The system is designed with a **Fan-out** pattern. The **Token Management Service** stores the mapping between `user_id` and `device_tokens`. When an event occurs, the **Dispatcher** retrieves the tokens, pushes a message to a **Queue**, and **Workers** handle the actual delivery to FCM/APNs. This decoupling allows us to scale horizontally and handle bursts without crashing the API."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 7. MOBILE ARCHITECTURE (TOKEN LIFECYCLE)

### LEVEL 1: WHITEBOARD
UI/App → PushSDK → (Token Refresh) → Repository → API Gateway → Token DB

### LEVEL 2: EXPLANATION
"The mobile client's primary job is **Token Management**. When the app starts, the Push SDK (FCM/APNs) provides a token. We must register this token with our backend. If the token changes (refresh), we must update the backend immediately. We use a **Repository** to abstract this logic and ensure we don't send redundant registration calls."

### LEVEL 3: IMPLEMENTATION (Android Example)

**Kotlin (FCM Registration):**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 1. Store locally (EncryptedSharedPreferences)
        // 2. Upload to Backend with Retry Logic
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Handle foreground vs background
        if (message.data.isNotEmpty()) {
             handleDataPayload(message.data)
        }
        message.notification?.let {
             showSystemNotification(it)
        }
    }
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 8. SPECIFIC IMPLEMENTATION: TOKEN REFRESH & RETRY

### WHAT TO DRAW
FCM Service → `onNewToken` → Check Cache → Different? → API Call (Retry with Backoff) → Success → Update Cache.

### WHAT TO SAY
"Tokens can expire or be revoked. We need a robust **Retry Strategy** with **Exponential Backoff** to ensure the backend always has the latest token. We also track the `last_synced_token` locally to avoid unnecessary network calls during app launches."

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 9. DATA FLOW: NOTIFICATION JOURNEY

```mermaid
sequenceDiagram
    participant Event as App Logic
    participant Disp as Dispatcher
    participant DB as Token DB
    participant Queue as Kafka
    participant Worker
    participant FCM as FCM/APNs
    participant Device

    Event->>Disp: Trigger Notification (user_id, content)
    Disp->>DB: Get tokens for user_id
    DB-->>Disp: [token_1, token_2]
    Disp->>Queue: Push messages
    Queue->>Worker: Consume message
    Worker->>FCM: POST /send (payload, token)
    FCM-->>Worker: 200 OK / 400 Stale Token
    Worker->>DB: Delete token if stale
    FCM->>Device: Deliver Push
    Device->>Disp: ACK / Open Event (Optional)
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 10. API DESIGN

### 1. Register Device Token (REST)
**POST** `/v1/devices/register`
**Request:**
```json
{
  "user_id": "u_123",
  "device_token": "fcm_token_abc...",
  "device_type": "ANDROID",
  "app_version": "2.4.1",
  "os_version": "13"
}
```

### 2. Send Notification (Internal API)
**POST** `/v1/notifications/send`
**Request:**
```json
{
  "target_user_id": "u_123",
  "priority": "HIGH",
  "content": {
    "title": "New Message",
    "body": "You have a new message from Alice",
    "deep_link": "myapp://chat/456"
  },
  "ttl": 3600
}
```

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Device Tokens Table
- `user_id` (Partition Key)
- `device_token` (Sort Key)
- `device_type` (Enum: IOS, ANDROID)
- `last_updated` (Timestamp)
- `is_active` (Boolean)

**Why NoSQL?**
We need sub-millisecond lookups by `user_id` to retrieve tokens during fan-out. Cassandra/DynamoDB scales horizontally to handle billions of records and high write throughput for token refreshes.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.

## 12. RELIABILITY, PERFORMANCE & SECURITY

- **Reliability:**
    - **At-least-once delivery:** Use queues and acknowledgments.
    - **Stale Token Cleanup:** If FCM returns `Unregistered`, immediately mark the token as inactive in the DB.
- **Performance:**
    - **Thundering Herd:** Use rate-limiting for marketing notifications. Prioritize transactional notifications in a separate queue.
    - **TTL (Time To Live):** Set appropriate TTL so offline devices don't get flooded with stale news when they reconnect.
- **Security:**
    - **Payload Security:** Never send sensitive data (e.g., balance, passwords) in the push payload. Send a "data" message that triggers the app to fetch data securely from the API.
    - **HTTPS/TLS:** All communication between Mobile -> API and API -> FCM must be encrypted.

---

## 13. TESTING & OBSERVABILITY

- **Testing:**
    - **Unit Tests:** Verify token registration logic and repository caching.
    - **Integration Tests:** End-to-end flow from backend trigger to FCM mock.
    - **Load Testing:** Simulate 100k RPS fan-out to ensure the queue and workers don't bottleneck.
- **Observability:**
    - **Delivery Rate:** (Successfully delivered / Total attempted).
    - **Open Rate:** (Clicked notifications / Delivered notifications).
    - **Latency:** Time from Backend Trigger to FCM Dispatch.
    - **Error Monitoring:** Track FCM/APNs error codes (e.g., `QuotaExceeded`, `DeviceMessageRateLimitExceeded`).

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **FCM/APNs Down** | 5xx Errors from Gateway | Exponential Backoff / Multi-region Fallback | Delayed notifications. |
| **Stale Token** | 400 Unregistered Error | Delete from DB | No impact (user likely uninstalled). |
| **Queue Backlog** | Queue Depth Monitoring | Scale Workers / Prioritize Transcational | Marketing alerts arrive late. |
| **App Killed** | Notification not shown | OS handles system notifications | "Killed" state usually only receives system UI pushes. |

---

## 15. ARCHITECTURAL TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Push over Polling** | Real-time, battery efficient. | Polling | Polling kills battery and has high latency. |
| **NoSQL (Cassandra)** | Scaling billions of tokens. | SQL (Postgres) | Scaling Postgres to 1B rows with high RPS is hard. |
| **Internal Queue** | Handles thundering herds. | Synchronous API | Sync calls to FCM would block backend workers. |
| **Client-side Filter** | Specific local logic. | Server-side | Server-side is cleaner but harder to manage per-device. |

---

## 16. LIVE WHITEBOARD SEQUENCE

1. **Requirements:** Clarify Scale (1B), Priority, and Analytics.
2. **Scale:** Estimate 115k Peak RPS and 256GB Token storage.
3. **High-Level:** Draw Mobile → Gateway → Dispatcher → Queue → Workers → FCM.
4. **Mobile Deep-Dive:** Draw Token Lifecycle (Register/Refresh/Retry).
5. **Data Flow:** Sketch the Sequence Diagram (Event → Fan-out → Delivery).
6. **Failure & Trade-offs:** Discuss Stale tokens and Push vs Polling.

---

## 17. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **Payload Limits:** Mentions 4KB limit for FCM/APNs payloads.
- ✅ **Background Restrictions:** Discusses how iOS/Android limit background work (Doze mode, Background App Refresh).
- ✅ **Token Staling:** Deep understanding of why tokens become invalid (uninstalls, clears, expiry).
- ✅ **Notification Priority:** Differentiates between High (immediate) and Normal (battery-saver) priority.
- ✅ **Silent Pushes:** Knows how to use `content-available: 1` for background sync.

---

## 18. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Requirements & Clarifications.
- **5-10m:** Capacity Estimation (RPS, Storage).
- **10-25m:** High-Level Architecture (Fan-out pattern).
- **25-35m:** Mobile Architecture (Token management, Deep links).
- **35-45m:** Reliability, Scaling, and Trade-offs.

---

## 19. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable delivery to 1B users.
- **Mobile:** Token registration, Retry with backoff, Deep links.
- **Backend:** Dispatcher, Queue (Kafka), Workers, Token DB (NoSQL).
- **Gateways:** FCM (Android), APNs (iOS).
- **Metrics:** Delivery Rate, Open Rate, Dispatch Latency.
- **Scaling:** Horizontal fan-out, Rate limiting for broadcasts.
- **Security:** No PII in payloads, HTTPS everywhere.
