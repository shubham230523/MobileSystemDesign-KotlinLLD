# Mobile System Design Interview Guide: Location Tracking System (Uber/Lyft)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 1. PROBLEM STATEMENT
We are designing a real-time location tracking system for a ride-sharing or delivery platform where drivers' locations are tracked and broadcasted to riders in real-time.

- **Users:** Drivers (active tracking) and Riders (passive observation).
- **Primary Journey:** Driver goes online → Location streamed to server → Rider sees car moving on map → Ride progress updates.
- **Challenges:** Battery consumption (GPS is expensive), network instability, high-frequency updates, and smooth UI visualization.

---

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Update Frequency?** | Battery vs. Real-time smoothness. | Every 3–5 seconds while active. |
| **Precision Required?** | High (GPS) vs. Low (Cell/Wi-Fi). | High (meter-level accuracy for navigation). |
| **Scale?** | RPS and Geo-indexing complexity. | 1M DAU, 100k Concurrent Drivers. |
| **Offline Support?** | What if network drops? | Batch updates and upload when restored. |
| **Background Tracking?** | OS-level restrictions. | Required for drivers when app is backgrounded. |
| **Map Visualization?** | Smoothing and interpolation. | Yes, smooth vehicle movement on map. |

---

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Real-time location streaming from Driver to Server.
- Real-time location visualization from Server to Rider.
- Background location tracking for Drivers.
- Handling ride states (Online, Busy, Offline).
- Smooth car movement (interpolation) on the Rider's map.

### NICE TO HAVE
- Predictive routing (ETA updates).
- Geofencing (Arrival notifications).
- Battery-saver mode (Adaptive frequency).

### OUT OF SCOPE
- Payment processing.
- Driver onboarding/verification.
- Chat/Messaging.

---

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Latency:** < 1s end-to-end for location updates.
- **Availability:** 99.9% (Critical for core business).
- **Mobile Specifics:**
    - **Battery:** GPS is the #1 battery killer. Must optimize sampling.
    - **Data Usage:** Optimize payload (Protobuf/WebSockets).
    - **Foreground Services:** Necessary for Android background persistence.
    - **System Restrictions:** iOS "Always" vs "While in Use" permissions.

---

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 100,000 Concurrent Drivers.
- 1 update every 5 seconds.

**Calculation:**
1. **RPS (Incoming):** 100,000 / 5 = 20,000 updates/sec.
2. **Bandwidth (Incoming):** 20k * 200 bytes (JSON) ≈ 4 MB/sec.
3. **Fan-out (Outgoing):** If each driver is watched by 1 rider, RPS doubles.
4. **Storage:** No need to store every single ping long-term. Only store latest in Redis; archive history in cold storage (S3).

---

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Driver App] -- WebSocket/gRPC --> B[API Gateway / Load Balancer]
    B --> C[Location Service]
    C --> D[(Redis - Latest Location / TTL)]
    C --> E[Pub/Sub - Redis/Kafka]

    E --> F[Push Service / WebSocket Gateway]
    F -- WebSocket --> G[Rider App]

    C --> H[Geo-Indexing Service - H3/S2]
    H --> I[(PostGIS / Cassandra)]
