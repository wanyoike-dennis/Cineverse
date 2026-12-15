# 🎬 Cineverse

### Discover. Explore. Your Next Favourite Movie.

Cineverse is a modern Android movie-discovery application that helps people explore films, discover new releases, learn about movies and the people behind them, and manage a personal movie collection.

> **Product boundary:** Cineverse is a discovery and information app, not a movie-streaming or downloading service. It will show movie information, available trailers, and legitimate viewing destinations where supported.

---

## 1. Project vision

Build a production-ready Android application that makes discovering movies enjoyable, simple, and personal. Cineverse will bring movie discovery into one place, with rich artwork, useful movie information, search and exploration tools, and personal collections.

### Product goals

- Discover trending, popular, top-rated, upcoming, and currently playing movies.
- Explore films across genres, countries, and release periods.
- View detailed movie, cast, and crew information.
- Find trailers and similar movies where available.
- Search and filter the movie catalogue.
- Maintain favourites, a watchlist, watched titles, and personal ratings.
- Provide useful access to saved information when offline.
- Deliver a polished, accessible, reliable Android experience.

## 2. Target platform and initial scope

| Item | Initial decision |
|---|---|
| Product | Cineverse |
| Platform | Android |
| Application ID / namespace | `com.inventsolutions.cineverse` |
| Minimum Android version | Android 8.0 (API 26) |
| Compile / target SDK | API 37 |
| Language | Kotlin |
| UI | Jetpack Compose |
| Design system | Material 3 |
| Primary movie data provider | TMDB |
| Initial experience | Movie discovery and personal collections |
| Streaming | Out of scope |
| Future expansion | TV series, anime, and further entertainment discovery |

## 3. Technology stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design | Material 3 |
| Architecture | MVVM with Clean Architecture principles |
| Dependency injection | Hilt |
| Networking | Retrofit and OkHttp |
| Movie data | TMDB API |
| Local database | Room |
| Image loading | Coil |
| Navigation | Navigation Compose |
| Async operations | Kotlin Coroutines and Flow |
| Preferences | DataStore |
| Background work | WorkManager, only where needed |
| Unit testing | JUnit and MockK |
| UI testing | Compose UI Testing |
| Version control | Git and GitHub |

Dependencies and versions will be selected from stable, compatible releases during setup. Changes to the agreed stack must have a clear technical reason and be documented.

## 4. Functional requirements

### 4.1 Home and discovery

- Trending movies.
- Popular movies.
- Top-rated movies.
- Upcoming releases.
- Movies currently playing.
- Featured movie or hero section.
- Genre-based discovery.
- Recommended and similar movies.
- Pagination or incremental loading where appropriate.

### 4.2 Movie details

- Poster and backdrop artwork.
- Title and original title.
- Synopsis.
- Release date and runtime.
- Genres and production information.
- Average rating and vote count.
- Cast and crew.
- Available trailers and videos.
- Similar movies and recommendations.

### 4.3 Search and explore

- Search by movie title.
- Search for actors and directors.
- Browse by genre.
- Filter by release year and rating.
- Sort results where supported.
- Maintain recent search history.
- Provide useful empty, loading, and error states.

### 4.4 Personal collection

- Favourites.
- Watchlist.
- Watched movies.
- Personal ratings.
- Add, remove, and update saved titles.
- Persist collections locally.
- Access saved collections offline.

### 4.5 People and filmographies

- Actor and director profiles.
- Biography information where available.
- Known-for titles.
- Filmography.
- Cast and crew credits.

### 4.6 Recommendations

- Similar movie discovery.
- Genre-based suggestions.
- Recommendations based on saved titles and ratings.
- Improve discovery as users build their collections.

Recommendation quality must be based on available data and transparent logic; personalized recommendations should not be presented as AI-powered unless an actual AI recommendation capability is implemented.

### 4.7 Offline and data management

- Cache previously loaded movie information.
- Persist watchlist, favourites, watched titles, and ratings locally.
- Show cached information when the device is offline.
- Refresh stale data when connectivity returns.
- Define sensible cache expiration and refresh behaviour.
- Handle network failures without losing locally saved collections.

