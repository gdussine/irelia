# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Irelia is a Java library wrapping the Riot Games API (League of Legends), plus Data Dragon (`ddragon.leagueoflegends.com`), CommunityDragon (`raw.communitydragon.org`) and Riot's static developer docs. Gradle build, Jackson for JSON, SLF4J/Logback for logging, JUnit Jupiter for tests.

## Commands

There is no Gradle wrapper in the repo (`gradlew` is gitignored); use the system `gradle` (9.x).

```
gradle build                     # compile + test
gradle compileJava               # compile only
gradle test                      # all tests (hit the live Riot API, see below)
gradle test --tests "irelia.api.AccountAPITests"
gradle test --tests "irelia.api.AccountAPITests.existingAccount"
gradle run                       # runs irelia.tools.Launcher.main
gradle publishToMavenLocal       # publishes io.gdussine:irelia to ~/.m2
```

Dependency versions live in `gradle/libs.versions.toml` (version catalog). The `com.github.ben-manes.versions` plugin provides `gradle dependencyUpdates`.

## API key / tests

- `Launcher` reads the key from a classpath resource `secrets.properties` with property `apikey` (must start with `RGAPI`). Put it in `src/main/resources/secrets.properties` or `src/test/resources/secrets.properties`; both are gitignored.
- All tests are integration tests against the real Riot API (EUW1, `Locale.FRANCE`). `IreliaExtension` creates one started `Irelia` per test class and injects it as an `Irelia` method parameter. Tests are tagged `@Tag("APITest")`. Without a valid key, `Irelia.start()` fails and every test fails.
- `IreliaTestUtils.modelIsFull` reflectively asserts every `get*()` on a model is non-null.

## Architecture

**Entry point:** `irelia.core.Irelia` (implements `irelia.api.RiotAPI`). Constructed with key + `Platform` (e.g. `EUW1`; each platform maps to a routing `Region`) + `Locale`. `start()` launches queues and services, then verifies connectivity via `status().platformData()`; `stop()` must be called to shut down executors and the `HttpClient`.

**Layers:**
- `irelia.api.*` — public interfaces per Riot endpoint group (`AccountAPI`, `LeagueAPI`, …). Every method returns `CompletableFuture<T>`.
- `irelia.service.impl.*` — implementations. `RiotServices` instantiates every field reflectively (no-arg constructor + `setIrelia`), so adding a service means adding a field + accessor there (and on `Irelia`/`RiotAPI` if public).
  - `RiotService` base: non-rate-limited sources (DDragon, CommunityDragon, Developer) via `createDDragonRequest` / `createRawCommunityRequest`.
  - `RateLimitedRiotService`: Riot API services; use `createAPIRequest(type, Region|Platform, URI_FORMAT, args...)`. Use `Region` for regional routing (account, match) and `Platform` for platform routing (summoner, league, …).
  - `getRiotObject(request)` maps the response to the `TypeReference` type and **returns `null` on HTTP 404** (other errors propagate as `CompletionException` wrapping `RiotResponseException`). `getData`/`getString` return `null` on any error.
- `irelia.request.*` — request pipeline. `RiotRequestBuilder` URL-encodes format args into the URI template; the unformatted template string is the "endpoint" key used for per-method rate limiting. `RiotRequestType` holds base URLs; only `API` gets the `X-Riot-Token` header.
- `irelia.data.*` — models, grouped by API. Recent convention (see `account`): a Jackson-deserialized `record XxxDTO` plus a domain class (`Account`) constructed from the DTO, which owns validation (e.g. Riot ID length / `#` checks throwing `IllegalArgumentException`).

**Rate limiting (three chained queues):** a rate-limited request goes
`IreliaMethodQueue` (one per endpoint, created lazily, auto-stops when idle and detaches from its service) → `IreliaAppQueue` (app-wide) → `IreliaHttpQueue` (actually sends). Each queue handles one request at a time, waits for its response, and updates `RiotRequestRates` from the `x-method-rate-limit*` / `x-app-rate-limit*` response headers; the next request is delayed by the scheduler accordingly. Non-rate-limited services put straight into the `IreliaHttpQueue`. Threads are managed by `IreliaQueueManager`. Loggers come from `IreliaLogger` (`irelia.core.*`, `irelia.service.*`, `irelia.limiter.*` categories).

## Generated enums

`irelia.data.ddragon.Champions` and `irelia.data.community.QueueTypes` are generated — don't hand-edit them. `irelia.tools.lib.IreliaEnumBuilder` fetches live data and fills `src/main/resources/template/*.tmpl` (`buildChampions()`, `buildQueueTypes()`); run it from `Launcher.main` (the call is commented out there) with the working directory at the repo root. Regenerate after a new LoL patch adds champions/queues.
