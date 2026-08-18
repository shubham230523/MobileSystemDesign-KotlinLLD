# Mobile System Design Interview Guide: E-commerce App (Amazon)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android/iOS focus)

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / BFF]
    B --> C[Catalog Service]
    B --> D[Search Service]
    B --> E[Cart/Checkout Service]
    B --> F[Order Service]

    C <--> G[(NoSQL - Product Details)]
    D <--> H[(ElasticSearch - Index)]
    E <--> I[(Redis - Cart Cache)]
    E <--> J[(SQL - Payments/Orders)]

    A <--> K[CDN - Product Images]
    L[Asset Storage - S3] --> K

    M[Notification Service] --> A
    N[Analytics/Personalization] --> B
```

**What to Say:**
"The architecture follows a microservices pattern with an **API Gateway** or **BFF (Backend for Frontend)** to optimize mobile requests. We use **ElasticSearch** for high-performance search with filters. For product details, **NoSQL** provides high scalability. **SQL** is used for Orders and Payments where ACID compliance is non-negotiable. Images are delivered via **CDN** to minimize latency."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Catalog Repository** abstracts the data source. For the Home Feed, we use a **Pagination/Paging Library** to load items efficiently. The **Cart Repository** is special; it uses a **Local-First** approach, persisting to a **Room/SQLite** database so the user's cart is never lost, even if they go offline. We then sync this local state with the server in the background."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code)

**Android (Kotlin):**
- **Feed:** `Paging 3` + `RemoteMediator` for seamless local/remote loading.
- **Cart:** `Room` DB with `Flow` observation for real-time UI updates.
- **Networking:** `Retrofit` with `OkHttp` interceptors for auth and logging.

**iOS (Swift):**
- **Feed:** `SwiftUI List` + `@ObservableObject` + Custom pagination.
- **Cart:** `SwiftData` or `CoreData` for persistence.
- **Networking:** `URLSession` + `Async/Await`.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 1. PROBLEM STATEMENT
We are building a global e-commerce platform that allows users to browse a massive catalog of products, search with filters, manage a shopping cart, and complete purchases securely.

- **Users:** 100M+ DAU, varying device capabilities and network speeds.
- **Primary Journey:** Open app → Browse Home/Categories → Search for Product → View Details → Add to Cart → Checkout → Track Order.
- **Challenges:** Handling massive product metadata, image-heavy UI, offline cart persistence, real-time inventory updates, and high-reliability payment processing.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / BFF]
    B --> C[Catalog Service]
    B --> D[Search Service]
    B --> E[Cart/Checkout Service]
    B --> F[Order Service]

    C <--> G[(NoSQL - Product Details)]
    D <--> H[(ElasticSearch - Index)]
    E <--> I[(Redis - Cart Cache)]
    E <--> J[(SQL - Payments/Orders)]

    A <--> K[CDN - Product Images]
    L[Asset Storage - S3] --> K

    M[Notification Service] --> A
    N[Analytics/Personalization] --> B
```

**What to Say:**
"The architecture follows a microservices pattern with an **API Gateway** or **BFF (Backend for Frontend)** to optimize mobile requests. We use **ElasticSearch** for high-performance search with filters. For product details, **NoSQL** provides high scalability. **SQL** is used for Orders and Payments where ACID compliance is non-negotiable. Images are delivered via **CDN** to minimize latency."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Catalog Repository** abstracts the data source. For the Home Feed, we use a **Pagination/Paging Library** to load items efficiently. The **Cart Repository** is special; it uses a **Local-First** approach, persisting to a **Room/SQLite** database so the user's cart is never lost, even if they go offline. We then sync this local state with the server in the background."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code)

**Android (Kotlin):**
- **Feed:** `Paging 3` + `RemoteMediator` for seamless local/remote loading.
- **Cart:** `Room` DB with `Flow` observation for real-time UI updates.
- **Networking:** `Retrofit` with `OkHttp` interceptors for auth and logging.

