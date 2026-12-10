# Nexus Virtual Studio

A rootless Android virtual media and live-studio project.

## Development roadmap

1. **Control Center** — Android host app and project dashboard.
2. **Media Engine** — local media sources and processing.
3. **Virtual App Environment** — app isolation and compatibility research.
4. **Camera Routing** — per-app camera source integration, subject to Android and app compatibility.
5. **Live Studio** — streaming output and production tools.

## Important technical note

A normal third-party Android app cannot automatically expose a universal system-wide virtual camera to every installed app. Camera routing is a separate compatibility milestone. The first APK will establish the control-center foundation; it will not claim universal camera replacement is already working.

## Build

Android APK builds will be provided through GitHub Actions.