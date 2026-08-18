# Mobile System Design Interview Guide: Video Streaming App (YouTube/Netflix)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[Playback/Discovery Service]
    B --> D[Upload/Transcoding Service]
    B --> E[User/Social Service]

    A <--> F[CDN - Video Content]
    C <--> G[(Redis - Cache/History)]
    C <--> H[(NoSQL - Video Metadata)]
    D --> I[(Object Storage - S3/GCS)]
    I --> F

    E <--> J[(SQL - User Data)]
    K[Push Notification Service] --> A
```

**What to Say:**
"The architecture separates the **Control Plane** (Metadata, API, Social) from the **Data Plane** (Video Content Delivery). The Data Plane relies on a **CDN** to serve video segments from the edge, while the Control Plane uses microservices to manage business logic. We use **Object Storage** for master video files and a **Transcoding Pipeline** to generate multiple bitrates (ABR)."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Video Player)

### LEVEL 2: EXPLANATION
"The **Video Repository** is the single source of truth. It manages video metadata, watch status, and offline downloads. The UI observes state from the **ViewModel**, which interacts with the Repository. The actual **Video Player** (ExoPlayer/AVPlayer) is managed within a dedicated Playback Manager or via the Repository for playback URL resolution."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + `LazyColumn`.
- **State:** ViewModel + `StateFlow`.
- **Media:** **Media3 / ExoPlayer** for playback.
- **Local DB:** Room (Metadata & Download status).
- **Network:** Retrofit + OkHttp.

**iOS (Swift):**
- **UI:** SwiftUI + `List`.
- **Media:** **AVFoundation** (AVPlayer, AVPlayerItem).
- **Local DB:** SwiftData / Core Data.
- **Network:** URLSession.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 1. PROBLEM STATEMENT
We are building a video streaming platform that allows users to browse, watch, and download video content. The system must handle millions of concurrent users across diverse network conditions.

- **Users:** Global audience, varying device capabilities and network speeds.
- **Primary Journey:** Open app → Browse feed → Search/Select video → Play video (ABR) → Like/Comment → Download for offline.
- **Challenges:** High bandwidth consumption, low-latency playback (TTFF - Time to First Frame), battery-efficient decoding, and large-scale data synchronization.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[Playback/Discovery Service]
    B --> D[Upload/Transcoding Service]
    B --> E[User/Social Service]

    A <--> F[CDN - Video Content]
    C <--> G[(Redis - Cache/History)]
    C <--> H[(NoSQL - Video Metadata)]
    D --> I[(Object Storage - S3/GCS)]
    I --> F

    E <--> J[(SQL - User Data)]
    K[Push Notification Service] --> A
```

**What to Say:**
"The architecture separates the **Control Plane** (Metadata, API, Social) from the **Data Plane** (Video Content Delivery). The Data Plane relies on a **CDN** to serve video segments from the edge, while the Control Plane uses microservices to manage business logic. We use **Object Storage** for master video files and a **Transcoding Pipeline** to generate multiple bitrates (ABR)."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Video Player)

### LEVEL 2: EXPLANATION
"The **Video Repository** is the single source of truth. It manages video metadata, watch status, and offline downloads. The UI observes state from the **ViewModel**, which interacts with the Repository. The actual **Video Player** (ExoPlayer/AVPlayer) is managed within a dedicated Playback Manager or via the Repository for playback URL resolution."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + `LazyColumn`.
- **State:** ViewModel + `StateFlow`.
- **Media:** **Media3 / ExoPlayer** for playback.
- **Local DB:** Room (Metadata & Download status).
- **Network:** Retrofit + OkHttp.

**iOS (Swift):**
- **UI:** SwiftUI + `List`.
- **Media:** **AVFoundation** (AVPlayer, AVPlayerItem).
- **Local DB:** SwiftData / Core Data.
- **Network:** URLSession.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Video types?** | Long-form (Movies) vs Short-form (TikTok). | Both, focusing on VOD (Video on Demand). |
| **Real-time / Live?** | Dictates low-latency protocols (WebRTC/LL-HLS). | Primarily VOD, but extensible to Live. |
| **User Uploads?** | Influences transcoding and storage logic. | Primarily consumption-focused app. |
| **Resolution?** | 4K/HDR vs 720p (Bandwidth impact). | Up to 4K, using Adaptive Bitrate (ABR). |
| **Offline support?** | Local storage and DRM requirements. | Yes, full download support. |
| **Monetization?** | Ads vs Subscriptions (DRM complexity). | Freemium (Ads + Subscription for DRM). |
| **Social features?** | Read/Write ratio for comments/likes. | Yes: Likes, Comments, Subscriptions. |
| **Cross-device?** | Watch history and position sync. | Yes, primary mobile + web/TV. |

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[Playback/Discovery Service]
    B --> D[Upload/Transcoding Service]
    B --> E[User/Social Service]

    A <--> F[CDN - Video Content]
    C <--> G[(Redis - Cache/History)]
    C <--> H[(NoSQL - Video Metadata)]
    D --> I[(Object Storage - S3/GCS)]
    I --> F

    E <--> J[(SQL - User Data)]
    K[Push Notification Service] --> A
