# Changelog

## 2.1.0

### Fixed
- Query parameters (match history filters, mastery `top(count)`, league pages) are sent as real
  URL-encoded parameters and no longer split the rate limit of their endpoint: looping over pages
  or queries no longer triggers 429s.
- `LeagueAPI.byQueue(..., page)` returns the requested page (it always returned page 1).
- Match history on the SEA platforms (OC1, PH2, SG2, TH2, TW2, VN2) uses the `sea` cluster;
  their accounts use `asia`. New `Region.SEA`, `Platform.ME1`, `Platform.getAccountRegion()`.
- A response body that cannot be read fails with an `IreliaException` instead of a raw
  `RuntimeException`.

### Changed (breaking)
- `MatchQuery` is an immutable record: `new MatchQuery().withCount(10).withQueue(...)`
  replaces the setters.
- Removed: `MasteryCountQuery`, `Champions.info(Irelia)` (use
  `ddragon().getDDragon().thenApply(d -> d.champion(c))`), `Irelia.getHttp()`,
  `Irelia.getDispatcher()`, `DDragonService.clearCahche()`.

## 2.0.0

### Added
- `Irelia.builder(key)` (platform, locale, request timeout, connection check, transport) and an
  explicit lifecycle `NEW -> RUNNING -> STOPPED`; `Irelia` is `AutoCloseable`.
- `ApiKey.load()`: the key from `RIOT_API_KEY` or `secrets.properties`.
- Non-blocking rate limiting: many requests in flight, per-host application limits, per-endpoint
  method limits, `Retry-After` honored on 429 (retried up to 3 times).
- `RiotResponseException` names the status and the request, and exposes `isRetryable()`,
  `isServerError()`, `getRetryAfter()`, `getRiotMessage()`.
- `DDragonAPI`, `CommunityAPI`, `StatusAPI.isUp()`, `RiotId`.
- Unknown JSON properties and enum values sent by Riot no longer break deserialization (logged
  once at debug level, logger `irelia.mapper`).

### Changed (breaking)
- `RiotAPI` and `Irelia` return interfaces only (`MatchAPI`, `DDragonAPI`...), never service
  classes; `MatchServices` is renamed `MatchService`.
- Every model of `irelia.data` is an immutable record: `account.puuid()` instead of
  `account.getPuuid()`, no setters. `AccountDTO` is removed; `Account` no longer validates.
- `AccountAPI.byRiotId(RiotId)`: the `String` variants remain and validate the Riot ID.
- `getData` (DDragon images) no longer returns `null` on any error: only on 404.
- `MasteryAPI.byChampion(String, long)` takes a primitive `long`.
- Development tools (`Launcher`, enum generation) moved out of the published jar.

## 1.1.3

Last version before the changelog.
