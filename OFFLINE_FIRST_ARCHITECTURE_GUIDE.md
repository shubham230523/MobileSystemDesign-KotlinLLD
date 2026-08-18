# Mobile System Design Interview Guide: Offline-First Architecture for Data-Heavy Apps

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 1. PROBLEM STATEMENT
We are building a data-heavy application (e.g., a Project Management tool like Trello/Notion or a Field Service app) that must be fully functional without network connectivity.

- **Users:** Professionals working in remote areas or high-mobility environments.
- **Primary Journey:** Open App → View/Edit Complex Data → Automatic Background Sync when online.
- **Challenges:** Data consistency, conflict resolution (multi-device edits), large local datasets (10k+ entities), and battery/network efficiency.

---

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Data Volume?** | Relational vs. Binary data. | 50k+ relational rows + media. |
| **Conflict Strategy?** | LWW vs. Manual vs. CRDT. | "Last Write Wins" + high-level CRDT mention. |
| **Sync Granularity?** | Full vs. Delta sync. | Delta sync (sync only changes). |
| **Multi-device sync?** | Versioning requirements. | Yes, primary mobile + web. |
| **Background Sync?** | OS restrictions (WorkManager). | Yes, periodic and immediate sync. |
| **Security?** | Encryption at rest. | Required (SQLCipher/Keychain). |

---

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Full read/write access to data offline.
- Automatic background synchronization.
- Conflict detection and resolution.
- Optimistic UI updates.
- Delta synchronization (save bandwidth).

### NICE TO HAVE
- Binary data (images/files) background upload/download.
- Selective sync (User chooses what to keep offline).
- Real-time collaborative editing (CRDTs).

### OUT OF SCOPE
- User authentication service.
- Third-party integrations (Slack/Email).

---

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Consistency:** Eventual consistency across devices.
- **Availability:** High availability for local operations (zero latency).
- **Mobile Specifics:**
    - **Storage:** Efficient indexing for 50k+ rows.
    - **Battery:** Use OS-scheduled tasks (WorkManager/BackgroundTasks).
    - **Robustness:** Handle process death during sync.
    - **Conflict handling:** Graceful UI for unresolved conflicts.

---

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 10k entities (tasks, notes) per user.
- Average entity size: 1KB.
- 10 entities updated per day by active users.

**Calculation:**
1. **Local Storage:** 10,000 entities * 1KB = 10MB per user (relational).
2. **Metadata Overhead:** (Sync markers, indexes) ≈ 5MB.
3. **Total Local Data:** ~15MB (excluding media).
4. **Sync Payload:** 10 updates * 1KB = 10KB/day (Highly efficient delta sync).
5. **Backend Scale:** 1M DAU * 10 updates = 10M writes/day.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile UI] <--> B[Local Repository]
    B <--> C[(Local SQLite - SQLCipher)]
    B <--> D[Sync Engine]

    D <--> E[Outbox/Queue]
    D <--> F[API Gateway]

    F --> G[Sync Service]
    G --> H[(Central DB)]
    G --> I[Conflict Resolver]

    F --> J[Media Service]
    J --> K[Object Storage/CDN]