**iOS (Swift):**
- **Feed:** `SwiftUI List` + `@ObservableObject` + Custom pagination.
- **Cart:** `SwiftData` or `CoreData` for persistence.
- **Networking:** `URLSession` + `Async/Await`.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Number of Users?** | Dictates scale and RPS. | 100M DAU. |
| **Offline Support?** | Impacts cart and browsing. | Offline cart and recently viewed products. |
| **Payments?** | Internal vs External (Stripe/PayPal). | Integration with 3rd-party Payment SDKs. |
| **Search Requirements?** | Text search vs Image/Voice search. | Text search with autocomplete and filters. |
| **Real-time Inventory?** | How fresh must "In Stock" data be? | Near real-time; critical at checkout. |
| **Multi-platform Sync?** | Web vs Mobile cart sync. | Yes, unified cart across devices. |
| **Push Notifications?** | Marketing vs Order updates. | Yes, for order status and promotions. |
| **Globalization?** | Multi-currency and multi-language. | Yes, localized content and pricing. |

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / BFF]
    B --> C[Catalog Service]
    B --> D[Search Service]
    B --> E[Cart/Checkout Service]
    B --> F[Order Service]

    C <--> G[(NoSQL - Product Details)]
    D <--> H[(ElasticSearch - Index)]
    E <--> I[(Redis - Cart Cache)]
    E <--> J[(SQL - Payments/Orders)]

    A <--> K[CDN - Product Images]
    L[Asset Storage - S3] --> K

    M[Notification Service] --> A
    N[Analytics/Personalization] --> B
```

**What to Say:**
"The architecture follows a microservices pattern with an **API Gateway** or **BFF (Backend for Frontend)** to optimize mobile requests. We use **ElasticSearch** for high-performance search with filters. For product details, **NoSQL** provides high scalability. **SQL** is used for Orders and Payments where ACID compliance is non-negotiable. Images are delivered via **CDN** to minimize latency."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Catalog Repository** abstracts the data source. For the Home Feed, we use a **Pagination/Paging Library** to load items efficiently. The **Cart Repository** is special; it uses a **Local-First** approach, persisting to a **Room/SQLite** database so the user's cart is never lost, even if they go offline. We then sync this local state with the server in the background."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code)

**Android (Kotlin):**
- **Feed:** `Paging 3` + `RemoteMediator` for seamless local/remote loading.
- **Cart:** `Room` DB with `Flow` observation for real-time UI updates.
- **Networking:** `Retrofit` with `OkHttp` interceptors for auth and logging.

**iOS (Swift):**
- **Feed:** `SwiftUI List` + `@ObservableObject` + Custom pagination.
- **Cart:** `SwiftData` or `CoreData` for persistence.
- **Networking:** `URLSession` + `Async/Await`.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- **Home Feed:** Personalized recommendations and deals.
- **Search & Discovery:** Text search with categories and filters.
- **Product Details:** High-quality images, descriptions, reviews.
- **Cart Management:** Add/Remove items, offline persistence.
- **Checkout & Payment:** Address management and secure payment.
- **Order History & Tracking:** Real-time status updates.

### NICE TO HAVE
- **Image Search:** Find products using the camera.
- **Wishlist:** Save for later.
- **Voice Search:** Hands-free searching.
- **AR View:** "View in your room" for furniture.

### OUT OF SCOPE
- **Seller Dashboard:** (Focus on consumer app).
- **Logistics/Warehouse Management:** (Backend systems).
- **Customer Support Chat:** (Third-party integration).

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / BFF]
    B --> C[Catalog Service]
    B --> D[Search Service]
    B --> E[Cart/Checkout Service]
    B --> F[Order Service]

    C <--> G[(NoSQL - Product Details)]
    D <--> H[(ElasticSearch - Index)]
    E <--> I[(Redis - Cart Cache)]
    E <--> J[(SQL - Payments/Orders)]

    A <--> K[CDN - Product Images]
    L[Asset Storage - S3] --> K

    M[Notification Service] --> A
    N[Analytics/Personalization] --> B
```

