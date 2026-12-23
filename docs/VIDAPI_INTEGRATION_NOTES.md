# VidAPI integration experiment

## Scope

VidAPI is an optional playback provider experiment. It does not replace the existing YouTube trailer player or the Media3 playback foundation. The integration is isolated behind a dedicated playback route so it can be removed or replaced without changing the rest of the app.

## Provider endpoints

The VidAPI website at https://vidapi.tw/ publishes these iframe patterns:

- Movie: `https://vaplayer.ru/embed/movie/{tmdbId}`
- TV episode: `https://vaplayer.ru/embed/tv/{tmdbId}/{season}/{episode}`

The published API documentation is currently served from https://vidapi.ru/api and the marketing site links its player examples to `vaplayer.ru`. Confirm the provider's canonical domains and embed host before production use.

## Implemented experiment

- Movie details includes a **Play with VidAPI** action using the movie's TMDB ID.
- TV episode details includes a **Play episode with VidAPI** action using the show's TMDB ID, season and episode.
- A native Android WebView hosts the provider iframe inside a responsive 16:9 frame.
- Portrait and landscape layouts keep the player centered; the provider's fullscreen custom view is hosted in a dedicated fullscreen container and requests landscape orientation.
- The embed URL starts with autoplay disabled.
- The documented `resumeAt` query parameter is populated from locally stored progress.
- The documented `PLAYER_EVENT` postMessage events are listened for in the wrapper page. Only messages from the documented `https://vaplayer.ru` embed origin or the linked `https://vidapi.ru` documentation origin are forwarded to the Android bridge; the native bridge also validates the TMDB ID and media coordinates.
- Progress is stored locally in SharedPreferences as an experiment. Completed items clear their saved resume point. This is not yet the app's production watch-history/Continue Watching repository.

## Provider features to test on device

1. Movie playback by TMDB ID.
2. TV episode playback by TMDB ID + season + episode.
3. Player quality selector and subtitle menu.
4. Resume after leaving playback and opening the same item again.
5. Portrait, landscape and fullscreen transitions, including Android Back.
6. Whether progress events arrive consistently while playing, pausing, seeking and completing.
7. Standard-mode advertising, pop-ups and any impact on navigation or playback stability.

## Documented parameters and events

The provider API documentation describes:

- `resumeAt` / `startAt`: playback timestamp in seconds.
- `sub_url` / `sub_file`, `sub_label`, `sub_lang`, `sub_default`, `ds_lang` / `lang`: subtitle configuration.
- `PLAYER_EVENT` postMessage events with `player_info`, `player_status`, `player_progress`, `player_duration`, `quality` and `availableQualities`.
- Player statuses: `playing`, `paused`, `completed` and `seeked`.

The current experiment uses the player-provided quality and subtitle controls rather than attempting to control the cross-origin iframe from native code.

## Commercial and security review

VidAPI's FAQ says it is a content aggregator, does not host or store copyrighted content, and aggregates publicly available video sources. It also says Standard mode includes one advertisement per play and Premium mode is ad-free with wallet top-ups. These statements are provider claims, not independent verification.

Before any production or commercial use:

- Obtain written confirmation of the rights and licenses covering every underlying content source and territory.
- Review the provider's current Terms, Privacy, DMCA and advertising behavior.
- Confirm allowed-site/domain-whitelist requirements and the supported Android WebView embedding policy.
- Confirm service availability, support, rate limits, data handling and business continuity.
- Do not treat TMDB metadata availability as proof of video distribution rights.

References:
- https://vidapi.tw/
- https://vidapi.tw/faq
- https://vidapi.ru/api
