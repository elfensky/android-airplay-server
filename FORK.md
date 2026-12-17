# About this fork

This fork of [jqssun/android-airplay-server](https://github.com/jqssun/android-airplay-server) adds open upstream pull requests that are not merged yet. Their code is reviewed, and the review fixes are included.

- **Base:** upstream v0.0.36 (`a46cca0`, 2026-10-19).
- **Package ID:** `ren.lav.airplay`, app name "AirPlay Server (fork)". It installs beside the upstream app. Run only one of the two, because each one advertises a receiver. Settings do not carry over.
- **Signing:** the fork's own key. An upstream or F-Droid build cannot update it.
- **Download:** the APK of the [latest release](https://github.com/elfensky/android-airplay-server/releases/latest).

## Upstream pull requests included

Bug fixes:

- [#75](https://github.com/jqssun/android-airplay-server/pull/75) Fix idle HLS crashes and restore the background receiver (by StixHub)
- [#103](https://github.com/jqssun/android-airplay-server/pull/103) Redact AirPlay Video URLs in logs (by Siddhant)
- [#104](https://github.com/jqssun/android-airplay-server/pull/104) Wake the screen when an AirPlay sender connects (by eoleedi)
- [#68](https://github.com/jqssun/android-airplay-server/pull/68) AirPlay Video: fall back to other decoders, then H.264, on decoder errors (by MoonZhe)
- [#102](https://github.com/jqssun/android-airplay-server/pull/102) Hold at the end of an AirPlay video instead of ending the session (by Siddhant)
- [#86](https://github.com/jqssun/android-airplay-server/pull/86) Fix direct HLS playback and use HTTP/2 for HTTPS video (by dypaul)
- [#81](https://github.com/jqssun/android-airplay-server/pull/81) Avoid multi-second audio stalls after seeks and silent RTP packets (by ablikim915). It includes the fix of [#71](https://github.com/jqssun/android-airplay-server/pull/71) (by petrushin-n-s).
- [#108](https://github.com/jqssun/android-airplay-server/pull/108) DACP: fall back to a one-shot mDNS query when the NSD resolve never answers (by diawel)
- [#112](https://github.com/jqssun/android-airplay-server/pull/112) Trust Let's Encrypt roots on Android < 7.1.1 (by Maksyn23)
- [#94](https://github.com/jqssun/android-airplay-server/pull/94) Honor the sender's audio language choice (by ttrabold)

Features:

- [#66](https://github.com/jqssun/android-airplay-server/pull/66) Manual light/dark theme setting (by maxhayim)
- [#98](https://github.com/jqssun/android-airplay-server/pull/98) Return to the previous app when the session that opened the receiver ends (by bzumik1)
- [#69](https://github.com/jqssun/android-airplay-server/pull/69) Pause other players while a sender is connected (by MoonZhe)
- [#70](https://github.com/jqssun/android-airplay-server/pull/70) TV: Back jumps to the tab bar (by MoonZhe)
- [#113](https://github.com/jqssun/android-airplay-server/pull/113) Forward TV remote keys to the sender over DACP while mirroring (by sega057)
- [#107](https://github.com/jqssun/android-airplay-server/pull/107) Sync audio-only streams to sender timestamps (by Anoopnk)

## Changes in this fork

- New setting "When AirPlay stops": previous screen (default, the behaviour of #98), home screen, or stay. The home-screen intent comes from [#85](https://github.com/jqssun/android-airplay-server/pull/85) (by philsaino). It acts only while the receiver is on screen.
- The DACP one-shot query (#108) no longer stops the app on a network error.
- An HTTPS video playlist with plain-HTTP segments (#86) plays again.
- Reopening the receiver from Recents no longer closes it again for a session that already ended (#98).
- A configuration change keeps the "opened for this session" mark (#98).
- The play log names only the URL schemes `http`, `https` and `mlhls`, and "other" for any other (#103).
- After a seek (#81), "Sync audio to sender" (#107) holds the new audio until its presentation time. Before, it could drop the first new audio.
- A seek to a part of the video that is not loaded yet no longer pauses the video. While the receiver loads, it reports the play speed to the sender, not 0. Before, the sender read the 0 as a pause.
- The log shows the sender's play-speed and seek requests.
- A seek while the sender pauses (a drag on the progress bar in the iOS YouTube app) no longer ends paused. The receiver reports the new position from the moment the seek arrives. Before, the first position report after the seek could still hold the old position. A paused iOS sender checks its seek only once, so it then waited forever.
- The receiver reports only the media it has really loaded (UxPlay patch 0014). Before, it reported all media to the end as loaded.
- The UxPlay patches have unique numbers (0010 to 0013).

## Known limits

- The remote-control lookup (#108) accepts any answer on the local network. A hostile device on the same network could pause or skip the sender's playback.
- On Android 6, the Let's Encrypt roots of #112 do not apply. Android reads that configuration only from Android 7.
- A direct HTTP(S) video, for example from Safari (#86), does not apply the sender's audio language choice (#94). The YouTube app is not affected.
- "Sync audio to sender" (#107) is on by default. Turn it off if music stutters.
