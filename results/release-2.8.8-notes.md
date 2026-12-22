Nestvane 2.8.8 fixes missing and displaced text in Luanti 5.18.1 and Minetest 5.9.0 menus on iPhone 14.

On Apple graphics hosts, the GLES translator now flushes after drawing client-array indexed elements. The exact release IPA extraction shows complete menu text and panels in both affected apps, including repeat captures after the menus settle. See [the iPhone 14 verification record](https://github.com/atomsprout/nestvane/blob/v2.8.8/results/release-2.8.8-progress.md) and [issue #15](https://github.com/atomsprout/nestvane/issues/15).

The exact IPA extraction passed the 25-app iPhone 14 regression: 25/25 foreground checks, no fatal signals, exceptions or ANRs. The mandatory 11-start iPhone 14 boot check measured a median of 7,994 ms against the 7,452 ms same-model baseline (+7.3%), within the required 10% limit. The baseline remains at 7,452 ms.

The IPA is unsigned. Sign it with your own Apple developer identity before installing: https://github.com/atomsprout/nestvane/blob/main/docs/installing.md

Historical compatibility reports in #9 and the unexplained iOS foreground departure in #11 remain open because their original exact triggers or cause are unavailable. This release addresses the confirmed graphics defect in #15.
