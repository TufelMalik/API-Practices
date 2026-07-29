# 📋 Pixster Studio – Android Interview Evaluation
**Candidate Task:** User List + Detail Screen  
**Evaluator:** Antigravity AI | **Date:** 2026-07-29

---

## Evaluation Criteria

### 1. ✓ Retrofit — API Call + Data Display
**Rating: ✓ Good**

- `UserApi` interface correctly uses `@GET`, `@Path`, `suspend` functions, and wraps responses in `retrofit2.Response<T>`.
- Base URL and endpoints are cleanly separated into `ApiConsts` and `ApiEndpoints` objects — good practice.
- `NetworkModule` provisions `Retrofit`, `UserApi`, and `UserRepository` all as singletons.
- Data from API is cached to Room on success and displayed via `LazyColumn` in `HomeScreen`.
- Detail screen fetches user by ID from Room cache via `getUserById`.

**Minor Issues:**
- `UserResponseItem` uses both `@Serializable` (kotlinx) and is parsed via Gson — mixing two serialization libraries unnecessarily (both `kotlinx.serialization.json` and `converter-gson` are in deps). The `@SerialName` annotations are from kotlinx but Retrofit uses Gson. This inconsistency is a code smell even if it works at runtime.

---

### 2. ✓ Room DB — Entity/DAO Integration
**Rating: ✓ Good**

- `UserResponseItem` is annotated with `@Entity(tableName = "user_response_item")` and has `@PrimaryKey val id`.
- `UserDao` has `@Insert(onConflict = REPLACE)`, `@Query`, and `@Update` — standard and correct.
- `UserDatabase` properly declares the entity, version, and `TypeConverters`.
- `Converter` handles `Address` and `Company` via Gson serialization — correct approach for nested objects.
- Repository uses Room as an offline cache with network-first strategy — solid offline-first pattern.

**Minor Issues:**
- DAO functions are **not** `suspend` and don't return `Flow<>`. Blocking DB calls on the IO dispatcher work here, but using `suspend` or `Flow` from the DAO layer is the modern Room best practice.
- `getUserById` returns `List<UserResponseItem>` instead of a single nullable item — semantically odd for a by-ID lookup. Works via `firstOrNull()` in the repo but is a minor design inconsistency.
- `@Update` exists in the DAO but is never used anywhere in the codebase — dead code.

---

### 3. ~ MVVM Architecture — ViewModel, StateFlow, No DB in UI
**Rating: ~ Partial**

**What's correct:**
- `HomeViewModel` extends `ViewModel`, uses `viewModelScope`, `MutableStateFlow` / `StateFlow`, and `asStateFlow()` — textbook correct.
- UI observes state via `collectAsStateWithLifecycle()` — lifecycle-aware, correct.
- Neither screen accesses the DB or repository directly — all data flows through the ViewModel.
- `LaunchedEffect(Unit)` / `LaunchedEffect(userId)` correctly triggers data loading once.

**Issues:**
- **`AppModules.kt` manually provides `HomeViewModel` as a Singleton.** This is a critical anti-pattern. `@HiltViewModel` + `@Inject constructor` (already present) is the correct Hilt ViewModel injection mechanism. Providing a ViewModel from a Hilt module as a `@Singleton` means the same ViewModel instance is shared across all screens for the entire app lifecycle — this breaks ViewModel scoping, state isolation, and back-stack correctness.
- **Shared state between List and Detail screens:** Both `HomeScreen` and `HomeDetailsScreen` use the **same `HomeViewModel` instance** (due to the singleton provision) and the **same `_apiStates` StateFlow**. When navigating to the detail screen, `getUserById` overwrites the list state. On navigating back, the list shows stale/detail data until re-fetched. A separate `DetailViewModel` should own detail state.
- `repository` and `userApi` fields in `UserRepository` are `val` (public) instead of `private val` — breaks encapsulation.

---

### 4. ~ Hilt DI Setup
**Rating: ~ Partial**

**What's correct:**
- `@HiltAndroidApp` on `ApiCallingApplication` ✓
- `@AndroidEntryPoint` on `MainActivity` ✓
- `@HiltViewModel` + `@Inject constructor` on `HomeViewModel` ✓
- `DatabaseModule` and `NetworkModule` are properly scoped to `SingletonComponent` ✓
- `hiltViewModel()` used in Composables ✓

**Issues:**
- **`AppModules.kt` is incorrect and should not exist.** It manually provides `HomeViewModel` via `@Provides @Singleton`, which conflicts with the `@HiltViewModel` annotation already on the class. Hilt generates its own factory for `@HiltViewModel`; manually providing it in a module overrides that factory and creates a singleton ViewModel — a fundamental misunderstanding of how Hilt + ViewModel integration works.
- `NetworkModule` is a `class` not an `object` — Hilt modules providing only `@Provides` (non-abstract) methods should be `object` for efficiency (avoids unnecessary instantiation). `DatabaseModule` has the same issue.
- Room imports (`import androidx.room.Room`, `UserDao`, `UserDatabase`) appear in `NetworkModule.kt` — wrong file, these belong in `DatabaseModule.kt`. This is likely a leftover from a refactor.

