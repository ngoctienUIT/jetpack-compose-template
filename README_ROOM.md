# Room Database Guide

## Layout

Everything lives in the `core:database` module. Paths below are relative to its package.

```
core/database/
├── AppDatabase.kt
├── ManualMigrations.kt
├── entity/                 # Room tables
├── dao/
├── data/                   # Repository, local data source, mapper
├── domain/                 # Model, repository interface, use cases
├── di/                     # DatabaseModule, UserRepositoryModule
└── security/               # SQLCipher and its passphrase
```

---

## 1. Add a New Entity

1. Create `entity/PostEntity.kt` with table/column constants and optional `@Index`.
2. Register in `AppDatabase.kt` and rebuild to export the schema to `core/database/schemas/`.
3. Add domain model in `domain/model/` and mapper in `data/mapper/`.
4. Never expose entities to UI — map in the data layer.

---

## 2. Add a New DAO and Wire Through DI

1. Create `dao/PostDao.kt`.
2. Add `abstract fun postDao(): PostDao` on `AppDatabase`.
3. Add `@Provides` in `DatabaseModule`.
4. Create `PostLocalDataSource` in `data/local/` (mirror `UserLocalDataSource`).
5. Add repository interface + impl + Hilt `@Binds` module.

---

## 3. Migrations: AutoMigration First, Manual Fallback

**Simple changes** (nullable column, new table):

```kotlin
@Database(
    entities = [UserEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
```

**Complex changes** — add to `ManualMigrations.kt` and include in `ALL`.

| Build | Behavior |
|-------|----------|
| DEBUG | `fallbackToDestructiveMigration(dropAllTables = true)` |
| RELEASE | `@AutoMigration` + `ManualMigrations.ALL` |

Extend `AppDatabaseMigrationTest` when bumping version.

---

## 4. Security

### SQLCipher (RELEASE only)

- Native lib loaded once in `TemplateApplication` via `SqlCipherInitializer`
- Passphrase stored in encrypted DataStore + Tink (`DatabasePassphraseProvider`)
- `openHelperFactory(SupportOpenHelperFactory(...))` in `DatabaseModule` when `!AppConfig.isDebug`

### Backup exclusion

Keep in sync with `SecureStorageNames` in `core:common`:

- `database_passphrase_prefs.xml` (legacy migration source)
- `database_passphrase_keyset.xml` (Tink keyset)
- `app_database`, `app_database-shm`, `app_database-wal`

Configured in `backup_rules.xml` and `data_extraction_rules.xml`.

---

## 5. UseCases (recommended)

Inject UseCases in ViewModels, not repositories directly. This keeps the ViewModel clean and allows for easy reuse of business logic.

```kotlin
@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeUsers: ObserveUsersUseCase,
    saveUser: SaveUserUseCase,
) : ViewModel() {
    // Collect Flow from UseCase
    val users = observeUsers().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
```

- **Read operations**: Usually return `Flow<T>` or `Flow<List<T>>`.
- **Write operations**: Should return `Result<Unit>` to allow the UI to handle success/failure states.
- **Mapping**: The UseCase should typically return Domain models, while the Repository handles the conversion from Entities.

---

## 6. Paging (local Room sample)

```kotlin
// ViewModel
val usersPaged = observeUsersPagedUseCase()
    .cachedIn(viewModelScope)
```

Backed by `UserDao.pagingSource()` + `Pager` in `UserRepositoryImpl`.

---

## 7. Tests

### Unit tests (JVM, runs in CI)

```bash
./gradlew :core:database:testDebugUnitTest
```

- `UserMapperTest` — mapping round-trip
- `UserRepositoryImplTest` — fake DAO + `Result` handling

### Instrumented tests (device/emulator required)

```bash
./gradlew :core:database:connectedDebugAndroidTest
```

- `AppDatabaseTest` — DAO CRUD + `@Transaction replaceAll`
- `AppDatabaseMigrationTest` — `MigrationTestHelper` schema validation

Commit the schema JSON in `core/database/schemas/` after every version bump. Migration tests read it.

---

## Key Conventions

| Topic | Convention |
|-------|------------|
| Database instance | Hilt `@Singleton` via `DatabaseModule` |
| Data access | Repository → LocalDataSource → DAO |
| Domain models | `domain/` only |
| Mapping | `data/mapper/` |
| SQLCipher | RELEASE builds only |
| Schema export | Commit `core/database/schemas/` after every bump |