```

---

## 7. MOBILE ARCHITECTURE (SINGLE SOURCE OF TRUTH)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → Local DB (SOT) → Sync Engine → Remote API

### LEVEL 2: EXPLANATION
"The **Local Database is the Single Source of Truth (SSOT)**. The UI never waits for the network. When a change happens, it's written to the Local DB and an 'Outbox' table. The **Sync Engine** then processes the Outbox independently, ensuring that user interaction remains fluid regardless of connectivity."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Persistence:** Room (with SQLCipher for security).
- **Background Sync:** WorkManager (ensures execution even if app is killed).
- **Observability:** Flow/LiveData observing Room DAO.

**iOS (Swift):**
- **Persistence:** SwiftData or Core Data.
- **Background Sync:** `BackgroundTasks` framework.
- **Observability:** `@Query` (SwiftUI) or `NSFetchedResultsController`.

---

## 8. SPECIFIC IMPLEMENTATION: DELTA SYNC & VERSIONING

### WHAT TO DRAW
Client (Last_Sync_Version) → API → Backend (Filter items > Client_Version) → Response (New_Version + Changes) → Client Update.

### WHAT TO SAY
"We use a **Sync Token** or **Vector Clock**. Instead of downloading the whole DB, the client sends its last successful sync timestamp/version. The server returns only the records modified since then (Deltas). This is critical for data-heavy apps."

### CODE SNIPPET (Local Outbox Pattern - Android)
```kotlin
// 1. User edits a task
suspend fun updateTask(task: Task) {
    db.withTransaction {
        taskDao.update(task) // Optimistic update
        outboxDao.insert(SyncAction(entityId = task.id, type = "UPDATE"))
    }
    SyncWorker.schedule(context) // Kickstart sync
}
```

---

## 9. CONFLICT RESOLUTION STRATEGIES

| Strategy | Description | Best For |
| :--- | :--- | :--- |
| **LWW (Last Write Wins)** | Server timestamp determines the winner. | Simple apps, low collision. |
| **Client Wins** | Local change always overrides server. | User-specific settings. |
| **Manual Merge** | User chooses which version to keep. | Complex documents (Notion). |
| **CRDT / OT** | Mathematical merge (Commutative). | Real-time collaboration (Google Docs). |

---

## 10. RELIABILITY: HANDLING PROCESS DEATH

**Scenario:** The app is syncing 500 records and the OS kills the process.
**Solution:**
- **Atomic Transactions:** Wrap local DB updates in transactions.
- **Checkpointing:** Mark records as 'Synced' one by one or in small batches (e.g., 50).
- **Idempotency:** Server must handle the same sync request twice without creating duplicates (using `client_uuid`).

---

## 11. API DESIGN (SYNC ENDPOINT)

### 1. Delta Pull
**POST** `/v1/sync/pull`
**Request:** `{ "last_sync_token": "v_102", "limit": 100 }`
**Response:** `{ "changes": [...], "new_token": "v_150" }`

### 2. Push Changes (Outbox)
**POST** `/v1/sync/push`
**Request:** `{ "batch": [{ "id": "1", "action": "PUT", "data": {...} }] }`

---

## 12. DATA MODEL (SYNC METADATA)

Each entity needs:
- `local_id`: UUID generated on device.
- `server_id`: Null until first sync.
- `version`: Sequence number or timestamp.
- `sync_status`: `SYNCED`, `PENDING`, `ERROR`.
- `is_deleted`: Boolean (Soft delete to sync deletions).

---

## 13. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle large file uploads (e.g., 100MB video) offline?**
*A:* We use a **Chunked Upload** strategy. The file is split into 1MB chunks locally. The Sync Engine uploads chunks one by one. If interrupted, it resumes from the last successful chunk index.

**Q: How do you prevent the local DB from growing too large?**
*A:* **Eviction Policy**. We keep a 'Last Accessed' timestamp. If the DB exceeds 200MB, we delete the oldest/least-relevant entities that are already synced to the server.

**Q: Why use a UUID for IDs instead of an Auto-incrementing Integer?**
*A:* In an offline app, the client must create new records without talking to the server. UUIDs ensure that two different devices don't create the same ID for different records.

---

## 14. SENIOR SIGNALS
- ✅ Prioritizes **Single Source of Truth** (Local DB).
- ✅ Mentions **Soft Deletes** (so deletions can be synced).
- ✅ Discusses **Idempotency** to avoid sync-loop duplicates.
- ✅ Explains **Exponential Backoff** for sync retries.

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale? Conflicts? Delta sync?).
- **5-10m:** Capacity & Storage (Local DB limits).
- **10-25m:** High-level Arch: Outbox Pattern & Sync Engine.
- **25-35m:** Deep Dive: Delta Sync, Versioning, Conflict resolution.
- **35-45m:** Reliability (Process death), Security, and Performance (SQL indexing).
