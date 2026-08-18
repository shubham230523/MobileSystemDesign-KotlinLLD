# Mobile System Design Interview Guide: Dependency Injection Framework (Dagger/Hilt)

**Target Experience:** 3–6 Years
**Duration:** 45–60 Minutes
**Platform:** General Mobile (Android Focus for implementation)

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Source Code + Annotations] --> B[Annotation Processor / KSP]
    B --> C[Metadata Parser]
    C --> D[Graph Builder / Validator]
    D --> E[Directed Acyclic Graph - DAG]
    E --> F[Code Generator]
    F --> G[Generated Java/Kotlin Source]
    G --> H[Final App Binary]

    subgraph "Validation Step"
    E --> E1[Cycle Detection]
    E --> E2[Missing Binding Check]
    end
```

**What to Say:**
"The framework operates primarily at **compile-time**. It parses annotations to build a **Directed Acyclic Graph (DAG)** of all dependencies. If a cycle or missing binding is detected, the build fails immediately. Once validated, the framework generates **Factory classes** for every dependency, which are then called at runtime to instantiate objects without using slow reflection."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
Annotations (@Inject) → Annotation Processor → Factories → Component (Container) → Client (Activity)

### LEVEL 2: EXPLANATION
"The architecture is centered around **Components** (the containers) and **Modules** (the provider definitions). For mobile, we map these components to the **App, Activity, and Fragment lifecycles**. The framework generates a 'Mirror' of our lifecycle: an `ApplicationComponent` lives for the app's life, and an `ActivityComponent` is created and destroyed with the Activity."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code for Generated Code)

**Manual Definition:**
```kotlin
class UserRepository @Inject constructor(val api: Api)
```

**Generated Factory (Simplified):**
```kotlin
class UserRepository_Factory(val apiProvider: Provider<Api>) {
    fun get(): UserRepository {
        return UserRepository(apiProvider.get())
    }
}
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 8. SPECIFIC IMPLEMENTATION: GRAPH VALIDATION (DAG)

### WHAT TO DRAW
Node A → Node B → Node C (Valid)
Node A → Node B → Node A (Compile Error: Cycle Detected)

### WHAT TO SAY
"We use a **Topological Sort** or **DFS (Depth First Search)** to validate the graph. As we traverse the dependencies, we track nodes in the current 'path'. If we encounter a node already in the path, we've found a **circular dependency**. This must be caught at compile-time to prevent `StackOverflowError` at runtime."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 1. PROBLEM STATEMENT
We are building a **Dependency Injection (DI) Framework** for mobile applications. A DI framework automates the creation and management of objects (dependencies) and their lifecycles, reducing boilerplate and improving testability.

- **Primary Users:** Mobile developers.
- **Primary Journey:** Define dependencies (@Inject/@Provide) → Define containers (@Component/@Module) → Framework generates code → Inject into client (Activity/Fragment).
- **Challenges:** Minimizing app startup latency, ensuring compile-time safety (no runtime crashes due to missing dependencies), and integrating with strict mobile lifecycles (Process death, Configuration changes).

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Source Code + Annotations] --> B[Annotation Processor / KSP]
    B --> C[Metadata Parser]
    C --> D[Graph Builder / Validator]
    D --> E[Directed Acyclic Graph - DAG]
    E --> F[Code Generator]
    F --> G[Generated Java/Kotlin Source]
    G --> H[Final App Binary]

    subgraph "Validation Step"
    E --> E1[Cycle Detection]
    E --> E2[Missing Binding Check]
    end
```

**What to Say:**
"The framework operates primarily at **compile-time**. It parses annotations to build a **Directed Acyclic Graph (DAG)** of all dependencies. If a cycle or missing binding is detected, the build fails immediately. Once validated, the framework generates **Factory classes** for every dependency, which are then called at runtime to instantiate objects without using slow reflection."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
Annotations (@Inject) → Annotation Processor → Factories → Component (Container) → Client (Activity)

### LEVEL 2: EXPLANATION
"The architecture is centered around **Components** (the containers) and **Modules** (the provider definitions). For mobile, we map these components to the **App, Activity, and Fragment lifecycles**. The framework generates a 'Mirror' of our lifecycle: an `ApplicationComponent` lives for the app's life, and an `ActivityComponent` is created and destroyed with the Activity."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code for Generated Code)

**Manual Definition:**
```kotlin
class UserRepository @Inject constructor(val api: Api)
```

**Generated Factory (Simplified):**
```kotlin
class UserRepository_Factory(val apiProvider: Provider<Api>) {
    fun get(): UserRepository {
        return UserRepository(apiProvider.get())
    }
}
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 8. SPECIFIC IMPLEMENTATION: GRAPH VALIDATION (DAG)

