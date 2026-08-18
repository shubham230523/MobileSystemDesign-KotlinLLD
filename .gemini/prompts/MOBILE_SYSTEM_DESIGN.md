# MOBILE SYSTEM DESIGN INTERVIEW — 3–6 YOE
# ONE-CLICK MASTER PROMPT

Create a complete, senior-leaning but practical **Mobile System Design Interview Guide** for:

TOPIC: {{TOPIC}}

TARGET EXPERIENCE:
3–6 years

PLATFORM:
General Mobile
(Android/iOS concepts should be used where implementation details are helpful)

INTERVIEW DURATION:
45–60 minutes

============================================================
GOAL
============================================================

The goal is NOT to create a generic backend system-design article.

Create a practical interview guide that helps a 3–6 YOE Mobile Engineer answer a real system-design interview.

The candidate should be able to:

1. Understand the requirements.
2. Ask good clarification questions.
3. Estimate scale.
4. Draw the architecture on a whiteboard.
5. Explain mobile architecture.
6. Explain backend architecture at an appropriate level.
7. Explain API and data flow.
8. Explain caching and offline behavior.
9. Explain pagination and synchronization.
10. Discuss performance, reliability and security.
11. Explain important implementation details.
12. Discuss trade-offs.
13. Handle interviewer follow-up questions.
14. Finish the design within 45–60 minutes.

The output should feel like:

"Here is exactly what I would draw, say, implement and defend in the interview."

NOT:

"Here is a textbook explanation of distributed systems."

============================================================
OUTPUT FORMAT
============================================================

Create a professional PDF-ready document.

Prefer:

- Landscape A4/Letter for architecture pages
- Clear diagrams
- Whiteboard-style architecture
- Tables
- Sequence diagrams
- Data-flow diagrams
- State diagrams
- API examples
- Code snippets
- Decision tables
- Interview talking points

Avoid large walls of text.

Every major architecture section should have:

1. WHAT TO DRAW
2. WHAT TO SAY
3. WHY
4. IMPLEMENTATION EXAMPLE
5. TRADE-OFF
6. INTERVIEW FOLLOW-UP

============================================================
IMPORTANT — THREE LEVELS OF DEPTH
============================================================

For every major topic, provide three levels.

LEVEL 1 — WHITEBOARD

What should I draw in 2–5 minutes?

LEVEL 2 — EXPLANATION

What should I explain to the interviewer?

LEVEL 3 — IMPLEMENTATION

How could this actually be implemented in a mobile application?

Example:

LEVEL 1:

UI
 ↓
ViewModel
 ↓
Repository
 ↓
API + Local DB

LEVEL 2:

"The repository abstracts the data sources and allows the UI to consume
cached data while synchronizing with the server."

LEVEL 3:

Android:
ViewModel + StateFlow + Repository + Room + Retrofit

iOS:
SwiftUI + ObservableObject/Observation + Repository + Core Data/SwiftData + URLSession

General Mobile:
Presentation → Domain → Repository → Local/Remote Data Sources

============================================================
1. PROBLEM STATEMENT
============================================================

Start with a concise explanation of the system.

Include:

- What are we building?
- Who are the users?
- What is the primary user journey?
- What makes the system challenging?

Keep this to approximately 1 page.

============================================================
2. CLARIFYING QUESTIONS
============================================================

Before designing, provide 8–12 questions a candidate should ask.

Examples:

- How many users?
- What platforms?
- Is offline support required?
- Is real-time behavior required?
- How fresh must the data be?
- What is the read/write ratio?
- What is the expected latency?
- Are notifications required?
- Are media uploads required?
- What happens when network connectivity is lost?

For each question explain:

WHY AM I ASKING THIS?

Then provide reasonable assumptions if the interviewer says:

"Make reasonable assumptions."

============================================================
3. FUNCTIONAL REQUIREMENTS
============================================================

Separate:

MUST HAVE

NICE TO HAVE

OUT OF SCOPE

Do not over-design.

Explain which requirements are important for the interview.

============================================================
4. NON-FUNCTIONAL REQUIREMENTS
============================================================

Discuss:

- Latency
- Availability
- Scalability
- Reliability
- Consistency
- Offline behavior
- Battery
- Memory
- Network efficiency
- Security
- Privacy
- Accessibility
- Observability

For mobile systems specifically discuss:

- Cold start
- App lifecycle
- Process death
- Background restrictions
- Poor network
- Battery constraints
- Memory pressure
- UI performance

============================================================
5. CAPACITY ESTIMATION
============================================================

Provide realistic assumptions.

Calculate:

- DAU
- MAU
- Concurrent users
- Requests/day
- Average RPS
- Peak RPS
- Read/write ratio
- Storage growth
- Bandwidth

Show the calculation step by step.

Example:

10M DAU
×
20 feed requests/day
=
200M requests/day

200M / 86,400
≈
2,315 average RPS

Assume 5x peak:

≈
11,575 peak RPS

Make the numbers reasonable rather than unnecessarily complicated.

============================================================
6. HIGH-LEVEL ARCHITECTURE
============================================================

Create the main architecture diagram.

Example:

                  MOBILE CLIENT
                       |
                       v
                API Gateway
                       |
          +------------+-------------+
          |            |             |
          v            v             v
       User         Feed         Content
      Service      Service       Service
          |            |             |
          +------------+-------------+
                       |
                 Cache / DB
                       |
                Async Queue
                       |
                    Workers

Adapt the diagram to the actual problem.

Show:

- Mobile client
- API gateway
- Services
- Cache
- Database
- Queue
- Object storage
- CDN
- Notification service
- Search
- Analytics

ONLY include components that are justified.

============================================================
7. MOBILE ARCHITECTURE
============================================================

This is one of the most important sections.

Use a platform-neutral architecture:

UI
 ↓
Presentation / ViewModel
 ↓
Use Case / Domain
 ↓
Repository
 ↓
+-------------------+
|                   |
Local Data       Remote API
|                   |
Database          Network
                   |
                Backend

Explain:

- UI state
- User events
- ViewModel/presentation state
- Domain/business logic
- Repository
- Local database
- API client
- Synchronization

============================================================
8. PLATFORM IMPLEMENTATION EXAMPLES
============================================================

For important mobile concepts, provide implementation examples for:

ANDROID

Use modern Android approaches such as:

- Kotlin
- Jetpack Compose
- ViewModel
- StateFlow
- Coroutines
- Room
- Retrofit/OkHttp
- Paging 3
- WorkManager
- Hilt/Dagger

iOS

Where relevant show:

- Swift
- SwiftUI
- Observation / ObservableObject
- async/await
- URLSession
- SwiftData/Core Data
- BackgroundTasks
- dependency injection

Do NOT force both platforms into every section.

Only show platform-specific implementation when it adds value.

============================================================
9. SPECIFIC IMPLEMENTATION EXAMPLES
============================================================

THIS SECTION IS REQUIRED.

For every major architectural component, provide at least one concrete implementation example.

Examples:

------------------------------------------
A. PAGINATION
------------------------------------------

Architecture:

Feed
 ↓
Cursor
 ↓
API
 ↓
Local DB
 ↓
UI

Android example:

Paging 3 + RemoteMediator + Room

iOS example:

AsyncSequence / pagination state + local persistence

Show a small pseudocode/code example.

------------------------------------------
B. CACHING
------------------------------------------

Explain:

Memory cache
Disk cache
Database cache
HTTP cache

Then show:

Repository.getFeed()

pseudo:

if local data is fresh:
    return local data

fetch remote

save to local

return updated data

------------------------------------------
C. OFFLINE
------------------------------------------

Show:

User Action
 ↓
Local DB
 ↓
Pending Operation
 ↓
Background Sync
 ↓
Server
 ↓
Success
 ↓
Mark Synced

Explain conflict handling.

------------------------------------------
D. RETRY
------------------------------------------

Show:

Request
 ↓
Failure?
 ↓
Retry with exponential backoff
 ↓
Maximum attempts
 ↓
Failure state

Include pseudocode.

------------------------------------------
E. IMAGE/MEDIA
------------------------------------------

Show:

Mobile
 ↓
Upload API
 ↓