```

**What to Say:**
"The architecture separates the **Control Plane** (Metadata, API, Social) from the **Data Plane** (Video Content Delivery). The Data Plane relies on a **CDN** to serve video segments from the edge, while the Control Plane uses microservices to manage business logic. We use **Object Storage** for master video files and a **Transcoding Pipeline** to generate multiple bitrates (ABR)."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Video Player)

### LEVEL 2: EXPLANATION
"The **Video Repository** is the single source of truth. It manages video metadata, watch status, and offline downloads. The UI observes state from the **ViewModel**, which interacts with the Repository. The actual **Video Player** (ExoPlayer/AVPlayer) is managed within a dedicated Playback Manager or via the Repository for playback URL resolution."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + `LazyColumn`.
- **State:** ViewModel + `StateFlow`.
- **Media:** **Media3 / ExoPlayer** for playback.
- **Local DB:** Room (Metadata & Download status).
- **Network:** Retrofit + OkHttp.

**iOS (Swift):**
- **UI:** SwiftUI + `List`.
- **Media:** **AVFoundation** (AVPlayer, AVPlayerItem).
- **Local DB:** SwiftData / Core Data.
- **Network:** URLSession.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Home Feed (Trending/Recommendations).
- Video Search.
- High-quality Playback with Adaptive Bitrate (ABR).
- Watch History & "Continue Watching".
- Offline Downloads.
- Likes, Comments, and Subscriptions.

### NICE TO HAVE
- Picture-in-Picture (PiP).
- Casting (Chromecast/AirPlay).
- Live Chat for Live streams.
- Playlists/Watch Later.

### OUT OF SCOPE
- Professional Video Editing tools.
- Social Networking (Stories/Reels).
- VR/360-degree video.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[Playback/Discovery Service]
    B --> D[Upload/Transcoding Service]
    B --> E[User/Social Service]

    A <--> F[CDN - Video Content]
    C <--> G[(Redis - Cache/History)]
    C <--> H[(NoSQL - Video Metadata)]
    D --> I[(Object Storage - S3/GCS)]
    I --> F

    E <--> J[(SQL - User Data)]
    K[Push Notification Service] --> A
```

**What to Say:**
"The architecture separates the **Control Plane** (Metadata, API, Social) from the **Data Plane** (Video Content Delivery). The Data Plane relies on a **CDN** to serve video segments from the edge, while the Control Plane uses microservices to manage business logic. We use **Object Storage** for master video files and a **Transcoding Pipeline** to generate multiple bitrates (ABR)."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Video Player)

### LEVEL 2: EXPLANATION
"The **Video Repository** is the single source of truth. It manages video metadata, watch status, and offline downloads. The UI observes state from the **ViewModel**, which interacts with the Repository. The actual **Video Player** (ExoPlayer/AVPlayer) is managed within a dedicated Playback Manager or via the Repository for playback URL resolution."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + `LazyColumn`.
- **State:** ViewModel + `StateFlow`.
- **Media:** **Media3 / ExoPlayer** for playback.
- **Local DB:** Room (Metadata & Download status).
- **Network:** Retrofit + OkHttp.

**iOS (Swift):**
- **UI:** SwiftUI + `List`.
- **Media:** **AVFoundation** (AVPlayer, AVPlayerItem).
- **Local DB:** SwiftData / Core Data.
- **Network:** URLSession.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Latency:** Start playback in < 2s (Time to First Frame).
- **Availability:** 99.9% uptime.
- **Consistency:** Eventual consistency for likes/views, but strong consistency for watch position.
- **Offline Behavior:** Browse cached metadata; play downloaded content securely.
- **Mobile Specifics:**
    - **Battery:** Use hardware-accelerated decoding (H.264/HEVC/VP9).
    - **Memory:** Efficient thumbnail caching and video segment buffering.
    - **Network:** Data-saver mode; pre-fetching next video metadata.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[Playback/Discovery Service]
    B --> D[Upload/Transcoding Service]
    B --> E[User/Social Service]

    A <--> F[CDN - Video Content]
    C <--> G[(Redis - Cache/History)]
    C <--> H[(NoSQL - Video Metadata)]
    D --> I[(Object Storage - S3/GCS)]
    I --> F

    E <--> J[(SQL - User Data)]
    K[Push Notification Service] --> A
