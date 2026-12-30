# RxMvp: A Research Framework for Reactive Stream Orchestration in MVP-based Android Architectures

> **Research Project** — Investigating declarative reactive pipelines, operator composition semantics, and lifecycle-aware stream management within Model-View-Presenter architectures on Android.

---

## Abstract

This repository presents **RxMvp**, an evolving research prototype that explores the intersection of **Reactive Streams (RxJava 2)**, **Dependency Injection (Dagger 2)**, and the **Model-View-Presenter (MVP)** architectural pattern on Android. The project investigates how reactive operator chains can be composed, scheduled, and lifecycle-managed within strictly separated presentation layers, and introduces an interactive **Rx Playground** environment for empirical observation of operator semantics under varying input distributions.

The work contributes:
1. A reproducible MVP scaffold with Dagger 2 scoped injection for reactive dependencies.
2. A live operator-evaluation environment (Rx Playground) supporting 9 canonical Rx operators with real-time debounced re-evaluation.
3. A JVM-isolated operator model (`PlaygroundModle`) enabling deterministic unit verification independent of the Android runtime.
4. Empirical observations on scheduling strategies (`Schedulers.io` vs `Schedulers.trampoline`) within MVP presenter lifecycles.

---

## 1. Motivation & Research Questions

Modern Android applications increasingly adopt reactive paradigms to manage asynchronous data flows, UI event streams, and network orchestration. However, the literature lacks systematic empirical studies on:

- **RQ1:** How does operator composition depth affect main-thread responsiveness in MVP presenters?
- **RQ2:** What is the measurable impact of `debounce`-driven re-evaluation on perceived UI latency?
- **RQ3:** Can a pure-JVM operator model faithfully reproduce Android-observable stream semantics for testing purposes?
- **RQ4:** How do Dagger 2 scoped components interact with `CompositeDisposable` lifecycle boundaries?

RxMvp serves as an instrumentation platform to investigate these questions incrementally.

---

## 2. Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        Application (G.java)                      │
│         Builds app-scoped Main1Component (Dagger 2)             │
└────────────────────────────┬────────────────────────────────────┘
                             │ injects
        ┌────────────────────┼────────────────────┐
        ▼                    ▼                    ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────────┐
│  MainActivity│   │ ShopActivity │   │PlaygroundActivity│
│  (Home MVP)  │   │  (Shop MVP)  │   │ (Rx Playground)  │
└──────┬───────┘   └──────┬───────┘   └────────┬─────────┘
       │                  │                     │
       ▼                  ▼                     ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────────┐
│HomePersenter │   │ShopPersenter │   │PlaygroundPersenter│
│HomeModle     │   │ShopModle     │   │PlaygroundModle   │
│HomeView      │   │ShopView      │   │PlaygroundView    │
└──────────────┘   └──────────────┘   └──────────────────┘
```

### Layer Responsibilities

| Layer | Responsibility | Reactive Role |
|-------|---------------|---------------|
| **Model** | Data production, parsing, pure operator pipelines | `Observable` source / transformer |
| **View** | UI rendering, user-event emission | `Observable` producer (via RxBinding) |
| **Presenter** | Orchestration, scheduling, lifecycle binding | Subscriber / `CompositeDisposable` owner |

---

## 3. Technology Stack

| Concern | Technology | Version | Role in Research |
|---------|-----------|---------|-----------------|
| Reactive Streams | RxJava 2 | 2.1.2 | Core operator semantics |
| Android Scheduling | RxAndroid | 2.0.1 | Main-thread delivery |
| UI Event Binding | RxBinding 2 | 2.0.0 | Declarative click/text streams |
| Dependency Injection | Dagger 2 | 2.10 | Scoped component lifecycle |
| Networking | Retrofit + OkHttp | 2.3 / 3.9 | Async data source (cached) |
| Image Loading | Picasso + OkHttp3 DL | 2.5.2 | Reactive-ready image pipeline |
| Build System | Gradle + AGP | 4.1 / 3.0.1 | Reproducible builds |
| Min SDK | Android API | 16–27 | Broad device coverage |

---

## 4. The Rx Playground (Interactive Operator Lab)

The centerpiece of the current research phase is the **Rx Playground** — an interactive environment for observing operator behavior in real time.

### 4.1 Supported Operators

| Operator | Transformation | Research Focus |
|----------|---------------|----------------|
| `map` | x → x² | Pure function composition |
| `filter` | x → x (if even) | Predicate-based stream reduction |
| `scan` | Running sum (seedless) | Stateful accumulation |
| `buffer(2)` | Pairwise grouping | Windowing semantics |
| `distinctUntilChanged` | Consecutive dedup | Equality-based suppression |
| `take(3)` | First-N truncation | Bounded stream termination |
| `skip(1)` | Head elimination | Stream offset |
| `zip` | Value × index pairing | Multi-source synchronization |
| `onErrorReturn` | Exception → fallback | Error recovery strategies |

### 4.2 Live Evaluation Pipeline

```
User Input (EditText)
    │
    ▼ RxTextView.textChanges().skip(1).debounce(400ms)
    │
    ▼ parseInput("1, 2;3  4") → [1, 2, 3, 4]
    │
    ▼ modle.run(operator, input)
    │   └── subscribeOn(Schedulers.io())
    │   └── observeOn(AndroidSchedulers.mainThread())
    │   └── toList()
    │
    ▼ view.showResults(List<String>)
