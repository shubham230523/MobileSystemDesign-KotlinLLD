# Mobile System Design Interview Guide: File Downloader (Pause/Resume)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile App UI] <--> B[Download Manager / Service]
    B <--> C[(Local DB - Progress/Chunks)]
    B --> D[Network Engine - OkHttp/URLSession]
    D <--> E[CDN / File Server]
    B <--> F[File System / Storage]

    subgraph "Mobile Client"
    B
    C
    D
    F
    end
```

**What to Say:**
"The core of the system is the **Download Manager**, which acts as a state machine. It persists the current state (downloaded bytes, total bytes, status) in a **Local DB (SQLite/Room)**. This ensures that even if the app process is killed, we can resume from the exact byte where we left off using **HTTP Range Headers**."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → DownloadRepository → (DownloadManager + Local DB) → Network

### LEVEL 2: EXPLANATION
"We use the **Repository Pattern** to abstract the download logic. The `DownloadManager` handles the actual execution using background-compatible APIs (`WorkManager` on Android, `URLSessionDownloadTask` on iOS). The UI observes progress from the `Local DB` via the `Repository`."

### LEVEL 3: IMPLEMENTATION (Android Example)
- **Engine:** `WorkManager` (guarantees execution even if app is closed).
- **Network:** `OkHttp` with `Range` header support.
- **Persistence:** `Room` to store `DownloadEntity` (url, progress, local_path, etag).

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 8. SPECIFIC IMPLEMENTATION: PAUSE & RESUME (HTTP RANGE)

### WHAT TO DRAW
Client: `GET /file HTTP/1.1` → Server: `200 OK` (Total 1000 bytes)
*Pause at 400 bytes*
Client: `GET /file HTTP/1.1`, `Range: bytes=400-` → Server: `206 Partial Content`

### WHAT TO SAY
"Pause/Resume is powered by the **HTTP 206 Partial Content** status and the **Range header**. When resuming, the client sends `Range: bytes=X-`, where X is the number of bytes already stored on disk. To ensure the file hasn't changed on the server between pause and resume, we validate the **ETag** or **Last-Modified** header."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 1. PROBLEM STATEMENT
We are building a robust file downloader component for a mobile application. It must allow users to download large files (videos, assets, documents) reliably across varying network conditions, with the ability to pause, resume, and handle failures gracefully.

- **Users:** Mobile app users downloading large content.
- **Primary Journey:** Start download → Observe progress → Pause → Resume → Complete → Handle error.
- **Challenges:** Handling network transitions (Wi-Fi to LTE), process death, backgrounding restrictions, and ensuring file integrity.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile App UI] <--> B[Download Manager / Service]
    B <--> C[(Local DB - Progress/Chunks)]
    B --> D[Network Engine - OkHttp/URLSession]
    D <--> E[CDN / File Server]
    B <--> F[File System / Storage]

    subgraph "Mobile Client"
    B
    C
    D
    F
    end
```

**What to Say:**
"The core of the system is the **Download Manager**, which acts as a state machine. It persists the current state (downloaded bytes, total bytes, status) in a **Local DB (SQLite/Room)**. This ensures that even if the app process is killed, we can resume from the exact byte where we left off using **HTTP Range Headers**."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → DownloadRepository → (DownloadManager + Local DB) → Network

### LEVEL 2: EXPLANATION
"We use the **Repository Pattern** to abstract the download logic. The `DownloadManager` handles the actual execution using background-compatible APIs (`WorkManager` on Android, `URLSessionDownloadTask` on iOS). The UI observes progress from the `Local DB` via the `Repository`."

### LEVEL 3: IMPLEMENTATION (Android Example)
- **Engine:** `WorkManager` (guarantees execution even if app is closed).
- **Network:** `OkHttp` with `Range` header support.
- **Persistence:** `Room` to store `DownloadEntity` (url, progress, local_path, etag).

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 8. SPECIFIC IMPLEMENTATION: PAUSE & RESUME (HTTP RANGE)

