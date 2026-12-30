# Changelog

All notable changes to the RxMvp research project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

---

## [2.0.0] — 2026-12-30

### Added
- **Rx Playground screen**: Interactive operator evaluation environment with 9 RxJava 2 operators
- **Operator enum** (`datamodel/Operator.java`): Declarative operator registry with label and chain description
- **PlaygroundModle**: Pure-JVM reactive pipeline engine (zero Android dependencies)
- **PlaygroundView**: RxBinding-driven UI with debounced live re-evaluation (400ms)
- **PlaygroundPersenter**: Lifecycle-aware orchestration with `CompositeDisposable`
- **PlaygroundActivity**: Entry point for the Rx Playground
- **AdapterPlaygroundResults**: RecyclerView adapter for stream emission visualization
- **activity_playground.xml**: ConstraintLayout-based Playground UI
- **row_playground_result.xml**: Item layout for emitted values
- **PlaygroundModleTest**: 13 JUnit 4 tests covering all operators and edge cases
- **README.md**: Complete research documentation with abstract, methodology, and roadmap
- **RESEARCH_NOTES.md**: Internal research methodology and observations
- **CHANGELOG.md**: This file

### Changed
- **build.gradle**: Migrated from retired `jcenter()` to `google()` + `mavenCentral()` + JCenter mirror
- **activity_main.xml**: Added Rx Playground navigation button; improved RecyclerView constraints
- **HomeView.java**: Added Playground navigation via `RxView.clicks`; fixed empty `onNext` in `disposableObserver`
- **strings.xml**: Added Playground-related string resources
- **AndroidManifest.xml**: Registered `PlaygroundActivity`

### Fixed
- Removed spurious `disposableObserver().dispose()` call in HomeView constructor that immediately disposed a fresh observer
- Replaced non-ASCII characters (×, —) with ASCII equivalents for build toolchain compatibility

---

## [1.5.0] — 2018-01-09

### Added
- `CompositeDisposable` integration in `HomePersenter`
- Multiple Observable factory demos: `just`, `create`, `defer`
- `switchMap` click-driven stream in Home MVP

---

## [1.4.0] — 2017-12-30

### Added
- RxBinding integration for declarative click handling
- `RxView.clicks()` in HomeView

---

## [1.3.0] — 2017-12-30

### Added
- Initial RxJava dependency integration
- Basic Observable subscription in HomePersenter

---

## [1.2.0] — 2017-12-30

### Changed
- Restructured package hierarchy: `activities/` → `activity/`
- Separated MVP classes into `mvp/` sub-packages per screen

---

## [1.0.0] — 2017-12-22

### Added
- Initial project scaffold
- MVP architecture for Home and Shop screens
- Dagger 2 dependency injection with scoped components
- Retrofit + OkHttp networking layer with caching
- Picasso image loading with OkHttp3 downloader
- RecyclerView adapter skeleton

---

*Project maintained by Younes Aliabadi — [github.com/younes372/RxMvp](https://github.com/younes372/RxMvp)*
