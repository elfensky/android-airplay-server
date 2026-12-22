# Fork roadmap

This file holds the order of the work and the reason for that order. [FORK.md](../FORK.md) describes what the fork contains today.

**State on 2026-12-22:** v0.0.36-elfensky.8 is the latest release. Upstream has merged nothing since v0.0.36 (2026-10-19).

**Checks before each release:** native tests, JVM unit tests, `assembleRelease`, one test on a real TV box, and a code review.

## Decided on 2026-12-22

- **Each version gets a build, not each version gets a release.** `release/elfensky` is the integration branch (`main` mirrors upstream). Each code change enters through a pull request that raises the version. CI then tags the version and keeps its APK as a build artifact: an in-between development version. A public release is a separate, manual start of the workflow on the version tag. It publishes the APK that CI built for that tag, so the tested file is the released file:

  ```bash
  gh workflow run apk.yml --ref v0.0.36-elfensky.<N>
  ```

  Always give `--ref`. Without it, GitHub starts the old workflow of `main`, which publishes. GitHub keeps a build for 90 days. After that, publish a new version. Do not use a `skip ci` marker: it also skips the tag.

- **The next public release** contains phase 3. Phase 2 needed no change.

## Phase 1: a test loop without public releases

It comes first because each test needs a build. On 2026-12-17, four public releases were published in one evening to test one fix. Two of them carried a wrong claim.

- [x] Local build: Android SDK 37, NDK 27.0.12077973, CMake 3.22.1 and JDK 21.
- [x] Debug build with its own package ID (`ren.lav.airplay.dev`), so that a test never replaces the installed release. Stop the release app during a test: both use port 7000.
- [x] Run the JVM unit tests. CI runs them on each pull request and push.
- [x] CI, first of all: a push builds, tests, tags and uploads the APK as an artifact. Only a manual start publishes the release.
- [x] CI on pull requests: build, native tests, unit tests, and a check that a code change raises the version (`scripts/check-version-raise.sh`).
- [x] Unit test for the .5 and .7 seek changes: speed while buffering, target position before the seek runs.

## Phase 2: a YouTube drag continues to play (closed, not a fault of the receiver)

Closed on 2026-12-22. The iOS YouTube app stays paused after a drag on its progress bar without AirPlay too: three drags by finger and three by script. A receiver cannot change that, so the `didSeek` event was built, tested and removed. Evidence: [ios-sender-events.md](ios-sender-events.md).

## Phase 3: failures that any user can meet

- [ ] `POST /scrub?x` or `/rate?x` (no `=`) reads a null pointer and stops the app. Any device on the network can send it. Found by code reading on 2026-12-22.
- [ ] [#110](https://github.com/jqssun/android-airplay-server/issues/110) The app closes on Android 8 devices without picture-in-picture. `enterPip()` has no feature check.
- [ ] [#101](https://github.com/jqssun/android-airplay-server/issues/101) The receiver disappears from the iPhone's list on Android 14. The issue contains a tested patch. Keep it off by default at first: it replaces Android's own discovery.
- [ ] [#111](https://github.com/jqssun/android-airplay-server/issues/111) A video playlist URL without `.m3u8` does not play. The issue contains a tested patch.
- [ ] [#84](https://github.com/jqssun/android-airplay-server/issues/84) After a pause from the TV, the app shows "playing" again for some seconds. `onProgress` sets the playing state.

[#79](https://github.com/jqssun/android-airplay-server/issues/79) (playlist URL with a query string) is already in the fork through #86.

## Phase 4: release and announcement

- [ ] Code review of everything after .4. The .5 to .8 changes had no independent review.
- [ ] Open box tests: sound returns at once after a seek (#81), music without stutter (#107), and the AirPlay picker does not pause another player (#69).
- [ ] One comment per fixed upstream issue or pull request. The maintainer of the fork approves each text before it is posted.

## Later, not selected

- [#80](https://github.com/jqssun/android-airplay-server/pull/80) Keep PIN-paired senders after a restart.
- [#116](https://github.com/jqssun/android-airplay-server/issues/116) Wrong mirroring colours on some Fire TV devices. No test device.
- [#82](https://github.com/jqssun/android-airplay-server/issues/82) Mac mirroring: the audio offset changes at each connection.
- [#115](https://github.com/jqssun/android-airplay-server/issues/115), [#117](https://github.com/jqssun/android-airplay-server/issues/117) AirPlay video does not start. The fork logs the player error (#103), so a log from a reporter comes first.