### WHAT TO DRAW
Client: `GET /file HTTP/1.1` → Server: `200 OK` (Total 1000 bytes)
*Pause at 400 bytes*
Client: `GET /file HTTP/1.1`, `Range: bytes=400-` → Server: `206 Partial Content`

### WHAT TO SAY
"Pause/Resume is powered by the **HTTP 206 Partial Content** status and the **Range header**. When resuming, the client sends `Range: bytes=X-`, where X is the number of bytes already stored on disk. To ensure the file hasn't changed on the server between pause and resume, we validate the **ETag** or **Last-Modified** header."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Max file size?** | Impacts storage and chunking strategy. | Up to 2GB files. |
| **Multi-part download?** | Parallelizing chunks for speed. | Yes, if server supports it. |
| **Pause/Resume?** | Requires HTTP Range headers. | Yes, mandatory. |
| **Backgrounding?** | OS-level restrictions for long tasks. | Yes, must work in background. |
| **Network conditions?** | Auto-retry on connection loss. | Yes, with exponential backoff. |
| **Storage location?** | Internal vs External (Android). | Internal/App-private storage. |
| **Concurrent downloads?** | Queueing vs. Parallel. | Support for a queue of downloads. |

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile App UI] <--> B[Download Manager / Service]
    B <--> C[(Local DB - Progress/Chunks)]
    B --> D[Network Engine - OkHttp/URLSession]
    D <--> E[CDN / File Server]
    B <--> F[File System / Storage]

    subgraph "Mobile Client"
    B
    C
    D
    F
    end
```

**What to Say:**
"The core of the system is the **Download Manager**, which acts as a state machine. It persists the current state (downloaded bytes, total bytes, status) in a **Local DB (SQLite/Room)**. This ensures that even if the app process is killed, we can resume from the exact byte where we left off using **HTTP Range Headers**."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → DownloadRepository → (DownloadManager + Local DB) → Network

### LEVEL 2: EXPLANATION
"We use the **Repository Pattern** to abstract the download logic. The `DownloadManager` handles the actual execution using background-compatible APIs (`WorkManager` on Android, `URLSessionDownloadTask` on iOS). The UI observes progress from the `Local DB` via the `Repository`."

### LEVEL 3: IMPLEMENTATION (Android Example)
- **Engine:** `WorkManager` (guarantees execution even if app is closed).
- **Network:** `OkHttp` with `Range` header support.
- **Persistence:** `Room` to store `DownloadEntity` (url, progress, local_path, etag).

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 8. SPECIFIC IMPLEMENTATION: PAUSE & RESUME (HTTP RANGE)

### WHAT TO DRAW
Client: `GET /file HTTP/1.1` → Server: `200 OK` (Total 1000 bytes)
*Pause at 400 bytes*
Client: `GET /file HTTP/1.1`, `Range: bytes=400-` → Server: `206 Partial Content`

### WHAT TO SAY
"Pause/Resume is powered by the **HTTP 206 Partial Content** status and the **Range header**. When resuming, the client sends `Range: bytes=X-`, where X is the number of bytes already stored on disk. To ensure the file hasn't changed on the server between pause and resume, we validate the **ETag** or **Last-Modified** header."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- Start, Pause, Resume, Cancel downloads.
- Real-time progress updates (Percentage, Speed).
- Resume after network failure or app restart.
- Background downloading (survives app backgrounding).
- Success/Failure notifications.

### NICE TO HAVE
- Parallel chunk downloading for speed.
- Wi-Fi only mode (Data Saver).
- Checksum verification (MD5/SHA256).
- Download prioritization.

### OUT OF SCOPE
- Peer-to-peer downloading (Torrent style).
- Server-side file compression logic.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile App UI] <--> B[Download Manager / Service]
    B <--> C[(Local DB - Progress/Chunks)]
    B --> D[Network Engine - OkHttp/URLSession]
    D <--> E[CDN / File Server]
    B <--> F[File System / Storage]

    subgraph "Mobile Client"
    B
    C
    D
    F
    end
```