**What to Say:**
"The architecture follows a microservices pattern with an **API Gateway** or **BFF (Backend for Frontend)** to optimize mobile requests. We use **ElasticSearch** for high-performance search with filters. For product details, **NoSQL** provides high scalability. **SQL** is used for Orders and Payments where ACID compliance is non-negotiable. Images are delivered via **CDN** to minimize latency."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Catalog Repository** abstracts the data source. For the Home Feed, we use a **Pagination/Paging Library** to load items efficiently. The **Cart Repository** is special; it uses a **Local-First** approach, persisting to a **Room/SQLite** database so the user's cart is never lost, even if they go offline. We then sync this local state with the server in the background."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code)

**Android (Kotlin):**
- **Feed:** `Paging 3` + `RemoteMediator` for seamless local/remote loading.
- **Cart:** `Room` DB with `Flow` observation for real-time UI updates.
- **Networking:** `Retrofit` with `OkHttp` interceptors for auth and logging.

**iOS (Swift):**
- **Feed:** `SwiftUI List` + `@ObservableObject` + Custom pagination.
- **Cart:** `SwiftData` or `CoreData` for persistence.
- **Networking:** `URLSession` + `Async/Await`.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Latency:** < 200ms for search results; fast image loading.
- **Availability:** 99.99% (Downtime = Revenue loss).
- **Reliability:** Strong consistency for payments/inventory.
- **Mobile Specifics:**
    - **Battery:** Efficient image caching and networking.
    - **Memory:** Handle long lists of products without OOM.
    - **Network:** Graceful handling of flaky connections during checkout.
    - **App Size:** Modularize for fast downloads.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / BFF]
    B --> C[Catalog Service]
    B --> D[Search Service]
    B --> E[Cart/Checkout Service]
    B --> F[Order Service]

    C <--> G[(NoSQL - Product Details)]
    D <--> H[(ElasticSearch - Index)]
    E <--> I[(Redis - Cart Cache)]
    E <--> J[(SQL - Payments/Orders)]

    A <--> K[CDN - Product Images]
    L[Asset Storage - S3] --> K

    M[Notification Service] --> A
    N[Analytics/Personalization] --> B
```

**What to Say:**
"The architecture follows a microservices pattern with an **API Gateway** or **BFF (Backend for Frontend)** to optimize mobile requests. We use **ElasticSearch** for high-performance search with filters. For product details, **NoSQL** provides high scalability. **SQL** is used for Orders and Payments where ACID compliance is non-negotiable. Images are delivered via **CDN** to minimize latency."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Catalog Repository** abstracts the data source. For the Home Feed, we use a **Pagination/Paging Library** to load items efficiently. The **Cart Repository** is special; it uses a **Local-First** approach, persisting to a **Room/SQLite** database so the user's cart is never lost, even if they go offline. We then sync this local state with the server in the background."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code)

**Android (Kotlin):**
- **Feed:** `Paging 3` + `RemoteMediator` for seamless local/remote loading.
- **Cart:** `Room` DB with `Flow` observation for real-time UI updates.
- **Networking:** `Retrofit` with `OkHttp` interceptors for auth and logging.

**iOS (Swift):**
- **Feed:** `SwiftUI List` + `@ObservableObject` + Custom pagination.
- **Cart:** `SwiftData` or `CoreData` for persistence.
- **Networking:** `URLSession` + `Async/Await`.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 5. CAPACITY ESTIMATION

**Assumptions:**
- 100M DAU.
- 5 product searches/day per user.
- 1 purchase/month per user.

**Calculation:**
1. **Search RPS:**
   - 100M * 5 = 500M searches/day.
   - 500M / 86,400 ≈ 5,800 avg RPS.
   - Peak RPS ≈ 30,000 (5x avg).
2. **Order Volume:**
   - 100M users * 1 / 30 days ≈ 3.3M orders/day.
   - ~40 orders per second.
3. **Storage:**
   - 1 Billion products.
   - 10 KB metadata per product ≈ 10 TB total catalog metadata.
   - Images: 1B products * 5 images * 100 KB ≈ 500 TB on S3/CDN.
4. **Bandwidth:**
   - Image-heavy feed: 100M * 20 images * 100 KB ≈ 200 TB/day.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Mobile Client] <--> B[API Gateway / BFF]
    B --> C[Catalog Service]
    B --> D[Search Service]
    B --> E[Cart/Checkout Service]
    B --> F[Order Service]

    C <--> G[(NoSQL - Product Details)]
    D <--> H[(ElasticSearch - Index)]
    E <--> I[(Redis - Cart Cache)]
    E <--> J[(SQL - Payments/Orders)]

    A <--> K[CDN - Product Images]
    L[Asset Storage - S3] --> K

    M[Notification Service] --> A
    N[Analytics/Personalization] --> B
```

