# Mobile System Design Interview Guide: Music Streaming App (Spotify)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B --> C[Search/Discovery Service]
    B --> D[User/Playlist Service]
    B --> E[Playback Metadata Service]

    A <--> F[CDN - Audio Assets]
    C <--> G[(ElasticSearch - Catalog)]
    D <--> H[(SQL - User/Relations)]
    E <--> I[(Redis - Session/State)]

    J[Object Storage - S3] --> F
    K[Pub/Sub - Redis/Kafka] --> L[Recommendation Engine]
    L --> C
```

**What to Say:**
"I've separated the **Control Plane** (Metadata, Playlists, Search) from the **Data Plane** (Audio Delivery). The Data Plane uses a **CDN** to serve audio segments close to the user. The Control Plane uses **Microservices** to handle specific domains. We use **Redis** to maintain real-time playback state for cross-device synchronization."

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Audio Engine)

### LEVEL 2: EXPLANATION
"The **Music Repository** acts as the single source of truth, managing metadata and download status. The **Playback Manager** is a singleton that wraps the system audio engine, ensuring playback continues when the UI is backgrounded. It coordinates between the Repository (for URL/DRM) and the Audio Engine."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Media Controller:** **Media3 / MediaSession**.
- **Audio Engine:** **ExoPlayer** (supports HLS/Dash).
- **Service:** `MediaSessionService` for background playback.

**iOS (Swift):**
- **Media Controller:** **MPNowPlayingInfoCenter** & **MPRemoteCommandCenter**.
- **Audio Engine:** **AVPlayer**.
- **Service:** Background Audio Capability.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 8. SPECIFIC IMPLEMENTATION: AUDIO PLAYBACK & CACHING

### WHAT TO DRAW
UI (Play Button) → PlaybackManager → AudioEngine → (Buffer ⇄ Local Cache) ← CDN.

### WHAT TO SAY
"Audio playback must be robust. We use **Segmented Streaming** (HLS/Dash) even for audio. We implement a **Two-Layer Cache**:
1. **Memory Cache:** Decoded audio frames for the current track.
2. **Disk Cache:** Encrypted raw audio segments for recently played and downloaded tracks."

### IMPLEMENTATION EXAMPLE (Android Media3)
```kotlin
// In MusicService.kt (MediaSessionService)
val player = ExoPlayer.Builder(context)
    .setAudioAttributes(AudioAttributes.DEFAULT, true) // Handles Audio Focus
    .setHandleAudioBecomingNoisy(true) // Pause on headphone unplug
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(5000, 30000, 1000, 2500)
        .build())
    .build()

mediaSession = MediaSession.Builder(this, player).build()
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 1. PROBLEM STATEMENT
We are building a music streaming platform that allows users to discover, listen to, and download music. The system must provide a seamless, low-latency audio experience across millions of devices.

- **Users:** Global audience with varying network qualities and device types.
- **Primary Journey:** Open app → Browse/Search for music → Play audio (foreground/background) → Like/Add to playlist → Download for offline listening.
- **Challenges:** Background audio playback management, low-latency audio start (TTFF), efficient local caching, offline sync, and cross-device playback state synchronization.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B --> C[Search/Discovery Service]
    B --> D[User/Playlist Service]
    B --> E[Playback Metadata Service]

    A <--> F[CDN - Audio Assets]
    C <--> G[(ElasticSearch - Catalog)]
    D <--> H[(SQL - User/Relations)]
    E <--> I[(Redis - Session/State)]

    J[Object Storage - S3] --> F
    K[Pub/Sub - Redis/Kafka] --> L[Recommendation Engine]
    L --> C
