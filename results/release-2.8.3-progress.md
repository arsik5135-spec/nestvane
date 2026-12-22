# 2.8.3 release verification

Status: **candidate under test; not published**.

The candidate contains the VLC FUSE, `readv`, and timer fixes on `codex/vlc-fuse-ioctl`, plus static Fontconfig instances for VLC's native text renderer. The normal-mode iPhone 14 trial displayed a colored frame from the 20-second 512×960 H.264 test video. Details and the all-log diagnostic crash are in [vlc-fuse-ioctl-investigation.md](vlc-fuse-ioctl-investigation.md). Host validation passed before this version bump. Release requires repeat app checks, the exact signed IPA test, and the mandatory 11-start iPhone 14 boot comparison against 7452 ms.
