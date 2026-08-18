# Mobile System Design Interview Guide: News Feed Application (Facebook/Instagram/LinkedIn)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 1. PROBLEM STATEMENT
We are designing a News Feed application where users can see a scrollable list of posts (text, images, videos) from people or pages they follow.

- **Users:** Global scale, ranging from low-end to flagship devices.
- **Primary Journey:** Open App → Render Feed → Scroll → Like/Comment → Post New Content.
- **Challenges:** Smooth scrolling (60fps), rapid cold start, massive data fan-out, and inconsistent network conditions.

---

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Number of Users?** | Dictates scale and feed computation. | 10M DAU. |
| **Media Types?** | Influences caching and bandwidth. | Text, Images, and Video. |
| **Feed Ranking?** | Simple chronological vs. Algorithmic. | Algorithmic (Engagement-based). |
| **Offline Support?** | Local persistence requirement. | Yes, read cached feed + queue likes. |
| **Search?** | Indexing requirements. | Out of scope. |
| **Ad Integration?** | Business requirements. | Mention high-level placement logic. |

---

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Display a feed of posts from followed users.
- Support text, image, and video content.
- Like and Comment on posts.
- Create new posts (Text + Media).
- Pagination (Infinite Scroll).

### NICE TO HAVE
- Real-time notifications for likes/comments.
- Feed pre-fetching (Predictive loading).
- Video auto-play on scroll.

### OUT OF SCOPE
- User search.
- Recommendation engine (ML model internals).
- Messaging / Chat.

---

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Performance:** 60fps scrolling (no jank).
- **Latency:** < 2s for fresh feed on cold start.
- **Reliability:** 99.9% uptime.
- **Mobile Specifics:**
    - **Battery:** Minimize radio wake-ups for background sync.
    - **Memory:** Aggressive bitmap recycling for image-heavy feeds.
    - **Disk:** Limit local cache size (e.g., 200MB).
    - **Data:** Adaptive image quality (High/Low) based on network.

---

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 10M DAU.
- Average 20 feed refreshes/day.
- Average 50 posts viewed/day.

**Calculation:**
1. **Total Feed Requests:** 10M * 20 = 200 Million requests/day.
2. **Average RPS:** 200M / 86,400 ≈ 2,300 requests/sec.
3. **Peak RPS (5x):** ≈ 11,500 requests/sec.
4. **Storage (User-side):**
   - 1 Post Metadata (Text, IDs) ≈ 2KB.
   - 50 Posts cached ≈ 100KB per user.
5. **Storage (Backend):**
   - 1M new posts/day * 2KB ≈ 2GB/day (Metadata only).
   - Media (Images/Video) stored in S3, metadata in DB.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / Edge Cache]
    B --> C[Feed Service]
    B --> D[Post Service]
    B --> E[User/Graph Service]

    C <--> F[(Redis - Precomputed Feeds)]
    D --> G[(NoSQL - Post Store)]
    E --> H[(Graph DB - Following)]

    D --> I[Async Queue - Kafka]
    I --> J[Feed Fan-out Worker]
    J --> F

    B --> K[Media Service]
    K --> L[Object Storage/CDN]