---

### 5. ✓ Error / Loading States Handled
**Rating: ✓ Good**

- `ApiStates` is a clean `sealed interface` with `Idle`, `Loading`, `Success`, `Error` states.
- `HomeScreen` handles `Loading` (spinner), `Success` (list), `Error` (message), and `Idle` (empty/no-op).
- `HomeDetailsScreen` handles all four states with appropriate UI for each.
- Repository emits `Loading` first, then either `Success` or fallback to cache, then `Error` — resilient offline-first strategy.
- `getUserById` in the repo uses `Result<T>` and the ViewModel maps it to `ApiStates` — consistent.

**Minor Issues:**
- `HomeScreen` `HomeScreenContent` uses `verticalArrangement = Arrangement.Center` on the outer `Column`, which means the `LazyColumn` list is center-aligned. When there are many items the list renders correctly, but visually the column should use `Arrangement.Top` or be removed for the list case.
- `AppNavigation` receives `innerPadding` but never uses it — the scaffold padding is unused, which can cause content to render under the system navigation bar.

---

### 6. ~ Code Cleanliness
**Rating: ~ Partial**

**Positives:**
- Package structure is logical: `core`, `di`, `local`, `models`, `modules`, `navigation`, `remote`, `theme`.
- Feature modules (`home`, `userDetails`) each have their own `navigation` and `ui` sub-packages.
- `InfoCard` and `InfoRow` are extracted as reusable composables — good single responsibility.
- Naming is mostly consistent and descriptive.
- `sealed interface` for states, `@Serializable` route classes — modern Kotlin idioms used.

**Issues:**
- `HomeDetailsNavGraph.kt` uses `backStackEntry.savedStateHandle.get<Int>("userId")` to retrieve the argument — this is the **wrong API**. Type-safe navigation with `composable<T>` should use `backStackEntry.toRoute<HomeDetailsNavRoutes.HomeDetails>()` to get the typed argument. Using `savedStateHandle` with a string key bypasses type-safety and is likely to return `null` at runtime, breaking navigation to the detail screen.
- `HomeDetailsScreen.kt` imports both `Icons.AutoMirrored.Filled.ArrowBack` and the deprecated `Icons.Filled.ArrowBack` — unused import left in.
- `HomeDetailsScreen.kt` has a wrong import: `import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel` — this is an old, non-existent import path. The correct one is `androidx.hilt.navigation.compose.hiltViewModel` (used correctly in `HomeScreen.kt`). This would cause a compile error.
- `NetworkModule` contains leftover Room-related imports that don't belong there.
- No unit tests or instrumented tests written (test dirs are default empty).

---

## Summary Scorecard

| Criterion | Rating | Points (max 20) |
|---|---|---|
| 1. Retrofit + Data Display | ✓ Good | 17 |
| 2. Room DB (Entity/DAO) | ✓ Good | 16 |
| 3. MVVM (ViewModel/StateFlow/No DB in UI) | ~ Partial | 11 |
| 4. Hilt DI Setup | ~ Partial | 10 |
| 5. Error/Loading States | ✓ Good | 17 |
| 6. Code Cleanliness | ~ Partial | 12 |
| **Total** | | **83 / 120 → 69%** |

---

## 🏆 Final Verdict: **Good (65–79)**
**Score: ~69 / 100**

### Reasoning
The candidate demonstrates a solid grasp of the Android tech stack — Retrofit, Room, Compose, StateFlow, and Hilt are all present and wired together. The offline-first caching pattern in the repository is a genuine strength and shows architectural awareness. UI state handling with a sealed interface is clean and complete.

However, two significant issues prevent an "Excellent" rating:

1. **ViewModel provided as a Hilt Singleton** (`AppModules.kt`) — this is a fundamental DI/ViewModel lifecycle mistake that causes shared mutable state across screens and breaks back-stack behaviour. It suggests the candidate does not fully understand how `@HiltViewModel` works.
2. **Broken type-safe navigation** — `HomeDetailsNavGraph` reads the route argument from `savedStateHandle` using a string key instead of `toRoute<T>()`, which likely returns `null` at runtime and prevents the detail screen from loading.

These are not cosmetic issues — they are functional bugs in the core user journey. The candidate is clearly capable but needs to deepen their understanding of Hilt ViewModel scoping and Compose Navigation's type-safe API.

---
*Evaluated by Antigravity | Pixster Studio Android Interview*