### WHAT TO DRAW
Node A → Node B → Node C (Valid)
Node A → Node B → Node A (Compile Error: Cycle Detected)

### WHAT TO SAY
"We use a **Topological Sort** or **DFS (Depth First Search)** to validate the graph. As we traverse the dependencies, we track nodes in the current 'path'. If we encounter a node already in the path, we've found a **circular dependency**. This must be caught at compile-time to prevent `StackOverflowError` at runtime."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 2. CLARIFYING QUESTIONS

| Question | Why am I asking this? | Assumption for this Guide |
| :--- | :--- | :--- |
| **Compile-time vs Runtime?** | Compile-time (Dagger) is faster at runtime; Runtime (Koin) is easier to use. | **Compile-time** (for performance). |
| **Reflection usage?** | Reflection is slow on Android/iOS. | **Zero Reflection** (Code Generation). |
| **Lifecycle Awareness?** | Android Activities are recreated. | Yes, built-in support for Android Lifecycles. |
| **Multi-module support?** | Large apps are split into many Gradle/Bazel modules. | Yes, must support cross-module injection. |
| **Graph Validation?** | How do we catch circular dependencies? | **Strict Compile-time validation**. |
| **Scoping?** | Do we need Singleton vs. Short-lived scopes? | Yes (Singleton, ActivityScoped, etc.). |
| **Kotlin/Java/Swift?** | Impacts annotation processing tools. | **Kotlin/Java** (KSP/KAPT). |

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Source Code + Annotations] --> B[Annotation Processor / KSP]
    B --> C[Metadata Parser]
    C --> D[Graph Builder / Validator]
    D --> E[Directed Acyclic Graph - DAG]
    E --> F[Code Generator]
    F --> G[Generated Java/Kotlin Source]
    G --> H[Final App Binary]

    subgraph "Validation Step"
    E --> E1[Cycle Detection]
    E --> E2[Missing Binding Check]
    end
```

**What to Say:**
"The framework operates primarily at **compile-time**. It parses annotations to build a **Directed Acyclic Graph (DAG)** of all dependencies. If a cycle or missing binding is detected, the build fails immediately. Once validated, the framework generates **Factory classes** for every dependency, which are then called at runtime to instantiate objects without using slow reflection."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
Annotations (@Inject) → Annotation Processor → Factories → Component (Container) → Client (Activity)

### LEVEL 2: EXPLANATION
"The architecture is centered around **Components** (the containers) and **Modules** (the provider definitions). For mobile, we map these components to the **App, Activity, and Fragment lifecycles**. The framework generates a 'Mirror' of our lifecycle: an `ApplicationComponent` lives for the app's life, and an `ActivityComponent` is created and destroyed with the Activity."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code for Generated Code)

**Manual Definition:**
```kotlin
class UserRepository @Inject constructor(val api: Api)
```

**Generated Factory (Simplified):**
```kotlin
class UserRepository_Factory(val apiProvider: Provider<Api>) {
    fun get(): UserRepository {
        return UserRepository(apiProvider.get())
    }
}
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 8. SPECIFIC IMPLEMENTATION: GRAPH VALIDATION (DAG)

### WHAT TO DRAW
Node A → Node B → Node C (Valid)
Node A → Node B → Node A (Compile Error: Cycle Detected)

### WHAT TO SAY
"We use a **Topological Sort** or **DFS (Depth First Search)** to validate the graph. As we traverse the dependencies, we track nodes in the current 'path'. If we encounter a node already in the path, we've found a **circular dependency**. This must be caught at compile-time to prevent `StackOverflowError` at runtime."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 3. FUNCTIONAL REQUIREMENTS

### MUST HAVE
- **Annotation-based API** (@Inject, @Module, @Provides).
- **Code Generation** of Factories and Providers.
- **Scoping support** (e.g., @Singleton).
- **Dependency Graph Validation** (Cycles, Missing bindings).
- **Mobile Lifecycle Integration** (e.g., @AndroidEntryPoint).

### NICE TO HAVE
- **Subcomponents/Modules** for feature isolation.
- **Lazy Injection** (`Lazy<T>`) and **Provider Injection** (`Provider<T>`).
- **Assisted Injection** (Passing runtime parameters).

