# Open-issue audit after 2.8.8

The published 2.8.8 tag points to `44f4395`; the exact IPA passed the tests in [release-2.8.8-progress.md](release-2.8.8-progress.md). Confirmed graphics defect #15 was closed after publication. Open issues #9 and #11 are not covered by the 2.8.8 fix.

## #9: historical compatibility reports

This is a reproduction tracker for reports made against 1.20, not a confirmed 2.8.8 defect. The concrete black-video, share, and microphone variants discovered since then were tracked separately as #12, #10, and #14 and fixed in published releases. The original flashing-line report still lacks its app, page, orientation and screenshot. The original HeeSay slow-start report lacks an APK/version and steps; the current Play route was blocked before APK transfer by an account/region response. The 2.8.8 25-app pass and Luanti/Minetest graphics fix do not prove these unspecified cases fixed. See [legacy-compatibility-followup-2.8.5.md](legacy-compatibility-followup-2.8.5.md) and issue #9 comments for exact attempts.

## #11: unexplained iOS foreground departure during Aurora install

The original 2.8.1 foreground departure has no same-time iOS process log or crash report. Controlled interrupted-install tests reproduced Aurora's stale installation state and documented recovery, but did not establish the host departure's cause. Two full Aurora → VLC installs on the exact 2.8.7 IPA succeeded with a live iOS log and no host exit; [aurora-vlc-install-2.8.7.md](aurora-vlc-install-2.8.7.md) has the evidence. This remains insufficient to close #11.

I attempted a postrelease 2.8.8 iPhone 14 retest. I saved the app's original `Library/Preferences/com.atomsprout.nestvane.plist` with `GoogleServices=false`, stopped the host, copied back a temporary plist with `GoogleServices=true`, started a full iOS syslog, and launched the exact installed 2.8.8 app with a test hook for Aurora. The preference file read back as `true`, but `pm list packages com.aurora.store org.videolan.vlc` returned no package and the captured app drawer had no Aurora. Thus the copied preference did not enable the optional app set for this run. No Aurora install was attempted, and this is **not** a #11 retest result. I stopped the log, stopped the host, restored the original plist, and verified `GoogleServices=false` on the device. Local artifacts under ignored `generated/issue11-288-*` contain the attempted boot, screenshot, live log and preference copies.

A future #11 closure needs either a reproduced host departure with live iOS and Android logs spanning it, or evidence that the original event was an external foreground transition rather than a Nestvane exit. Repeating a successful install alone cannot establish the original cause.
