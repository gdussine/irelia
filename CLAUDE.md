# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Irelia is a Java library wrapping the Riot Games API (League of Legends), plus Data Dragon (`ddragon.leagueoflegends.com`), CommunityDragon (`raw.communitydragon.org`) and Riot's static developer docs. Gradle build, Jackson for JSON, SLF4J/Logback for logging, JUnit Jupiter for tests.

## Commands

There is no Gradle wrapper in the repo (`gradlew` is gitignored); use the system `gradle` (9.x).

```
gradle build                     # compile + unit tests (no API key needed)
gradle compileJava               # compile only
gradle test                      # unit tests only
gradle integrationTest           # integration tests against the live Riot API (needs a key)
gradle integrationTest --tests "irelia.api.AccountAPITests.existingAccount"
gradle run                       # runs irelia.tools.Launcher.main (tools source set)
gradle generateEnums             # regenerates Champions/QueueTypes (-Ptargets=champions,queues)
gradle publishToMavenLocal       # publishes io.gdussine:irelia to ~/.m2
```

GitHub Actions (`.github/workflows/build.yml`) runs `gradle build compileToolsJava` on every push/PR (no key, so no integration tests). Record user-visible changes in `CHANGELOG.md`.

Dependency versions live in `gradle/libs.versions.toml` (version catalog). The `com.github.ben-manes.versions` plugin provides `gradle dependencyUpdates`.

## API key / tests

- `ApiKey.load()` reads the key from the `RIOT_API_KEY` environment variable, or else from the classpath resource `secrets.properties` (property `apikey`, must start with `RGAPI`). Put it in `src/tools/resources/secrets.properties` (tools) and `src/test/resources/secrets.properties` (tests); all `*.properties` there are gitignored, and the jar task excludes `secrets.properties`.
- Tests in `irelia.api` are integration tests against the real Riot API (EUW1, `Locale.FRANCE`), run by `gradle integrationTest` only. Annotate such a class with `@IreliaIntegrationTest` (tag `APITest` + `IreliaExtension`, which creates one started `Irelia` per test class and injects it as an `Irelia` method parameter); `test` excludes that tag. Without a valid key, `Irelia.start()` fails and every one of them fails. A test failing on a Riot 5xx (e.g. the frequent 503 on champion rotations) is reported as skipped by `IreliaExtension`, not failed.
- Tests in `irelia` (root), `irelia.core`, `irelia.data`, `irelia.request` and `irelia.service` are unit tests (`@Tag("UnitTest")`, no key needed, `gradle test`), run against `irelia.request.dispatch.FakeTransport`.
- `IreliaTestUtils.modelIsFull` reflectively asserts every component of a model record is non-null.

## Architecture

**Entry point:** `irelia.core.Irelia` (implements `irelia.api.RiotAPI`, `AutoCloseable`). Built with `Irelia.builder(key).platform(..).locale(..).requestTimeout(..).checkConnectionOnStart(..).transport(..).build()` (`new Irelia(key, platform, locale)` is a shortcut); the key is validated by `ApiKey`. Lifecycle `NEW -> RUNNING -> STOPPED`: `start()` starts the services and, by default, checks the key with `status().platformData()` (a failed start stays `NEW`); `stop()`/`close()` fails pending requests and closes the `HttpClient`; a stopped instance cannot be restarted.