### OUT OF SCOPE
- **Service Locator** patterns.
- **Remote DI** (Dynamic feature delivery injection).

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Source Code + Annotations] --> B[Annotation Processor / KSP]
    B --> C[Metadata Parser]
    C --> D[Graph Builder / Validator]
    D --> E[Directed Acyclic Graph - DAG]
    E --> F[Code Generator]
    F --> G[Generated Java/Kotlin Source]
    G --> H[Final App Binary]

    subgraph "Validation Step"
    E --> E1[Cycle Detection]
    E --> E2[Missing Binding Check]
    end
```

**What to Say:**
"The framework operates primarily at **compile-time**. It parses annotations to build a **Directed Acyclic Graph (DAG)** of all dependencies. If a cycle or missing binding is detected, the build fails immediately. Once validated, the framework generates **Factory classes** for every dependency, which are then called at runtime to instantiate objects without using slow reflection."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
Annotations (@Inject) → Annotation Processor → Factories → Component (Container) → Client (Activity)

### LEVEL 2: EXPLANATION
"The architecture is centered around **Components** (the containers) and **Modules** (the provider definitions). For mobile, we map these components to the **App, Activity, and Fragment lifecycles**. The framework generates a 'Mirror' of our lifecycle: an `ApplicationComponent` lives for the app's life, and an `ActivityComponent` is created and destroyed with the Activity."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code for Generated Code)

**Manual Definition:**
```kotlin
class UserRepository @Inject constructor(val api: Api)
```

**Generated Factory (Simplified):**
```kotlin
class UserRepository_Factory(val apiProvider: Provider<Api>) {
    fun get(): UserRepository {
        return UserRepository(apiProvider.get())
    }
}
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 8. SPECIFIC IMPLEMENTATION: GRAPH VALIDATION (DAG)

### WHAT TO DRAW
Node A → Node B → Node C (Valid)
Node A → Node B → Node A (Compile Error: Cycle Detected)

### WHAT TO SAY
"We use a **Topological Sort** or **DFS (Depth First Search)** to validate the graph. As we traverse the dependencies, we track nodes in the current 'path'. If we encounter a node already in the path, we've found a **circular dependency**. This must be caught at compile-time to prevent `StackOverflowError` at runtime."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 4. NON-FUNCTIONAL REQUIREMENTS

- **Performance (Runtime):** Near-zero overhead; minimize app startup time.
- **Performance (Build):** Incremental annotation processing to avoid slow builds.
- **Reliability:** 100% type-safety; no `NullPointerException` due to DI.
- **Developer Experience:** Clear error messages for broken graphs.
- **Mobile Specifics:**
    - **Memory:** Avoid storing unnecessary object references.
    - **Binary Size:** Minimize the amount of generated code (Dex limit).

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Source Code + Annotations] --> B[Annotation Processor / KSP]
    B --> C[Metadata Parser]
    C --> D[Graph Builder / Validator]
    D --> E[Directed Acyclic Graph - DAG]
    E --> F[Code Generator]
    F --> G[Generated Java/Kotlin Source]
    G --> H[Final App Binary]

    subgraph "Validation Step"
    E --> E1[Cycle Detection]
    E --> E2[Missing Binding Check]
    end
```

**What to Say:**
"The framework operates primarily at **compile-time**. It parses annotations to build a **Directed Acyclic Graph (DAG)** of all dependencies. If a cycle or missing binding is detected, the build fails immediately. Once validated, the framework generates **Factory classes** for every dependency, which are then called at runtime to instantiate objects without using slow reflection."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
Annotations (@Inject) → Annotation Processor → Factories → Component (Container) → Client (Activity)

### LEVEL 2: EXPLANATION
"The architecture is centered around **Components** (the containers) and **Modules** (the provider definitions). For mobile, we map these components to the **App, Activity, and Fragment lifecycles**. The framework generates a 'Mirror' of our lifecycle: an `ApplicationComponent` lives for the app's life, and an `ActivityComponent` is created and destroyed with the Activity."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code for Generated Code)

**Manual Definition:**
```kotlin
class UserRepository @Inject constructor(val api: Api)
```

**Generated Factory (Simplified):**
```kotlin
class UserRepository_Factory(val apiProvider: Provider<Api>) {
    fun get(): UserRepository {
        return UserRepository(apiProvider.get())
    }
}
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 8. SPECIFIC IMPLEMENTATION: GRAPH VALIDATION (DAG)

### WHAT TO DRAW
Node A → Node B → Node C (Valid)
Node A → Node B → Node A (Compile Error: Cycle Detected)

