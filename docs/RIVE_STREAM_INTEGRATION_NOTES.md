# Rive Stream playback experiment

## Scope

Rive Stream is an optional playback-provider experiment for Cineverse. It is separate from TMDB metadata and does not change the app's discovery, collection, or trailer data flows. The previous VidAPI player source remains in the repository for rollback, but movie and episode actions currently open Rive.

## Documented embed endpoints

The Rive Stream embed documentation at https://watch.rivestream.app/embed/docs specifies:

- Movie: `https://watch.rivestream.app/embed?type=movie&id={tmdbId}`
- TV episode: `https://watch.rivestream.app/embed?type=tv&id={tmdbId}&season={season}&episode={episode}`
- Movie aggregator: `https://watch.rivestream.app/embed/agg?type=movie&id={tmdbId}`
- TV aggregator: `https://watch.rivestream.app/embed/agg?type=tv&id={tmdbId}&season={season}&episode={episode}`

Cineverse now uses the first-party watch page route observed working in Chrome: `https://rivestream.xyz/watch?type={movie|tv}&id={tmdbId}` with `&season={season}&episode={episode}` for TV. The documented `/embed/agg` route returned `404 source not found` in the user's direct Chrome test, so Cineverse no longer uses it.

## Android implementation

- A dedicated native Android WebView loads the Rive watch page directly, matching the route verified by the user in Chrome. It does not wrap the page in an additional local HTML iframe.
- The same screen is used for movies and TV episodes.
- The WebView allows JavaScript, DOM storage, third-party cookies and the iframe capabilities needed for media playback and fullscreen.
- Android TV uses a mobile-compatible user-agent token experiment; this is not a guarantee of TV support.
- The provider's own watch-page UI and player controls are used. No undocumented cross-origin JavaScript API or watch-progress event contract is assumed.
- The app does not automatically start playback; users operate the embedded player's controls.

## Device verification checklist

Test on a real Android TV device and a phone:

1. Movie watch page loads and starts after selecting the provider's Play control.
2. TV watch page loads using the correct TMDB ID, season and episode.
3. D-pad focus can reach the embedded player's controls.
4. Play, pause, seek, quality and subtitle controls respond to the remote.
5. Fullscreen opens and Android Back exits fullscreen correctly.
6. Playback survives screen rotation where supported.
7. Repeated opens and back navigation do not leave audio playing in the background.
8. Record whether the player fails before or after its controls appear; capture WebView/Chromium errors if it fails.

## Rights, privacy and production review

Rive's documentation describes third-party streaming embeds and aggregator servers. This documentation does not independently establish the licensing status of any underlying source, content availability in Kenya, privacy practices, or service reliability.

Before production or commercial use:

- Obtain written confirmation that every underlying content source is properly licensed for the intended territories and use.
- Review current terms, privacy practices, advertising, redirects and security behavior.
- Do not infer streaming rights from TMDB metadata or from the presence of an embed URL.
- Treat this integration as experimental until legal, security and device-compatibility checks are complete.

## References

- https://watch.rivestream.app/embed/docs
- https://www.rivestream.app/embed/docs