```

---

## 7. MOBILE ARCHITECTURE (THE CLEAN REPOSITORY)

### LEVEL 1: WHITEBOARD
UI → ViewModel → UseCase → Repository → (Local Room/CoreData + Remote API)

### LEVEL 2: EXPLANATION
"The **Repository** manages data synchronization. On app launch, it serves the **cached feed** immediately for instant UI. Simultaneously, it triggers a network request to fetch 'Newer' posts. Once received, it updates the Local DB, and the UI (observing a Flow/Stream) updates automatically."

### LEVEL 3: IMPLEMENTATION

**Android (Kotlin):**
- **Architecture:** MVVM + Paging 3.
- **Image Loading:** Coil (Coroutines-based, lifecycle-aware).
- **Video:** ExoPlayer with SurfaceView recycling.

**iOS (Swift):**
- **Architecture:** MVVM + AsyncSequence.
- **Image Loading:** SDWebImage or Kingfisher.
- **Video:** AVPlayerLayer in UICollectionViewCells.

---

## 8. SPECIFIC IMPLEMENTATION: FEED PAGINATION

### WHAT TO DRAW
UI (Scroll to Bottom) → PagingSource → API (with `next_cursor`) → Response → Local DB Insert → UI Diffing.

### WHAT TO SAY
"We use **Cursor Pagination**. Unlike Page numbers, cursors (usually a timestamp or unique ID) prevent duplicate items or gaps when new posts are inserted at the top while a user is scrolling."

### CODE SNIPPET (Android Paging 3 RemoteMediator)
```kotlin
class FeedRemoteMediator(private val api: FeedApi, private val db: FeedDatabase) : RemoteMediator<Int, PostEntity>() {
    override suspend fun load(loadType: LoadType, state: PagingState<Int, PostEntity>): MediatorResult {
        val cursor = when (loadType) {
            LoadType.APPEND -> state.lastItemOrNull()?.id
            else -> null
        }
        val response = api.getFeed(cursor = cursor)
        db.withTransaction {
            if (loadType == LoadType.REFRESH) db.postDao().clearAll()
            db.postDao().insertAll(response.posts)
        }
        return MediatorResult.Success(endOfPaginationReached = response.posts.isEmpty())
    }
}
```

---

## 9. OFFLINE & CONSISTENCY (LIKE/UNLIKE)

### THE "OPTIMISTIC UI" PATTERN
1. **User Taps Like.**
2. **UI:** Instantly toggles color and increments count.
3. **Local DB:** Update `isLiked = true`, `likeCount += 1`, and add to `PendingActions` table.
4. **Sync Worker:** Attempts to call API.
   - **Success:** Clear from `PendingActions`.
   - **Failure:** Retry with exponential backoff.
   - **Critical Failure:** Rollback Local DB, UI reverts (show error toast).

---

## 10. IMAGE OPTIMIZATION (THE MOBILE WAY)

### THREE-LAYER CACHING
1. **Memory Cache:** LRU cache for immediate access (decoded Bitmaps).
2. **Disk Cache:** Persistent storage of compressed images.
3. **CDN:** Edge servers for low-latency network fetches.

### STRATEGIES
- **Downsampling:** Only load a bitmap size that matches the `ImageView` dimensions.
- **Progressive JPEGs:** Show a blurry version while high-res loads.
- **WebP:** Use WebP format to save 30% bandwidth compared to JPEG.

---

## 11. API DESIGN (REST)

### 1. Get Feed
**GET** `/v1/feed?cursor={cursor}&limit=20`
**Response:**
```json
{
  "posts": [
    { "id": "p123", "author": "User A", "content": "Hello!", "media_url": "...", "likes": 42 }
  ],
  "next_cursor": "p124"
}
```

### 2. Create Post
**POST** `/v1/posts`
**Request:** `{ "text": "...", "media_ids": ["m1"] }`

---

## 12. DATA MODEL (POST ENTITY)

- `post_id` (PK)
- `user_id` (FK)
- `content_type` (TEXT, IMAGE, VIDEO)
- `content_body` (Text content or JSON metadata)
- `media_urls` (List of URLs)
- `engagement` (Likes, Comments count)
- `created_at` (Indexed for chronological fallback)

---

## 13. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle "Pull to Refresh"?**
*A:* We call the API with `LoadType.REFRESH`. This fetches the latest items, clears the local cache for the first page, and prepends new items. We use a shimmer effect or a progress spinner for perceived latency.

**Q: How do you prevent "Jank" while scrolling?**
*A:* 1. Move image decoding to background threads. 2. Use fixed-height containers or aspect-ratio-based layouts to prevent "Layout Thrashing". 3. Prefetch the next page before the user hits the bottom.

**Q: Why NoSQL for Posts?**
*A:* Posts are largely independent and write-heavy. NoSQL (like Cassandra) allows horizontal scaling and high availability. Relational joins aren't needed for fetching a precomputed list of Post IDs.

---

## 14. SENIOR SIGNALS
- ✅ Discusses **Feed Pre-computation** (Fan-out on write).
- ✅ Mentions **Idempotency** for post creation (client-generated UUID).
- ✅ Explains **Adaptive Bitrate Streaming (ABR)** for video (HLS/DASH).
- ✅ Prioritizes **Main Thread hygiene** (no heavy lifting in `onBindViewHolder`).

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (DAU? Algorithmic? Media types?).
- **5-10m:** Scale & Capacity (RPS, Bandwidth).
- **10-25m:** High-level Arch & Feed Fan-out logic.
- **25-35m:** Mobile Deep Dive: Caching, Pagination, 60fps scrolling.
- **35-45m:** Reliability, Security, and Trade-offs (Pull vs Push model).
