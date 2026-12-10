# Mika: Hey Mika + Special Mode implementation plan

Status: Special Mode navigation/dashboard MVP committed on the feature branch. Wake-word service is not implemented or enabled yet.

## Product goals

Mika keeps its current assistant experience as the default. A separate Special Mode is opened only by an explicit command ("Özel Modu aç") or its dedicated UI entry, and closed with "Özel Modu kapat". It must not replace, fork, or silently change the normal assistant.

### 1. Wake word: "Hey Mika"

- Add an explicit user-controlled Wake Word setting (off by default).
- Explain microphone use and show a persistent foreground-service notification while listening.
- Start listening only from a visible user action after RECORD_AUDIO permission is granted; provide a clear stop action.
- Use sherpa-onnx KeywordSpotter 2.0.3 already bundled in app/libs; do not duplicate or upgrade the native runtime without a compatibility check.
- Keep keyword spotting separate from the existing OfflineRecognizer speech-to-text backend.
- Start with the GigaSpeech Zipformer KWS model only as an English-model experiment. Validate Turkish-speaker "Hey Mika" samples, false accepts, misses, battery, and warm-start latency on the target POCO X7 Pro before enabling it as a recommended model.
- Do not claim reliable Turkish recognition until a Turkish-capable model or measured validation exists.
- [x] Add a small monotonic-time cooldown gate and unit tests to prevent duplicate detections from opening multiple sessions.
- On detection, use the gate, release or hand off the KWS microphone cleanly, then invoke the existing default-assistant session through MikaVoiceInteractionService.showSession(). Do not create a parallel chat/voice stack.
- Handle audio focus/recording conflicts, permission revocation, service restart, model load failure, and notification stop actions. If microphone access is unavailable, fail closed and explain why.

### 2. Fast command path

- Preserve the existing CapsuleTalk / AssistantSession path and current action tools.
- Profile the full path (wake detection -> session show -> capture -> STT -> model first token -> tool start -> TTS first audio) before optimizing.
- Give deterministic local actions priority over LLM planning when an existing, permission-safe command handler can satisfy the request.
- Stream progress/first response as soon as available; do not wait for the complete model response before beginning eligible tool work.
- Keep confirmations for destructive, financial, messaging, calling, or privacy-sensitive actions.
- Treat provider limits and network latency as external constraints; never advertise a free model as unlimited or instant.

### 3. Special Mode

- [x] Add a separate workspace route and a dedicated sidebar shortcut.
- [x] Add an initial dashboard that opens existing Teach, Memory, Plans, and speech-model pages.
- [x] Add a lightweight animated deep-space backdrop with slowly drifting nebula gradients and stars.
- [x] Add a Turkish entry greeting using Android system text-to-speech: “Özel Mod'a giriş yapılıyor efendim.” (requires a Turkish system voice installed).
- [x] Add a colored, animated voice orb that pulses while the Special Mode TTS greeting is being spoken; this currently follows utterance activity, not measured audio amplitude.
- [ ] Add voice command entry/exit and persistent section state.
- Separate workspace and state; normal Mika remains the default and is not modified by entering or leaving Special Mode.
- Main areas: Learn (English and other languages), Study/Teach, News Briefing, Future Planner, and saved goals/projects.
- Reuse existing capabilities where appropriate: TeachRuntime/TeachScreen, proactive learning/digest components, memory, task/workflow runtime, voice input/output, and existing chat/project stores.
- Keep a single clear entry/exit path and persist the user's last Special Mode section without changing normal chat state.
- News must be fetched on demand or through an explicitly enabled digest, with source links and timestamps; do not fabricate current events.
- Learning should support short lessons, speaking practice, vocabulary review, progress tracking, and user-selected language/level.
- Planning should turn goals into editable tasks and milestones; actions with external side effects require confirmation.

### 4. Quality and privacy gates

- Main branch remains untouched until a reviewed change is ready.
- Each phase has unit tests and a build check; wake-word work also needs real-device tests.
- Wake-word tests: quiet room, TV/background speech, Turkish and English pronunciations, screen off/on, locked device, app foreground/background, incoming call, another app recording, battery saver, reboot, and permission revocation.
- No hidden recording. A visible notification and one-tap stop control are mandatory while listening.
- If Android/HyperOS prevents background microphone capture, show a truthful limitation rather than bypassing platform protections.

## Delivery sequence

1. Inspect current assistant, voice, teach, proactive-learning, and task architecture (done for this planning pass).
2. Implement the opt-in wake-word lifecycle and KWS engine against the bundled Sherpa 2.0.3 API; add model delivery with integrity checks.
3. Add device-test instrumentation and validate the actual Turkish phrase on target hardware before declaring wake-word support ready.
4. Implement Special Mode shell and navigation, reusing existing learning/teach systems.
5. Add language-learning, sourced news briefing, and goal planner screens incrementally.
6. Profile and optimize the end-to-end fast command path; keep safety confirmations intact.

## Current verified repository facts

- The app already bundles sherpa-onnx 2.0.3 static AAR and has an OfflineRecognizer backend for STT.
- The bundled backend is not a KeywordSpotter implementation; KWS must use the separate KeywordSpotter / OnlineStream API.
- The v2.0.3 Kotlin API exposes KeywordSpotterConfig, createStream, decode, isReady, getResult, and reset.
- The Sherpa GigaSpeech KWS model is English. It is not evidence that Turkish "Hey Mika" works.
- The manifest already declares RECORD_AUDIO and FOREGROUND_SERVICE_MICROPHONE permissions; a dedicated listening service still needs correct service type, lifecycle, notification, and user-start flow.
- Existing TeachScreen/TeachRuntime, proactive learning components, assistant session, and CapsuleTalk provide reusable foundations.

## Acceptance criteria

- "Hey Mika" only claims success after repeatable target-device tests with acceptable false-accept and miss rates.
- Wake detection opens the existing Mika assistant session, not a second assistant UI.
- User can see and stop listening at any time; normal mic/voice input continues to work after wake detection.
- Special Mode can be entered/exited without losing or altering normal Mika conversations.
- Existing tests pass and Codemagic debug APK build succeeds before a release candidate is offered.


## Current implementation checkpoint (2026-12-10)

- The feature branch now contains the first Special Mode UI and navigation integration. Normal Chat remains a separate root route; leaving the workspace returns to Chat or the previous page.
- The Special Mode entrance now has a locally rendered, slowly drifting deep-space/nebula visual, a Turkish TTS greeting, and a colored orb that pulses during the greeting. The orb tracks TTS speaking state (not true waveform/amplitude); the greeting depends on the device having a supported Turkish system voice.
- Added a navigation unit test for entering Special Mode from the drawer and returning.
- The branch-specific debug APK workflow was updated to include this feature branch. The GitHub Actions API currently reports zero workflow runs, so build/test execution is still unverified and may need a manual Actions dispatch.
- Added a standalone wake-word cooldown gate and three unit tests; the test suite has not yet been executed.
- Not yet verified: Gradle compilation, unit tests, APK artifact, wake-word model/audio integration, Turkish detection, voice-command routing, News Briefing, and dedicated language lessons.
- Do not merge until CI passes and the wake-word feature is validated on the target device.