**What to Say:**
"The architecture follows a microservices pattern with an **API Gateway** or **BFF (Backend for Frontend)** to optimize mobile requests. We use **ElasticSearch** for high-performance search with filters. For product details, **NoSQL** provides high scalability. **SQL** is used for Orders and Payments where ACID compliance is non-negotiable. Images are delivered via **CDN** to minimize latency."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 7. MOBILE ARCHITECTURE (THE REPOSITORY PATTERN)

### LEVEL 1: WHITEBOARD
UI → ViewModel → Repository → (Local DB + Remote API)

### LEVEL 2: EXPLANATION
"The **Catalog Repository** abstracts the data source. For the Home Feed, we use a **Pagination/Paging Library** to load items efficiently. The **Cart Repository** is special; it uses a **Local-First** approach, persisting to a **Room/SQLite** database so the user's cart is never lost, even if they go offline. We then sync this local state with the server in the background."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code)

**Android (Kotlin):**
- **Feed:** `Paging 3` + `RemoteMediator` for seamless local/remote loading.
- **Cart:** `Room` DB with `Flow` observation for real-time UI updates.
- **Networking:** `Retrofit` with `OkHttp` interceptors for auth and logging.

**iOS (Swift):**
- **Feed:** `SwiftUI List` + `@ObservableObject` + Custom pagination.
- **Cart:** `SwiftData` or `CoreData` for persistence.
- **Networking:** `URLSession` + `Async/Await`.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 8. SPECIFIC IMPLEMENTATION: SEARCH & DISCOVERY

### WHAT TO DRAW
UI (Search Bar) → SearchViewModel → SearchRepository → API (Autocomplete) → Local Cache → Search Results UI.

### WHAT TO SAY
"Search is the entry point for most users. We implement **Type-ahead (Autocomplete)** with a **Debounce** mechanism (e.g., 300ms) to avoid overwhelming the API. Results are cached locally to provide an instant 'Recently Searched' feature. Filters and Sorting are handled via query parameters passed to the Search API."

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 9. OFFLINE CART & SYNCHRONIZATION

### DATA FLOW: ADD TO CART
1. **User Action:** Taps "Add to Cart".
2. **Local Repository:** Immediately updates **Local DB** (Optimistic UI).
3. **Sync Worker:** **WorkManager** (Android) or **BackgroundTasks** (iOS) attempts to sync with the server.
4. **Conflict Handling:** If the user added items on Web, we merge the local cart with the server cart using a `merged_at` timestamp or **Unique ID** merging.

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 10. API DESIGN

### 1. Product Feed (REST)
**GET** `/v1/products?category={id}&cursor={cursor}&limit=20`
**Response:**
```json
{
  "products": [
    { "id": "p123", "name": "...", "price": "...", "thumb": "..." }
  ],
  "next_cursor": "..."
}
```