### 4.8 Settings

- Theme preferences.
- Search-history management.
- Cache management.
- About Cineverse.
- Privacy information.
- TMDB attribution and applicable notices.

## 5. UI/UX direction

Cineverse will use a premium, cinematic visual language.

### Visual identity

- Dark-first interface using deep navy and charcoal surfaces.
- A restrained, recognizable accent palette.
- High-quality posters and backdrops.
- Clear typography and visual hierarchy.
- Rounded movie cards and cinematic featured artwork.
- Subtle gradients, elevation, and transitions.
- Consistent spacing, icons, and reusable components.

### Proposed primary navigation

1. Home
2. Explore
3. Search
4. Watchlist
5. Profile / Settings

The final navigation model will be validated during UI design. Layouts must adapt to different screen sizes and support accessibility, readable contrast, and appropriate touch targets.

## 6. Architecture and project structure

The application will use clear feature boundaries, separation of concerns, immutable UI state, repositories, and testable business logic. Avoid both a monolithic app module and unnecessary abstraction.

The initial implementation uses one Android application Gradle module with package-level feature and layer boundaries. Separate Gradle modules will be introduced only when there is a demonstrated need. Current structure:

```text
app/src/main/java/com/inventsolutions/cineverse/
├── core/
│   ├── designsystem/components/
│   ├── designsystem/theme/
│   └── navigation/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
├── feature/
│   └── home/presentation/
├── CineverseApp.kt
├── CineverseApplication.kt
└── MainActivity.kt
```

The project currently uses one Android application Gradle module. Feature and layer boundaries are organized through packages; separate Gradle modules are deferred until justified by project scale.

### Architecture principles

- Separation of presentation, domain, and data responsibilities.
- Repository pattern and a clear source of truth.
- Remote movie catalogue operations and local collection operations use separate repository contracts.
- Unidirectional data flow where appropriate.
- Immutable UI state and lifecycle-aware collection.
- Dependency injection.
- Reusable design-system components.
- Testable use cases and business logic.
- Explicit loading, success, empty, offline, and error states.

## 7. Development roadmap

Work through the phases in order. A phase is complete only when its acceptance criteria are met, relevant tests pass, and the implementation is committed and pushed.

### Phase 1 — Project foundation

- [x] Inspect and document the initial repository state.
- [x] Create/open the Android Studio project.
- [x] Configure Kotlin and Jetpack Compose.
- [x] Decide minimum Android SDK and application ID.
- [x] Establish the agreed package-level project structure.
- [x] Configure dependency management and build conventions.
- [x] Configure Hilt and application startup.
- [x] Establish navigation foundations.
- [x] Create the initial Cineverse dark design system and theme.
- [x] Configure Git ignore rules and repository conventions.
- [x] Verify a clean debug build and unit-test task.
- [x] Install and launch the app on a physical device.
- [x] Verify the latest architecture and theme changes with a successful build.

**Exit criteria — satisfied:** The app launches on the device, the agreed package-level architecture is established, the Cineverse base theme and navigation foundations are in place, and the latest project passes the clean unit-test and debug assembly tasks.

### Phase 2 — TMDB integration

- [x] Create a TMDB developer account and obtain API credentials.
- [x] Review current TMDB API documentation and usage requirements.
- [x] Configure credentials without committing secrets (verified locally; `local.properties` remains uncommitted).
- [x] Implement Retrofit/OkHttp configuration.
- [x] Define API service interfaces and DTOs.
- [x] Create domain models and mapping.
- [x] Implement the remote movie repository and API data source.
- [x] Handle request failures and preserve coroutine cancellation.
- [x] Run and verify unit tests for mapping and repository behaviour.
- [x] Add Android instrumented smoke tests for trending, popular, movie details, and movie search endpoints.
- [x] Run the trending endpoint smoke test on a physical device or emulator.
- [x] Run the expanded instrumented tests for popular, movie details, and movie search endpoints (5 instrumented tests passed on the Android device).