```

**What to Say:**
"I've separated the **Control Plane** (Metadata, Playlists, Search) from the **Data Plane** (Audio Delivery). The Data Plane uses a **CDN** to serve audio segments close to the user. The Control Plane uses **Microservices** to handle specific domains. We use **Redis** to maintain real-time playback state for cross-device synchronization."

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Audio Engine)

### LEVEL 2: EXPLANATION
"The **Music Repository** acts as the single source of truth, managing metadata and download status. The **Playback Manager** is a singleton that wraps the system audio engine, ensuring playback continues when the UI is backgrounded. It coordinates between the Repository (for URL/DRM) and the Audio Engine."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Media Controller:** **Media3 / MediaSession**.
- **Audio Engine:** **ExoPlayer** (supports HLS/Dash).
- **Service:** `MediaSessionService` for background playback.

**iOS (Swift):**
- **Media Controller:** **MPNowPlayingInfoCenter** & **MPRemoteCommandCenter**.
- **Audio Engine:** **AVPlayer**.
- **Service:** Background Audio Capability.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 8. SPECIFIC IMPLEMENTATION: AUDIO PLAYBACK & CACHING

### WHAT TO DRAW
UI (Play Button) → PlaybackManager → AudioEngine → (Buffer ⇄ Local Cache) ← CDN.

### WHAT TO SAY
"Audio playback must be robust. We use **Segmented Streaming** (HLS/Dash) even for audio. We implement a **Two-Layer Cache**:
1. **Memory Cache:** Decoded audio frames for the current track.
2. **Disk Cache:** Encrypted raw audio segments for recently played and downloaded tracks."

### IMPLEMENTATION EXAMPLE (Android Media3)
```kotlin
// In MusicService.kt (MediaSessionService)
val player = ExoPlayer.Builder(context)
    .setAudioAttributes(AudioAttributes.DEFAULT, true) // Handles Audio Focus
    .setHandleAudioBecomingNoisy(true) // Pause on headphone unplug
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(5000, 30000, 1000, 2500)
        .build())
    .build()

mediaSession = MediaSession.Builder(this, player).build()
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Number of Users?** | Dictates backend scale and CDN strategy. | 100M DAU, 1M Concurrent. |
| **Offline Support?** | Impacts local storage and DRM requirements. | Yes, full download support. |
| **Social Features?** | Read/Write ratio for likes/playlists. | Yes: Playlists, Likes, Following. |
| **Real-time Sync?** | Cross-device "Connect" feature. | Yes, sync play state across devices. |
| **Audio Quality?** | Bandwidth and storage impact. | Standard (96kbps) to High (320kbps). |
| **Platform?** | OS-specific playback APIs. | Android (Media3) and iOS (AVFoundation). |
| **Search?** | Latency and indexing requirements. | Real-time "Type-ahead" search. |
| **Monetization?** | Ad-supported vs Premium (DRM). | Freemium (Ads + Subscription). |

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B --> C[Search/Discovery Service]
    B --> D[User/Playlist Service]
    B --> E[Playback Metadata Service]

    A <--> F[CDN - Audio Assets]
    C <--> G[(ElasticSearch - Catalog)]
    D <--> H[(SQL - User/Relations)]
    E <--> I[(Redis - Session/State)]

    J[Object Storage - S3] --> F
    K[Pub/Sub - Redis/Kafka] --> L[Recommendation Engine]
    L --> C
```

**What to Say:**
"I've separated the **Control Plane** (Metadata, Playlists, Search) from the **Data Plane** (Audio Delivery). The Data Plane uses a **CDN** to serve audio segments close to the user. The Control Plane uses **Microservices** to handle specific domains. We use **Redis** to maintain real-time playback state for cross-device synchronization."

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Audio Engine)

### LEVEL 2: EXPLANATION
"The **Music Repository** acts as the single source of truth, managing metadata and download status. The **Playback Manager** is a singleton that wraps the system audio engine, ensuring playback continues when the UI is backgrounded. It coordinates between the Repository (for URL/DRM) and the Audio Engine."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Media Controller:** **Media3 / MediaSession**.
- **Audio Engine:** **ExoPlayer** (supports HLS/Dash).
- **Service:** `MediaSessionService` for background playback.

**iOS (Swift):**
- **Media Controller:** **MPNowPlayingInfoCenter** & **MPRemoteCommandCenter**.
- **Audio Engine:** **AVPlayer**.
- **Service:** Background Audio Capability.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 8. SPECIFIC IMPLEMENTATION: AUDIO PLAYBACK & CACHING

### WHAT TO DRAW
UI (Play Button) → PlaybackManager → AudioEngine → (Buffer ⇄ Local Cache) ← CDN.

### WHAT TO SAY
"Audio playback must be robust. We use **Segmented Streaming** (HLS/Dash) even for audio. We implement a **Two-Layer Cache**:
1. **Memory Cache:** Decoded audio frames for the current track.
2. **Disk Cache:** Encrypted raw audio segments for recently played and downloaded tracks."

### IMPLEMENTATION EXAMPLE (Android Media3)
```kotlin
// In MusicService.kt (MediaSessionService)
val player = ExoPlayer.Builder(context)
    .setAudioAttributes(AudioAttributes.DEFAULT, true) // Handles Audio Focus
    .setHandleAudioBecomingNoisy(true) // Pause on headphone unplug
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(5000, 30000, 1000, 2500)
        .build())
    .build()

