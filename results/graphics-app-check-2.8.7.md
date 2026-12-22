# Additional graphics app check on 2.8.7

Device: iPhone 14, iOS 17.3.1. Nestvane: exact published 2.8.7 IPA extraction, re-signed for installation, version 2.8.7 (61). Google services off. These checks broaden current app coverage but do not reproduce the historical green/blue-line report in #9, whose app, page, and screenshot remain unknown.

## Unciv

Input: existing `generated/apks-games/com.unciv.app_1288.apk`, package `com.unciv.app`, version 5.0.3 (1288), SHA-256 `6424b4ccae496e34500c344fd377d0f724fe1a3e3be6deea4d87c876dcbbfb88`.

Nestvane's APK inbox reported `accepted 1`, install result `0`, in 0.6 seconds (`generated/issue9-287/apk-result2.txt`). Unciv started at its menu, Quickstart opened the Austria game map, and a map drag moved the rendered terrain. Screenshots are `generated/issue9-287/unciv-after-install.png`, `unciv-map.png`, and `unciv-map-drag.png`. The host stayed running. No green/blue line was visible in these captured views; a short screen check cannot rule out an intermittent artifact elsewhere.

## Luanti

Input: existing `generated/apks-luanti/net.minetest.minetest_5180001.apk`, package `net.minetest.minetest`, version 5.18.1 (5180001), SHA-256 `6244e68e0d40caec7864b852aea1a15b8b43d650a6ea21d2e76b925b4d89dfac`.

Nestvane's APK inbox reported `accepted 1`, install result `0`, in 0.9 seconds (`generated/issue9-287/luanti-apk-result.txt`). Luanti reached its first-run menu, but title and body text had missing or displaced glyphs. The artifact remained after 10 seconds and again after restarting Nestvane and relaunching Luanti; see [screenshot](luanti-text-2.8.7.png). The host stayed running. No green/blue line was visible.

Android logcat from the relaunch (`generated/issue9-287/luanti-logcat.txt`) records two GFXSTREAM `GL error 0x502` messages in `GL2Encoder.cpp(5406)` while Luanti was starting, with a condition checking texture format suitability for mipmaps. This is correlated with the visual defect, not yet a proven cause. [Luanti upstream #15447](https://github.com/luanti-org/luanti/issues/15447) describes a similar missing-text problem on some Android devices, so attribution to Nestvane also remains open. The next investigation should identify Luanti's texture format and GL call, then compare the same APK on a reference Android graphics stack before changing Nestvane's renderer.

After the checks, both temporary guest apps were uninstalled. A `pm list packages` query for both package IDs returned no entries (`generated/issue9-287/shell-after-uninstall.txt`). The two APK copies in Nestvane's iOS Documents folder were removed; CoreDevice could no longer retrieve either path.
