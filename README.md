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

**Phase status:** In progress.

**Implementation note:** The implementation is on `feature/tmdb-integration`: live discovery endpoints and genre filtering, repository/use-case wiring, a Hilt-backed home ViewModel, and the Compose discovery screen. The initial implementation passed a local build and 10 instrumented tests, and dark-theme text visibility was confirmed on device. The reusable animated shimmer component is now integrated into Home and genre loading placeholders; the latest clean build/test run passed all 10 instrumented tests, and shimmer behaviour was visually confirmed on device. A focused Home testing batch has now been added: coroutine-based HomeViewModel tests cover discovery loading, partial failures, empty responses, refresh recovery, genre selection/retry, and popular pagination/retry; Compose UI tests cover genre interaction and empty-feed recovery. Local validation of these new tests is pending.

- [ ] Build the home screen.
- [ ] Implement trending and popular sections.
- [ ] Implement top-rated, upcoming, and now-playing sections.
- [ ] Build the featured movie area.
- [ ] Add genre discovery.
- [ ] Add pagination/incremental loading where appropriate.
- [ ] Add image loading, placeholders, and failure handling.
- [ ] Test loading, empty, error, and retry states.

**Exit criteria:** Users can browse the agreed discovery categories using live data with reliable UI states.

### Phase 4 — Movie details

- [ ] Build the movie details screen.
- [ ] Display artwork and core movie information.
- [ ] Implement cast and crew sections.
- [ ] Implement available trailers and videos.
- [ ] Add similar movies and recommendations.
- [ ] Connect navigation between movie details.
- [ ] Test missing or incomplete API fields.

**Exit criteria:** Users can open a movie and explore its available details and related content.

### Phase 5 — Search and explore

- [ ] Implement movie search.
- [ ] Implement people search where supported.
- [ ] Add genre filters.
- [ ] Add release-year and rating filters where supported.
- [ ] Add sorting options.
- [ ] Persist and manage recent searches.
- [ ] Handle debouncing, pagination, and empty results.
- [ ] Test search and filter combinations.

**Exit criteria:** Users can find movies and people and refine results without unstable or confusing UI behaviour.

### Phase 6 — Personal collections

- [ ] Implement Room entities and database access.
- [ ] Implement favourites.
- [ ] Implement watchlist.
- [ ] Implement watched movies.
- [ ] Implement personal ratings.
- [ ] Add and remove collection entries.
- [ ] Persist collections across app restarts.
- [ ] Verify offline access to saved collections.

**Exit criteria:** Collection actions persist reliably and are available without a network connection.

### Phase 7 — People and recommendations

- [ ] Implement actor profiles.
- [ ] Implement director profiles.
- [ ] Display biographies and filmographies where available.
- [ ] Connect people credits to movie details.
- [ ] Implement similar movie discovery.
- [ ] Implement recommendations using available movie data and collection signals.
- [ ] Test missing data and recommendation fallbacks.

**Exit criteria:** Users can explore people and discover related titles through reliable, explainable recommendation behaviour.

### Phase 8 — Offline support and synchronization

- [ ] Define local cache policies.
- [ ] Implement local/remote data coordination.
- [ ] Cache appropriate movie details and discovery results.
- [ ] Implement cache expiration and refresh.
- [ ] Handle connectivity changes.
- [ ] Add background refresh only where it provides real value.
- [ ] Verify offline-to-online recovery.

**Exit criteria:** The app provides a predictable experience on poor or unavailable networks without losing user collections.

### Phase 9 — Settings and product polish

- [ ] Implement settings.
- [ ] Persist theme preferences.
- [ ] Add search-history and cache controls.
- [ ] Add About and privacy information.
- [ ] Add required TMDB attribution.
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
| 3. Home and movie discovery | In progress |
| 4. Movie details | Not started |
| 5. Search and explore | Not started |
| 6. Personal collections | Not started |
| 7. People and recommendations | Not started |
| 8. Offline support and synchronization | Not started |
| 9. Settings and product polish | Not started |
| 10. Testing and production release | Not started |

**Current phase:** Phase 3 — Home and movie discovery  
**Previous phase:** Phase 2 — TMDB integration (complete)  
**Current milestone:** Home discovery categories, genre filtering, featured movie area, loading states, and animated shimmer placeholders are implemented on `feature/tmdb-integration`. The latest clean build/test run passed all 10 instrumented tests, and the shimmer effect has been visually confirmed on device. Phase 3 remains in progress while its remaining acceptance criteria are reviewed and verified.  
**Next milestone:** Complete the remaining Phase 3 discovery-screen acceptance checks before beginning Phase 4.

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
