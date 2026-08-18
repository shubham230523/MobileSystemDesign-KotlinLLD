# Mobile System Design Interview Guide: Designing a Networking Library (Retrofit/OkHttp)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Library Development focus)

---

## 1. PROBLEM STATEMENT
We are designing a robust, efficient, and extensible networking library for mobile applications that simplifies HTTP communication while handling low-level complexities like concurrency, connection management, and data serialization.

- **Primary Goal:** Provide a clean API for developers to perform network operations.
- **Challenges:** Thread safety, connection reuse (latency), memory management (large payloads), and extensibility (interceptors).

---

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Protocols supported?** | Dictates low-level engine complexity. | HTTP/1.1 and HTTP/2. |
| **Sync vs Async?** | Determines API and thread management. | Both (Callbacks and Coroutines/Swift Concurrency). |
| **Serialization?** | JSON, XML, or Protobuf? | Extensible via Converters (default JSON). |
| **Caching?** | Disk vs Memory caching. | Standard HTTP caching (RFC 7234). |
| **Interceptors?** | Cross-cutting concerns (Auth, Logging). | Yes, Chain of Responsibility pattern. |
| **Connection Pooling?** | Performance optimization. | Yes, to reuse sockets. |

---

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Support for standard HTTP methods (GET, POST, PUT, DELETE).
- Asynchronous and Synchronous execution.
- Header management and URL parameters.
- Interceptors for request/response modification.
- Type-safe serialization (Mapping JSON to Objects).

### NICE TO HAVE
- Request prioritization.
- Progress tracking for uploads/downloads.
- Certificate Pinning.
- HTTP/3 support.

### OUT OF SCOPE
- Image processing (that belongs in an Image library).
- Higher-level "Sync Engines" (Offline-first logic).

---

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Low Overhead:** The library itself should not add significant latency.
- **Thread Safety:** Safe to use from multiple threads simultaneously.
- **Memory Efficiency:** Use streaming/buffering for large bodies to avoid OOM.
- **Extensibility:** Easy to add custom logging, auth, or retry logic.
- **Resilience:** Built-in retry mechanisms with configurable timeouts.

---

## 5. CAPACITY ESTIMATION (LIBRARY OVERHEAD)

**Assumptions:**
- **Memory:** Each active request takes ~10-50KB for metadata + buffers.
- **Threads:** A default pool of 5-10 threads for networking.

**Calculation:**
- 100 concurrent requests (extreme) ≈ 5MB memory overhead.
- **Socket Reuse:** Without pooling, each request costs ~50-100ms for TCP/TLS handshake. With pooling, overhead drops to <5ms for reused connections.
- **Binary Size:** The library should be small (<500KB) to avoid bloating the host app.

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[App Code / Interface] --> B[Library Facade / Proxy]
    B --> C[Dispatcher / Thread Pool]
    C --> D[Interceptor Chain]

    subgraph Interceptor Chain
        D1[Logging Interceptor] --> D2[Auth Interceptor]
        D2 --> D3[Cache Interceptor]
        D3 --> D4[Network Interceptor]
    end

    D4 --> E[Connection Manager]
    E --> F[Socket / TLS Engine]
    F --> G[Internet]
```

---

## 7. LIBRARY ARCHITECTURE (LAYERING)

### LEVEL 1: WHITEBOARD
API Layer (Annotations/Proxy) → Execution Layer (Call/Dispatcher) → Network Layer (Interceptors/Sockets)

### LEVEL 2: EXPLANATION
"The library is split into two main parts: the **High-Level API** (like Retrofit) which uses Dynamic Proxies to turn interfaces into requests, and the **Low-Level Engine** (like OkHttp) which handles the actual byte-transfer, connection pooling, and the Interceptor Chain."

### LEVEL 3: IMPLEMENTATION (Dynamic Proxy Pattern)

**Android/Kotlin (Retrofit-style):**
```kotlin
interface ApiService {
    @GET("users/{id}")
    fun getUser(@Path("id") id: String): Call<User>
}