```

### 4.3 Design Decisions

- **Pure-JVM Model:** `PlaygroundModle` contains zero Android imports, enabling deterministic unit testing without instrumentation.
- **Debounced Re-evaluation:** 400 ms debounce window balances responsiveness against redundant computation during rapid typing.
- **`skip(1)` on InitialValueObservables:** Prevents spurious re-execution from RxBinding's initial emission semantics.
- **CompositeDisposable Lifecycle:** All subscriptions are disposed in `onDestroy()`, preventing leaked observers across configuration changes.

---

## 5. Testing & Verification

### 5.1 Unit Test Coverage

The `PlaygroundModleTest` suite (13 tests) verifies:

- Input parsing robustness (commas, semicolons, spaces, invalid tokens, null/blank)
- Correct output for all 9 operators
- Pipeline description string generation
- Error recovery semantics (`onErrorReturn`)

All tests execute on the JVM via JUnit 4 + RxJava `TestObserver`, requiring no Android runtime.

```bash
# Run unit tests
./gradlew test

# Or standalone (JDK 8+):
javac -cp rxjava-2.1.2.jar:reactive-streams-1.0.0.jar:junit-4.12.jar:hamcrest-core-1.3.jar \
      app/src/main/java/younes/yones/datamodel/Operator.java \
      app/src/main/java/younes/yones/activity/playground/mvp/PlaygroundModle.java \
      app/src/test/java/younes/yones/activity/playground/mvp/PlaygroundModleTest.java
java -cp ... org.junit.runner.JUnitCore younes.yones.activity.playground.mvp.PlaygroundModleTest
```

### 5.2 Results

```
JUnit version 4.12
.............
Time: 0.125s

OK (13 tests)
```

---

## 6. Dependency Injection Topology

```
Main1Component (@MainScope, app-level)
├── ApiServiceMoldule → Retrofit → ApiService
├── PiassoModule → Picasso (OkHttp3-backed)
└── Context2Module → @Named("2") Context