**Exit criteria:** Satisfied — the required movie endpoints were exercised through the configured Android networking stack; mapping and repository behaviour are covered by passing unit tests; request failures and coroutine cancellation are handled; API credentials remain local and are not committed to Git.

**Phase status:** Complete.

### Phase 3 — Home and movie discovery

**Phase status:** Complete.

**Implementation and verification:** Implemented on `feature/tmdb-integration`. The Home screen presents live trending, popular, top-rated, now-playing, and upcoming discovery sections; a featured movie area; genre-based discovery; and incremental loading for popular movies. Poster/backdrop loading and fallback states, animated shimmer placeholders, empty-feed handling, section errors, and retry actions are implemented. Verification completed: the HomeViewModel unit-test suite passed, both Compose UI tests passed (genre interaction and empty-feed recovery), the project build had previously passed, and the shimmer effect and dark-theme text visibility were visually confirmed on device.

- [x] Build the home screen.
- [x] Implement trending and popular sections.
- [x] Implement top-rated, upcoming, and now-playing sections.
- [x] Build the featured movie area.
- [x] Add genre discovery.
- [x] Add pagination/incremental loading where appropriate.
- [x] Add image loading, placeholders, and failure handling.
- [x] Test loading, empty, error, and retry states.

**Exit criteria — satisfied:** Users can browse the agreed discovery categories using live data with reliable loading, empty, error, and retry states.

### Phase 4 — Movie details

**Phase status:** Complete.

**Implementation and verification:** Implemented on `feature/tmdb-integration`. Movie cards on Home open a rich details screen with artwork, core movie information, genres, production information, cast and crew, and available YouTube videos. Similar and recommended movies are displayed with navigation to their own details pages. The details flow includes loading, error, retry, and missing/incomplete appended-response handling. Local verification completed successfully: the full `:app:testDebugUnitTest` task passed, `:app:connectedDebugAndroidTest` passed, and `:app:assembleDebug` passed. Manual device checks confirmed that a movie opens from Home and that a similar/recommended movie opens its own details page.

- [x] Build the movie details screen.
- [x] Display artwork and core movie information.
- [x] Implement cast and crew sections.
- [x] Implement available trailers and videos.
- [x] Add similar movies and recommendations.
- [x] Connect navigation between movie details.
- [x] Test missing or incomplete API fields.

**Exit criteria — satisfied:** Users can open a movie and explore its available details and related content, including navigating from one movie's details to another.

### Phase 5 — Search and explore

**Phase status:** Complete.

**Implementation and verification:** Implemented on `feature/search-and-explore`. Movie and people search, recent-search persistence, debouncing, pagination, genre/year/rating filters, sorting, and result navigation are implemented. The Search and Explore screens received the agreed cinematic UI redesign. The dedicated Compose test host resolved the Home screen test-host issue; the connected instrumentation test run passed. The latest Explore pagination UI change built successfully, and manual acceptance confirmed the Load more action's placement and append behaviour.

- [x] Implement movie search.
- [x] Implement people search where supported.
- [x] Add genre filters.
- [x] Add release-year and rating filters where supported.
- [x] Add sorting options.
- [x] Persist and manage recent searches.
- [x] Handle debouncing, pagination, and empty results.
- [x] Test search and filter combinations.

**Exit criteria — satisfied:** Users can search for movies and people, refine results, and load additional results with stable UI behaviour.

### Phase 6 — Personal collections

**Phase status:** Complete.

**Implementation and verification:** The Room-backed personal collection experience is implemented. Users can manage favourites, watchlist, watched movies, and personal ratings; collection state is exposed through repository flows and integrated with movie details and My List. Collection persistence and the collection-card controls have been implemented and verified in the feature workflow. Collection repository, ViewModel, and UI behaviour are covered by tests.

- [x] Implement Room entities, DAOs, database, and dependency-injection bindings.
- [x] Implement the local collection repository behind the existing domain contract.
- [x] Implement favourites.
- [x] Implement watchlist.
- [x] Implement watched movies.
- [x] Implement personal ratings.
- [x] Add, remove, and update collection entries from movie details.
- [x] Build the My List / personal collections screen and enable its navigation destination.
- [x] Persist collections across app restarts.
- [x] Verify offline access to saved collections.
- [x] Add unit and database/repository tests for collection behaviour.

