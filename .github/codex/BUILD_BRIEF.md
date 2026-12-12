# Nexus Virtual Studio — Full Virtual Machine Build Brief

## Mission
Transform the existing Android app into a native Android ARM64 virtual-machine manager for the Tecno Spark 10C (Android 12, ARM64, Unisoc T606, approximately 3.9 GB RAM). The product must operate without Termux for normal users.

## First requirement: inspect before changing
Inspect the entire repository, existing build workflow, app architecture, Android manifest, and current screens. Preserve working workspace/media features unless they conflict with the VM architecture. Do not assume missing files or APIs. Produce a concise implementation plan and then execute the highest-value complete vertical slice.

## Product architecture
- Native Android Kotlin application and UI.
- QEMU ARM64 engine packaged as Android-compatible native binaries/libraries (not a Termux dependency).
- VM lifecycle manager: create, configure, start, stop, restart, pause/resume only if supported.
- Guest image/storage manager with user-visible disk usage and safe deletion.
- Lightweight ARM64 Linux guest provisioning. Prefer a documented minimal distribution/rootfs suitable for QEMU user/system emulation; clearly distinguish a rootfs/container from a full system VM.
- CPU/RAM/disk settings with conservative defaults suitable for a 3.9 GB device.
- Local graphical display via an embedded VNC viewer if feasible; otherwise provide reliable AVNC connection instructions and local-only VNC binding.
- Host/guest file exchange with explicit Android Storage Access Framework permissions.
- Diagnostics screen showing QEMU version, selected accelerator, guest state, memory/disk allocation, logs and actionable errors.
- Media subsystem milestone: prove a Linux guest virtual camera using v4l2loopback and a test media source inside Linux. Do not claim that this camera appears to Android host apps; guest camera availability is distinct from system-wide Android camera replacement.

## Engineering requirements
1. Verify QEMU's Android ARM64 build/distribution and licensing. Build or fetch reproducible, pinned artifacts; do not download unverified binaries at runtime.
2. Detect KVM availability and permissions at runtime. Use KVM only when demonstrably available; otherwise use multi-threaded TCG where supported. Never claim hardware acceleration without a runtime check.
3. Avoid unsupported assumptions about /dev/kvm, Android SELinux, background execution, or privileged access. No root requirement unless explicitly documented as an optional path.
4. Account for Android 12 compatibility, foreground-service requirements, process death, thermal throttling, battery use, and the device's limited RAM.
5. Do not bundle a large guest image inside the APK. Download or import it on demand with checksum verification and resumable downloads.
6. Keep VNC bound to localhost; do not expose an unauthenticated VNC server to the network.
7. Add automated tests for configuration validation, VM state transitions, file management and error handling.
8. Add a clear capability matrix: implemented, tested on emulator, tested on physical device, not supported.
9. Build debug APK in GitHub Actions and upload it as an artifact. Preserve the existing release flow.
10. Never report a feature as working merely because the APK compiles. Provide separate evidence for build success, QEMU launch, Linux boot, desktop display, and guest virtual-camera operation.

## Acceptance milestones
A. APK builds reproducibly.
B. App launches and existing workspace/media features remain usable.
C. App can provision and start a lightweight ARM64 Linux guest without Termux.
D. Guest console is usable and lifecycle controls work.
E. Linux desktop can be viewed and controlled through embedded VNC or documented AVNC integration.
F. Guest can expose a v4l2loopback camera to Linux guest applications using a test source.
G. Physical Spark 10C testing report documents performance, RAM, thermals, and limitations.

## Device constraints
Primary target: Tecno Spark 10C / TECNO KI5k, Android 12, ARM64, Unisoc T606, about 3.9 GB RAM, approximately 41 GB currently free storage. Design for constrained memory. Start with a minimal headless guest before attempting a desktop.

## Delivery
Commit working code in small coherent changes, keep the main branch buildable, and attach the APK plus a truthful test report. If a required credential, API, binary distribution, kernel feature, or hardware capability is unavailable, stop and report the exact blocker rather than fabricating success.
