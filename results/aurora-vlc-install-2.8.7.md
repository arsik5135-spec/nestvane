# Aurora VLC installation retest on 2.8.7

Device: iPhone 14, iOS 17.3.1. Nestvane: exact published 2.8.7 IPA extraction, re-signed for installation, version 2.8.7 (61). Aurora Store: bundled 4.8.4, anonymous session. Test app: VLC for Android 3.7.2 (13070209), 101 MB. Google services was enabled only for this test.

1. Started a live iOS syslog before opening Aurora. The Nestvane host PID was 2209 throughout the installation runs.
2. Searched VLC in Aurora, downloaded it, and reached Android's **Install this app?** confirmation (`generated/issue11-287/aurora-vlc-progress.png`). Confirmed **Install**. Aurora showed **Uninstall** and **Open**, and the host remained PID 2209 (`aurora-vlc-installed.png`).
3. Uninstalled VLC through Aurora and confirmed the Android uninstall prompt. Aurora returned to **Install**.
4. Repeated the install. The Android confirmation appeared again (`aurora-vlc-reinstall.png`); after confirming, Aurora again showed **Uninstall** and **Open** and the host remained PID 2209 (`aurora-vlc-reinstalled.png`). No stuck **Installing** state or unexpected return to the iOS home screen occurred in either pass.
5. Uninstalled VLC again. Aurora returned to **Install** (`aurora-vlc-final-uninstall.png`). Turned Google services off and restarted Nestvane to apply the original setting.

The ignored live log is `generated/issue11-287/ios-live.log`. It has two Nestvane `Process exited` entries: at 06:20:35 when the host was intentionally restarted to enable Google services, and at 06:30:10 when it was intentionally restarted to disable them. There is no host exit during either installation. This narrows [#11](https://github.com/atomsprout/nestvane/issues/11) but does not establish the cause of the original 2.8.1 spontaneous foreground exit; keep it open until a same-time log from a recurrence is available.
