# How an iOS sender handles a seek, and the events that it accepts

Tested on 2026-12-22 with an iPad, the YouTube app and a Mi Box S. The names come from the sender code in macOS 27.3 (`MediaToolbox`, `FigPlayer_AP`). iOS logs the same names.

## Result: the pause after a YouTube drag comes from YouTube

A drag on the progress bar of the iOS YouTube app ends paused **without AirPlay too**. Three drags by finger and three by script gave the same log, with local playback:

| Step | Player log |
|---|---|
| The drag starts | rate 0 |
| The finger leaves | seek |
| The seek is complete | rate 0 again |
| The user presses play | rate 1 |

A double tap (±10 s) does not send rate 0, so playback continues. With AirPlay, the sequence is the same: `/rate 0`, `/scrub`, `/rate 0`. The receiver can do nothing about it.

**Lesson:** test the sender without AirPlay first. Versions .5 to .8 looked for this fault in the receiver.

## How the sender completes a seek

1. The sender sends `/scrub` and keeps the seek as pending.
2. After the reply, it asks for `/playback-info` once, also when it is paused.
3. That answer completes the seek if it has a `position`, and has loaded ranges or `readyToPlay`. The log then shows `pending seek N(N)`. It is the completion, not a fault: the sender does not log `SeekDidComplete` for AirPlay.

So the position must be correct in the first answer after a seek (.7). A paused sender does not ask again.

## Events

The receiver can send `POST /event` on the reverse channel (`/reverse`). UxPlay uses it for `unhandledURLRequest` only (`lib/fcup_request.h`). Patch 0015 adds `itemPlayedToEnd`. Two more events were tested. The iPad accepted both, and neither one made YouTube play:

| `type` | Other keys | Effect in the sender |
|---|---|---|
| `didSeek` | `position` (dictionary: `value`, `timescale`, `epoch`, `flags` = 1), `rate` (number) | Posts `SeekDidComplete` with a seek number of its own, not with the number of the pending seek |
| `playbackLikelyToKeepUp` | `value` (boolean) | Posts `LikelyToKeepUp` or `UnlikelyToKeepUp`, only when the value changes |

Names seen in the code and not tested: `timeJumped`, `rateChanged`, `stallCountChanged` (`value`), `loadedTimeRangesChanged` (`loadedTimeRanges`), `currentItemChanged`, `itemRemoved`, `accessLogChanged`; `category` = `video` with `state` = `playing`, `stopped`, `loading` or `paused`; `action` = `play`, `pause`, `next` or `previous`.

### `itemPlayedToEnd`: the end of a song or video

A position equal to the duration at rate 0 does not tell the sender that the item has ended. Plex on an iPhone then stays on the old song. The event is a flat dictionary:

| Key | Value |
|---|---|
| `type` | `itemPlayedToEnd` |
| `uuid` | The `uuid` of the item from `/play` |

With this event, Plex starts the next song at once, and YouTube shows its end screen. The same data inside `item` or `params` has no effect. The receiver sends the event once for each end, also after a seek back. [tools/check_end_of_item.py](../tools/check_end_of_item.py) checks this without a phone.

## How to read the sender log

The complete log of the iPad loses lines. Let the device filter by process:

```bash
pymobiledevice3 syslog live --udid <device> --label --no-debug --pid <pid of mediaplaybackd> | grep -E 'FigPlayer_AP|FigStreamPlayer'
```

`SetRateWithOptionsAndAnchorTime` and `Set rate` show each play and pause. [tools/ipad_ui.py](../tools/ipad_ui.py) controls the sender for repeatable drags.

## Tried and rejected

- Report only the loaded part as `loadedTimeRanges` (.6): YouTube then waited for a load, and play only showed a spinner. Reverted in .8.
- Send `didSeek`, and `playbackLikelyToKeepUp` false and true around the load: no effect on YouTube. Not in any release.
