# Template

Android app built with Kotlin, Jetpack Compose and Material 3, split into real Gradle modules.

<!-- template-only:start -->
> **This repository is the template.** To start an app, do not edit it. Run
> `make create-project` and follow [TEMPLATE.md](TEMPLATE.md).
<!-- template-only:end -->

## Get started

You need JDK 17, Python 3 and the Android SDK (Android Studio installs it).

```bash
./gradlew :app:installStagingDebug  # installs the staging app on a device
make verify                         # everything CI checks; run it before a pull request
```

There are two flavors, `staging` and `production`. Each has its own API URL, Firebase project and app
name, and both can be installed on the same phone.

## Modules

Dependencies go one way: `app → feature → core`.

| Module | What it holds |
|---|---|
| `app` | Startup, splash, bottom tabs, Hilt wiring, Crashlytics |
| `feature:auth` | Login, sign-up, forgot password |
| `feature:explore` | **The example to copy**: API, paging, use case |
| `feature:home` | Home, detail, favorites, activity |
| `feature:profile` | Profile, theme and language settings |
| `core:common` | `BaseViewModel`, `AppLogger`, `AppConfig` |
| `core:navigation` | `AppNavigator` and every route |
| `core:designsystem` | `AppTheme` and the `App*` components |
| `core:network` | Retrofit, `ApiResult`, `NetworkManager`, paging base classes |
| `core:auth` | Tokens, session, refresh, the signed-in Retrofit client, social login |
| `core:database` | Room with a sample `User` table ([guide](README_ROOM.md)) |
| `core:security` | Encrypted DataStore (Tink) |
| `core:settings` | Saved theme and language |
| `core:appinfo` | App and device details sent as request headers |
| `core:notification` | Firebase messages and notifications |
| `core:testing` | `MainDispatcherRule` and test libraries |

A feature never depends on another feature; Gradle stops the build if it does. To open another feature's
screen, navigate to its route.

## Add a feature

```bash
make gen-feature NAME=OrderHistory
```

This creates `feature/order-history` with a screen, ViewModel, API service, repository, English and
Vietnamese strings and tests. It also adds `OrderHistoryRoute` and registers the module, so the screen
works right away:

```kotlin
LocalAppNavigator.current.navigate(OrderHistoryRoute)
```

Then set the real endpoint in `OrderHistoryApiService` and shape the item to match the API.

## How a screen works

A ViewModel extends `BaseViewModel<State, Intent, Effect>`:

- **State** is everything the screen shows. Change it with `reduce { copy(...) }`.
- **Intent** is what the user did. The screen sends it to `onIntent`.
- **Effect** happens once, such as a toast or navigation. Use `Nothing` if the screen has none.

Repositories wrap calls in `networkManager.safeApiCall { ... }` and return an `ApiResult`. ViewModels call
use cases, not repositories. Inject `@AuthenticatedRetrofit` for signed-in endpoints and `@PublicRetrofit`
for the rest.

A feature registers its screens in its own Hilt module, so nobody edits a shared navigation file:

```kotlin
@Provides
@IntoSet
fun provideHomeEntries(): NavEntryInstaller = {
    entry<DetailRoute> { route -> DetailScreen(id = route.id) }
}
```

## Configuration

| File | Committed? | What it sets |
|---|---|---|
| `config/brand.properties` | Yes | Package, app names, colours |
| `secrets/env.*.properties.example` | Yes | API URL, Google and Facebook login ids for everyone |
| `secrets/env.{staging,production}.properties` | No | Your local copy; replaces the whole file above |
| `secrets/signing.properties` | No | Release keystore |
| `app/src/{staging,production}/google-services.json` | Yes | Firebase project |

To point your own build at another server, run `./scripts/brand init` and edit the copies it makes.

After editing `brand.properties` or adding files to [brand/assets](brand/assets/README.md), run
`make brand-dry-run`, then `make brand-apply`. It renames packages and applies colours, icons, the splash
logo and Firebase files.

## Release

`make bundle-production` builds the minified, signed bundle. It stops if:

- Firebase is still a placeholder or belongs to the template.
- `secrets/signing.properties` or the keystore is missing.

Pushing a `v*` tag does the same in CI. The CI job needs the `RELEASE_*` variables listed in
`scripts/ci/configure_signing.sh`.

In release builds, `AppLogger.w` and `AppLogger.e` go to Crashlytics. Debug builds only write to Logcat.

## Security

- Tokens and the database passphrase are stored encrypted (Tink).
- Release builds encrypt the Room database with SQLCipher. Debug builds do not, so you can inspect it.
- Cleartext HTTP is blocked, and sensitive files are left out of cloud backups.

See also [CONTRIBUTING.md](CONTRIBUTING.md), [SECURITY.md](SECURITY.md) and
[docs/decisions](docs/decisions).