**Exit criteria — satisfied:** Users can manage their personal collections and ratings, with collection data persisted locally and covered by the implemented tests.

### Phase 7 — People and recommendations

**Phase status:** Complete.

**Implementation and verification:** Actor and director discovery is implemented through people search and person profiles, including biographies and available filmography credits linked to movie details. Home now includes a personalized **Picked for You** feed based on collection signals. The recommendation use case applies genre affinity and TMDB vote averages, excludes titles already saved in any collection and adult movies, and uses trending/popular results as a cold-start fallback. Unit tests cover ranking, exclusions, adult-content filtering, limits, and fallback behaviour. The user verified the recommendation feed on device, including collection updates, ratings influence, saved-title exclusions, and the no-history Popular picks state. The clean unit-test and debug APK assembly tasks passed.

- [x] Implement actor profiles.
- [x] Implement director profiles.
- [x] Display biographies and filmographies where available.
- [x] Connect people credits to movie details.
- [x] Implement similar movie discovery (already delivered with Phase 4 movie details).
- [x] Implement recommendations using available movie data and collection signals.
- [x] Test missing data and recommendation fallbacks.

**Exit criteria — satisfied:** Users can explore people and discover related and personalized titles through tested, explainable recommendation behaviour.

### Phase 8 — Offline support and synchronization

**Phase status:** Complete.

**Implementation and verification:** Implemented on `feature/offline-database-foundation`. Room now stores cached movie records and ordered feed snapshots separately from the user's saved collections. The offline-first repository coordinates remote responses with matching cached Trending, Popular, Top-rated, Upcoming, Now-playing, genre-discovery, filtered-discovery, and movie-search feeds. Cache freshness policies distinguish Trending, catalogue/discovery, and search data; expired snapshots are not served as valid fallback data. A connectivity monitor drives the global offline status banner, and a unique six-hour WorkManager job refreshes only previously cached standard feeds when the network is connected and the battery is not low. Failed refreshes preserve existing cache data and are retried. Movie detail, genre-list, and people-profile requests remain remote-only; caching those individual responses is a possible future enhancement.

Verification completed: database migration and repository tests passed; cache freshness, offline fallback, cancellation, connectivity, and background-refresh use cases are covered by unit tests. Manual device checks confirmed cached Trending and Popular lists remain visible offline, the offline banner appears and clears when connectivity returns, and the refresh worker completed successfully. Final verification on SM-A155F / Android 17 passed with `clean testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon`.

- [x] Define local cache policies.
- [x] Implement local/remote data coordination.
- [x] Cache catalogue, discovery, and search result lists (movie-detail responses remain remote-only).
- [x] Implement cache expiration and refresh.
- [x] Handle connectivity changes.
- [x] Add background refresh for previously cached feeds.
- [x] Verify offline-to-online recovery.

**Exit criteria — satisfied:** Previously loaded movie lists remain available within their stale-cache limits when offline; locally saved collections remain separate and persistent; connectivity recovery and background refresh are verified without deleting cached data on failure.

### Phase 9 — Settings and product polish

**Phase status:** In progress — Batches 9A, 9B, and 9C complete; Batch 9D remains.

#### Batch 9A — Settings and theme preferences

**Implementation and verification:** Implemented on `feature/settings-theme-preferences`. Settings is accessible from the bottom navigation. Theme selection supports System, Light, and Dark modes, persists through DataStore, and is applied at the app root. Missing or unrecognized stored values fall back to System. The Settings screen exposes the appearance choices.

Verification completed: `clean testDebugUnitTest assembleDebug --no-daemon` passed. Manual device checks confirmed Settings navigation, immediate Light/Dark switching, System appearance following Android, persistence after closing and reopening the app, and readable screens/dialogs across themes.

