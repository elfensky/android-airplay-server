# AirPlay Receiver for Android

> [!IMPORTANT]
> **This app is now [Luftspiel](https://github.com/elfensky/luftspiel).** This repository is closed: it gets no new versions, and it stays readable. Download Luftspiel: [latest release](https://github.com/elfensky/luftspiel/releases/latest).
>
> Luftspiel has a new package ID (`ren.lav.luftspiel`), so it cannot update this app. Install Luftspiel, set it up, then remove this app. Settings and paired senders do not carry over. What this last version contains: [FORK.md](FORK.md).

[![Stars](https://img.shields.io/github/stars/jqssun/android-airplay-server)](https://github.com/jqssun/android-airplay-server)
[![GitHub](https://img.shields.io/github/downloads/jqssun/android-airplay-server/total?label=GitHub&logo=GitHub)](https://github.com/jqssun/android-airplay-server/releases)
[![license](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://github.com/jqssun/android-airplay-server/blob/main/LICENSE)
[![build](https://img.shields.io/github/actions/workflow/status/jqssun/android-airplay-server/apk.yml?label=build)](https://github.com/jqssun/android-airplay-server/actions/workflows/apk.yml)
[![release](https://img.shields.io/github/v/release/jqssun/android-airplay-server)](https://github.com/jqssun/android-airplay-server/releases)

A fully featured free and open-source implementation of AirPlay for Android that turns your device into an AirPlay-compatible display and speaker, based on [UxPlay](https://github.com/FDH2/UxPlay). It is the first open-source AirPlay 2 receiver for Android and Android TV, and works with iOS/iPadOS, macOS devices as well as other sender implementations.

Upstream builds (package `io.github.jqssun.airplay`, not this fork):

[<img height="48" alt="Get it on Google Play" src="https://jqssun.github.io/images/badges/google-play-store.svg">](https://play.google.com/store/apps/details?id=io.github.jqssun.airplay)
[<img height="48" alt="Get it on F-Droid" src="https://jqssun.github.io/images/badges/fdroid.svg">](https://f-droid.org/packages/io.github.jqssun.airplay)
[<img height="48" alt="Get it on GitHub" src="https://jqssun.github.io/images/badges/github.svg">](https://github.com/jqssun/android-airplay-server/releases/latest)

<video loop src='https://github.com/user-attachments/assets/79ed7c0c-0102-43cc-8816-4f00ce6a4199' alt="demo" width="200" style="display: block; margin: auto;"></video>

## Music on a TV

When a sender plays only sound, a TV shows a full-screen music view (this fork only, not in the upstream builds). Any remote key shows the controls, and Back returns to the normal screen. The setting "Album cover side" puts the cover left (default), right, or on alternating sides against OLED burn-in.

| | |
|---|---|
| ![Album cover on the left, title, artist, album and progress on the right](docs/images/tv-music-cover.jpg) | ![The same view with rewind, previous, pause, next and fast forward buttons](docs/images/tv-music-controls.jpg) |
| ![A long title in smaller text](docs/images/tv-music-long-title.jpg) | ![A track without a cover, with large text](docs/images/tv-music-no-cover.jpg) |

The app of version 0.0.36-elfensky.15 rendered these pictures. The covers are drawings, not the real album art.

Some apps, such as Plex, send music as a video stream without a picture. It has the same music view. The view shows the title and the cover when the stream contains them. Plex usually converts the music and then sends neither, so the view shows "Unknown".

### Music from one app, pictures from another

AirPlay music continues in the background. So a TV with Google Cast can show pictures at the same time:

1. Play the music with AirPlay to this receiver, for example from Plexamp on an iPad.
2. Cast the photos with Google Cast to the same TV, for example from Immich on a phone.

The music comes from this app, the pictures come from the Google Cast app of the TV. The setting "Run in background" must be on. Seen on a Mi Box S with Plexamp and Immich. Videos in Immich also need Google Cast: over AirPlay the Immich app stays on its loading symbol. A video over Google Cast can stop the music, because both use the sound output. That case is not tested.

## Compatibility

- Android 7.0+, including Android TV
- AirPlay devices on the same subnet, including iOS/iPadOS, macOS devices, or other sender implementations

## Features

- Screen mirroring with H.264 and H.265 (HEVC) video decoding
- Audio streaming with AAC-ELD, AAC-LC and ALAC audio decoding
- Video playback with support for HLS, downloads, and remote controls
- Music playback with track information, cover art, and remote controls, full screen on a TV
- Support for Android TV with directional pad navigation and seeking controls
- Support for Picture-in-Picture, automatic resolution and mode switching
- Optional PIN authentication
- Video resolution, overscan, and frame rate control
- Light, dark and black (OLED) themes with an accent color of your choice
- Audio latency control and support for software decoder fallback
- Video lip sync offset for soundbars and AV receivers that delay audio (e.g. over HDMI ARC)
- Debug overlay with real-time statistics (FPS, bitrate, codec, resolution, frame count, audio volume, etc.)
- Android native media session integration with notification controls
- Wired secondary display for macOS/iPadOS devices over USB tethering
- Automatic screen wake when launch-on-connect brings the receiver forward. On supported TV boxes, this can also wake the TV over HDMI-CEC when enabled on both devices; manual app opens do not request screen wake.

> [!WARNING]
> DRM content (e.g. from the Apple TV application) is not supported.

## Configure from ADB

On devices without a display, settings can also be changed over ADB. The receiver is protected by `android.permission.DUMP` so regular installed apps cannot change them. Values are passed as text using `--es`. Using `adb shell`:

```bash
export KEY="server_name" VALUE="Speaker"
am broadcast -n ren.lav.airplay/io.github.jqssun.airplay.SettingsReceiver -a io.github.jqssun.airplay.SET_SETTING --es key "$KEY" --es value "$VALUE"
```

To list all settings with their current values as JSON:

```bash
am start -n ren.lav.airplay/io.github.jqssun.airplay.MainActivity
am broadcast -n ren.lav.airplay/io.github.jqssun.airplay.SettingsReceiver -a io.github.jqssun.airplay.LIST_SETTINGS
```

## Screens

| Start screen on a TV | Settings on a TV |
|---|---|
| ![The name of the receiver in large text, with buttons for stop and settings](docs/images/tv-home.jpg) | ![Groups of settings on the left, the settings of one group on the right](docs/images/tv-settings.jpg) |

| Phone | Music on a phone | Settings on a phone |
|---|---|---|
| ![Start screen with the name of the receiver](docs/images/phone-home.jpg) | ![Album cover, title, controls and two volume sliders](docs/images/phone-music.jpg) | ![Settings in one list](docs/images/phone-settings.jpg) |

## Implementation

This application uses the C-based [UxPlay](https://github.com/FDH2/UxPlay) library to implement the AirPlay/RAOP protocol, with a JNI bridge to the Android application layer. Audio can be decoded via MediaCodec or a software ALAC decoder, while mirroring video is decoded via MediaCodec and rendered to a SurfaceView. HLS sessions are served through a local playlist proxy.

When using USB tethering, the Android device can act as a reliable secondary display over a wired connection. Apple devices natively support USB tethering over CDC-NCM, so on Android devices that default to RNDIS, you may need to switch to CDC-NCM over ADB:

```bash
adb shell settings put global tether_force_usb_functions 1
```

```mermaid
flowchart LR
    AppleDevice["Apple Device (Sender)"]
    UxPlay["UxPlay (C/JNI)<br/>RAOP + mDNS<br/>FairPlay + HLS"]
    AndroidApp["Android (Receiver)<br/>MediaCodec + AudioTrack<br/>ExoPlayer (HLS)"]

    AppleDevice -- "RAOP / HLS" --> UxPlay
    UxPlay --> AndroidApp
```

CMake is used for native C/C++ components under [`app/src/main/cpp`](app/src/main/cpp). Submodules must be initialized before building. 

```bash
git submodule update --init --recursive
./gradlew assembleDebug
```

Check out the [CI](https://github.com/jqssun/android-airplay-server/blob/main/.github/workflows/apk.yml) for more details on reproducible builds.

## Credits

- [UxPlay](https://github.com/FDH2/UxPlay) for the AirPlay/RAOP server implementation
- [FFmpeg](https://ffmpeg.org) for the lossless audio decoder
- [Next Player](https://github.com/anilbeesetti/nextplayer) for the video player

---

Disclaimer: This project is not affiliated with Apple Inc.
