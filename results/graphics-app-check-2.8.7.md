# Additional graphics app check on 2.8.7

Device: iPhone 14, iOS 17.3.1. Nestvane: exact published 2.8.7 IPA extraction, re-signed for installation, version 2.8.7 (61). Google services off. These checks broaden current app coverage but do not reproduce the historical green/blue-line report in #9, whose app, page, and screenshot remain unknown.

## Unciv

Input: existing `generated/apks-games/com.unciv.app_1288.apk`, package `com.unciv.app`, version 5.0.3 (1288), SHA-256 `6424b4ccae496e34500c344fd377d0f724fe1a3e3be6deea4d87c876dcbbfb88`.

Nestvane's APK inbox reported `accepted 1`, install result `0`, in 0.6 seconds (`generated/issue9-287/apk-result2.txt`). Unciv started at its menu, Quickstart opened the Austria game map, and a map drag moved the rendered terrain. Screenshots are `generated/issue9-287/unciv-after-install.png`, `unciv-map.png`, and `unciv-map-drag.png`. The host stayed running. No green/blue line was visible in these captured views; a short screen check cannot rule out an intermittent artifact elsewhere.

## Luanti

Input: existing `generated/apks-luanti/net.minetest.minetest_5180001.apk`, package `net.minetest.minetest`, version 5.18.1 (5180001), SHA-256 `6244e68e0d40caec7864b852aea1a15b8b43d650a6ea21d2e76b925b4d89dfac`.

Nestvane's APK inbox reported `accepted 1`, install result `0`, in 0.9 seconds (`generated/issue9-287/luanti-apk-result.txt`). Luanti reached its first-run menu, but title and body text had missing or displaced glyphs. The artifact remained after 10 seconds and again after restarting Nestvane and relaunching Luanti; see [screenshot](luanti-text-2.8.7.png). The host stayed running. No green/blue line was visible.

