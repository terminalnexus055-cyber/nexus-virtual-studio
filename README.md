# Nexus Virtual Studio

Nexus Virtual Studio runs an ARM64 Linux virtual machine locally on Android phones.

## Android VM engine

The Android VM engine is based on [QubeVM](https://github.com/rhn-1k/QubeVM), pinned to revision `2d0251df24877d77c90c0b3508dbb189aa5b4296`.

- Host ABI: `arm64-v8a`
- Guest backend: `aarch64-softmmu`
- QEMU: `11.1.4`
- Accelerator: software TCG (`USE_KVM=false`)
- VirGL is compiled, but runtime GPU acceleration is not yet device-verified.
- Venus Vulkan is disabled.
- Android 11+; first physical target is Tecno Spark 10C / Android 12.

## Linux desktop guest

The same GitHub Actions build now creates a separate **Debian 13 ARM64** guest package:

- Expandable 8 GiB QCOW2 virtual disk (sparse; actual download/storage use is lower initially).
- NoCloud cloud-init seed ISO.
- Creates a local `nexus` desktop user with automatic local graphical login.
- Installs a lean XFCE desktop, LightDM, Xorg, Thunar, XFCE Terminal and basic utilities on first boot.
- Requires QEMU user-mode networking and internet access during first boot.
- The desktop is provisioned inside the guest; it is not bundled into the Android APK.

Download the `nexus-debian-arm64-xfce-guest` artifact from the same Actions run as the APK. Extract the files on Android and follow [the guest setup guide](guest-image/README.md).

## Phone-only input

Use QubeVM's built-in QGE display, Android soft keyboard and touchscreen input. The guest profile uses the USB tablet input device; no physical mouse, keyboard, root access or external accessories are required. Tap, drag and trackpad-style controls are available through QGE. Long-press/right-click behavior and gestures must still be confirmed on the physical Spark 10C.

## Performance and safety

The Spark 10C has about 3.9 GiB physical RAM, shared with Android. Start with 768 MiB guest RAM and one emulated CPU core; close memory-heavy Android apps before booting. Software TCG can be slow and may heat the phone. Stop the VM if the phone becomes unusually hot or Android starts killing apps. The 768 MiB setting is a conservative starting point, not a measured performance guarantee.

## What CI proves

CI checks the APK package, launcher and ARM64 QEMU library, and validates the guest image format, architecture metadata and cloud-init seed. It does **not** prove that the VM has booted on your phone or that XFCE installation and touchscreen input work on the Spark 10C. Those are the physical-device acceptance tests.

## Scope

This is a Linux guest VM, not a second native Android installation and not a system-wide Android virtual camera. Guest-side camera work is a separate later project.

## Licensing

The Android VM engine is based on GPL-3.0 QubeVM/QEMU components. The build publishes the corresponding source and notices. Debian guest images and installed packages retain their respective Debian licenses.