mediaSession = MediaSession.Builder(this, player).build()
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Home Discovery Feed (Personalized).
- Music Player (Play/Pause/Skip/Seek).
- Background Playback & Lock Screen Controls.
- Search (Artists, Albums, Tracks).
- Playlists (Create/Edit/Follow).
- Offline Downloads.

### NICE TO HAVE
- Social Feed (What friends are listening to).
- Real-time Lyrics.
- Spotify "Connect" (Cross-device control).
- Collaborative Playlists.

### OUT OF SCOPE
- Professional Music Production tools.
- Video Podcasts (focusing on Audio).
- Social Networking (Stories).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B --> C[Search/Discovery Service]
    B --> D[User/Playlist Service]
    B --> E[Playback Metadata Service]

    A <--> F[CDN - Audio Assets]
    C <--> G[(ElasticSearch - Catalog)]
    D <--> H[(SQL - User/Relations)]
    E <--> I[(Redis - Session/State)]

    J[Object Storage - S3] --> F
    K[Pub/Sub - Redis/Kafka] --> L[Recommendation Engine]
    L --> C
```

**What to Say:**
"I've separated the **Control Plane** (Metadata, Playlists, Search) from the **Data Plane** (Audio Delivery). The Data Plane uses a **CDN** to serve audio segments close to the user. The Control Plane uses **Microservices** to handle specific domains. We use **Redis** to maintain real-time playback state for cross-device synchronization."

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Audio Engine)

### LEVEL 2: EXPLANATION
"The **Music Repository** acts as the single source of truth, managing metadata and download status. The **Playback Manager** is a singleton that wraps the system audio engine, ensuring playback continues when the UI is backgrounded. It coordinates between the Repository (for URL/DRM) and the Audio Engine."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Media Controller:** **Media3 / MediaSession**.
- **Audio Engine:** **ExoPlayer** (supports HLS/Dash).
- **Service:** `MediaSessionService` for background playback.

**iOS (Swift):**
- **Media Controller:** **MPNowPlayingInfoCenter** & **MPRemoteCommandCenter**.
- **Audio Engine:** **AVPlayer**.
- **Service:** Background Audio Capability.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 8. SPECIFIC IMPLEMENTATION: AUDIO PLAYBACK & CACHING

### WHAT TO DRAW
UI (Play Button) → PlaybackManager → AudioEngine → (Buffer ⇄ Local Cache) ← CDN.

### WHAT TO SAY
"Audio playback must be robust. We use **Segmented Streaming** (HLS/Dash) even for audio. We implement a **Two-Layer Cache**:
1. **Memory Cache:** Decoded audio frames for the current track.
2. **Disk Cache:** Encrypted raw audio segments for recently played and downloaded tracks."

### IMPLEMENTATION EXAMPLE (Android Media3)
```kotlin
// In MusicService.kt (MediaSessionService)
val player = ExoPlayer.Builder(context)
    .setAudioAttributes(AudioAttributes.DEFAULT, true) // Handles Audio Focus
    .setHandleAudioBecomingNoisy(true) // Pause on headphone unplug
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(5000, 30000, 1000, 2500)
        .build())
    .build()

