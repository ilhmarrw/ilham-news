# ilham-news

English | [Bahasa Indonesia](README.id.md)

A news reader built on [NewsAPI](https://newsapi.org) for the Alfagift Android Engineer tech test (Option 2).
Kotlin, Jetpack Compose, offline-first with Room and Paging 3.

## Screenshots

| Categories | Sources (search) | Articles |
|---|---|---|
| <img src="docs/screenshots/categories.png" width="240"> | <img src="docs/screenshots/sources-search.png" width="240"> | <img src="docs/screenshots/articles.png" width="240"> |

| Reader | Offline, cached list | Empty source |
|---|---|---|
| <img src="docs/screenshots/reader.png" width="240"> | <img src="docs/screenshots/offline.png" width="240"> | <img src="docs/screenshots/empty.png" width="240"> |

## Features

- **Categories → Sources → Articles → Reader.** Seven fixed categories, the sources in each, a source's
  articles, and the full article in a WebView (open in browser, back goes through page history first).
- **Search** on Sources and Articles. Sources are searched offline in Room; articles are searched on the
  server. Typing waits for a 500 ms pause, clearing is instant, and the same query never reloads.
- **Infinite scroll** with a Retry footer when the next page fails, and pull to refresh on Articles.
- **Offline-first.** Lists are read from Room. When a refresh fails over saved data, the list stays and a banner
  says why. When the device comes back online, failed loads retry by themselves. Tapping an article while
  offline shows a message instead of opening a reader that can only fail.
- **Error states** for no connection, a missing or invalid API key, the rate limit, and empty results.
- Crossfades between loading, error, empty and list; the offline banner slides in and out; thumbnails fade in.

## Setup

1. Get a free API key at [newsapi.org/register](https://newsapi.org/register).
2. Add it to `local.properties` in the project root (the file is gitignored):
   ```properties
   newsApiKey=your_key_here
   ```
3. Build and install with JDK 17+:
   ```bash
   ./gradlew installDebug
   ```

Min SDK 24, target SDK 37. With no key, or a wrong one, the app shows a setup message instead of crashing.

## Architecture

Clean architecture in one module. Dependencies point inward: `presentation` and `data` both depend on
`domain`, and `domain` depends on nothing Android-specific.

```
presentation ──▶ domain ◀── data
   (Compose,      (models,      (Retrofit, Room,
    ViewModels)    use cases,    RemoteMediators)
                   repository
                   interfaces)
```

| Package | Contents |
|---|---|
| `data/remote` | `NewsApi` (Retrofit), DTOs, `ErrorMapper` (NewsAPI error body → `NewsError`) |
| `data/local` | `NewsDatabase`; `base/BaseDao`, `dao/`, `entity/` |
| `data/paging` | `SourcesRemoteMediator`, `ArticlesRemoteMediator` |
| `data/mapper`, `data/repository` | DTO ↔ entity ↔ domain mapping, repository implementations |
| `domain/model`, `domain/usecase` | `Article`, `Source`, `Category`, `NewsError`; `GetSourcesUseCase`, `GetArticlesUseCase` |
| `presentation/base` | `BaseViewModel` (immutable state + one-shot events), `ScreenHost` |
| `presentation/common` | Shared UI: scaffold, search field, list states, paging footer |
| `presentation/screen/*` | One `Screen` + `ViewModel` per screen: categories, sources, articles, reader |
| `di/`, `core/` | Hilt modules; `NetworkMonitor` |

**Data flow.** Room is the single source of truth. The UI pages from a Room `PagingSource`; a `RemoteMediator`
fetches from NewsAPI and writes into Room. Screens never read the network directly.

## Tech stack

| Concern | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation 3 (typed `NavKey` routes) |
| DI | Hilt (assisted injection for route arguments) |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Storage | Room |
| Paging | Paging 3 with `RemoteMediator` |
| Images | Coil 3 |
| Async | Coroutines, Flow |
| Tests | JUnit 4, Robolectric, MockWebServer, Compose UI test, `paging-testing` |

## Caching and offline

| | Sources | Articles |
|---|---|---|
| Fetched | Whole category in one request | 20 per page |
| Cached per | Category | Source + query (each search is its own list) |
| Fresh for | 24 hours | 15 minutes |
| Search | SQL `LIKE` in Room, works offline | NewsAPI `q`, results cached like any list |

- A refresh replaces the cached first page in one transaction, and only after the request succeeds.
  A failed refresh keeps the old list on screen.
- Pull to refresh always goes to the network, ignoring the 15-minute window.
- `NetworkMonitor` watches the default network. Going from offline to online calls `retry()` on the visible list.

## Error handling

| Case | What the user sees |
|---|---|
| Offline, nothing cached | Full-screen message with Retry |
| Offline, list cached | The list, with "You're offline. Showing saved results." |
| Back online | Failed loads retry automatically |
| Missing or invalid API key | Full-screen setup message, no Retry (retrying can't help) |
| Rate limited | Message, or the cached list with a banner |
| Free-plan result cap reached | The list just ends; not shown as an error |
| Next page fails | Retry footer under the list |
| Search finds nothing | "No results for "…"" |
| Article tapped while offline | Snackbar; the reader doesn't open |
| Article page fails to load | Error with Retry inside the reader |

NewsAPI reuses HTTP statuses (401 for both missing and invalid keys, 429 for two different limits), so errors
are mapped from the `code` field in the response body.

## Testing

```bash
./gradlew testDebugUnitTest
```

72 tests, all on the JVM (no emulator needed):

- **Remote mediators** (Robolectric + in-memory Room): refresh replaces the cache, failed refresh keeps it,
  append, end of list, the free-plan cap, TTL skip/launch, search cached separately, removed articles skipped.
- **Error mapping** (MockWebServer with real NewsAPI error bodies).
- **ViewModels** (`StandardTestDispatcher`): debounce, instant clear, no reload for the same query, no reader
  while offline.
- **Reconnect detection**: only offline → online triggers a retry.
- **List state decision** (`listContent`): no empty flash while Room re-reads after a network refresh.
- **Compose UI**: category clicks, Retry shown or hidden per error, cached banner, empty search, append footer,
  reader back handling, and a double tap during a screen transition opening only one screen.
- **Reader WebView client**: a failed page is an error, a broken image on the page is not, web links stay in
  the reader, other schemes open their app.

## NewsAPI notes and trade-offs

- **Free plan limits.** 100 requests a day, and `/everything` returns at most 100 results per query. Paging is
  tuned so one search costs one request (`initialLoadSize` = page size); reaching the cap ends the list.
- **Search matches whole words.** `/everything` misses "kaller" when you type "kalle". The app adds `*` to the
  last word so the word being typed matches as a prefix. `*` isn't documented; it's noted in code
  (`ArticlesRemoteMediator`) to drop if the API starts rejecting it.
- **Truncated content.** NewsAPI cuts `content` to 200 characters, so full articles open in a WebView and need
  a connection; the list itself works offline, and tapping an article offline says so instead of opening it.
- **Some sources return no articles.** For a few sources NewsAPI reports a large `totalResults` but an empty
  `articles` array (Engadget at the time of writing) or nothing at all (Ars Technica). The app shows the empty
  state; there is nothing to fix on the client.
- **Top headlines not used.** `/top-headlines?sources=` was tried as a second tab. Its content per source is
  inconsistent (BuzzFeed's feed is the Spanish-language Mexico section, three weeks old), and `sources`
  can't be combined with `country` to fix it, so the app uses `/everything` only.
- **Skipped:** cleanup of old cached searches, and a two-pane layout for tablets (the category grid does adapt
  its column count to the screen width).