**What to Say:**
"The core of the system is the **Download Manager**, which acts as a state machine. It persists the current state (downloaded bytes, total bytes, status) in a **Local DB (SQLite/Room)**. This ensures that even if the app process is killed, we can resume from the exact byte where we left off using **HTTP Range Headers**."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → DownloadRepository → (DownloadManager + Local DB) → Network

### LEVEL 2: EXPLANATION
"We use the **Repository Pattern** to abstract the download logic. The `DownloadManager` handles the actual execution using background-compatible APIs (`WorkManager` on Android, `URLSessionDownloadTask` on iOS). The UI observes progress from the `Local DB` via the `Repository`."

### LEVEL 3: IMPLEMENTATION (Android Example)
- **Engine:** `WorkManager` (guarantees execution even if app is closed).
- **Network:** `OkHttp` with `Range` header support.
- **Persistence:** `Room` to store `DownloadEntity` (url, progress, local_path, etag).

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 8. SPECIFIC IMPLEMENTATION: PAUSE & RESUME (HTTP RANGE)

### WHAT TO DRAW
Client: `GET /file HTTP/1.1` → Server: `200 OK` (Total 1000 bytes)
*Pause at 400 bytes*
Client: `GET /file HTTP/1.1`, `Range: bytes=400-` → Server: `206 Partial Content`

### WHAT TO SAY
"Pause/Resume is powered by the **HTTP 206 Partial Content** status and the **Range header**. When resuming, the client sends `Range: bytes=X-`, where X is the number of bytes already stored on disk. To ensure the file hasn't changed on the server between pause and resume, we validate the **ETag** or **Last-Modified** header."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Reliability:** 100% data integrity; no corrupted files.
- **Availability:** Service should be available whenever the app is running.
- **Consistency:** Local DB state must match the physical file state.
- **Mobile Specifics:**
    - **Battery:** Use efficient APIs (WorkManager/URLSession) to minimize radio wake-ups.
    - **Storage:** Handle "Disk Full" scenarios gracefully.
    - **Network:** Gracefully handle "Flight Mode" or network switching.
    - **Memory:** Buffer streams to avoid OOM for large files.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile App UI] <--> B[Download Manager / Service]
    B <--> C[(Local DB - Progress/Chunks)]
    B --> D[Network Engine - OkHttp/URLSession]
    D <--> E[CDN / File Server]
    B <--> F[File System / Storage]

    subgraph "Mobile Client"
    B
    C
    D
    F
    end
```

**What to Say:**
"The core of the system is the **Download Manager**, which acts as a state machine. It persists the current state (downloaded bytes, total bytes, status) in a **Local DB (SQLite/Room)**. This ensures that even if the app process is killed, we can resume from the exact byte where we left off using **HTTP Range Headers**."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → DownloadRepository → (DownloadManager + Local DB) → Network

### LEVEL 2: EXPLANATION
"We use the **Repository Pattern** to abstract the download logic. The `DownloadManager` handles the actual execution using background-compatible APIs (`WorkManager` on Android, `URLSessionDownloadTask` on iOS). The UI observes progress from the `Local DB` via the `Repository`."

### LEVEL 3: IMPLEMENTATION (Android Example)
- **Engine:** `WorkManager` (guarantees execution even if app is closed).
- **Network:** `OkHttp` with `Range` header support.
- **Persistence:** `Room` to store `DownloadEntity` (url, progress, local_path, etag).

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 8. SPECIFIC IMPLEMENTATION: PAUSE & RESUME (HTTP RANGE)

### WHAT TO DRAW
Client: `GET /file HTTP/1.1` → Server: `200 OK` (Total 1000 bytes)
*Pause at 400 bytes*
Client: `GET /file HTTP/1.1`, `Range: bytes=400-` → Server: `206 Partial Content`

### WHAT TO SAY
"Pause/Resume is powered by the **HTTP 206 Partial Content** status and the **Range header**. When resuming, the client sends `Range: bytes=X-`, where X is the number of bytes already stored on disk. To ensure the file hasn't changed on the server between pause and resume, we validate the **ETag** or **Last-Modified** header."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 10M DAU.
- Average 2 downloads per user per day.
- Average file size: 100MB.

**Calculation:**
1. **Total Downloads/Day:** 10M * 2 = 20M downloads/day.
2. **Total Data/Day:** 20M * 100MB = 2 Petabytes/day.
3. **Storage (on device):** 100MB is significant; we need a clear cleanup policy.
4. **Metadata RPS:**
   - 20M * 5 requests (start, progress sync, complete) = 100M requests/day.
   - 100M / 86,400 ≈ 1,150 avg RPS.
   - Peak RPS ≈ 5,750.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile App UI] <--> B[Download Manager / Service]
    B <--> C[(Local DB - Progress/Chunks)]
    B --> D[Network Engine - OkHttp/URLSession]
    D <--> E[CDN / File Server]
    B <--> F[File System / Storage]

    subgraph "Mobile Client"
    B
    C
    D
    F
    end
```

