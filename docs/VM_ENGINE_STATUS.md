# Nexus Virtual Studio — VM engine and Linux desktop status

## Integrated build target

The coordinated build produces both:
1. The Android APK containing the ARM64 QEMU engine.
2. A separate Debian 13 ARM64 guest package containing a QCOW2 disk and a NoCloud cloud-init seed ISO.

The guest disk is based on the official Debian 13 generic ARM64 cloud image. On first boot, cloud-init installs a lean XFCE desktop and LightDM, creates a local `nexus` user and enables automatic local graphical login. Internet access through QEMU user-mode networking is required while packages install. The desktop is provisioned on first boot, not preinstalled in the base image and not bundled into the APK.

## Android engine

- Upstream QubeVM revision: `2d0251df24877d77c90c0b3508dbb189aa5b4296`
- Android host ABI: `arm64-v8a`
- Linux guest backend: `aarch64-softmmu`
- QEMU: `11.1.4`
- Software TCG only; KVM disabled.
- VirGL compiled; runtime acceleration unverified.
- Venus disabled.

## Guest package

The CI artifact `nexus-debian-arm64-xfce-guest` contains:
- `nexus-debian-arm64-xfce.qcow2`: Debian 13 ARM64 guest disk, resized to an expandable 8 GiB virtual capacity.
- `nexus-cloud-init-seed.iso`: first-boot user and XFCE provisioning.
- SHA-256 checksums and setup guide.

The qcow2 disk is sparse and will grow as the guest writes data. The desktop packages download and install during the first guest boot. The image is not claimed to be preboot-tested on Android.

## Initial Spark 10C profile

Use the following conservative starting configuration in the QubeVM interface:
- Architecture: AArch64.
- Machine: `virt`.
- CPU: `cortex-a72`.
- CPU cores: 1.
- RAM: 768 MiB initially.
- Firmware: bundled ARM UEFI.
- Primary disk: supplied QCOW2 as HDA.
- CD-ROM: supplied cloud-init seed ISO.
- Network: User/NAT, compatible e1000 NIC.
- Display: QGE.
- Mouse/input device: `usb-tablet` for touchscreen input.
- Boot: UEFI default.

Do not allocate 2–3 GiB to the guest on the Spark 10C. Android remains active and needs memory too. If first boot cannot complete package installation with 768 MiB, stop and reassess before increasing RAM; available memory and thermal behavior vary by device and workload.

## Touchscreen operation

QGE provides native Android display, soft-keyboard forwarding and touchscreen/trackpad input modes. The guest setup guide selects the USB tablet input device. No physical mouse or keyboard is part of the target design. The exact long-press/right-click and drag behavior still needs physical verification; upstream gestures may expose right-click through the device volume control depending on input mode.

## Acceptance gates

CI can verify that:
1. APK package identity, launcher and ARM64 native QEMU library are present.
2. The Debian disk is valid QCOW2 and reports ARM64 guest architecture.
3. The NoCloud seed ISO contains the intended cloud-init configuration.
4. The APK and guest package are uploaded as separate artifacts.

Physical Spark 10C acceptance still requires:
1. Install and launch the APK.
2. Create the VM using the profile above and boot the Debian disk.
3. Confirm DHCP/internet and cloud-init completion.
4. Confirm LightDM launches XFCE and the `nexus` session appears.
5. Confirm touchscreen tap, drag, keyboard, scrolling and return-to-Android behavior.
6. Measure memory pressure, speed and thermals before increasing desktop applications.

A green CI build is not proof of a successful physical-device Linux boot.

## Scope exclusions

This build does not create a second native Android OS, a host-level virtual camera, or WhatsApp/Telegram/Instagram camera replacement. Those remain separate future work.
