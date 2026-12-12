# Nexus Virtual Studio — VM engine status

## Implementation now in the build pipeline

The Android build workflow now uses the Android-native QEMU implementation from QubeVM, pinned to upstream revision `2d0251df24877d77c90c0b3508dbb189aa5b4296`.

The native build is configured for:
- Android host ABI: `arm64-v8a`
- Linux guest backend: `aarch64-softmmu`
- QEMU version: `11.1.4`
- Software TCG only: `USE_KVM=false`
- VirGL renderer is compiled into the native build; runtime GPU acceleration remains unverified and depends on Android graphics drivers.
- Venus Vulkan renderer is disabled.

The workflow builds the upstream Android VM application with Nexus branding because QubeVM's engine is an in-process native library with a Java/Kotlin integration layer; it cannot safely be treated as an ordinary standalone executable. The separate Nexus control-centre screen in `app/` is retained as an unintegrated prototype. The installable APK currently uses QubeVM's native Android interface and engine.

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


## Phone-first desktop requirements

The Android host remains the operating system; Linux runs as a guest and Android continues using memory in the background. The interface must remain practical on a small touchscreen:

- Keep primary VM controls large enough for touch and reachable without precision tapping.
- Preserve scrollable, single-column configuration on narrow screens; avoid desktop-only multi-column assumptions.
- Support portrait and landscape orientation without losing VM state.
- Prefer the guest's touch-friendly display/input path; retain on-screen keyboard and virtual mouse controls where available.
- Provide an obvious route back to Android while keeping the guest session state intact when supported.
- Test text scaling, keyboard overlap, touch scrolling, drag/scroll gestures and display rotation on the actual phone.

These are design and test requirements, not claims that all interactions have already been device-verified.

## Next implementation sequence

1. Verify APK identity and native ARM64 QEMU library packaging in CI.
2. Validate QEMU library loading and VM start/stop on the physical Spark 10C.
3. Provision and boot a minimal ARM64 Linux guest with conservative memory.
4. Establish a usable touch-controlled desktop display.
5. Install XFCE and a small set of applications, then measure RAM, responsiveness and thermals before expanding the application set.
