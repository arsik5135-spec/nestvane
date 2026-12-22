# 2.8.2 release verification

## Change and exact IPA

Version 2.8.2, build 57, contains the `linkat` handling from `f04a8d4` (confirmed mpv black-screen report [#12](https://github.com/atomsprout/nestvane/issues/12)); the version bump is `54123d9`. The guest-data store cannot persist hard links, so arm64 syscall 37 now returns `EOPNOTSUPP` instead of suspending its caller. The specific before/after iPhone reproduction is in [mpv-linkat-investigation.md](mpv-linkat-investigation.md).

The unsigned `generated/release/Nestvane-2.8.2.ipa` was packaged from the signed Release build, passed `unzip -tq`, and is 1,454,628,785 bytes with SHA-256 `92dc1d71e89e2c37a6104db267c5d527f374c4f6ea91878d8888cdb853b5d805`. The exact IPA was unpacked, signed with the existing development identity and installed on iPhone 14 (iOS 17.3.1) for the gates below. `tools/validate-host.sh` passed on the source tree with network access. The sandbox-only attempt failed DNS proxy checks because it had no network access; its kernel ABI and instruction checks passed.

## Boot performance gate

The exact IPA passed `tools/boot-check.sh 00008110-001650202E81401E --record`. The first start was 10,743 ms and excluded by the script. Starts 2–11 were 7453, 8367, 8066, 8127, 7609, 7461, 7920, 7364, 7614 and 7636 ms. Their median was **7625 ms**, 2.33 GB, **+2.3%** versus the same-model **7452 ms** baseline. All starts reported nominal thermal state. The difference is below the required 10% limit, so it passed. The result is slightly slower, so `--record` correctly kept the 7452 ms baseline rather than moving it upward. The temporary mpv app and APK were removed before this run. Full local log: ignored `generated/release-2.8.1-checks/release-2.8.2-boot-check.log`.

## Functional regression on the exact IPA

`tools/regress-apps.sh` passed **25/25** foreground checks across Settings and seven apps. Peak iOS physical footprint was 2.97 GB, 1.36 GB below the limit. Nestvane ended zero apps; waiting-thread index errors, fatal signals, exceptions and ANRs were all zero. Full local log: ignored `generated/release-2.8.1-checks/release-2.8.2-regress-apps.log`.

The same [mpv-android 2026-09-17 arm64 APK](https://github.com/mpv-android/mpv-android/releases/tag/2026-09-17) installed successfully (`pm install -S`, `package:is.xyz.mpv`). The same 512×960 H.264 test video from Movies showed a blue-purple frame about 4 seconds after selection and a red frame about 10 seconds after selection. The Android log showed mpv's GPU renderer and no mpv syscall-37 suspension, fatal exception, fatal signal or ANR. Ignored screenshots and log are `generated/release-2.8.2-checks/mpv-video-4s.png`, `mpv-video-10s.png` and `mpv-boot.txt`. mpv and its staged APK were uninstalled afterward.

This release verifies the concrete #12 video failure. Historical microphone crackle, flashing-line and HeeSay slow-load reports in [#9](https://github.com/atomsprout/nestvane/issues/9) still lack a reproducible current app/content sequence; the separate Aurora/VLC install investigation [#11](https://github.com/atomsprout/nestvane/issues/11) remains open. These are not claimed as fixed by 2.8.2.
