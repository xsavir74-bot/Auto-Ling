# Auto Ling

Auto Ling is an Android companion app prototype with a purple interface and an activation-screen concept. It does not modify Mobile Legends, matchmaking, game servers, or reveal hidden opponent data.

## Build

Pushes to `main` run the GitHub Actions Android build. The debug APK is uploaded as the `Auto-Ling-debug-apk` workflow artifact.

## Activation

The current prototype provides the activation UI only. A production per-user key system requires a configured backend and must not rely on hardcoded client-side keys.