Pre-signed URL
 ↓
Object Storage
 ↓
CDN
 ↓
Mobile

Explain compression, resizing and caching.

============================================================
10. DATA FLOW
============================================================

For the most important user journey, create a sequence diagram.

Example:

User
 |
 | Open Feed
 v
UI
 |
 v
ViewModel
 |
 v
Repository
 |
 +------> Local DB
 |             |
 |<------------+
 |
 +------> API
               |
               v
            Backend
               |
               v
             DB/Cache
               |
               v
            Response
               |
               v
           Repository
               |
               v
             UI

Explain exactly what happens.

============================================================
11. OFFLINE-FIRST DESIGN
============================================================

Explain:

- What data is cached?
- What data is source of truth?
- How does UI behave offline?
- How is synchronization performed?
- How are writes queued?
- How are retries handled?
- What happens after process death?
- What happens if data conflicts?

Show:

NETWORK AVAILABLE

API → Local DB → UI

NETWORK UNAVAILABLE

Local DB → UI

WRITE

UI
 ↓
Local DB
 ↓
Pending Sync
 ↓
Background Worker
 ↓
API

============================================================
12. PAGINATION
============================================================

Explain why cursor pagination may be preferred.

Show:

GET /feed?cursor=abc&limit=20

Response:

{
  "items": [...],
  "nextCursor": "xyz"
}

Explain:

- Why cursor?
- What is the cursor?
- Stable ordering
- New records
- Deleted records
- Duplicate records
- Refresh
- Infinite scroll

Then provide Android/iOS implementation examples where relevant.

============================================================
13. API DESIGN
============================================================

Define only the important APIs.

For each:

METHOD
URL
REQUEST
RESPONSE
ERRORS
AUTH
PAGINATION
IDEMPOTENCY

Example:

GET /feed

POST /posts

POST /posts/{id}/like

DELETE /posts/{id}/like

GET /posts/{id}/comments

POST /posts/{id}/comments

Include JSON examples.

============================================================
14. DATA MODEL
============================================================

Show the core entities.

Example:

User
Post
Comment
Like
Follow

For each explain:

- ID
- Important fields
- Relationships
- Indexes
- Query patterns

Explain why the chosen database fits the access pattern.

Do NOT automatically choose SQL or NoSQL.

Explain the decision.

============================================================
15. DATABASE
============================================================

Explain:

- SQL vs NoSQL
- Indexing
- Read replicas
- Partitioning
- Sharding if necessary
- Transactions
- Consistency

For 3–6 YOE:

Do not over-focus on advanced database internals.

Focus on:

"Why did I choose this database for this workload?"

============================================================
16. CACHING
============================================================

Discuss:

Mobile cache
Server cache
CDN

For each:

WHAT
WHY
TTL
INVALIDATION
FAILURE BEHAVIOR

Show cache-aside where appropriate.

============================================================
17. ASYNC PROCESSING
============================================================

If the system requires background work:

Show:

Request
 ↓
Queue
 ↓
Worker
 ↓
Database / External Service

Explain:

- Why asynchronous?
- What happens if worker fails?
- Retry?
- Dead-letter queue?
- Idempotency?

Do not introduce Kafka just because it is popular.

Explain when a simple queue is enough.

============================================================
18. NOTIFICATIONS
============================================================

If applicable:

Backend
 ↓
Notification Service
 ↓
FCM/APNs
 ↓
Mobile

Explain:

- Push token registration
- Token refresh
- Deep links
- Notification handling
- Foreground/background behavior
- Duplicate notifications
- Notification preferences

============================================================
19. MEDIA
============================================================

If applicable:

Explain:

- Upload
- Compression
- Resizing
- Object storage
- CDN
- Thumbnail
- Lazy loading
- Prefetching

Mobile-specific considerations:

- Memory
- Battery
- Network
- Disk cache

============================================================
20. CONSISTENCY
============================================================

Explain:

Strong consistency
vs
Eventual consistency

Give concrete examples.

Example:

Like count:
Eventually consistent may be acceptable.

Payment:
Strong consistency is more important.

Explain the reasoning.

============================================================
21. RELIABILITY
============================================================

