# Legacy compatibility follow-up after 2.8.5

Issue #9 collects reports originally made against 1.20, without exact reproducing app versions, files, or steps. The confirmed video and share cases found during the 2.8 series were split into #10 and #12 and fixed. The 2.8.5 release gate and Aurora/VLC retest are recorded separately in [release-2.8.5-progress.md](release-2.8.5-progress.md) and [release-2.8.5-postrelease.md](release-2.8.5-postrelease.md).

## HeeSay source check

The [developer's help page](https://www.heesay.com/intl/help.html) directs Android users to [Google Play](https://play.google.com/store/apps/details?id=com.blued.international) and does not provide a standalone APK. On the 2.8.1 iPhone 14 test, Aurora Store 4.8.4 found `com.blued.international`, but returned version `0`, size `0 B`, and “App not supported”; the Play purchase request returned HTTP 400. No HeeSay binary was installed in that run. Third-party mirrors list newer multi-APK bundles, including [APKMirror's 5.14.9 variants](https://www.apkmirror.com/apk/irainbow/heesay-lgbtq-community/heesay-lgbtq-community-5-14-9-release/), but a different version and delivery format would not identify the old slow-start report. A reproducible check needs the reported APK/version or a Play-compatible current install, plus exact startup steps and diagnostics. This remains **blocked by missing reproducer**, not a confirmed current Nestvane defect.

## Other historical reports

- Microphone crackle: the prior 48 kHz, 96,000-frame loopback capture was too quiet to judge sound quality. A sound-quality claim needs an audible controlled recording and its source, output route, and repeated result. No current crackle has been confirmed.
- Green/blue lines: no specific app, page, orientation, or screenshot accompanies the original report. The published 2.8.5 app regression had no reported line artifact, but it is not a reproduction of that old symptom.
- APK “Preparing app”, share crash, and black video: the concrete Files APK install, Fossify Gallery share, Gallery H.264 playback, and mpv H.264 playback paths were tested in the 2.8 series; the confirmed defects were corrected in #10 and #12 and their release records. Other unspecified variants remain unverified.

Next action for #9 is to test an exact named input as soon as one is available, then file a separate issue only for a reproduced current defect. Do not label the missing-input reports fixed merely because adjacent paths pass.