```

**What to Say:**
"The architecture separates the **Control Plane** (Metadata, API, Social) from the **Data Plane** (Video Content Delivery). The Data Plane relies on a **CDN** to serve video segments from the edge, while the Control Plane uses microservices to manage business logic. We use **Object Storage** for master video files and a **Transcoding Pipeline** to generate multiple bitrates (ABR)."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Video Player)

### LEVEL 2: EXPLANATION
"The **Video Repository** is the single source of truth. It manages video metadata, watch status, and offline downloads. The UI observes state from the **ViewModel**, which interacts with the Repository. The actual **Video Player** (ExoPlayer/AVPlayer) is managed within a dedicated Playback Manager or via the Repository for playback URL resolution."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + `LazyColumn`.
- **State:** ViewModel + `StateFlow`.
- **Media:** **Media3 / ExoPlayer** for playback.
- **Local DB:** Room (Metadata & Download status).
- **Network:** Retrofit + OkHttp.

**iOS (Swift):**
- **UI:** SwiftUI + `List`.
- **Media:** **AVFoundation** (AVPlayer, AVPlayerItem).
- **Local DB:** SwiftData / Core Data.
- **Network:** URLSession.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 100M DAU.
- Average 30 mins video watched/day per user.
- Peak Load = 5x Average.

**Calculation:**
1. **Total Minutes/Day:** 100M * 30 = 3 Billion minutes/day.
2. **Average Bandwidth:** 1080p @ 5 Mbps.
3. **Total Data Transferred/Day:** 3B mins * 60s * 0.625 MB/s (5Mbps) ≈ 112.5 Petabytes/day.
4. **Metadata RPS:**
   - 100M users * 20 actions (browse, like, history) = 2 Billion actions/day.
   - 2B / 86,400 ≈ 23,000 avg RPS.
   - Peak RPS ≈ 115,000.
5. **Storage:**
   - 1M new videos/day @ 500MB (multi-bitrate versions).
   - 500 TB/day storage growth.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Load Balancer]
    B <--> C[Playback/Discovery Service]
    B --> D[Upload/Transcoding Service]
    B --> E[User/Social Service]

    A <--> F[CDN - Video Content]
    C <--> G[(Redis - Cache/History)]
    C <--> H[(NoSQL - Video Metadata)]
    D --> I[(Object Storage - S3/GCS)]
    I --> F

    E <--> J[(SQL - User Data)]
    K[Push Notification Service] --> A
```

**What to Say:**
"The architecture separates the **Control Plane** (Metadata, API, Social) from the **Data Plane** (Video Content Delivery). The Data Plane relies on a **CDN** to serve video segments from the edge, while the Control Plane uses microservices to manage business logic. We use **Object Storage** for master video files and a **Transcoding Pipeline** to generate multiple bitrates (ABR)."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API + Video Player)

### LEVEL 2: EXPLANATION
"The **Video Repository** is the single source of truth. It manages video metadata, watch status, and offline downloads. The UI observes state from the **ViewModel**, which interacts with the Repository. The actual **Video Player** (ExoPlayer/AVPlayer) is managed within a dedicated Playback Manager or via the Repository for playback URL resolution."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **UI:** Jetpack Compose + `LazyColumn`.
- **State:** ViewModel + `StateFlow`.
- **Media:** **Media3 / ExoPlayer** for playback.
- **Local DB:** Room (Metadata & Download status).
- **Network:** Retrofit + OkHttp.

**iOS (Swift):**
- **UI:** SwiftUI + `List`.
- **Media:** **AVFoundation** (AVPlayer, AVPlayerItem).
- **Local DB:** SwiftData / Core Data.
- **Network:** URLSession.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 8. SPECIFIC IMPLEMENTATION: ADAPTIVE BITRATE (ABR)

### WHAT TO DRAW
Player (Monitor Bandwidth) → Select Representation (720p vs 1080p) → Fetch Segment (Chunk) → Buffer → Render.

### WHAT TO SAY
"We use **Adaptive Bitrate (ABR)** protocols like **HLS (HTTP Live Streaming)** or **DASH**. The video is split into small segments (e.g., 2-6 seconds). The mobile client's **ABR algorithm** dynamically monitors network throughput and selects the best representation to prevent buffering."