### WHAT TO SAY
"We use a **Topological Sort** or **DFS (Depth First Search)** to validate the graph. As we traverse the dependencies, we track nodes in the current 'path'. If we encounter a node already in the path, we've found a **circular dependency**. This must be caught at compile-time to prevent `StackOverflowError` at runtime."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 5. CAPACITY ESTIMATION (FRAMEWORK SCALE)

**Assumptions:**
- **Project Size:** 5,000+ classes.
- **Dependency Count:** 20,000+ bindings.
- **Target Startup Impact:** < 50ms for DI initialization.

**Calculation:**
1. **Graph Complexity:** O(N + E) where N is nodes (classes) and E is edges (dependencies).
2. **Build Time Impact:** For a 5,000 class app, KSP/KAPT might add 2-5 minutes to a full build, but must be < 10s for incremental builds.
3. **Memory Overhead:** If 1,000 Singletons are created, each taking 1KB, that's 1MB of heap—significant on low-end devices.
4. **Binary Size:** Each generated Factory adds ~100-200 bytes. 20k bindings ≈ 4MB added to the APK/IPA.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 6. HIGH-LEVEL ARCHITECTURE (WHITEBOARD)

```mermaid
graph TD
    A[Source Code + Annotations] --> B[Annotation Processor / KSP]
    B --> C[Metadata Parser]
    C --> D[Graph Builder / Validator]
    D --> E[Directed Acyclic Graph - DAG]
    E --> F[Code Generator]
    F --> G[Generated Java/Kotlin Source]
    G --> H[Final App Binary]

    subgraph "Validation Step"
    E --> E1[Cycle Detection]
    E --> E2[Missing Binding Check]
    end
```

**What to Say:**
"The framework operates primarily at **compile-time**. It parses annotations to build a **Directed Acyclic Graph (DAG)** of all dependencies. If a cycle or missing binding is detected, the build fails immediately. Once validated, the framework generates **Factory classes** for every dependency, which are then called at runtime to instantiate objects without using slow reflection."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 7. MOBILE ARCHITECTURE (COMPONENT PATTERN)

### LEVEL 1: WHITEBOARD
Annotations (@Inject) → Annotation Processor → Factories → Component (Container) → Client (Activity)

### LEVEL 2: EXPLANATION
"The architecture is centered around **Components** (the containers) and **Modules** (the provider definitions). For mobile, we map these components to the **App, Activity, and Fragment lifecycles**. The framework generates a 'Mirror' of our lifecycle: an `ApplicationComponent` lives for the app's life, and an `ActivityComponent` is created and destroyed with the Activity."

### LEVEL 3: IMPLEMENTATION (Pseudo-Code for Generated Code)

**Manual Definition:**
```kotlin
class UserRepository @Inject constructor(val api: Api)
```

**Generated Factory (Simplified):**
```kotlin
class UserRepository_Factory(val apiProvider: Provider<Api>) {
    fun get(): UserRepository {
        return UserRepository(apiProvider.get())
    }
}
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 8. SPECIFIC IMPLEMENTATION: GRAPH VALIDATION (DAG)

### WHAT TO DRAW
Node A → Node B → Node C (Valid)
Node A → Node B → Node A (Compile Error: Cycle Detected)

### WHAT TO SAY
"We use a **Topological Sort** or **DFS (Depth First Search)** to validate the graph. As we traverse the dependencies, we track nodes in the current 'path'. If we encounter a node already in the path, we've found a **circular dependency**. This must be caught at compile-time to prevent `StackOverflowError` at runtime."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 9. MOBILE LIFECYCLE & SCOPING

### SCOPING STRATEGY
- **@Singleton:** Instance lives in `ApplicationComponent`. Reused throughout app life.
- **@ActivityScoped:** Instance lives in `ActivityComponent`. Reused within one Activity instance (destroyed on Finish).
- **@FragmentScoped:** Instance lives in `FragmentComponent`.

### WHAT TO SAY
"Mobile DI frameworks must handle **lifecycle-bound containers**. When an Activity starts, we create its component and inject dependencies. When it's destroyed, we clear the component to prevent **Memory Leaks**. This is achieved by generating 'Hilt-style' wrappers that hook into `onCreate` and `onDestroy`."

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 10. API DESIGN (ANNOTATIONS)

### 1. Dependency Declaration
`@Inject`: Marks constructor or field to be populated.
`@Provides`: Used in Modules for third-party classes (e.g., Retrofit).
`@Bind`: Efficiently binds an interface to its implementation.

### 2. Container Declaration
`@Component`: The top-level bridge between Modules and Clients.
`@Module`: A class that 'packages' related @Provides methods.

### 3. Scope Declaration
`@Scope`: Meta-annotation to define custom lifetimes.

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.

## 11. DATA FLOW: INJECTION PROCESS

```mermaid
sequenceDiagram
    participant Dev as Developer
    participant KSP as KSP/Annotation Processor
    participant Gen as Generated Code
    participant App as Mobile App Runtime

    Dev->>KSP: Build Project (@Inject UserRepository)
    KSP->>KSP: Validate Graph (No Cycles)
    KSP->>Gen: Generate UserRepository_Factory.java
    KSP->>Gen: Generate ActivityComponent_Impl.java
    App->>App: Activity.onCreate()
    App->>Gen: ActivityComponent.inject(this)
    Gen->>Gen: Factory.get()
    Gen-->>App: Injects UserRepository instance
