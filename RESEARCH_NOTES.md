# Research Notes — RxMvp Project

> Internal working notes for the RxMvp research initiative.
> Maintainer: Younes Aliabadi (younes372@gmail.com)

---

## Project Identity

**Full Title:** RxMvp: A Research Framework for Reactive Stream Orchestration in MVP-based Android Architectures

**Short Description:** An evolving Android research prototype investigating reactive operator composition, lifecycle-aware stream management, and dependency-injection-scoped presenters within the MVP architectural pattern.

**Keywords:** Reactive Programming, RxJava 2, MVP Architecture, Dagger 2, Android, Operator Semantics, Lifecycle Management, RxBinding, Stream Orchestration

---

## Research Positioning

### Problem Statement

While reactive programming libraries (RxJava, Project Reactor, Kotlin Flow) are widely adopted in Android development, there is limited systematic investigation into:

1. How operator composition patterns interact with Android lifecycle boundaries
2. The empirical behavior of debounced reactive UI pipelines under real user input patterns
3. Testability of reactive operator chains when decoupled from the Android framework

### Contribution Framework

This project contributes a **reproducible instrumentation platform** rather than a production application. Each screen (Home, Shop, Playground) serves as a controlled environment for observing specific reactive patterns:

| Screen | Reactive Pattern Under Study |
|--------|------------------------------|
| Home (MainActivity) | Click-driven `switchMap` with `Schedulers.trampoline` |
| Shop (ShopActivity) | Synchronous MVP data flow (baseline, non-reactive) |
| Playground (PlaygroundActivity) | Multi-operator composition with debounced re-evaluation |

### Differentiation from Prior Work

- Unlike RxJava sample repositories (which demonstrate API usage), RxMvp investigates **architectural integration**: how reactive streams fit within MVP contracts and DI scopes.
- Unlike production apps, RxMvp isolates variables: each screen tests exactly one reactive hypothesis.
- The Playground provides **live, observable output** rather than static unit test assertions, enabling qualitative analysis of operator behavior.

---

## Methodology Notes

### Phase I–IV (2017–2018): Foundation

Initial phases established the MVP scaffold and incrementally integrated RxJava capabilities:
- Phase I: Dagger 2 component hierarchy with `@MainScope` / `@Main2Scope`
- Phase II: Basic Observable factories (`just`, `create`, `defer`)
- Phase III: `CompositeDisposable` for lifecycle-bound subscription management
- Phase IV: RxBinding for declarative UI event streams

### Phase V (2026): Rx Playground

The Playground represents a methodological shift from **demonstration** to **instrumentation**:

- **Input Model:** User-provided numeric sequences parsed with tolerance for malformed input (commas, semicolons, spaces, invalid tokens). This models real-world data ingestion robustness.
- **Operator Isolation:** Each operator is tested independently against the same input, enabling controlled comparison.
- **Live Re-evaluation:** The 400ms debounce window was chosen empirically: short enough for perceptual immediacy, long enough to avoid redundant computation during active typing.
- **JVM Isolation:** `PlaygroundModle` deliberately avoids all Android imports, validating RQ3 (pure-JVM fidelity).

### Observations (Preliminary)

1. `Schedulers.trampoline()` in the Home presenter causes synchronous execution on the calling thread — acceptable for `Observable.just()` but would block on network calls.
2. `skip(1)` is mandatory when subscribing to RxBinding's `InitialValueObservable` (e.g., `textChanges`, `itemSelections`) to avoid spurious initial emissions triggering re-evaluation.
3. `buffer(2)` with odd-length input produces a trailing partial buffer — documented behavior but often surprising to practitioners.
4. `onErrorReturn` terminates the stream after the first error; for continuous error handling, `onErrorResumeNext` with a retry observable would be more appropriate (future work).

---

## Planned Investigations

### Phase VI: Performance Benchmarking
- Measure `subscribeOn(Schedulers.io())` vs `Schedulers.computation()` overhead for CPU-bound operator chains
- Quantify allocation pressure of `toList()` vs incremental `subscribe()` for large streams
- Instrument with `System.nanoTime()` around operator application

### Phase VII: Backpressure
- Extend Playground to support `Flowable` with backpressure strategies
- Compare `BUFFER`, `DROP`, `LATEST`, `ERROR` modes under synthetic high-frequency emission
- Visualize item loss under each strategy

### Phase VIII: Concurrency Stress Testing
- Introduce `flatMap` with configurable concurrency parameter
- Test `CompositeDisposable.dispose()` under active multi-threaded emission
- Verify no leaked subscriptions via `RxJavaPlugins.setOnObservableSubscribe`

### Phase IX: Migration Analysis
- Document mechanical transformation from RxJava 2 → Kotlin Coroutines/Flow
- Compare cognitive complexity of equivalent operator chains
- Assess whether MVP contracts simplify or complicate migration

---

## Technical Debt & Known Issues

| Issue | Severity | Notes |
|-------|----------|-------|
| AGP 3.0.1 / Gradle 4.1 | Low | Intentional for research reproducibility; not production-targeted |
| `compile` keyword (deprecated) | Low | Would need `implementation` migration for AGP 7+ |
| `butterknifelite` from JCenter mirror | Medium | Legacy dependency; consider migration to ViewBinding |
| No instrumentation tests | Medium | JVM tests cover logic; UI tests deferred |
| `HomeModle.y()` returns hardcoded string | Low | Placeholder for future network-backed data |

---

## Collaboration Notes

For collaborators joining this project:

1. **Read the README.md** for architectural overview and research questions.
2. **Run `PlaygroundModleTest`** to verify your environment: `./gradlew test`
3. **Follow the MVP naming convention:** `<Screen>Modle`, `<Screen>Persenter`, `<Screen>View` (note: intentional spelling preserved from original codebase for consistency).
4. **All reactive subscriptions** must be added to the presenter's `CompositeDisposable` and disposed in `onDestory()`.
5. **New operators** should be added to the `Operator` enum, implemented in `PlaygroundModle.run()`, and covered by at least one test in `PlaygroundModleTest`.

---

*Last updated: 2026-12-30*
*Status: Active research — Phase V complete, Phase VI planning*
