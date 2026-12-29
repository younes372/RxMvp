# RxMvp

A small Android playground for **MVP + Dagger2 + Retrofit + Picasso + RxJava2/RxBinding2**, written while learning RxJava step by step.

## Stack

| Concern | Library |
| --- | --- |
| UI | AppCompat 27, ConstraintLayout, RecyclerView |
| Presentation | Hand-written MVP (`activity/<screen>/mvp/`) |
| DI | Dagger 2.10 (`id/component`, `id/module`, `id/scope`) |
| Networking | Retrofit 2.3 + OkHttp 3.9 (cached) + Gson |
| Images | Picasso + OkHttp3 downloader |
| Reactive | RxJava 2.1.2, RxAndroid 2.0.1, RxBinding 2.0.0 |

## Project layout

```
app/src/main/java/younes/yones/
├── G.java                     Application, builds the app-wide Main1Component
├── activity/
│   ├── main/                  Home screen (MVP) with Rx click -> switchMap demo
│   ├── shop/                  Shop screen (MVP) with intent extra + EditText echo
│   └── playground/            Rx Playground screen (MVP) added later
├── adapter/                   RecyclerView adapters
├── common/Confing.java        API base URLs and intent keys
├── datamodel/                 DataSlider, Operator
├── id/                        Dagger components, modules, qualifiers, scopes
└── networking/ApiService.java Retrofit API
```

## Screens

### Main (`MainActivity`)
- **shop** opens `ShopActivity` and passes the string returned by `HomeModle`.
- **click** demonstrates `RxView.clicks` -> `switchMap` -> `Observable.just(1, 2, 3)` with a `DisposableObserver`; every emitted number is toasted.
- **Rx Playground** opens the new `PlaygroundActivity` (wired with `RxView.clicks`).
- `CompositeDisposable` is disposed in `onDestroy` to avoid leaks.

### Shop (`ShopActivity`)
Displays the intent extra as a toast and echoes whatever is typed in the `EditText` into the `TextView` through a small MVP presenter.

### Rx Playground (`PlaygroundActivity`) — new
An interactive screen for watching RxJava2 operators work on a stream of numbers:

- Choose an operator from the spinner: `map`, `filter`, `scan`, `buffer`, `distinctUntilChanged`, `take`, `skip`, `zip`, `onErrorReturn`.
- Type numbers in the input (`1, 2, 2, 3, 4, 5`); commas, spaces and semicolons all work and invalid tokens are ignored.
- The pipeline re-runs **automatically 400 ms after typing stops** via `RxTextView.textChanges(...).debounce(400, MILLISECONDS)`, or immediately when pressing *Run pipeline* or changing the operator.
- The actual operator chain (e.g. `fromIterable([1, 2]).map(x -> x * x)`) is shown above the results, and every emitted item is listed by a dedicated adapter (`AdapterPlaygroundResults`).
- Results are produced on `Schedulers.io()` and delivered on `AndroidSchedulers.mainThread()`; all subscriptions live in a `CompositeDisposable` disposed in `onDestroy`.
- `PlaygroundModle` contains pure-Java Rx pipelines with no Android imports, so the operators are covered by JVM unit tests in `app/src/test/java/younes/yones/activity/playground/mvp/PlaygroundModleTest.java`.

## Build & test

```bash
./gradlew test          # JVM unit tests (including PlaygroundModleTest)
./gradlew assembleDebug # build the debug APK
```

> Note: the original project targeted AGP 3.0.1 / Gradle 4.1 / compileSdk 27 with `jcenter()`.
> `build.gradle` now prefers `google()` + `mavenCentral()` and falls back to a JCenter mirror
> for legacy artifacts (e.g. `butterknifelite`). A JDK 8 and an Android SDK with API 27 are required.