Android logcat from the relaunch (`generated/issue9-287/luanti-logcat.txt`) records two GFXSTREAM `GL error 0x502` messages in `GL2Encoder.cpp(5406)` while Luanti was starting. A reference Android 37 emulator with the **same APK**, display size `1064×578`, and density `213` renders [complete menu text](luanti-reference-android37.png), yet its logcat has the same mipmap-validation error (`generated/issue9-287/luanti-reference-logcat.txt`). That error does **not** explain this visual difference. [Luanti upstream #15447](https://github.com/luanti-org/luanti/issues/15447) describes similar missing text on some Android devices, but this matched emulator comparison supports investigating Nestvane's graphics environment.

The reference emulator used gfxstream with software rendering. Its deprecated macOS host-GPU mode instead produced [black glyph blocks](luanti-reference-hostgpu.png) and printed BGRA `glTexImage2D` errors. That is an auxiliary graphics-backend observation; its symptom is different from Nestvane's partial missing text. On iPhone 14, `NESTVANE_DISPLAY_READBACK=1` still showed missing text (`generated/issue9-287/luanti-readback.png`), locating the defect before final iOS display-surface presentation. Three diagnostic host-gfxstream changes were tried only in ignored build outputs: map BGRA internal format to sized RGBA8, map it to unsized RGBA, and convert BGRA bytes to RGBA for full and partial texture uploads. They produced black or missing glyphs, or left the defect, so none is a candidate fix. A controlled trace of the GL texture, draw, and blend state is needed before changing the renderer.

A final unmodified 2.8.7 iPhone launch captured the host console (`generated/issue9-287/ios-app-console.log`). It reports OpenGL ES 3.0 through ANGLE Metal on the Apple A15 GPU and advertises `GL_EXT_texture_format_BGRA8888` and `GL_APPLE_texture_format_BGRA8888`. No `glTexImage2D` failure was emitted to that captured console during Luanti startup. The macOS host-GPU BGRA error therefore cannot be treated as the iPhone cause. Luanti and its APK were removed again after this trace (`generated/issue9-287/shell-console-uninstall.txt`).

After the checks, both temporary guest apps were uninstalled. A `pm list packages` query for both package IDs returned no entries (`generated/issue9-287/shell-after-uninstall.txt`); the final Luanti retest was followed by another empty package query (`shell-final-uninstall.txt`). The two APK copies in Nestvane's iOS Documents folder were removed. The exact previously verified 2.8.7 extraction was reinstalled after the diagnostic builds and launched successfully (host PID 2256). The temporary reference emulator was stopped and removed.

## Display completion follow-up

The unmodified published build was relaunched on iPhone 14 with `NESTVANE_DISPLAY_FINISH=1`, which calls `glFinish` after copying each display surface. Its [screen capture](luanti-display-finish-2.8.7.png) still has the same missing words and displaced glyphs. Waiting for the GPU at that point does not resolve the defect; the synchronized path is not a candidate default.

The Luanti package was uninstalled again; `pm list packages net.minetest.minetest` returned no entry (`generated/issue15-candidate/shell-finish-uninstall.txt`). Its APK copy was removed from the iOS Documents folder.

## Texture sub-upload diagnostic

An isolated iPhone build inserted a `glGetError` check immediately after the host GLES translator's `glTexSubImage2D` dispatch, preserving any error for guest `glGetError` and logging its call parameters. Luanti reached the same [partially missing menu](luanti-texsub-diagnostic.png), but the captured [host console](luanti-texsub-diagnostic.log) has no `nestvane-diagnostic glTexSubImage2D error` line. The diagnostic marker was confirmed present in the installed framework binary. This narrows the investigation: the observed fault is not accompanied by an error from those texture sub-upload calls. It does not prove the uploaded pixel content is correct. The instrumentation was removed from the local gfxstream source and rebuilt, and the exact previously verified 2.8.7 app was reinstalled. `pm list packages net.minetest.minetest` returned no entry after uninstall; the APK copy was removed from iOS Documents.

## Minetest version boundary on iPhone 14

Official GitHub release APKs on the same exact 2.8.7 app and iPhone 14:

| Guest APK | SHA-256 | Install | Menu result |
| --- | --- | --- | --- |
| Minetest 5.8.0 `arm64-v8a` | `7eea10af16e8f5f78ac2ef493091d1cb17c1eec5c98cbac39daf4b9f979fe3e3` | result 0, 0.6 s | [Text, tabs, and panel complete](minetest-5.8.0-iphone14.png) |
| Minetest 5.9.0 `arm64-v8a` | `4908c202c0c1e3f21a0cdee2f6e7460684e1def0a4dffe04236ff090a9dd41f0` | result 0, 0.7 s | [Tabs, body text, and panel partly missing](minetest-5.9.0-iphone14.png); still present ten seconds later |
| Luanti 5.18.1 | `6244e68e0d40caec7864b852aea1a15b8b43d650a6ea21d2e76b925b4d89dfac` | result 0, 0.9 s | Partial missing text and panel, as above |

The APKs are the official assets from [Minetest 5.8.0](https://github.com/luanti-org/luanti/releases/tag/5.8.0) and [Minetest 5.9.0](https://github.com/luanti-org/luanti/releases/tag/5.9.0). The install records are `generated/issue15-apks/minetest-5.8.0-apk-result.txt` and `minetest-5.9.0-apk-result.txt`. This reproduces the 5.8-to-5.9 affected boundary reported in [Luanti #15447](https://github.com/luanti-org/luanti/issues/15447) on this graphics stack. Both asset archives contain the same `Renderer2D.vsh` and `Renderer2D.fsh`, so the release boundary is not explained by a change to those two shader source files. Other renderer state or geometry paths may differ. The result does not establish that the upstream issue and this issue have identical causes.

The 5.8.0 and 5.9.0 packages were each uninstalled after capture, and both APK copies were deleted from iOS Documents. Final `pm list packages net.minetest.minetest` returned no entry (`generated/issue15-apks/shell-5.9-cleanup.txt`).

## Indexed-draw synchronization candidate

The same iPhone 14 reproduced the missing UI on the published 2.8.7 renderer above. Isolated builds changed only the host GLES translator's draw completion behavior:

| Diagnostic change | Observed menu |
| --- | --- |
| `glFinish` after every `glDrawArrays` and `glDrawElements` | [Minetest 5.9.0](minetest-5.9.0-drawfinish-iphone14.png) and [Luanti 5.18.1](luanti-5.18.1-drawfinish-iphone14.png) complete |
| `glFlush` after both draw functions | [Luanti 5.18.1](luanti-5.18.1-drawflush-iphone14.png) complete |
| `glFlush` after `glDrawElements` only | [Luanti 5.18.1](luanti-5.18.1-elementflush-iphone14.png) complete |
| `glFlush` only after the client-array emulation branch of `glDrawElements` | [Luanti 5.18.1](luanti-5.18.1-client-index-flush-iphone14.png) complete in two captures |

This supports a synchronization problem on the emulated indexed-draw path. The tracked [candidate gfxstream patch](../tools/patches/gfxstream-client-index-flush.patch) applies only on Apple hosts and only after that branch. It passed a reverse application check against the tested gfxstream tree and compiled for iPhoneOS. The screenshots are diagnostic evidence, not a release gate: Minetest 5.9.0, other apps, runtime performance, and the iPhone boot baseline still need checks on the final candidate.

The narrowly scoped client-index flush also restored the full [Minetest 5.9.0 menu](minetest-5.9.0-client-index-flush-iphone14.png), including tabs, both body paragraphs, and the translucent panel, in captures separated by ten seconds. This checks both sides of the version boundary with the same candidate implementation. The candidate still needs a release-package build, broader regression, and boot-performance gate before #15 can be closed.

The same narrowly scoped candidate also restored [Minetest 5.9.0](minetest-5.9.0-client-index-flush-iphone14.png): its tabs, body text, and panel remained complete in captures ten seconds apart. This checks both affected versions with the client-index flush. Release-package regression and startup performance remain separate gates.