**Layers:**
- `irelia.api.*` — public interfaces per endpoint group (`AccountAPI`, `LeagueAPI`, …, `DDragonAPI`, `CommunityAPI`). Every method returns `CompletableFuture<T>`; the completion contract (value / `null` on 404 / `RiotResponseException` / `IreliaException`) is documented once in `irelia/api/package-info.java`. `RiotAPI` and `Irelia` expose only these interfaces, never `service.impl` classes: a new public method goes on the interface first.
- `irelia.service.impl.*` — implementations. Each service receives an `IreliaContext` (key, platform/region, locale/lang, request timeout, dispatcher) in its constructor and never sees `Irelia`. `RiotServices` constructs them explicitly, so adding a service means adding a field, its construction and accessor there (and, if public, an interface in `irelia.api` exposed by `RiotAPI` and `Irelia`). `DDragonService` caches DDragon lazily (shared future, cleared on failure) and only preloads it in background on `start()`.
  - `RiotService` base: non-rate-limited sources (DDragon, CommunityDragon) via `createDDragonRequest` / `createRawCommunityRequest`.
  - `RateLimitedRiotService`: Riot API services; use `createAPIRequest(type, Region|Platform, URI_FORMAT, args...)`, or `apiRequest(...)` + `addQuery(name, value)` + `build()` for query parameters (never append `?…` to the URI template: the template is the method rate-limit key). Use `context.region()` for match-v5 (`SEA` for OC1/PH2/SG2/TH2/TW2/VN2), `context.accountRegion()` for account-v1 (no `SEA`), and `Platform` for platform routing (summoner, league, …).
  - `getRiotObject(request)` (mapped to the `TypeReference` type) and `getData(request)` (raw bytes) **return `null` on HTTP 404**; any other error fails the future (`CompletionException` wrapping `RiotResponseException` or `IreliaException`). Never swallow errors into `null`. `RiotResponseException` keeps the raw status code (any code, not only the `RiotResponseStatus` ones), builds its message from the status, request and Riot's JSON `status.message`, and exposes `isClientError`/`isServerError`/`isRetryable`/`getRetryAfter`; 5xx are logged as warnings by `sendAsync` but **not** retried (only 429 is).
- `irelia.request.*` — request pipeline. `RiotRequestBuilder` URL-encodes format args into the URI template and query parameters (`addQuery`, null values skipped); the unformatted template string is the "endpoint" key used for per-method rate limiting. A body that cannot be mapped fails with `IreliaException.unreadableResponse`. `RiotRequestType` holds base URLs; only `API` gets the `X-Riot-Token` header.
- `irelia.data.*` — models, grouped by API: one immutable `record` per Riot response, its components named after the JSON properties (`@JsonProperty` only when the JSON name is not a valid/consistent Java name), accessors `puuid()` not `getPuuid()`. Convenience methods live on the record (`Account.riotId()`, `LeagueEntry.elo()`, `Participant.account()`, `DDragon.champion(..)`); no setters, no separate DTO/domain class. `RiotDataMapper` ignores unknown JSON properties and maps unknown enum values to `null`, so Riot additions never break deserialization; `UnknownPropertyLogger` logs each unknown property once at debug level (logger `irelia.mapper.*`): that is how to spot a model to update (`Participant`/`Challenges` instead keep them in `unknownProperties()`). Input validation belongs to request-side types such as `RiotId` (validated on creation, used by `AccountAPI.byRiotId`), never to response models. `MatchQuery` is an immutable request-side record (`with*` methods, `parameters()` sent through `addQuery`); the enums are not records.

**Rate limiting (`irelia.request.dispatch.IreliaDispatcher`):** non-blocking. Every request goes through `dispatcher.submit()`; non-`API` requests are sent directly. `API` requests enter a FIFO lane per (host, endpoint); a lane sends its head as soon as both its method `RateLimiter` and the application `RateLimiter` of its host allow it (no thread waits on a response, many requests are in flight), otherwise it schedules a drain when the limit expires. `RateLimiter` does local sliding-window accounting (`RateWindow`, +`MARGIN_MS` per window): limits are unknown until the first response, so a single probe request goes first; each response re-syncs limits/counts from the `x-app-rate-limit*` / `x-method-rate-limit*` headers, and a 429 blocks the limiter (per `X-Rate-Limit-Type`) until `Retry-After`. `RiotService.sendAsync` additionally retries 429s (max 3). HTTP goes through the `HttpTransport` interface so the dispatcher is unit-tested with a fake transport. Every request future is always completed: network errors and `stop()` fail it with an `IreliaException`. Loggers come from `IreliaLogger` (`irelia.core.*`, `irelia.service.*`, `irelia.limiter.*`, `irelia.mapper.*` categories).

## Tools source set

`src/tools/` (Gradle source set `tools`, compiled against `main`) holds development-only code that is **not** in the published jar: `irelia.tools.Launcher` (`gradle run`), `irelia.tools.EnumGenerator` (`gradle generateEnums`), `IreliaEnumBuilder`, `SampleAccountProvider`, and the enum templates in `src/tools/resources/template/`. Library code in `src/main` must never depend on it.

## Generated enums

`irelia.data.ddragon.Champions` and `irelia.data.community.QueueTypes` are generated — don't hand-edit them. Regenerate them with `gradle generateEnums` (runs `IreliaEnumBuilder`, which fills `src/tools/resources/template/*.tmpl` and writes into `src/main/java/irelia/data/`) after a new LoL patch adds champions/queues.