- [x] Add the Settings destination and screen.
- [x] Enable Settings bottom navigation.
- [x] Implement System, Light, and Dark theme modes.
- [x] Persist the selected theme preference.
- [x] Apply theme preference at the app root.
- [x] Verify theme switching and persistence on device.
- [x] Run clean unit tests and debug assembly.

#### Batch 9B — Search history and cache management

**Implementation and verification:** Implemented on `feature/settings-data-management`. Settings now displays the recent-search count and provides a confirmed clear-history action. It also provides a confirmed cache-clearing action with progress and success/error feedback. Cache clearing removes cached catalogue movie records and feed snapshots in a Room transaction while preserving the separate saved-movie collection and all personal collection fields.

Verification completed: `clean testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon` passed. Unit tests cover search-history count/clearing and cache-clear UI state. The Room instrumentation test verifies cached catalogue records and feed snapshots are removed while saved movies and their personal fields remain. Manual device checks confirmed search history is visible and can be cleared, cache clearing succeeds, favourites and watchlist remain intact, and previously marked watched state/personal ratings remain intact.

- [x] Add controls to clear recent searches.
- [x] Add controls to manage cached movie data without deleting favourites, watchlists, watched movies, or personal ratings.
- [x] Verify search-history clearing and cache clearing on device.
- [x] Verify personal collections and ratings survive cache clearing.
- [x] Run unit tests, debug assembly, and connected instrumentation tests.

#### Batch 9C — About, privacy, and attribution

**Implementation and verification:** Implemented on `feature/about-privacy-attribution`. Settings now links to dedicated About Cineverse and Privacy screens. About displays the app version, Invent Solutions developer attribution, the TMDB logo, links to TMDB and its attribution guidelines, and the required notice: “This product uses the TMDB API but is not endorsed or certified by TMDB.” Privacy information explains the app's current local-data practices, recent searches and personal collections, cached movie data, TMDB requests, and available data-removal controls.

Verification completed: `clean testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon` passed. Manual device checks confirmed the About screen and TMDB logo load, the required notice is visible, the Privacy screen opens and is readable in Light and Dark themes, and Back to Settings and bottom navigation work while existing theme, search-history, and cache-management settings remain available.

- [x] Add About Cineverse information.
- [x] Add privacy information.
- [x] Add required TMDB attribution and notices.
- [x] Verify About and Privacy screens on device in Light and Dark themes.
- [x] Verify navigation back to Settings and existing Settings features.
- [x] Run unit tests, debug assembly, and connected instrumentation tests.

#### Batch 9D — Final product polish
- [ ] Polish animations and transitions.
- [ ] Review accessibility and responsive layouts.
- [ ] Review all loading, empty, error, and offline states.

**Exit criteria:** The app has a consistent, accessible, polished experience across its main user journeys.

### Phase 10 — Testing and production release

- [ ] Run unit and repository tests.
- [ ] Run ViewModel and UI tests.
- [ ] Test API failures and rate/error responses.
- [ ] Test offline behaviour and persistence.
- [ ] Test supported Android versions and screen sizes.
- [ ] Fix release-blocking bugs.
- [ ] Review performance, memory, and image loading.
- [ ] Review permissions, secrets, and security.
- [ ] Configure release signing securely.
- [ ] Build and verify release APK/AAB.
- [ ] Prepare store listing, screenshots, and privacy disclosures.
- [ ] Complete production readiness review.

**Exit criteria:** Release builds install and work correctly, critical flows are tested, no known release-blocking defects remain, and store requirements are satisfied.

## 8. Security, privacy, and compliance

- Never commit API credentials, signing keys, passwords, or other secrets.
- Keep development and release configuration separate.
- Do not log credentials or sensitive user information.
- Request only permissions required by implemented features.
- Explain what data is stored locally and why.
- Provide appropriate privacy disclosures before release.
- Follow current TMDB API terms, attribution, and branding requirements.
- Do not imply that Cineverse is endorsed by or affiliated with TMDB.
- Review third-party dependency licences and security advisories.

TMDB data and images are provided under TMDB's applicable terms and are not owned by Cineverse. Required attribution and notices must be included in the app and store materials as applicable.

## 9. Git and collaboration workflow

### Branch strategy

