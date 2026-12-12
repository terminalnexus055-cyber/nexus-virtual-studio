# Nexus Virtual Studio

Nexus Virtual Studio is an Android application project for running an ARM64 Linux virtual machine locally on Android phones.

## VM engine

The Android VM engine is based on [QubeVM](https://github.com/rhn-1k/QubeVM), which packages QEMU as native Android libraries. The build pins upstream revision `2d0251df24877d77c90c0b3508dbb189aa5b4296` and builds only the ARM64 host + ARM64 guest backend to keep the first APK smaller.

- Host ABI: `arm64-v8a`
- Guest backend: `aarch64-softmmu`
- QEMU: `11.1.4`
- Accelerator: software TCG only (`USE_KVM=false`)
- VirGL renderer: enabled in the native build configuration; actual GPU acceleration depends on Android driver support and has not been device-tested.
- Venus Vulkan renderer: disabled.
- Android minimum: 11 (the initial test target is Android 12)

The first build uses the upstream QubeVM VM interface under Nexus branding. The existing Nexus control-centre screen is not yet wired into the QubeVM engine; that integration is a later app-layer task.

## Device test

Initial target: Tecno Spark 10C, Android 12, ARM64, about 3.9 GB RAM. Start with a small ARM64 guest and low memory allocation. Performance and heat must be measured on the physical phone; software emulation may be slow.

## Camera scope

A Linux guest can potentially use guest-side `v4l2loopback` after the guest kernel and media pipeline are configured. This does **not** create a universal Android host camera or automatically replace the camera in WhatsApp, Telegram, or Instagram.

## Build and licensing

GitHub Actions builds the Android-native QEMU engine and APK. It also publishes the exact upstream source snapshot and third-party notices with the APK artifact. The QubeVM-derived engine is GPL-3.0; see its license and the corresponding-source artifact.

Do not treat a successful APK build as proof that a Linux guest has booted. Physical-device boot testing is still required.
