# claude-smartwatch

A standalone Wear OS app that talks to Claude from your wrist. Speak or type a
question on the watch, and the answer streams back token by token over the
watch's own Wi-Fi/LTE connection — no companion phone app required.

Built for Wear OS 3 and newer (`minSdk 30`), which covers the Galaxy Watch4 /
Watch4 Classic and everything after it.

## What's here

```
wear/                                  the watch app (single Gradle module)
  src/main/java/.../MainActivity.kt    entry point
  src/main/java/.../ui/                Wear Compose Material 3 screens
  src/main/java/.../chat/              ChatViewModel — streaming state machine
  src/main/java/.../data/              API key storage + Anthropic client
```

- **Input** — `Speak` opens the system dictation activity; `Type` opens the Wear
  text-input activity (keyboard, handwriting, canned replies, dictation).
- **Streaming** — `ClaudeRepository` calls `messages().createStreaming(...)` on
  the official Anthropic Java SDK and emits text deltas as a `Flow<String>`, so
  the reply appears as it is generated instead of after a long blank pause.
- **Models** — Opus 5 (default), Sonnet 5, and Haiku 4.5, switchable in
  Settings. Requests run at `effort = LOW` with `max_tokens = 1024`: the answer
  is being read on a 1.4" screen, and long generations cost battery for text
  nobody scrolls to. The system prompt asks for plain prose — no markdown, since
  none of it renders here.
- **API key** — stored in shared preferences, encrypted with an AES-GCM key held
  in the AndroidKeyStore, so it is not readable from a backup of the app's data
  directory.

## Build

Requires JDK 17+ and an Android SDK with platform 37 and build-tools 37.0.0.
Point Gradle at your SDK by creating `local.properties`:

```properties
sdk.dir=/path/to/Android/sdk
```

Then:

```bash
./gradlew :wear:assembleDebug      # wear/build/outputs/apk/debug/wear-debug.apk
./gradlew :wear:assembleRelease    # R8-minified, unsigned
```

Both configurations build clean against AGP 9.3.2 / Gradle 9.7.1 / compileSdk 37.

## Install on the watch

Enable **Developer options → ADB debugging → Debug over Wi-Fi** on the watch
(Settings → About watch → Software info → tap Build number 7×), then:

```bash
adb connect <watch-ip>:5555
adb -s <watch-ip>:5555 install -r wear/build/outputs/apk/debug/wear-debug.apk
```

## First run

The app opens on Settings until a key is saved. Tap **Add API key** and paste or
dictate an `sk-ant-...` key. Entering a long key on a watch is unpleasant — the
easiest route is to use the watch's keyboard with the key on your phone screen
next to you, or to dictate it in chunks.

Two things worth knowing about putting a key on a wrist:

- Anyone who can unlock the watch can spend against that key. Use a key scoped
  to its own workspace with a spend limit, not your main one.
- Revoking is done in the Anthropic Console; **Forget key** in Settings only
  removes the local copy.

## Known gaps

- **APK size** — ~21 MB release. The Anthropic Java SDK plus Jackson is the bulk
  of it, and `proguard-rules.pro` deliberately keeps all of `com.anthropic.**`
  and Jackson so nothing breaks under reflection. Narrowing those keep rules is
  the lever if size becomes a problem, but it needs on-device testing to confirm
  deserialization still works.
- **No refusal fallback** — `stop_reason: "refusal"` surfaces to the wearer as
  "Claude didn't return an answer." Wiring up server-side fallbacks means moving
  to the beta messages endpoint; worth doing if refusals show up in practice.
- **Conversation history is in-memory** — a new conversation starts whenever the
  process is killed. No persistence, no tiles, no complication yet.
- **Not runtime-tested** — the app compiles and packages, but it has not been
  run on a physical Watch4 Classic or an emulator.