```

---

## 12. PERFORMANCE & RELIABILITY

- **App Startup Optimization:**
    - Use **Lazy Injection** for heavy objects (e.g., Analytics) to delay instantiation until needed.
    - Avoid heavy work in constructors of injected objects.
- **Incremental Build Performance:**
    - Use **KSP (Kotlin Symbol Processing)** over KAPT for 2x faster build times.
    - Avoid 'Giant' modules; split the DI graph into multiple smaller components.
- **Reliability:**
    - Catch all graph errors at **Compile Time**.
    - Ensure **Thread Safety** in generated Singleton providers (using Double-Checked Locking).

---

## 13. FAILURE SCENARIOS

| Failure | Detection | Recovery | Developer Experience |
| :--- | :--- | :--- | :--- |
| **Circular Dependency** | DAG Traversal (DFS) | Fail Build | Error: "Node A -> Node B -> Node A" |
| **Missing Binding** | Graph Validation | Fail Build | Error: "Api cannot be provided without @Provides" |
| **Multiple Bindings** | Duplicate Check | Fail Build | Error: "Multiple @Provides for the same type" |
| **Scope Mismatch** | Component Validation | Fail Build | Error: "Singleton cannot be injected into ActivityComponent" |

---

## 14. TESTING THE DI FRAMEWORK

- **Unit Tests:** Verify generated code correctly instantiates classes.
- **Integration Tests:** Test that `@Inject` correctly populates fields in an Activity.
- **Graph Tests:** Create 'Mock' modules to verify the framework handles graph swaps for testing.
- **Build Performance Benchmarks:** Measure KSP overhead as the number of classes increases.

---

## 15. TRADE-OFFS

| Decision | Why | Alternative | Why not |
| :--- | :--- | :--- | :--- |
| **Code Generation** | Zero runtime overhead. | Reflection | Reflection is slow on Android/iOS. |
| **Compile-time Check**| Fails fast; safe. | Runtime DI (Koin) | Koin is easier to write but can crash at runtime. |
| **Scoping** | Reuses instances; saves memory. | Transient (New every time) | High memory churn; inconsistent state. |

---

## 16. SENIOR SIGNALS (INTERVIEW TIPS)
- ✅ **KSP vs KAPT:** Mentions KSP for faster builds.
- ✅ **DAG Validation:** Understands that the graph is a Directed Acyclic Graph.
- ✅ **Double-Checked Locking:** Mentions it for thread-safe Singleton generation.
- ✅ **Incremental Processing:** Discusses why DI frameworks can slow down large project builds.
- ✅ **Assisted Injection:** Recognizes the need to pass runtime IDs into DI-managed objects.

---

## 17. 45-MINUTE INTERVIEW PLAN
- **0-5m:** Clarify (Performance, Lifecycle, Reflection).
- **5-10m:** Estimation (Build impact, Binary size).
- **10-25m:** High-level Arch (Annotations -> KSP -> Code Gen -> DAG).
- **25-35m:** Deep dive: **Lifecycle Scoping** and **Graph Validation**.
- **35-45m:** Performance (Startup, Build-time) and Trade-offs (Compile-time vs Runtime).

---

## 18. ONE-PAGE CHEAT SHEET

- **Concepts:** DAG, Annotation Processing, Code Gen, Scoping, Factories.
- **Tools:** KSP, KAPT, JavaPoet/KotlinPoet (for code gen).
- **Annotations:** @Inject, @Module, @Provides, @Singleton, @Scope.
- **Performance:** Lazy injection, Double-checked locking, Incremental builds.
- **Failure:** Cycles, Missing bindings, Scope leakage.
- **Android:** Hilt, @AndroidEntryPoint, ViewModel Injection.