### 2. Cart Sync (REST)
**POST** `/v1/cart/sync`
**Request:**
```json
{
  "local_cart_items": [
    { "product_id": "p123", "quantity": 2, "added_at": "..." }
  ]
}
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.

## 11. DATA FLOW: CHECKOUT SEQUENCE

```mermaid
sequenceDiagram
    participant User
    participant UI
    participant VM as CheckoutVM
    participant Repo as OrderRepo
    participant API as OrderService
    participant Pay as PaymentSDK
    participant DB as SQL DB

    User->>UI: Tap "Place Order"
    UI->>VM: startCheckout()
    VM->>Repo: createOrder(cartItems)
    Repo->>API: POST /v1/orders
    API->>DB: Create "PENDING" Order
    API-->>Repo: OrderID + PaymentIntent
    Repo-->>VM: PaymentDetails
    VM->>Pay: Launch Payment UI (Stripe/Internal)
    Pay-->>VM: Payment Success Token
    VM->>Repo: confirmPayment(token)
    Repo->>API: POST /v1/orders/{id}/confirm
    API->>DB: Update "PAID"
    API-->>Repo: Success
    Repo-->>UI: Show Confirmation
```

---

## 12. PERFORMANCE & RELIABILITY (MOBILE)

- **Image Optimization:**
    - Use **WebP/AVIF** formats for smaller size.
    - Implement **Progressive Loading** (Low-res blurred image first).
    - **Caching:** Use 3-tier caching (Memory, Disk, CDN).
- **List Performance:**
    - Use `RecyclerView` (Android) or `LazyVStack` (iOS).
    - **Image Prefetching:** Load images for the next few rows before they appear.
- **Reliability:**
    - **Idempotency:** Ensure "Place Order" is idempotent via a unique `request_id` to prevent double charges if the user taps twice or network retries.

---

## 13. SECURITY & PRIVACY

- **PCI-DSS Compliance:** Never store credit card numbers on the device. Use **Tokenization** (Stripe/Braintree).
- **HTTPS/TLS:** All traffic must be encrypted.
- **Input Validation:** Sanitize all fields in the checkout form.

---

## 14. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **BFF Pattern:** Mentions using a Backend-for-Frontend to aggregate data for mobile UI.
- ✅ **Idempotency:** Discusses using Request IDs for payment safety.
- ✅ **Optimistic UI:** Explains why "Add to Cart" should be instant locally.
- ✅ **Deep Linking:** Mentions how `myapp://product/{id}` handles marketing and shares.
- ✅ **Modularization:** Discusses splitting the app into `feature-cart`, `feature-search` for faster builds and team isolation.

---

## 15. INTERVIEWER FOLLOW-UP QUESTIONS

**Q: How do you handle deep linking for a product?**
*A:* Use a **Modular Navigation** system. The deep link `.../product/123` is parsed by a Router, which fetches the product ID and pushes the `ProductDetailsFragment/View` onto the stack. If the app isn't running, we handle it in `onCreate/onOpenURL`.

**Q: What happens if the price changes while the item is in the cart?**
*A:* On the Checkout screen, we perform a **Price Validation** API call. If there's a discrepancy, we notify the user and ask for confirmation before proceeding.

**Q: Why use a BFF for an e-commerce app?**
*A:* E-commerce pages (like Home) often need data from 5+ services (Catalog, Deals, Recommendations, Cart status, User profile). A BFF aggregates these into a single mobile-optimized JSON response to reduce round-trips and battery consumption.

---

## 16. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Scale, Offline, Payments).
- **5-10m:** Capacity Estimation (RPS, Bandwidth).
- **10-20m:** High-level Arch (BFF, Microservices).
- **20-30m:** Mobile Arch (Repository, Local DB, Pagination).
- **30-40m:** Deep Dive: **Checkout Flow (Idempotency)** & **Search (Debounce)**.
- **40-45m:** Trade-offs, Performance, and Security.

---

## 17. ONE-PAGE CHEAT SHEET

- **Goal:** Amazon-like app, 100M DAU, Reliable Checkout.
- **Mobile:** Repository Pattern, Room/CoreData, Paging Library.
- **Backend:** BFF, ElasticSearch (Search), Redis (Cart), SQL (Orders).
- **State:** Optimistic UI for Cart, State Machine for Checkout.
- **Performance:** WebP images, 3-tier caching, Prefetching.
- **Security:** PCI-DSS (Tokenization), HTTPS, Idempotency keys.
- **Reliability:** Retry with backoff, Idempotent APIs.