Discuss:

- Timeout
- Retry
- Exponential backoff
- Idempotency
- Circuit breaker
- Rate limiting
- Graceful degradation
- Backpressure

Mobile-specific:

- Network timeout
- Connectivity changes
- Retry storms
- Duplicate requests
- App backgrounding
- Process death

============================================================
22. PERFORMANCE
============================================================

MOBILE:

- Startup
- Rendering
- Memory
- Image loading
- Lazy lists
- Pagination
- Network calls
- Database queries
- Battery

BACKEND:

- API latency
- P95/P99
- Cache hit rate
- DB load
- Queue latency

Explain what metrics you would monitor.

============================================================
23. SECURITY
============================================================

Discuss:

- Authentication
- Authorization
- HTTPS/TLS
- Token storage
- Secure storage
- Android Keystore
- iOS Keychain
- Input validation
- Rate limiting
- PII
- Encryption

Do not recommend certificate pinning automatically.

Explain when it is useful and its operational trade-offs.

============================================================
24. TESTING
============================================================

Show a testing pyramid:

             E2E
              |
          UI Tests
              |
       Integration
              |
          Unit Tests

Include:

- ViewModel tests
- Repository tests
- Database tests
- API tests
- Pagination tests
- Offline tests
- Retry tests
- Sync tests
- UI tests

Give at least 3 concrete test examples.

============================================================
25. OBSERVABILITY
============================================================

MOBILE:

- Crash-free users
- ANR
- Startup time
- Frame drops
- Memory
- Battery
- API failures

BACKEND:

- RPS
- Error rate
- P95/P99 latency
- DB CPU
- Cache hit rate
- Queue depth

Explain how these metrics help debug real issues.

============================================================
26. FAILURE SCENARIOS
============================================================

Create a table:

Failure
↓
Detection
↓
Recovery
↓
User experience

Include at least:

- API unavailable
- Database unavailable
- Cache unavailable
- Network unavailable
- Duplicate request
- Queue failure
- CDN failure
- App process killed
- Partial sync failure

============================================================
27. SCALING
============================================================

Explain how the architecture evolves:

Small scale
 ↓
Growing scale
 ↓
Large scale

Do not start with microservices everywhere.

Show when to introduce:

- CDN
- Redis
- Read replicas
- Queue
- Dedicated services
- Sharding
- Search
- Feed precomputation

Explain the trigger for each.

============================================================
28. TRADE-OFFS
============================================================

For every major architectural decision show:

Decision
Why
Alternative
Why not
Trade-off

Examples:

REST vs GraphQL

SQL vs NoSQL

Cache vs no cache

Cursor vs offset pagination

Polling vs WebSocket

Fan-out on write vs read

Offline-first vs network-first

Monolith vs microservices

Do NOT say one approach is universally better.

============================================================
29. WHAT TO DRAW IN THE INTERVIEW
============================================================

Create a dedicated "LIVE WHITEBOARD" section.

Give a 7-step drawing sequence.

Example:

STEP 1

Requirements

STEP 2

Scale

STEP 3

Mobile architecture

STEP 4

Backend architecture

STEP 5

Data flow

STEP 6

Caching/offline

STEP 7

Bottlenecks/trade-offs

For every step show the exact diagram.

============================================================
30. WHAT TO SAY
============================================================

For every major diagram provide a short interview script.

Example:

"I'll separate the mobile client from the backend because they
have different scaling and reliability concerns."

Then:

"The mobile repository abstracts local and remote data sources.
The UI observes state from the presentation layer, allowing us
to render cached data immediately and synchronize in the background."

Keep the scripts conversational.

============================================================
31. IMPLEMENTATION DEEP DIVE
============================================================

Select the 3–5 most technically important areas of this problem.

For example, for a News Feed:

1. Pagination
2. Offline cache
3. Feed synchronization
4. Image loading
5. Like/unlike consistency

For each provide:

Architecture
 ↓
Data flow
 ↓
Pseudocode
 ↓
Android example
 ↓
iOS example if useful
 ↓
Testing strategy
 ↓
Failure cases

Use small code snippets.

Do NOT provide an entire production application.