```

---

## 7. MOBILE ARCHITECTURE (DRIVER-SIDE)

### LEVEL 1: WHITEBOARD
Location Provider (GPS) → Filter/Smoother → Local Buffer → Sync Engine → WebSocket/gRPC

### LEVEL 2: EXPLANATION
"The driver app uses a **Foreground Service** to ensure the GPS stays active even when the screen is off. We don't send every raw GPS ping; we use a **Kalman Filter** to remove noise and only send data when the driver has moved a significant distance or a time interval has passed."

### LEVEL 3: IMPLEMENTATION (Android)

**Android (Foreground Service):**
```kotlin
class LocationTrackingService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification() // Required for Foreground
        startForeground(NOTIFICATION_ID, notification)
        requestLocationUpdates()
        return START_STICKY
    }
}
```

---

## 8. MOBILE ARCHITECTURE (RIDER-SIDE)

### LEVEL 1: WHITEBOARD
WebSocket → Location Buffer → Interpolator (Animation) → Map View

### LEVEL 2: EXPLANATION
"Since updates come every 5 seconds, the car would look jumpy. On the rider side, we use **Linear Interpolation (Lerp)** or **Dead Reckoning**. When we get Point B, we animate the car from Point A to Point B over the next 5 seconds, creating a smooth motion."

---

## 9. SPECIFIC IMPLEMENTATION: BATTERY OPTIMIZATION

- **Adaptive Sampling:**
    - High frequency (3s) when moving fast.
    - Low frequency (30s) when stationary (determined by Accelerometer).
- **Batching:** If the network is poor, store pings in Room/SQLite and send in bulk when back online to reduce radio wake-ups.
- **Fused Location Provider (Android):** Combines GPS, Wi-Fi, and Cell towers to get the best accuracy with the least power.

---

## 10. DATA FLOW: DRIVER TO RIDER

1. **Driver App:** Captures GPS (Lat: 12.97, Lng: 77.59).
2. **Protocol:** Sent via **WebSocket** or **gRPC** for low overhead.
3. **Server:** Updates Redis (`SET driver_123_loc "12.97, 77.59" EX 60`).
4. **Pub/Sub:** Server publishes to a channel `ride_456_updates`.
5. **Rider App:** Subscribed to `ride_456_updates`, receives new coordinates.
6. **UI:** Interpolates car movement from current position to new position.

---

## 11. API DESIGN (REAL-TIME)

### 1. Driver Update (WebSocket)
**Event:** `location_update`
```json
{
  "driver_id": "d_123",
  "lat": 12.9712,
  "lng": 77.5945,
  "bearing": 180.5,
  "speed": 45.0,
  "timestamp": 1678901234
}
```

### 2. Rider Subscription (REST/WebSocket)
**GET** `/v1/rides/{ride_id}/stream`
(Initiates WebSocket handshake for that specific ride).

---

## 12. DATA MODEL (REDIS/GEOSPATIAL)

- **Redis GEOHASH:** Use `GEOADD` to store driver positions.
- **Query:** `GEORADIUS` to find drivers near a rider.
- **Entity DriverLocation:**
    - `driver_id` (String)
    - `location` (Point)
    - `last_updated` (Timestamp)
    - `status` (Enum: IDLE, BUSY)

---

## 13. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: What happens when the driver goes through a tunnel?**
*A:* The GPS signal is lost. We use **Dead Reckoning**—estimating the new position based on the last known speed and bearing. Once the driver exits the tunnel, the Kalman filter helps snap the location back to the true GPS coordinate smoothly.

**Q: How do you handle 100k drivers sending updates simultaneously?**
*A:* **Sharding and Load Balancing**. We shard the WebSocket servers by `driver_id` or `region`. We use a distributed Pub/Sub like Redis or Kafka to handle the message passing between the driver's gateway and the rider's gateway.

**Q: Why WebSockets over Long Polling?**
*A:* Lower latency and much less header overhead. For high-frequency updates (every few seconds), Long Polling would waste significant battery and data on repeated HTTP handshakes.

---

## 14. SENIOR SIGNALS
- ✅ Discusses **Kalman Filters** or **Low-pass Filters** for location smoothing.
- ✅ Mentions **Dead Reckoning** for signal loss scenarios.
- ✅ Optimizes battery via **Accelerometer-based** motion detection.
- ✅ Explains **Linear Interpolation** for smooth UI animations.

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Accuracy? Battery? Scale?).
- **5-10m:** Capacity & Storage (Redis GEO, Throughput).
- **10-25m:** High-level Arch: WebSocket + Redis Pub/Sub.
- **25-35m:** Mobile Deep Dive: Background tracking, sampling, and battery.
- **35-45m:** Rider-side: Interpolation, animations, and handling signal loss.
