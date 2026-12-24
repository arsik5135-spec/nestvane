# 2.8.1 release verification

## Confirmed share defect

The published 2.8 IPA on iPhone 14 (iOS 17.3.1) did not show Android's share chooser when Fossify Gallery 1.14.3 shared a 720×1280 H.264 video. Android logged an `ACTION_CHOOSER` start with result code `-91`. The guest root contained the resolver permission XML, but no `IntentResolver.apk`.

Commit `b0ba03f` adds the factory resolver APK to the guest system image. Its reference `.odex` aborted in the translated guest during `ChooserActivity.onCreate`, so the image preparation skips that APK's prebuilt code and runs its bundled `classes.dex`. On the iPhone 14 candidate, the Android chooser showed “Sharing 1 file” with Element, Messaging, and Telegram. Choosing Messaging opened its conversation picker. Screenshots and Android logs are in the ignored `generated/release-2.8-checks/` directory. The confirmed defect is [#10](https://github.com/atomsprout/nestvane/issues/10); historical compatibility reports remain tracked in [#9](https://github.com/atomsprout/nestvane/issues/9).

## Exact IPA

Version 2.8.1, build 56, is committed as `8a26e80`. The unsigned `generated/release/Nestvane-2.8.1.ipa` was packaged from the signed Release build, passed `unzip -tq`, and has SHA-256 `2c8e19a91c0d3130ad4942459030b650ab031ad553686e38efaa44ab69cc3f1d`. It was unpacked, signed with the development identity and installed on the iPhone 14. The exact IPA contains `/system/priv-app/IntentResolver/IntentResolver.apk` and no prebuilt oat for that package; the Android package manager resolves it from the system path. Fossify Gallery was uninstalled after the functional test to restore the same app set as the 2.8 boot baseline.

## Boot performance gate

The exact IPA passed `tools/boot-check.sh 00008110-001650202E81401E --record` on iPhone 14. Starts 2–11 were 10387, 10600, 10505, 7664, 8060, 7771, 7869, 7633, 8017, and 7776 ms. The median was **7943 ms**, 2.31 GB, **+6.6%** against the same-model 7452 ms baseline. All starts reported nominal thermal state. The first three warm starts read roughly 91–94 thousand pages from storage; starts 5–11 read 27–40 thousand and returned to roughly 7.6–8.1 seconds. The rule allows a difference under 10%, so the check passed; because the median was slower, `--record` correctly left the 7452 ms baseline unchanged. Full local log: ignored `generated/release-2.8.1-checks/boot-check.log`.

## Final regression and share check

On the exact IPA, `tools/regress-apps.sh` passed **25/25** foreground checks across Settings and seven apps. Peak iOS physical footprint was 2.96 GB, with 1.36 GB below the limit. The log reported zero Nestvane-ended apps, waiting-thread index errors, fatal signals, exceptions or ANRs. `tools/validate-host.sh` passed on the same source tree. Full logs: ignored `generated/release-2.8.1-checks/regress-apps.log` and `validate-host.log`.

After the performance and app gates, the official F-Droid Gallery 1.14.3 APK installed through the exact IPA (`accepted 1`, result `0`, 1.0 s). With photo and video access but without optional media management access, a long press on a 20-second video in Movies and a tap on Share opened Android's “Sharing 1 file” chooser. Tapping Messaging opened its conversation picker. Android logged `Displayed com.android.intentresolver/.ChooserActivityLauncher ... +373ms`, with no corresponding fatal signal, exception or ANR. Screenshots and the log are in ignored `generated/release-2.8.1-checks/gallery-share.png`, `gallery-target.png`, and `share-log.txt`.

These checks confirm the share defect [#10](https://github.com/atomsprout/nestvane/issues/10) is fixed in the publishable IPA. The unrelated, unrepeatable historical reports in [#9](https://github.com/atomsprout/nestvane/issues/9) remain open for exact reproduction inputs.

## Post-release public-app exploration

With Google services temporarily enabled on the same iPhone 14, Aurora Store 4.8.4 started and anonymous login succeeded. Its Play catalog found HeeSay (`com.blued.international`), but the detail page showed `v(0)` and `0 B`. Install returned “App not supported.” The Android log shows the download worker requesting `vc=0`, the Play purchase endpoint returning HTTP 400, and the delivery endpoint returning HTTP 200 before the worker failed. No HeeSay APK reached Android's package installer, so this does **not** test HeeSay's startup or the historical slow-load report in #9. The version-zero result is specific to the Play/Aurora compatibility response observed on this guest.

As a control, Aurora returned a normal VLC for Android listing: version 3.7.2 (13070209), 101 MB. After starting its installation, Nestvane appeared at the iOS home screen. On relaunch, VLC was absent from `pm list packages`; Aurora continued to show “Installing” with disabled controls for over a minute. The next Android boot log reports the prior package-installer session abandoned. No same-time Nestvane crash report was present in the device's exported crash logs, so the cause of the iOS exit is undetermined. This is an additional installation-flow investigation, not a confirmed media-playback result.

Ignored local evidence is under `generated/release-2.8.1-checks/` (`heesay-install.png`, `heesay-install-boot.txt`, `vlc-listing.png`, `vlc-install.png`, `vlc-repeat-boot.txt`, `vlc-live-syslog.txt`). Google services was returned to **off** and Android restarted; `pm list packages` then found neither Aurora nor VLC. The Pixel 10 Pro was not available through ADB during these checks. The post-release tests did not alter the published 2.8.1 IPA or its release gate.