**What to Say:**
"The core of the system is the **Download Manager**, which acts as a state machine. It persists the current state (downloaded bytes, total bytes, status) in a **Local DB (SQLite/Room)**. This ensures that even if the app process is killed, we can resume from the exact byte where we left off using **HTTP Range Headers**."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → DownloadRepository → (DownloadManager + Local DB) → Network

### LEVEL 2: EXPLANATION
"We use the **Repository Pattern** to abstract the download logic. The `DownloadManager` handles the actual execution using background-compatible APIs (`WorkManager` on Android, `URLSessionDownloadTask` on iOS). The UI observes progress from the `Local DB` via the `Repository`."

### LEVEL 3: IMPLEMENTATION (Android Example)
- **Engine:** `WorkManager` (guarantees execution even if app is closed).
- **Network:** `OkHttp` with `Range` header support.
- **Persistence:** `Room` to store `DownloadEntity` (url, progress, local_path, etag).

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 8. SPECIFIC IMPLEMENTATION: PAUSE & RESUME (HTTP RANGE)

### WHAT TO DRAW
Client: `GET /file HTTP/1.1` → Server: `200 OK` (Total 1000 bytes)
*Pause at 400 bytes*
Client: `GET /file HTTP/1.1`, `Range: bytes=400-` → Server: `206 Partial Content`

### WHAT TO SAY
"Pause/Resume is powered by the **HTTP 206 Partial Content** status and the **Range header**. When resuming, the client sends `Range: bytes=X-`, where X is the number of bytes already stored on disk. To ensure the file hasn't changed on the server between pause and resume, we validate the **ETag** or **Last-Modified** header."

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 9. DATA FLOW: DOWNLOAD INITIALIZATION & RESUME

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant Manager as DownloadManager
    participant DB
    participant Net as NetworkEngine
    participant Server

    User->>UI: Tap Start
    UI->>Manager: enqueue(url)
    Manager->>DB: Save "PENDING"
    Manager->>Net: HEAD /file
    Server-->>Net: Accept-Ranges: bytes, Content-Length: 1000
    Net-->>Manager: File Info
    Manager->>Net: GET /file (Stream)
    Net->>Server: HTTP Request
    Server->>Net: 200 OK (Stream)
    loop Every 500KB
        Net->>Manager: Bytes received
        Manager->>DB: Update offset
        Manager->>UI: Update progress
    end
    Note over User, Server: User Pauses or Network Fails
    Manager->>Net: Close Connection
    Manager->>DB: Status: PAUSED, Offset: 400
    Note over User, Server: User Taps Resume
    Manager->>DB: Get Offset (400)
    Manager->>Net: GET /file (Range: bytes=400-)
    Net->>Server: HTTP Request (Range)
    Server->>Net: 206 Partial Content
    Net->>Manager: Bytes from 400...
