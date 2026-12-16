# AGENTS.md — Kombu

Kombu is the Compose Multiplatform client in `:sample:kombu:*` inside the `umami-kotlin` repo. It is a demo app, not published, and depends on `:umami-api` (`projects.umamiApi`). Root `AGENTS.md` rules still apply (targeted tests only, no autonomous commits/pushes, detekt rules).

## Modules

| Module | Path | Notes |
|---|---|---|
| `:sample:kombu:shared` | `shared/` | Core app logic/UI in `commonMain`; targets Android, JVM, WasmJS, iOS (`iosArm64`, `iosSimulatorArm64`). Static iOS framework `Shared`. |
| `:sample:kombu:android` | `android/` | Android app shell; `MainActivity` calls `App()`. |
| `:sample:kombu:desktop` | `desktop/` | JVM/Nucleus desktop shell; uses custom transparent title bar. |
| `:sample:kombu:web` | `web/` | WasmJS browser shell; `ComposeViewport { App() }`. |
| `:sample:kombu:ios` | `ios/` | Xcode project `Kombu.xcodeproj`; calls `MainViewControllerKt.MainViewController()`. |

Run all Gradle commands from the **repo root**, not `sample/kombu` (the wrapper is at root):

```bash
./gradlew :sample:kombu:desktop:run
./gradlew :sample:kombu:web:wasmJsBrowserDevelopmentRun
./gradlew :sample:kombu:shared:jvmTest --tests "dev.appoutlet.kombu.feature.signin.SignInViewModelTest"
```

- `jvmTest` is the fast way to run `commonTest`; always filter to the affected tests.
- `:sample:kombu:shared:wasmJsBrowserTest` runs tests in ChromeHeadless via Karma.
- Android run config lives in `.run/Kombu - Android.run.xml`.
- Detekt has `autoCorrect = true` and is wired to pre-push; do not run root-wide `detekt`/`allTests` autonomously (root `AGENTS.md`).

## Architecture

- **Entrypoint**: `shared/.../App.kt` starts Koin from the generated `KombuKoinApplication`, wraps in `KombuTheme`, then renders `Navigation()`.
- **DI is annotation-driven** (Koin compiler plugin): `AppModule` has `@ComponentScan("dev.appoutlet.kombu")`. Use `@Single`, `@Factory`, `@KoinViewModel`, and `@Module @Configuration`; never manually register modules. Platform bindings use `expect`/`actual` annotated classes (see `core/ksafe/KsafeModule.kt`, which needs Android `Context`).
- **Navigation (Navigation3)**: each destination is a `@Single` class implementing `Navigation<T : Route>`. `NavigationAggregator` injects `List<Navigation<*>>` and the root `Navigation()` calls `setup()` on each. Routes are `@Serializable`, implement `Route` with a stable `key`, and need matching `restore(parameters)`/`toMap()` for parameters (required for web history restore via `RouteRegistry`). Initial route is `SignInRoute`; sign-in success calls `navigator.setRoot(MainRoute)`.
- **Auth / API**: create `UmamiApi` clients only through `UmamiRepository` so they get `KSafeHeaders` and `UnauthorizedHttpSendInterceptor`. On any `401`, the interceptor clears the stored session + headers and emits `UnauthorizedSessionEvents`; root `Navigation.kt` resets the stack to `SignInRoute`. It returns the response unchanged, so callers still see the Ktor exception.
- **Persistence**: `AuthSessionStore`/`SessionStore` and `KSafeHeaders` store data in KSafe under app namespace `dev.appoutlet.kombu`. `AuthSession` persists cloud API key or self-hosted instance URL per `AuthType`.
- **Screens / MVI**: features live in `feature/<name>/` with a screen taking explicit `state` and `onEvent`, a sealed state/event/side-effect contract (`SignInState.kt`), an Orbit `ViewModel` (`@KoinViewModel` + `OrbitContainerHost`), and a `Navigation` class. Errors are modeled as Compose `StringResource`, not raw strings. `SignIn*` is the reference implementation.
- **UI**: use `MaterialTheme` colors/typography/shapes from `KombuTheme`, spacing via `MaterialTheme.spacing` (`core/ui/theme/Spacing.kt`), and platform padding via `Modifier.screenPadding()`. All user-visible copy goes in `shared/src/commonMain/composeResources/values/strings.xml`; generated resource imports use the long package `umami_kotlin.sample.kombu.shared.generated.resources.*` (e.g. `Res.string.sign_in_submit`). `BuildKonfig` is generated in `dev.appoutlet.kombu`.
- `Kombu.figcraft` in this directory is the design source of truth for screens, tokens, and components.

## Testing

Follow the repo testing skill `.agents/skills/testing/SKILL.md` and its fixture reference `.agents/skills/testing/reference/fixture.md`.

- Tests live in `shared/src/commonTest`; use backtick names, Kotest `shouldBe`, `runTest`, Ktor `MockEngine`, and Mokkery. Helpers are in `dev.appoutlet.kombu.core.testing` (`respond<T>()`, `clientRequestException`, `ViewModelTest`).
- **Mocking gotcha**: Mokkery cannot mock final Kotlin classes. Annotate production classes that tests mock with `dev.appoutlet.kombu.core.allopen.Open` (`@Open`), which the AllOpen plugin opens automatically. Prefix mock fields with `mock`; use `MockMode.autoUnit` for Unit-returning collaborators; do not use `any()` matchers.
- **ViewModel tests** extend `ViewModelTest<VM, State, SideEffect>`, implement `createViewModel()`, and use the inherited `assert { ... }` Orbit block (no extra `runTest`). Stub collaborators before `assert` because `assert` runs `onCreate`; assert initial state with `viewModel.container.stateFlow.value`, not `expectInternalState`.
- **UI tests** use `androidx.compose.ui.test.v2.runComposeUiTest` with `KombuTheme { Screen(state = ..., onEvent = ...) }`; never use Koin/real ViewModels/navigation. Query by stable test tags (`SignInScreen`, `SignInSubmit`, `SignInInstanceUrl`, …) and assert production copy via `getString(Res.string.*)`.
- **Fixtures** live in `commonTest` in the model's own package (`AuthSessionFixture.kt`, `SessionFixture.kt`, `UserFixture.kt`); call `Model.fixture()` and override only load-bearing parameters.
- `SharedCommonTest` and `iosTest` are placeholder scaffolding; `AppTest` only smoke-tests that `App()` composes. Add real coverage beside the feature being changed.

## Toolchain gotchas

- CI (`.github/workflows/verify.yml`) uses Java 21. The desktop module pins a JetBrains JDK 25 toolchain, the Android app uses Java 17, and the shared Android target compiles to JVM 11.
- Web browser-history sync is an `expect`/`actual` (`ChronologicalBrowserNavigation`): only `webMain` implements it, other targets are no-ops.