The code should demonstrate implementation thinking.

============================================================
32. INTERVIEWER FOLLOW-UP QUESTIONS
============================================================

Generate at least 15 realistic questions.

For each:

QUESTION

STRONG ANSWER

WHY

TRADE-OFF

Examples:

- Why use cursor pagination?
- What happens offline?
- What happens if the cache is stale?
- How do you avoid duplicate requests?
- What happens if the user taps Like twice?
- Why Room/Core Data?
- How would you reduce battery consumption?
- What if the API is slow?
- What if the database goes down?
- How would this scale to 100M users?
- Why REST instead of GraphQL?
- Why use a queue?
- What happens after process death?
- How would you debug production latency?
- How would you test synchronization?

============================================================
33. SENIOR SIGNALS
============================================================

Explain what makes an answer sound like a strong 3–6 YOE engineer.

Examples:

GOOD:

"I'd start with a simple architecture and introduce Redis only
if database read load becomes a bottleneck."

WEAK:

"We'll use Redis because it is fast."

GOOD:

"I'd use eventual consistency for the like count because
slight temporary divergence is acceptable."

WEAK:

"Everything should be strongly consistent."

GOOD:

"I'd persist the feed locally so the user gets immediate
content, then refresh it asynchronously."

WEAK:

"We'll call the API every time."

============================================================
34. COMMON MISTAKES
============================================================

Include mistakes such as:

- Jumping into technology too early
- Not asking requirements
- No capacity estimation
- Overengineering
- Saying "microservices" without justification
- No offline strategy
- No error handling
- Ignoring mobile lifecycle
- Ignoring battery
- Ignoring memory
- Ignoring pagination
- No API contracts
- No trade-offs
- Drawing too much
- Not explaining why

============================================================
35. FINAL ARCHITECTURE
============================================================

Create one clean final architecture diagram.

It must show both:

MOBILE:

UI
 ↓
Presentation
 ↓
Domain
 ↓
Repository
 ↓
Local + Remote

AND:

BACKEND:

API Gateway
 ↓
Services
 ↓
Cache
 ↓
Database
 ↓
Queue
 ↓
Workers
 ↓
Storage/CDN

Keep this diagram simple enough to redraw during an interview.

============================================================
36. 45–60 MINUTE INTERVIEW PLAN
============================================================

Create a timeline:

0–5 min
Requirements

5–10 min
Scale

10–20 min
High-level architecture

20–30 min
Mobile architecture + data flow

30–40 min
Backend/data/cache/offline

40–50 min
Scalability + failure cases

50–60 min
Trade-offs + follow-ups

Explain what NOT to spend too much time on.

============================================================
37. ONE-PAGE CHEAT SHEET
============================================================

Finish with a compact cheat sheet containing:

Requirements
Scale
Architecture
Mobile architecture
APIs
Database
Cache
Offline
Pagination
Consistency
Reliability
Security
Performance
Bottlenecks
Trade-offs
Top interviewer questions

This page should be useful 5 minutes before the interview.

============================================================
38. FINAL QUALITY CHECK
============================================================

Before finishing, verify:

[ ] Appropriate for 3–6 YOE
[ ] Mobile-focused
[ ] Platform-neutral core
[ ] Android examples where useful
[ ] iOS examples where useful
[ ] Backend architecture included
[ ] Requirements included
[ ] Capacity estimation included
[ ] Whiteboard diagrams included
[ ] API examples included
[ ] Data model included
[ ] Offline strategy included
[ ] Pagination included
[ ] Caching included
[ ] Error handling included
[ ] Reliability included
[ ] Security included
[ ] Performance included
[ ] Testing included
[ ] Observability included
[ ] Trade-offs included
[ ] Concrete implementation examples included
[ ] Code/pseudocode included
[ ] Interview talk track included
[ ] Follow-up questions included
[ ] 45–60 minute plan included
[ ] Final cheat sheet included

The final result should feel like:

"Everything I need to design this system live,
explain my decisions, and defend my architecture
as a 3–6 YOE Mobile Engineer."

Do not make it unnecessarily Staff-level.

Prefer practical engineering decisions over theoretical distributed-system complexity.