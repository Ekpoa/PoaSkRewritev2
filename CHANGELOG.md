# Changelog

## 4.16.18

- Fix the duplicated packet-injector declaration and cross-version map access in the 26.2 branch.
- Make 26.2 injector removal safe before first injection and after repeated cleanup.
- Register chunk event values once during class initialization; remove unreachable registration calls.
- Restore active item cooldowns, mount/passenger links, and nearby player-held leashes after player refresh on 1.21.11, 26.1.2, 26.2, and 26.3. Resynchronize 26.3 post-effects after refresh.
- Preserve existing 26.3 post-effects. Track only effects added by this addon and remove those on vision reset, disconnect, or plugin disable.
- Leave the 1.21.9 module unchanged.

Validation: source parsing, checks for duplicate local declarations and unreachable statements, routing and build-file consistency, and checks against the saved official Paper source and Minecraft 26.3 class signatures. No compilation or live-server test was performed.

## 4.16.17

- Add a dedicated Paper 26.3 module and route all versioned features, packet listeners, Skript events, and event values to it.
- Port entity movement to `PositionPath` and `VecDelta`, use the new hand-swing packet, and handle record-based particles/chunks and optional unsigned chat content.
- Update 26.3 item conversion and palette construction for the current Paper/Minecraft implementation. Keep the verified entity metadata layout and avoid duplicate values for a metadata index.
- Route fake scale through the correct version implementation and select the appropriate attribute name.
- Accept every registered chunk-data event in the fake-block effect; register its event values and remove its accidental chat broadcast.
- Correct the legacy metadata routes for 26.1.2 and 26.2, and fix the gravity inversion in maintained implementations.
- Restore vision and player refresh for 1.21.11, 26.1.2, and 26.2. Use Paper's post-effects API for 26.3 vision.
- Preserve modern debug-marker text, colour, alpha, and duration using temporary client-only displays.
- Correct particle Z coordinates/offsets, packet angle conversion, duplicate inbound forwarding on exceptions, and unresolved cancelled write promises in maintained implementations.
- Preserve existing entity flags when applying per-viewer glow in the 26.3 packet handler.
- Reject unsupported versions early and clean up injected handlers, guardian beams, and debug markers on disable. Avoid calling TAB when it is absent.
- Fix the 1.20.4 system-chat event class and the metadata section expression's declared return type.
- Remove the unused duplicate `poa.util.Messages` class from the 1.20.4 module so shading retains the shared converter.
- Remove duplicate compiler-plugin configuration, correct language levels and per-version Paper API dependencies, update Shade to 3.6.2, and mark the final artifact as Mojang-mapped.
- Leave the 1.21.9 module unchanged.

Validation: Java syntax parsing, Maven/XML consistency, routing coverage, source comparisons, and static checks against official 26.3 class signatures. No compilation or live-server test was performed.