// Internal library logic
val service = Proxy.newProxyInstance(
    serviceInterface.classLoader,
    arrayOf(serviceInterface)
) { proxy, method, args ->
    val request = parseAnnotations(method, args)
    return httpClient.newCall(request)
}
```

---

## 8. SPECIFIC IMPLEMENTATION: THE INTERCEPTOR CHAIN

### WHAT TO DRAW
Request → Interceptor 1 → Interceptor 2 → Network → Response ← Interceptor 2 ← Interceptor 1.

### WHAT TO SAY
"We use the **Chain of Responsibility** pattern. Each interceptor does some work (e.g., adding an API key), calls `chain.proceed(request)`, and then processes the resulting response. This is how we handle logging, retries, and authentication cleanly."

### CODE SNIPPET (Simple Interceptor Chain)
```kotlin
interface Interceptor {
    fun intercept(chain: Chain): Response
}

class RealInterceptorChain(val interceptors: List<Interceptor>, val index: Int, val request: Request) : Chain {
    override fun proceed(request: Request): Response {
        val next = RealInterceptorChain(interceptors, index + 1, request)
        val interceptor = interceptors[index]
        return interceptor.intercept(next)
    }
}
```

---

## 9. CONNECTION POOLING & PERFORMANCE

### WHY DO WE NEED IT?
TCP and TLS handshakes are expensive. Creating a new socket for every request is slow and battery-intensive.

### STRATEGY:
1. **Keep-Alive:** Keep the socket open after a request completes.
2. **Reuse:** When a new request comes for the same Host/Port, check the pool for an idle socket.
3. **Cleanup:** Remove sockets that have been idle for too long (e.g., 5 minutes).

---

## 10. ERROR HANDLING & RETRIES

- **Timeouts:** Define Connect, Read, and Write timeouts (usually 10-15s).
- **Retries:** Automatically retry on `IOException` (network glitches), but NOT on `4xx` (client errors).
- **Exponential Backoff:** If a request fails, wait 1s, then 2s, then 4s before giving up.

---

## 11. API DESIGN (BUILDER PATTERN)

**Kotlin Example:**
```kotlin
val client = HttpClient.Builder()
    .addInterceptor(LoggingInterceptor())
    .connectTimeout(15, TimeUnit.SECONDS)
    .build()

val request = Request.Builder()
    .url("https://api.example.com/data")
    .post(body)
    .build()
```

---

## 12. DATA MODEL (CORE CLASSES)

- **Request:** URL, Method, Headers, Body.
- **Response:** Code (Int), Message, Headers, Body (Source/Stream).
- **Call:** An executable request.
- **Dispatcher:** Manages the thread pool and execution queue.

---

## 13. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle large file downloads without OOM?**
*A:* We never load the entire response body into memory at once. Instead, we expose the body as an `InputStream` or `Source` (Okio). The app can then read from the stream and write to disk in small chunks (e.g., 8KB).

**Q: Why use annotations for the API?**
*A:* It reduces boilerplate. Instead of manually building a `Request` object for every API call, the developer just defines the contract, and the library uses reflection to generate the implementation.

**Q: How do you handle "Priority" in the queue?**
*A:* The Dispatcher can use a `PriorityBlockingQueue` instead of a standard `LinkedBlockingQueue`. Requests are assigned a priority (High, Medium, Low), and the dispatcher picks the highest priority one whenever a thread becomes free.

---

## 14. SENIOR SIGNALS
- ✅ Explains **Connection Pooling** and why handshakes are slow.
- ✅ Uses the **Chain of Responsibility** pattern for Interceptors.
- ✅ Mentions **Idempotency** (it's safe to retry GET but risky to retry POST without a unique ID).
- ✅ Discusses **Backpressure** (what happens if we create 1000 requests at once?).

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Async? HTTP/2? Interceptors?).
- **5-10m:** Performance (Handshakes, Connection Pooling).
- **10-25m:** Architecture: Proxy, Dispatcher, and Interceptor Chain.
- **25-35m:** Deep Dive: Thread management and Streaming large bodies.
- **35-45m:** Reliability (Retries, Timeouts), Security (TLS), and Trade-offs.
