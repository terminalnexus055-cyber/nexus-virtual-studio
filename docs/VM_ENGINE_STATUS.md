# Nexus Virtual Studio — VM engine status

## Implementation now in the build pipeline

The Android build workflow now uses the Android-native QEMU implementation from QubeVM, pinned to upstream revision `2d0251df24877d77c90c0b3508dbb189aa5b4296`.

The native build is configured for:
- Android host ABI: `arm64-v8a`
- Linux guest backend: `aarch64-softmmu`
- QEMU version: `11.1.4`
- Software TCG only: `USE_KVM=false`
- VirGL/Venus disabled to reduce dependencies and avoid GPU acceleration requirements.

The workflow builds the upstream Android VM application with Nexus branding because QubeVM's engine is an in-process native library with a Java/Kotlin integration layer; it cannot safely be treated as an ordinary standalone executable. The previous Nexus control-centre screen is retained in this repository but is not yet connected to that engine.

## What the build does not prove

A green GitHub Actions run proves only that the native libraries and APK compiled. It does not prove that the guest image boots or performs acceptably on the Tecno Spark 10C.

No guest Linux image is bundled into the first APK. The user will need to import or create a compatible ARM64 guest disk from within the VM app. Start with a lightweight headless ARM64 Linux image and conservative memory allocation.

## Test gates

1. Native Android ARM64 QEMU library is present in the APK.
2. APK installs and launches on Android 12.
3. An ARM64 Linux guest boots on the Spark 10C.
4. Guest networking and persistent disk writes work.
5. VNC or the built-in display works.
6. Guest-side virtual camera support is tested separately.

## Upstream and license

The engine is based on [QubeVM](https://github.com/rhn-1k/QubeVM), licensed under GNU GPL-3.0. The workflow uploads the pinned corresponding source and license notices alongside the APK artifact. See `THIRD_PARTY_NOTICES.txt` in the build artifact.