```

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 10. API & DATA MODEL

### Local Database Schema (Room/SQLite)
**Table: `downloads`**
- `id`: UUID (Primary Key)
- `url`: String
- `local_path`: String
- `total_bytes`: Long
- `downloaded_bytes`: Long
- `status`: Enum (PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED)
- `etag`: String (To verify file integrity on resume)

### HTTP Headers
- **Request:** `Range: bytes=X-Y` (e.g., `bytes=500-999`)
- **Response:** `Content-Range: bytes 500-999/1000`
- **Response Status:** `206 Partial Content`

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.

## 11. RELIABILITY & ERROR HANDLING

- **Process Death:** `WorkManager` (Android) or `URLSession` background sessions (iOS) ensure the OS resumes the task if the app is killed.
- **Checksum Verification:** After completion, calculate the **MD5/SHA256** of the local file and compare it with the server-provided hash (if available).
- **Disk Full:** Check available storage before starting and handle `IOException` (No space left on device) during writing.
- **Exponential Backoff:** If the server returns 5xx or connection times out, retry after 2, 4, 8... seconds.

---

## 12. PERFORMANCE OPTIMIZATION

- **Multi-part Downloading:** Split a single file into 3-4 chunks (e.g., 0-100MB, 100-200MB...) and download them in parallel using individual range requests. Merge chunks into the final file at the end.
- **Buffer Size:** Use a 4KB or 8KB buffer when reading from the network stream to the disk to avoid excessive I/O operations and memory spikes.
- **Throttling Progress Updates:** Don't update the UI for every byte. Update every 1% or every 500ms to avoid overwhelming the main thread.

---

## 13. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **ETag Validation:** Mentions checking `ETag` on resume to ensure the file hasn't changed.
- ✅ **WorkManager/URLSession:** Discusses using OS-level backgrounding APIs rather than custom background services.
- ✅ **Sparse Files / Pre-allocation:** Mentions pre-allocating file size on disk to avoid fragmentation (on some file systems).
- ✅ **Network Awareness:** Discusses `ConnectivityManager` to auto-pause on data roaming or non-Wi-Fi networks.
- ✅ **Atomic Completion:** Rename file from `.tmp` to `.mp4` only *after* success and checksum validation to avoid corrupted partial files in the library.

---

## 14. FAILURE SCENARIOS

| Failure | Detection | Recovery | User Experience |
| :--- | :--- | :--- | :--- |
| **Network Loss** | `IOException` / Connectivity callback | Auto-retry with backoff; save offset. | Progress bar stalls, then resumes. |
| **Disk Full** | `IOException` (No space left) | Pause download; show "Storage Full" error. | Error notification/Alert. |
| **Server change**| `ETag` mismatch on resume | Restart download from byte 0. | Progress resets to 0% (with explanation). |
| **App Killed** | System process death | `WorkManager` / `URLSession` resume task. | Download continues in background. |

---

## 15. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify Requirements (Max size, Resume, Parallel).
- **5-10m:** Capacity & Scale (Storage impact, RPS).
- **10-25m:** Architecture (DownloadManager, Local DB, Backgrounding).
- **25-35m:** Deep Dive: **HTTP Range Protocol** & **Persistence Logic**.
- **35-45m:** Performance (Parallel chunks), Reliability (Checksum), and Trade-offs.

---

## 16. ONE-PAGE CHEAT SHEET

- **Goal:** Reliable large file downloader with pause/resume.
- **Mobile:** WorkManager/URLSession, Room/SQLite, OkHttp.
- **Protocol:** HTTP 206 Partial Content, `Range` header, `ETag`.
- **Integrity:** MD5/SHA256 checksum, Temp file (.tmp) → Final file (.mp4).
- **Background:** Handle process death via OS-level background session managers.
- **Optimization:** Multi-part (parallel) chunks, Buffered I/O, UI throttling.
- **Error Handling:** Disk full check, Connectivity monitoring, Exponential backoff.
