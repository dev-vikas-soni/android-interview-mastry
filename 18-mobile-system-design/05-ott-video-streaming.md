# Design an Android OTT Video Streaming App

## In simple terms

An OTT app plays video over the internet. The app must choose a video quality that fits the current network, keep playback smooth, respond to interruptions, and remember where the viewer stopped.

The difficult part is not only starting a player. It is managing the full playback experience across changing networks, app lifecycle events, device limits, subscriptions, DRM, and downloads.

## 1. Clarify requirements first

Ask what the product needs:

- Live streaming, video on demand, or both?
- HLS, DASH, or both?
- Supported Android versions, TV devices, phones, and tablets?
- Is playback protected by DRM?
- Are offline downloads allowed?
- Can users switch audio tracks, subtitles, speed, and quality?
- Is casting, picture-in-picture, or background audio required?
- Should playback resume across devices?
- What are the expected startup and rebuffering targets?

The answers change the design. A live sports app has different latency needs from a movie app. A children's app may need stricter profile and download controls.

## 2. High-level architecture

~~~text
Browse / Details UI
       |
       v
Playback ViewModel / Controller
       |
       +---- Playback session state
       |
       +---- Playback position and resume service
       |
       v
Media3 ExoPlayer
       |
       +---- Media source / playlist
       +---- Adaptive track selection
       +---- Load control / buffering
       +---- DRM session manager
       +---- Audio and video renderers
       |
       v
Network / CDN / License server

Download manager ---- encrypted/offline media storage
Analytics collector - startup, rebuffer, errors, quality changes
~~~

Keep UI state and playback engine separate. The player should have a clear owner, usually a playback session or service for use cases that must continue outside one screen.

## 3. HLS and DASH

HLS and MPEG-DASH are streaming formats that describe how a video is split into small segments and which quality versions are available.

A playlist or manifest describes available tracks and segment locations. The player downloads segments as playback continues.

- **HLS** uses playlists and is widely supported across devices and platforms.
- **DASH** uses an MPD manifest and supports adaptive streaming with multiple representations.
- Both can offer multiple bitrates, resolutions, audio tracks, and subtitles.

Do not say the app downloads one giant video file before playback. In normal adaptive streaming, it requests segments as needed.

## 4. Adaptive bitrate streaming

A title may be available at several bitrates and resolutions. The player estimates available bandwidth and considers buffer health and device capability when choosing a representation.

For example:

- A weak connection may use a lower bitrate to keep playback moving.
- A stable fast connection may allow a higher resolution.
- If bandwidth drops, the player can switch down rather than repeatedly stalling.

The goal is not always the highest resolution. The goal is the best viewing experience with acceptable startup time and few interruptions.

Trade-offs:

- Aggressive high-quality selection can increase rebuffering.
- Conservative selection may look blurry even when the network could handle more.
- Fast up-switching can cause visible quality changes.
- Large buffers improve resilience but can increase live latency and memory use.

## 5. Player lifecycle and ownership

A common design mistake is creating a new player every time the user rotates the device or navigates between screens.

Define the playback ownership model:

- If playback ends when the screen closes, the screen/session can own the player.
- If playback continues in the background, use a MediaSession and an appropriate service integration.
- Release the player when the owning playback session ends.
- Attach and detach UI surfaces as screens appear and disappear.
- Do not let an Activity or Composable accidentally become the long-term owner of background playback.

For modern Android media apps, evaluate Jetpack Media3 and its ExoPlayer and MediaSession APIs. Follow the current Media3 guidance for service integration and foreground-service requirements for the target Android version.

## 6. Playback state

Represent playback as explicit state rather than several unrelated booleans.

Example state fields:

- Media item ID.
- Current position and duration.
- Whether the player is preparing, buffering, ready, ended, or failed.
- Whether playback is intended to be playing or paused.
- Selected audio and subtitle tracks.
- Current playback speed.
- Whether the item is live and whether seeking is allowed.

Keep player callbacks inside a playback abstraction and expose a stable state stream to the UI. Avoid letting multiple screens call the player directly.

## 7. Resume and watch progress

Save progress periodically and at meaningful lifecycle points, such as pause, item change, and session end.

A robust resume design should:

1. Identify the media item and user/profile.
2. Store the last known position and update time.
3. Avoid writing on every frame or every tiny position tick.
4. Send progress to the backend with a clear conflict rule.
5. Handle playback on multiple devices.
6. Avoid marking a title complete based only on one noisy position update.

The server should define how it resolves concurrent progress updates from multiple devices. The client should not assume its local position is always the latest.

## 8. DRM and content protection

Some services require protected playback. A typical flow is:

1. The app receives playback metadata and a license URL from its backend.
2. The player identifies the protection scheme from the stream.
3. The DRM integration requests a license using the device's supported DRM system.
4. The license server validates entitlement and returns license data.
5. The player uses the license to decrypt and play protected segments.

On Android, Widevine is a common DRM system. Actual support depends on device capability, security level, content policy, and service configuration.

Do not store license keys or bearer tokens in logs. Treat license requests as sensitive, enforce entitlement on the server, and plan for license expiry and renewal.

## 9. Offline downloads

Downloads are more than saving a video file.

Consider:

- Is the content permitted for offline use?
- Does the license allow offline playback, and when does it expire?
- Can the user pause, resume, and delete a download?
- How much storage is available?
- What happens when the account signs out?
- How are partially downloaded segments recovered?
- Can the download continue under current background execution rules?