### IMPLEMENTATION (Android Media3/ExoPlayer)
```kotlin
val player = ExoPlayer.Builder(context)
    .setTrackSelector(DefaultTrackSelector(context))
    .setLoadControl(DefaultLoadControl.Builder()
        .setBufferDurationsMs(15000, 50000, 2500, 5000)
        .build())
    .build()

// HLS Source
val mediaItem = MediaItem.fromUri("https://cdn.example.com/video/master.m3u8")
player.setMediaItem(mediaItem)
player.prepare()
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 9. CACHING STRATEGY

### WHAT TO SAY
"Caching happens at three levels:
1. **Metadata Cache:** Store video descriptions and thumbnails locally (Room + Glide/Coil).
2. **Buffer Cache:** Pre-fetch the next 10-30 seconds of the *current* video.
3. **Pre-warming:** While the user is browsing the feed, we pre-fetch the **Master Playlist (m3u8)** of the top recommendation to reduce 'Time to First Frame'."

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 10. OFFLINE DOWNLOADS & DRM

### DATA FLOW: DOWNLOADING
1. **User Taps Download:** App selects desired quality (e.g., 720p).
2. **Local DB:** Create entry in `DownloadTable` (Status: PENDING).
3. **Sync Service:** **WorkManager** (Android) or **BackgroundTasks** (iOS) starts downloading segments one by one.
4. **DRM License:** Fetch **Widevine/FairPlay** license to allow offline playback.
5. **Storage:** Encrypted local storage.

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---

## 11. DATA FLOW: PLAYBACK INITIALIZATION

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as ViewModel
    participant Repo as Repository
    participant API
    participant CDN
    participant Player

    User->>UI: Taps Video
    UI->>VM: loadVideo(id)
    VM->>Repo: getPlaybackInfo(id)
    Repo->>API: GET /v1/video/{id}/playback
    API-->>Repo: Master Playlist URL (HLS)
    Repo-->>VM: PlaybackData
    VM->>Player: setMediaItem(url)
    Player->>CDN: Request m3u8
    CDN-->>Player: Manifest Data
    Player->>Player: ABR Algorithm (Selects 480p)
    Player->>CDN: Request Segment 1 (480p)
    CDN-->>Player: Video Chunk
    Player->>UI: Render First Frame
```

---

## 12. API DESIGN

### 1. Fetch Feed (REST)
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "videos": [
    {
      "id": "vid_123",
      "title": "System Design Basics",
      "thumbnail_url": "...",
      "duration": 600,
      "views": "1.2M",
      "creator": { "id": "u_456", "name": "CodeMaster" }
    }
  ],
  "next_cursor": "abc"
}
```

### 2. Get Playback Info (REST)
**GET** `/v1/videos/{id}/playback`
**Response:**
```json
{
  "hls_url": "https://cdn.com/master.m3u8",
  "drm_type": "WIDEVINE",
  "license_server": "...",
  "subtitles": [...]
}
```

---

## 13. DATA MODEL (NOSQL - CASSANDRA/DYNAMODB)

### Video Entity
- `video_id` (Partition Key)
- `creator_id`
- `metadata` (Title, Desc, Tags)
- `media_refs` (Links to S3 for different resolutions)
- `stats` (Views, Likes - eventually consistent)

**Why NoSQL?**
Metadata for millions of videos is highly read-intensive. NoSQL allows horizontal scaling and high throughput for feed retrieval. Relational integrity isn't strictly needed for metadata.

---

## 14. RELIABILITY & PERFORMANCE (MOBILE)

- **Time to First Frame (TTFF):**
    - Pre-warm the player engine.
    - Use low-latency HLS/DASH.
    - Optimize CDN edge location.
- **Battery Efficiency:**
    - Use **Hardware Decoding** (H.264/HEVC). Software decoding is CPU-heavy.
- **Error Handling:**
    - If a segment fails to load, retry with exponential backoff.
    - If 1080p is slow, immediately drop to 480p without stopping the player.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Watch History" sync?**
*A:* Every 30 seconds, the app sends a "Heartbeat" API call with the current playhead position. On app launch, we fetch the `last_watched_position` from the metadata API to allow "Continue Watching".

**Q: Why CDN over direct server streaming?**
*A:* CDNs reduce latency by serving data from the geographically closest edge server. They also offload traffic from the application servers, which is crucial for high-bandwidth video data.

**Q: How do you handle massive live streams?**
*A:* We use a **fan-out** strategy. The stream is transcoded and pushed to multiple CDN nodes. For the chat, we use WebSockets with load-balanced nodes and a pub/sub system (Redis) to distribute messages.

---