mediaSession = MediaSession.Builder(this, player).build()
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Latency:** Start audio playback in < 1s (Time to First Frame).
- **Availability:** 99.9% uptime.
- **Reliability:** Audio should not stutter during network transitions.
- **Mobile Specifics:**
    - **Battery:** Use hardware-accelerated audio decoding; minimize radio wake-ups.
    - **Memory:** Efficient image (Album Art) caching.
    - **Offline:** Browse library and play downloaded tracks without network.
    - **App Size:** Optimized binary size for global distribution.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B --> C[Search/Discovery Service]
    B --> D[User/Playlist Service]
    B --> E[Playback Metadata Service]

    A <--> F[CDN - Audio Assets]
    C <--> G[(ElasticSearch - Catalog)]
    D <--> H[(SQL - User/Relations)]
    E <--> I[(Redis - Session/State)]

    J[Object Storage - S3] --> F
    K[Pub/Sub - Redis/Kafka] --> L[Recommendation Engine]
    L --> C
```

**What to Say:**
"I've separated the **Control Plane** (Metadata, Playlists, Search) from the **Data Plane** (Audio Delivery). The Data Plane uses a **CDN** to serve audio segments close to the user. The Control Plane uses **Microservices** to handle specific domains. We use **Redis** to maintain real-time playback state for cross-device synchronization."

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Audio Engine)

### LEVEL 2: EXPLANATION
"The **Music Repository** acts as the single source of truth, managing metadata and download status. The **Playback Manager** is a singleton that wraps the system audio engine, ensuring playback continues when the UI is backgrounded. It coordinates between the Repository (for URL/DRM) and the Audio Engine."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Media Controller:** **Media3 / MediaSession**.
- **Audio Engine:** **ExoPlayer** (supports HLS/Dash).
- **Service:** `MediaSessionService` for background playback.

**iOS (Swift):**
- **Media Controller:** **MPNowPlayingInfoCenter** & **MPRemoteCommandCenter**.
- **Audio Engine:** **AVPlayer**.
- **Service:** Background Audio Capability.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 8. SPECIFIC IMPLEMENTATION: AUDIO PLAYBACK & CACHING

### WHAT TO DRAW
UI (Play Button) → PlaybackManager → AudioEngine → (Buffer ⇄ Local Cache) ← CDN.

### WHAT TO SAY
"Audio playback must be robust. We use **Segmented Streaming** (HLS/Dash) even for audio. We implement a **Two-Layer Cache**:
1. **Memory Cache:** Decoded audio frames for the current track.
2. **Disk Cache:** Encrypted raw audio segments for recently played and downloaded tracks."

### IMPLEMENTATION EXAMPLE (Android Media3)
```kotlin
// In MusicService.kt (MediaSessionService)
val player = ExoPlayer.Builder(context)
    .setAudioAttributes(AudioAttributes.DEFAULT, true) // Handles Audio Focus
    .setHandleAudioBecomingNoisy(true) // Pause on headphone unplug
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(5000, 30000, 1000, 2500)
        .build())
    .build()

mediaSession = MediaSession.Builder(this, player).build()
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 100M DAU.
- Average 120 mins music/day per user.
- Average song size: 5MB (128kbps).

**Calculation:**
1. **Total Songs Played/Day:** 100M * 30 songs (avg 4m/song) = 3 Billion songs/day.
2. **Total Bandwidth/Day:** 3B * 5MB = 15 Petabytes/day.
3. **API RPS:**
   - 100M users * 50 actions (search, play, skip, like) = 5 Billion actions/day.
   - 5B / 86,400 ≈ 58,000 avg RPS.
   - Peak RPS ≈ 300,000 (5x avg).
4. **Storage:**
   - 50M tracks * 5MB = 250 TB total catalog.
   - Metadata (JSON) is negligible compared to binary data.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B --> C[Search/Discovery Service]
    B --> D[User/Playlist Service]
    B --> E[Playback Metadata Service]

    A <--> F[CDN - Audio Assets]
    C <--> G[(ElasticSearch - Catalog)]
    D <--> H[(SQL - User/Relations)]
    E <--> I[(Redis - Session/State)]

    J[Object Storage - S3] --> F
    K[Pub/Sub - Redis/Kafka] --> L[Recommendation Engine]
    L --> C
