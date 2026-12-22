# TV music screen: design

State: built in 0.0.36-elfensky.11 (2026-12-22). Not yet tested on a TV box.

## Goal

A TV that plays AirPlay music shows the album cover as large as possible, so the screen is nice to look at from the sofa.

Not a goal: a new home screen, a new phone layout, lyrics, a next-track display (the sender does not give it).

## Which screen shows

The receiver already knows what the sender does. The screen follows that state, also when it changes during a session.

| Sender does | Known from | Screen |
|---|---|---|
| Plays a video through AirPlay | `videoPlaybackActive` | video player (no change) |
| Mirrors its screen, with or without music | `mirroringActive` | full-screen mirror (no change) |
| Sends sound only | `audioOnly`, and a title or a cover arrived | **music screen (new)** |
| Is connected and sends nothing | none of these | normal screen |

Two cases need care:

- `audioOnly` also becomes true when mirroring stops, with no music. So the music screen waits for a title or a cover.
- A video app that sends only its sound looks the same as music. It gets the music screen, with the title that the app gives.

## Layout (1920x1080)

- The cover fills the full height, square, against the left or the right edge. The other side is one colour from the cover.
- The colour comes from a 56 px copy of the cover. It is made darker until white text has a contrast of at least 4.5:1.
- Title, artist, album and a thin progress line stay inside the safe area (48 dp and 27 dp).
- A long title gets smaller text and up to 6 lines. No text moves.
- Without a cover, the text uses three quarters of the width in a large size.
- An old cover goes away when the album changes and no new cover comes within 3 seconds.

## Behaviour

- The screen opens by itself when music starts, on a TV only. The setting "auto full screen" controls it, as for mirroring.
- Any remote key, except the volume keys and Back, shows the controls: rewind, previous, play or pause, next, fast forward, and the times. They go away after 5 seconds while music plays, and stay during a pause.
- Back hides the controls. A second Back opens the normal screen, which keeps the volume sliders. A button there opens the music screen again.
- The setting "Album cover side" is left (default), right or swap. With swap, cover and text change sides with each track, and every 10 minutes in a long track. Text without a cover moves too. This protects OLED screens.
- An AirPlay video ends the music state: the song before the video does not come back after it.
- A cover larger than 2160 px gets smaller. Android stops an app that draws a very large picture.
- The log gets one line with the pixel size of each cover.

## Approaches

1. **Own screen in one new file (chosen).** It uses the existing player buttons and state. No new library.
2. Take pull request 96 from upstream. It has the blurred look (direction B), opens on phones too and changes remote-control code that this fork already changed.
3. Change the existing Overview tab. The cover stays small, because the navigation bar and the card stay.

## Tests

- Unit tests: which screen shows for each state, the text contrast for light and dark covers, the side swap, the keys and Back. `TvMusicScreenTest` also writes pictures of the screen to `app/build/tv-music/`.
- Open, on the box: music, then mirroring, then video in one session; a track without a cover; a long title; Back; a TV that cuts the picture edge.
