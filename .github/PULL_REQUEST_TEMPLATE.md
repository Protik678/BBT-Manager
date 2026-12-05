## Summary

<!-- Describe the problem solved or capability added and link any related issue(s). -->

## Scope of Changes

- [ ] Manager App (`:manager`)
- [ ] Privileged Server / Native Starter (`:server`)
- [ ] ADB Client / Wireless Pairing (`:adb`)
- [ ] Plugin Igniter (`:reignite`)
- [ ] Documentation / Website (`website/`, `docs/`)
- [ ] Build / CI Configuration

## Verification Checklist

- [ ] `./gradlew :manager:testDebugUnitTest --no-daemon` passes locally
- [ ] `./gradlew :manager:assembleDebug --no-daemon` builds cleanly
- [ ] Privilege boundaries respected (Shell `uid 2000` vs Root separated; no unverified binder trust)
- [ ] No keystores, tokens, `local.properties`, or APK binaries committed
- [ ] Third-party attributions in `NOTICE` remain intact if derived code or binaries changed
