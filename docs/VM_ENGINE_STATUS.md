# Nexus Virtual Studio

Nexus Virtual Studio is an Android-native control application for a planned ARM64 Linux virtual machine. The project targets Android 12 ARM64 devices such as the Tecno Spark 10C.

## Current build status

The current app commit adds a VM control-centre interface, guest disk import into app-private storage, QEMU executable detection, a guarded VM launch path, stop control, and AVNC/VNC connection guidance.

**Important:** this is not yet a working Linux VM release. The Android APK build does not currently contain a verified Android/ARM64 `qemu-system-aarch64` executable or a guest Linux image. The app will explicitly report that missing engine instead of claiming a guest has booted.

## Architecture target

- Android Kotlin host app; normal operation must not require Termux.
- QEMU system emulation for an ARM64 Linux guest.
- KVM only if the device kernel exposes it and the app can use it; otherwise software TCG.
- Guest storage imported or downloaded on demand with integrity checks.
- Local-only VNC display, optionally viewed with AVNC.
- Guest-side `v4l2loopback` virtual camera for Linux applications. This does not imply a system-wide Android camera replacement.

## Device constraints

The initial target has approximately 3.9 GB physical RAM. The first guest should be headless and minimal, with conservative memory allocation. A desktop and media pipeline are later milestones. Performance, thermal behaviour, and Android background-process survival must be measured on the physical phone.

## Verification gates

1. GitHub Actions produces an installable APK.
2. APK launches on Android 12.
3. A real Android-compatible QEMU binary is packaged and starts.
4. A Linux ARM64 guest boots from a verified disk image.
5. VNC desktop works through localhost.
6. Guest virtual camera is loaded and tested by a Linux guest application.

Do not describe a gate as complete without its corresponding test evidence.