```

**What to Say:**
"I've separated the **Control Plane** (Metadata, Playlists, Search) from the **Data Plane** (Audio Delivery). The Data Plane uses a **CDN** to serve audio segments close to the user. The Control Plane uses **Microservices** to handle specific domains. We use **Redis** to maintain real-time playback state for cross-device synchronization."

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Audio Engine)

### LEVEL 2: EXPLANATION
"The **Music Repository** acts as the single source of truth, managing metadata and download status. The **Playback Manager** is a singleton that wraps the system audio engine, ensuring playback continues when the UI is backgrounded. It coordinates between the Repository (for URL/DRM) and the Audio Engine."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Media Controller:** **Media3 / MediaSession**.
- **Audio Engine:** **ExoPlayer** (supports HLS/Dash).
- **Service:** `MediaSessionService` for background playback.

**iOS (Swift):**
- **Media Controller:** **MPNowPlayingInfoCenter** & **MPRemoteCommandCenter**.
- **Audio Engine:** **AVPlayer**.
- **Service:** Background Audio Capability.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 8. SPECIFIC IMPLEMENTATION: AUDIO PLAYBACK & CACHING

### WHAT TO DRAW
UI (Play Button) → PlaybackManager → AudioEngine → (Buffer ⇄ Local Cache) ← CDN.

### WHAT TO SAY
"Audio playback must be robust. We use **Segmented Streaming** (HLS/Dash) even for audio. We implement a **Two-Layer Cache**:
1. **Memory Cache:** Decoded audio frames for the current track.
2. **Disk Cache:** Encrypted raw audio segments for recently played and downloaded tracks."

### IMPLEMENTATION EXAMPLE (Android Media3)
```kotlin
// In MusicService.kt (MediaSessionService)
val player = ExoPlayer.Builder(context)
    .setAudioAttributes(AudioAttributes.DEFAULT, true) // Handles Audio Focus
    .setHandleAudioBecomingNoisy(true) // Pause on headphone unplug
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(5000, 30000, 1000, 2500)
        .build())
    .build()

mediaSession = MediaSession.Builder(this, player).build()
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 9. OFFLINE-FIRST DESIGN & SYNC

### DATA FLOW: DOWNLOADING AN ALBUM
1. **User Taps Download:** UI updates state to `DOWNLOADING`.
2. **Local DB:** Album metadata is marked `download_requested = true`.
3. **Background Task:**
   - **Android:** `WorkManager` or `DownloadService` (Media3).
   - **iOS:** `AVAssetDownloadURLSession`.
4. **Segment Fetching:** Audio segments are downloaded, encrypted, and stored in the app's internal storage.
5. **Conflict Resolution:** If the user modifies a playlist offline, we use **Last-Write-Wins** or **Semantic Merging** (CRDTs for collaborative playlists) when network returns.

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 10. API DESIGN

### 1. Fetch Discovery Feed (REST)
**GET** `/v1/browse/feed?cursor={cursor}`
**Response:**
```json
{
  "sections": [
    {
      "title": "Recently Played",
      "items": [{"id": "t1", "type": "track", "title": "Song A", "art": "..."}]
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Track Playback Info (REST)
**GET** `/v1/tracks/{id}/playback`
**Response:**
```json
{
  "stream_url": "https://cdn.com/stream.m3u8",
  "drm_token": "...",
  "bitrates": [96, 160, 320]
}
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 11. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Catalog Schema (NoSQL)
- `track_id` (PK)
- `album_id` (GSI)
- `artist_id` (GSI)
- `metadata` (Title, Duration, BPM, Key)
- `resource_urls` (Map of bitrate to URL)

**Why NoSQL?**
The music catalog is massive (80M+ tracks) and highly read-intensive. NoSQL provides horizontal scaling and low latency for attribute-based lookups (Artist/Album).

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.

## 12. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Player as PlaybackManager
    participant Repo as Repository
    participant API
    participant CDN

    User->>UI: Taps Track
    UI->>VM: play(trackId)
    VM->>Player: prepare(trackId)
    Player->>Repo: getMetadata(trackId)
    Repo-->>Player: Cached Metadata
    Player->>UI: Show Loading UI
    Player->>API: GET /playback/{id}
    API-->>Player: Stream URL (HLS)
    Player->>CDN: Fetch Master Manifest
    CDN-->>Player: Segment List
    Player->>Player: Start Buffering
    Player-->>UI: Update CurrentPosition
    Player->>User: Audio Starts
