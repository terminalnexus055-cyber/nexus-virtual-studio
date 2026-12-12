# Nexus Debian ARM64 + XFCE guest

This package is separate from the Android APK.

## Files
- `nexus-debian-arm64-xfce.qcow2` — Debian 13 ARM64 virtual disk, expandable to 8 GiB.
- `nexus-cloud-init-seed.iso` — first-boot configuration. It creates the local `nexus` user and installs XFCE automatically.
- `SHA256SUMS.txt` — integrity checksums.

The base disk is an official Debian cloud image verified against Debian's published SHA-512 list. XFCE is installed during the first boot, so the first start needs internet access and can take a while. Keep the phone charging and do not force-stop the app while provisioning is in progress.

## Create the VM in Nexus Virtual Studio

1. Extract both image files using the Android Files app. Keep them together in a folder you can find again.
2. Open Nexus Virtual Studio and create a new machine named `Nexus Linux`.
3. Choose ARM64/AArch64 architecture.
4. Board: `virt`; CPU: `cortex-a72`; cores: `1`; RAM: start at `768 MiB`.
5. Firmware: ARM UEFI (the app's bundled default).
6. Add `nexus-debian-arm64-xfce.qcow2` as the first hard disk (HDA).
7. Add `nexus-cloud-init-seed.iso` as the CD-ROM.
8. Network: User/NAT; use the compatible `e1000` network card.
9. Use the QGE display interface. Set the mouse/input device to `usb-tablet` so the phone touchscreen is sent to the guest. Enable the Android soft keyboard in the QGE toolbar when typing.
10. Save the machine and press Start.

## First boot

Debian cloud-init detects the seed ISO, expands the root filesystem, creates the `nexus` user and installs a minimal XFCE desktop plus LightDM. It requires internet through QEMU User/NAT. The first boot may show text output and remain busy while packages download and install. Allow it to finish. The desktop user is automatically logged in locally; no password is set for the guest account. SSH password login is disabled.

After XFCE appears, eject the seed ISO from the removable-drive toolbar if desired. Keep the QCOW2 file: it contains the persistent Linux system and all future changes.

## Touch-only controls

- Tap: click.
- Tap-and-hold / drag: use QGE's touchscreen input mode; exact long-press behavior can vary and must be tested on the phone.
- Android soft keyboard: use the keyboard icon in the QGE toolbar.
- QGE also provides trackpad mode if a guest application expects a pointer. No physical mouse or keyboard is required.

## Spark 10C resource caution

Start with 768 MiB guest RAM and one emulated CPU. Android still consumes memory while the guest runs, and this QEMU build uses software TCG rather than KVM. The desktop may be slow. If Android becomes unstable, stop the VM; do not immediately raise guest RAM. The phone's available memory and thermal behavior must be measured on the actual device.

## Verification status

CI validates the download checksum, QCOW2 structure, disk resize, seed ISO creation and contents. CI cannot prove the guest has booted or XFCE has completed installation on a physical Android phone. That final acceptance test remains necessary.