Main2Component (@Main2Scope, activity-level)
├── AdapterModule → MainActivity reference
└── depends on: Main1Component
```

This two-tier component hierarchy demonstrates scoped injection where network and image-loading singletons live at the application scope, while activity-specific adapters are scoped to the activity lifecycle.

---

## 7. Repository Structure

```
RxMvp/
├── README.md                          ← This document
├── build.gradle                       ← Root build config (google + mavenCentral + JCenter mirror)
├── settings.gradle
├── gradle/wrapper/
└── app/
    ├── build.gradle                   ← Module dependencies
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/younes/yones/
        │   │   ├── G.java                         ← Application entry, DI bootstrap
        │   │   ├── activity/
        │   │   │   ├── main/                      ← Home screen (MVP)
        │   │   │   │   ├── MainActivity.java
        │   │   │   │   └── mvp/
        │   │   │   │       ├── HomeModle.java
        │   │   │   │       ├── HomePersenter.java
        │   │   │   │       └── HomeView.java
        │   │   │   ├── shop/                      ← Shop screen (MVP)
        │   │   │   │   ├── ShopActivity.java
        │   │   │   │   └── mvp/
        │   │   │   └── playground/                ← Rx Playground (NEW)
        │   │   │       ├── PlaygroundActivity.java
        │   │   │       └── mvp/
        │   │   │           ├── PlaygroundModle.java
        │   │   │           ├── PlaygroundPersenter.java
        │   │   │           └── PlaygroundView.java
        │   │   ├── adapter/
        │   │   │   ├── AdapterMain.java
        │   │   │   └── AdapterPlaygroundResults.java
        │   │   ├── common/Confing.java
        │   │   ├── datamodel/
        │   │   │   ├── DataSlider.java
        │   │   │   └── Operator.java              ← Operator enum (NEW)
        │   │   ├── id/                            ← Dagger components, modules, scopes
        │   │   └── networking/ApiService.java
        │   └── res/
        │       ├── layout/
        │       │   ├── activity_main.xml
        │       │   ├── activity_shop.xml
        │       │   ├── activity_playground.xml    ← NEW
        │       │   ├── row.xml
        │       │   └── row_playground_result.xml  ← NEW
        │       └── values/
        └── test/
            └── java/younes/yones/
                └── activity/playground/mvp/
                    └── PlaygroundModleTest.java   ← 13 unit tests (NEW)
```

---

## 8. Build & Run

### Prerequisites
- JDK 8 (required for AGP 3.0.1 / Gradle 4.1)
- Android SDK with API 27 installed
- `ANDROID_HOME` environment variable set

### Commands
```bash
./gradlew assembleDebug     # Build debug APK
./gradlew test              # Run JVM unit tests
./gradlew installDebug      # Install on connected device
```

### Repository Configuration
The build uses `google()` + `mavenCentral()` as primary repositories. A JCenter mirror (`maven.aliyun.com/repository/jcenter`) is retained for legacy artifacts (e.g., `com.mindorks:butterknifelite`) that are no longer available on Maven Central following JCenter's retirement.

---

## 9. Research Roadmap

| Phase | Status | Description |
|-------|--------|-------------|
| I | ✅ Complete | MVP scaffold with Dagger 2 scoped DI |
| II | ✅ Complete | RxJava integration (Observable.just, create, defer) |
| III | ✅ Complete | CompositeDisposable lifecycle management |
| IV | ✅ Complete | RxBinding declarative UI events |
| V | ✅ Complete | **Rx Playground** — interactive operator lab |
| VI | 🔲 Planned | Operator performance benchmarking (cold vs hot observables) |
| VII | 🔲 Planned | Backpressure strategy comparison (buffer, drop, latest) |
| VIII | 🔲 Planned | Multi-threaded scheduler stress testing |
| IX | 🔲 Planned | Migration path analysis: RxJava 2 → Kotlin Coroutines/Flow |

---

## 10. Contributing & Citation

This is an actively developed research prototype. Contributions that extend the operator set, add benchmarking instrumentation, or improve test coverage are welcome via pull request.

If referencing this work, please cite:

```bibtex
@software{rxmvp2026,
  author       = {Younes Aliabadi},
  title        = {RxMvp: Reactive Stream Orchestration in MVP Android Architectures},
  year         = {2026},
  url          = {https://github.com/younes372/RxMvp},
  version      = {2.0}
}
```

---

## 11. License

This project is provided as-is for research and educational purposes.

---

## Changelog

| Version | Date | Changes |
|---------|------|---------|
| 2.0 | 2026-12-30 | Rx Playground, Operator enum, unit tests, README rewrite, repository migration |
| 1.5 | 2018-01-09 | CompositeDisposable integration |
| 1.4 | 2017-12-30 | RxJava operator demos (just, create, defer) |
| 1.0 | 2017-12-22 | Initial MVP + Dagger 2 scaffold |

---

*Built with rigor. Tested with JUnit. Evolved with curiosity.*