Use Media3 download support where it fits the product. Persist download metadata and state. Keep downloaded media and DRM license state consistent, and enforce account/profile access when playing offline content.

## 10. Network changes and recovery

Playback must handle transitions such as Wi-Fi to mobile data, airplane mode, a tunnel, or a temporary CDN failure.

- Let the player adapt its selected bitrate as conditions change.
- Distinguish temporary connection errors from permanent manifest, authorization, or content errors.
- Use bounded retry behavior and avoid retry storms.
- Show useful UI when playback cannot recover.
- Preserve the last safe playback position.
- Do not restart the entire title for every segment failure if the player can recover at the segment level.

Measure network type and quality carefully, and follow privacy rules for telemetry.

## 11. Picture-in-picture, audio focus, and interruptions

A production player must handle more than network errors:

- Audio focus loss when another app starts audio.
- Phone calls and other interruptions.
- Bluetooth headset connect/disconnect.
- Headphones unplugged.
- Picture-in-picture entry and exit.
- App background/foreground transitions.
- Rotation and multi-window.
- User pause versus system pause.

Keep the playback state machine clear. For example, losing audio focus may pause playback or lower volume depending on the type of focus change and product behavior.

## 12. Analytics and quality metrics

Measure the experience from the viewer's point of view:

- Time to first frame.
- Rebuffer count and total rebuffer duration.
- Playback failure rate.
- Average and selected bitrate/resolution.
- Playback start success rate.
- Seek response time.
- Download success and failure.
- DRM/license failures.
- Crashes and player error codes.

Break down results by app version, device model, Android version, network type, CDN region, and content type. Avoid collecting unnecessary personal viewing data.

## 13. Testing strategy

- Unit test resume-position rules and playback state transitions.
- Use fake player abstractions to test ViewModel behavior.
- Test network loss and recovery.
- Test manifest and segment failures.
- Test DRM success, expiry, and license errors with approved test content.
- Test downloads across pause, resume, storage pressure, and sign-out.
- Test lifecycle transitions: rotate, background, return, PiP, and process recreation where applicable.
- Run device tests across low-end and high-end hardware.
- Benchmark startup and rebuffering with representative network conditions.

Do not rely only on a happy-path emulator test. Codec, DRM, and hardware behavior vary across real devices.

## 14. Interview trade-offs

**Why adaptive bitrate?** It adjusts video quality to network and buffer conditions, reducing stalls while using available bandwidth.

**Why use a playback service/session?** It gives playback an owner that can outlive one screen and supports system media controls and background behavior.

**Why save progress on the server?** It allows resume across devices. The server must define conflict handling when multiple devices update progress.

**Why not always select the highest bitrate?** It can cause repeated buffering on unstable networks. Smooth playback is usually more important than maximum resolution.

**Why are downloads complicated?** Offline access may require content permission, storage management, resumable work, DRM license handling, expiry, and account rules.

## 15. A clear interview answer

"I would clarify whether this is live or on-demand, which streaming formats and DRM are required, and whether playback must continue in the background. I would use Media3 ExoPlayer for playback and define a playback session as the owner. The player would handle segmented HLS or DASH streams and adaptive bitrate selection. I would expose playback state to the UI, persist resume progress with a server conflict policy, and use Media3 download support for permitted offline content. I would handle audio focus, PiP, network changes, and DRM expiry. I would measure time to first frame, rebuffering, playback failures, and download success, then test on real devices and poor networks."

## References

- [AndroidX Media3 overview](https://developer.android.com/media/media3)
- [ExoPlayer](https://developer.android.com/media/media3/exoplayer)
- [MediaSession](https://developer.android.com/media/media3/session)
- [Media3 download support](https://developer.android.com/media/media3/exoplayer/downloading-media)
- [Android picture-in-picture](https://developer.android.com/develop/ui/views/picture-in-picture)
- [Android audio focus](https://developer.android.com/media/optimize/audio-focus)

## Senior-level OTT streaming answers

### “What is adaptive bitrate streaming optimizing?”
It selects a representation based on estimated bandwidth, buffer health, device capability and playback policy to balance startup time, rebuffering and visual quality. A high average bitrate is not the goal if it increases stalls. Evaluate startup latency, rebuffer ratio, bitrate switches and playback failures.

### “How do you debug playback stalls?”
Correlate player state, buffer duration, segment request latency/errors, CDN/region, selected bitrate, device decoder capability and network changes. Separate manifest/license failures from media segment delivery and decoder/rendering issues. Reproduce with controlled bandwidth and packet loss.

### “What does offline download require?”
Durable download state, storage budgeting, encryption/DRM policy, license expiry, resumable segments, account/device authorization and cleanup. A downloaded file is not automatically playable offline if its license or metadata is unavailable.

## 12. Playback architecture interview drills

### “Should the Activity own the player?”
Usually not when playback must survive configuration changes, navigation or continue in the background. Define a playback/session owner with an explicit lifecycle, often coordinated through MediaSession and a service for background playback. The UI binds to player/session state and releases its view/controller resources independently. The exact owner depends on product requirements; do not keep a player alive after the user-visible session has ended.

### “Why isn't buffering duration enough to diagnose rebuffering?”
A buffer can be depleted because of segment download latency, CDN errors, throughput estimation, decoder/rendering stalls, DRM/license work or app scheduling. Correlate player analytics with segment requests, selected representation, buffer health, decoder state and network changes. Distinguish a network stall from a renderer stall before tuning ABR.