```

---

## 13. RELIABILITY & PERFORMANCE (MOBILE)

- **Audio Focus & Lifecycle:**
    - Handle interruptions (Calls, Alarms, Other Media).
    - **Duck Audio:** Temporarily lower volume for notifications.
    - **Noisy Audio:** Pause playback when headphones are unplugged.
- **Gapless Playback:**
    - Pre-fetch and buffer the *next* track manifest while the current one is at 95%.
    - Eliminate silence at start/end of tracks (Crossfade logic).
- **Time to First Frame (TTFF):**
    - Use low-bitrate initial segments (96kbps) for instant start, then upsample to 320kbps as buffer grows.

---

## 14. SECURITY & DRM

- **DRM (Digital Rights Management):** Use **Widevine** (Android) and **FairPlay** (iOS) for premium content. Audio segments are encrypted (AES-128).
- **Signed URLs:** Prevent unauthorized access to CDN assets by using time-limited signatures.
- **Root/Jailbreak Detection:** Block offline downloads on compromised devices to prevent rippers.

---

## 15. TESTING STRATEGY

```
             E2E (User Flow)
          UI Tests (Player States)
       Integration (Repo + Playback)
          Unit Tests (Sync Logic, ABR)
```

- **Unit Test:** Test playlist sync conflict resolution (CRDT/LWW).
- **Integration Test:** Verify `PlaybackManager` transitions from `BUFFERING` to `PLAYING`.
- **UI Test:** Screenshot test for lock screen controls (MediaSession).

---

## 16. TRADE-OFFS

| Decision | Why | Alternative | Trade-off |
| :--- | :--- | :--- | :--- |
| **Client-side ABR** | Real-time reaction to network. | Server-side | Higher client complexity but better UX. |
| **NoSQL Catalog** | Scaling and read latency. | Relational DB | Scaling millions of rows for search is harder in SQL. |
| **CRDT for Playlists** | Smooth collaborative editing. | LWW | CRDT is complex to implement but avoids data loss. |

---

## 17. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Spotify Connect" (Cross-device)?**
*A:* Use a **WebSocket** or **Long-Polling** session. Every playback action (Pause/Skip) is sent to a **Presence/Session Service** via the API, which broadcasts the event to all other active devices registered to the same user.

**Q: Why use HLS for audio?**
*A:* HLS allows **Adaptive Bitrate Switching**. If a user enters a tunnel, we drop from 320kbps to 96kbps without stopping the music. It also allows us to leverage standard **CDN Caching** for segments.

---

## 18. SENIOR SIGNALS (GO BEYOND JUNIOR)
- ✅ Discusses **Audio Focus** and **Becoming Noisy** handling.
- ✅ Mentions **Gapless Playback** and **Crossfading** as core audio UX.
- ✅ Understands **CRDTs** for collaborative playlist synchronization.
- ✅ Prioritizes **Battery Efficiency** via Hardware-accelerated decoding.
- ✅ Handles **DRM** and **Encrypted Caching** for legal compliance.

---

## 19. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarification (DAU, Offline, Sync).
- **5-10m:** Capacity Estimation (Storage, RPS, Bandwidth).
- **10-25m:** High-Level Arch & Mobile Repository Pattern.
- **25-35m:** Deep Dive: **Audio Playback Manager** & **Offline Sync**.
- **35-45m:** Performance (TTFF), Reliability, and Trade-offs.

---

## 20. ONE-PAGE CHEAT SHEET

- **Goal:** Spotify-like app, 100M DAU, Offline support.
- **Mobile:** Media3/ExoPlayer (Android), AVFoundation (iOS), Room/CoreData.
- **Backend:** API Gateway, NoSQL Catalog (Cassandra), Redis (Session), CDN.
- **Networking:** HLS/Dash for ABR, WebSockets for Connect.
- **Offline:** Widevine/FairPlay, Background Sync, CRDT for playlists.
- **Metrics:** TTFF (<1s), Buffer Ratio, Battery Impact.
