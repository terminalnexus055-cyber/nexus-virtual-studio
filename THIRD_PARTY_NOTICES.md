# Third-party notices

The Android VM implementation in Nexus Virtual Studio is based on **QubeVM** by rhn-1k.

- Upstream repository: https://github.com/rhn-1k/QubeVM
- Pinned revision: `2d0251df24877d77c90c0b3508dbb189aa5b4296`
- License: GNU General Public License version 3.0 (GPL-3.0)
- The upstream project incorporates QEMU and additional separately licensed components. Their notices and source files are retained in the corresponding-source archive produced by the build workflow.

The build workflow publishes a corresponding source archive and the upstream COPYING license file alongside the APK. The native QEMU engine is compiled specifically for Android ARM64 and the ARM64 system-emulation guest target.