- `main` — stable, verified code.
- `develop` — integration branch if needed.
- `feature/*` — feature development.
- `fix/*` — bug fixes.
- `release/*` — release preparation.

The branch strategy may be simplified for a small team, but changes must remain reviewable and the stable branch must be protected from unverified work.

### Standard development cycle

1. Check the current branch, working tree, and latest remote changes.
2. Confirm the phase, scope, and acceptance criteria.
3. Inspect existing code before proposing changes.
4. Agree on an implementation plan.
5. Implement in coherent batches.
6. Run relevant tests and build checks.
7. Resolve failures before moving on.
8. Review the diff and avoid unrelated changes.
9. Commit with a descriptive message and push.
10. Update this README and the progress tracker.

Do not make blind edits or overwrite existing work. Preserve unrelated user changes and explain any necessary architectural deviation before implementing it.

## 10. Definition of done

A feature is not complete just because its screen exists. It must:

- Meet the agreed acceptance criteria.
- Work through its intended user journey.
- Handle loading, success, empty, and error states.
- Handle relevant offline scenarios.
- Follow the agreed architecture and design system.
- Include appropriate tests.
- Pass relevant build and test checks.
- Have no known blocking regressions.
- Be committed and pushed to GitHub.
- Be marked complete in this README only after verification.

## 11. Project progress tracker

This is the authoritative high-level progress record. Update it as work is verified.

| Phase | Status |
|---|---|
| 1. Project foundation | Complete |
| 2. TMDB integration | Complete |
| 3. Home and movie discovery | Complete |
| 4. Movie details | Complete |
| 5. Search and explore | Complete |
| 6. Personal collections | Complete |
| 7. People and recommendations | Complete |
| 8. Offline support and synchronization | Complete |
| 9. Settings and product polish | In progress |
| 10. Testing and production release | Not started |

**Current phase:** Phase 9 — Settings and product polish  
**Previous phases:** Phases 1–8 complete, including offline caching, connectivity awareness, background refresh, and offline-to-online recovery.  
**Completed milestone:** Phase 8 is verified on SM-A155F / Android 17. The final `clean testDebugUnitTest assembleDebug connectedDebugAndroidTest --no-daemon` run passed.  
**Completed milestone:** Phase 9 Batch 9A — Settings navigation and persistent System/Light/Dark theme preferences; clean unit tests, debug assembly, and manual device checks passed.
**Completed milestone:** Phase 9 Batch 9B — search-history clearing and catalogue-cache management; automated verification and manual device checks passed. Favourites, watchlist, watched state, and personal ratings were preserved.
**Completed milestone:** Phase 9 Batch 9C — About Cineverse, privacy information, and required TMDB attribution; automated verification and manual device checks passed, including Light/Dark theme readability and navigation.
**Next milestone:** Phase 9 Batch 9D — accessibility, responsive layouts, animations, and final UI polish.

Detailed checklists inside each phase must also be updated as tasks are completed. Never mark work complete based only on an intention or an unverified code change.

## 12. Future enhancements (not part of the initial release)

Potential post-release improvements:

- User accounts and cloud synchronization.
- Cross-device watchlist synchronization.
- TV series discovery.
- Anime discovery.
- Release reminders and notifications.
- More advanced personalized recommendations.
- Additional languages and regional discovery improvements.

These ideas must not delay the initial movie-discovery release. Revisit them after the core application is stable.

---

## Project identity

- **Name:** Cineverse
- **Category:** Movie discovery and entertainment information
- **Platform:** Android
- **Application ID:** `com.inventsolutions.cineverse`
- **Minimum SDK:** API 26 (Android 8.0)
- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Primary data provider:** TMDB
- **Approach:** Package-level modular architecture within the app module
- **Repository:** [wanyoike-dennis/Cineverse](https://github.com/wanyoike-dennis/Cineverse)

## Our commitment

We will build Cineverse systematically, following this specification from foundation through production release. We will prioritize working features, clean architecture, excellent UI/UX, maintainability, testing, and reliability over rushing through development.

**Discover. Explore. Your Next Favourite Movie.**
