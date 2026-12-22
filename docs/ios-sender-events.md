# Events that an AirPlay video sender accepts

Read on 2026-12-22 from the sender code in macOS 27.3 (`MediaToolbox`, `FigPlayer_AP`). iOS logs the same function names. The behaviour on iOS is **not tested yet**.

## The problem

A drag in the iOS YouTube app sends `/rate 0`, `/scrub`, `/rate 0`. The sender then reads the playback state once and logs `pending seek N(N) checkPendingSeekReached 0`. It never logs `SeekDidComplete`, and YouTube stays paused. A paused sender does not read the state again.

## What the sender listens for

The receiver can send `POST /event` on the reverse channel (`/reverse`). UxPlay uses this for one event only: `unhandledURLRequest` (`lib/fcup_request.h`). The handler in the sender (`playerairplay_mediaControlServerEventHandler`) reads these top-level keys:

| Key | Values seen |
|---|---|
| `type` | `didSeek`, `timeJumped`, `playbackLikelyToKeepUp`, `stallCountChanged`, `loadedTimeRangesChanged`, `currentItemChanged`, `itemPlayedToEnd`, `itemRemoved`, `accessLogChanged`, `unhandledURLRequest`, and others |
| `category` | `video` |
| `state` | `playing`, `stopped`, `loading` and `paused` exist as names. Only `playing` and the stop path were seen in the handler |
| `action` | `play`, `pause`, `next`, `previous` |

## `didSeek`

- `position`: required, must be a valid time. The value goes into a `CMTime`, so the likely form is a dictionary with `value`, `timescale`, `epoch` and `flags`. Not tested.
- `rate`: required, a number.
- If a field is wrong, the sender logs `DidSeek event: seekTime is missing`, `seekTime is NOT valid` or `rate is missing`. Use these texts to correct the message.
- If the message is good, the sender calls the function that posts `SeekDidComplete` (or `SeekWasCanceled`).

The handler also raises the sender's own seek number. The effect of that on a seek that came from the sender is not known.

## How to read the sender log

```bash
pymobiledevice3 syslog live --udid <device> --label | grep -E 'FigPlayer_AP|itemairplay_|playerairplay_|SeekDidComplete'
```

[tools/ipad_ui.py](../tools/ipad_ui.py) controls the sender for repeatable drags.

## Tried and rejected

- Report only the loaded part as `loadedTimeRanges` (.6): YouTube then waited for a load, and play only showed a spinner. Reverted in .8.
- Report the new position at once (.7): correct and kept, but not sufficient.
