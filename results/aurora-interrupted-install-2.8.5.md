# Aurora interrupted-install recovery on 2.8.5

Device: iPhone 14, iOS 17.3.1, exact published Nestvane 2.8.5 IPA. Aurora Store 4.8.4 was signed in anonymously. VLC for Android 3.7.2 (`13070209`, 101 MB) was the test app. Screenshots and boot logs below are in ignored `generated/release-2.8.2-checks/`.

Two controlled interruption points distinguish a committed install from an abandoned session:

1. I tapped **Install** in Android's **Install this app?** dialog, then sent `SIGKILL` to the Nestvane host PID. After relaunch, VLC was on the Android desktop and Aurora displayed **Uninstall / Open** (`interruption-aurora-listing.png`). Installation committed before the host stopped. This did not reproduce the issue.
2. I uninstalled VLC, started a new Aurora install, and sent `SIGKILL` while **Install this app?** was still open (`interruption-pending-confirm2.png`). The next boot log records `PackageInstallerSession: Session [1162429586] was destroyed because of [Session was abandoned]` (`interruption-pending-boot.txt`). VLC was absent from the desktop. Aurora's detail page remained at **Installing**, with Cancel and Open disabled (`interruption-pending-listing.png`), matching #11's stale-state symptom.

Aurora's **Downloads** page contained one VLC job marked **Installing** (`interruption-downloads.png`). Its overflow menu offered **Force clear all** (`interruption-download-menu.png`). Selecting that command emptied Downloads (`interruption-force-clear.png`) and restored the VLC detail page's **Install** button (`interruption-listing-after-clear.png`). A retry opened Android's install confirmation and completed; Aurora then displayed **Uninstall / Open** (`interruption-retry-installed.png`). I uninstalled VLC and restored Google services to off before restarting Android.

This proves that an interrupted, unconfirmed Android package session can leave Aurora 4.8.4 with stale state, and that Aurora's own Force clear action recovers it without clearing all Aurora app data. The original 2.8.1 iOS foreground exit remains unexplained because no same-time crash report exists. The controlled `SIGKILL` reproduces the downstream session state, not that exit's cause. User-facing recovery steps are in [using.md](../docs/using.md) and [zh-CN/using.md](../docs/zh-CN/using.md).

## Original iOS event evidence boundary

I rechecked the preserved 2.8.1 artifacts. The first Aurora install screenshot is dated **2026-12-21 19:44:12**, and the post-exit relaunch screenshot is **19:44:59**. The available `generated/release-2.8.1-checks/vlc-live-syslog.txt` starts at **19:46:24**, after that first return to the iOS home screen. Its later 19:49:07 `runningboardd` message, “Terminating existing process instance prior to launch of new instance,” refers to a subsequent explicit relaunch of PID 1674; it is not evidence of the original exit. The iPhone 14 crash-report directory currently lists no Nestvane crash or Jetsam report dated December 21. Thus the original termination cause cannot be recovered from these artifacts. The issue remains open for a same-time capture if it recurs.

## Upstream version check

The bundled Aurora Store is 4.8.4 (`tools/add-store-apps.sh`). [Aurora's release notes](https://gitlab.com/AuroraOSS/AuroraStore/-/releases) describe download and install changes in 4.8.5 and Play details and update fixes in 4.8.6. They do not claim to fix an iOS host exit or to restore an abandoned Android package session automatically. Aurora's [troubleshooting guide](https://auroraoss.gitbook.io/wiki/troubleshooting-and-faqs/troubleshooting) also recommends **Force clear all** for stuck downloads. An Aurora upgrade remains a separate compatibility change requiring device regression and the release boot gate; it is not evidence that #11's unexplained host exit is fixed.
