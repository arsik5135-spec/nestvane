# 2.8 兼容性复测（2026-12-20）

设备：iPhone 14（iPhone14,7）、iOS 17.3.1，保留原有 Android 数据；iOS 应用不使用 JIT。下表的自带测试 APK 一轮运行于 2.8 版本号写入前的候选构建（2.7 的客体与图形产物、提交 `b1a7100` 的运行时）；2.8 最终构建仍需单独做应用回归。历史反馈来自 1.20，原 issue #5 已无法通过 GitHub API 打开，现由 [#9](https://github.com/atomsprout/nestvane/issues/9) 跟踪。下表只记录本次真正执行过的路径；“未复现”不等于所有应用和文件都正常。

| 场景 | 输入和操作 | 结果 | 状态 |
| --- | --- | --- | --- |
| iOS 菜单装 APK | 自带 `nestvane-media-test.apk`，通过 `NESTVANE_TEST_APK` 走应用的 Install APK 路径 | `accepted 1`、`result 0`，0.4 秒安装 | 此路径未复现失败；**不是** Android 文件管理器里点 APK 的测试 |
| 录音 | 测试应用 `RecordActivity` 的 `loop`：播放 1 kHz，同时录 2 秒麦克风 | 返回 48000 Hz、96000 帧，但 RMS 21、估计音调 649 Hz；声音太小，不能据此判断有无杂音 | 录音 API 运行；质量待复测 |
| 视频保存 | 同一应用 `store-recorder`：MediaRecorder 直接写 MediaStore | 返回 URI，媒体库和文件大小均为 847842 字节 | 保存路径未复现失败；未验证播放画面 |
| 分享崩溃、播放黑屏、闪线、Heesay 慢 | 旧反馈没有对应版本、具体文件或操作路径 | 无有效复现输入 | 未验证，保持 #9 开放 |

上述三项在同一轮设备启动中执行；`generated/release-2.8-checks/media-boot-progress.txt` 和 `media-apk-result.txt`、`media-shell.txt` 是本机生成的原始记录，不纳入 Git。日志里没有这三项对应的 `Fatal signal` 或 `FATAL EXCEPTION`。

按用户要求补充的可信 APK：F-Droid 官方提供的 [Material Files 1.7.5 (40)](https://f-droid.org/en/packages/me.zhanghai.android.files/) 与 [Fossify Gallery 1.14.3 (50)](https://f-droid.org/packages/org.fossify.gallery/)。下载后两份 ZIP 均通过 `unzip -tq`；SHA-256 分别为 `2fe900bf43d725b655008d438f5ca46d0da0f301e3784403b5b96c3fc2df6e8a`、`2d330eda61579d2ae499bc2accab6e4d6bb77de96d2877ff90e481fac96e1b76`。在正式开机门槛结束后安装并复测，避免改变与基线比较时的应用集合。

## 正式 2.8 IPA 上的新复现（2026-12-21）

在已通过启动门槛的正式 2.8 IPA 上，两份 F-Droid APK 经 iOS 安装入口分别以 `result 0` 安装，耗时 0.5、0.4 秒；Material Files 与 Gallery 均能启动。Pixel 10 Pro 上两份 APK 也可安装、启动。Gallery 在 iPhone 客体中只给了照片视频的读取权限，未授予其请求的“管理所有文件”权限。

**视频播放黑屏已复现，2.8 暂不可发布。** Gallery 在 Movies 中显示 `nestvane-direct.mp4` 的蓝色缩略图；点击播放后屏幕主体为黑色。把同一文件无转码循环为 20 秒后，Gallery 仍显示蓝色缩略图，播放中的画面仍黑色。源文件为 720×1280、H.264 Constrained Baseline、YUV420p，`ffmpeg` 解出第 1 秒是非黑的紫色帧。宿主 `NESTVANE_DISPLAY_RATE=1` 在完整播放期间每秒报告约 29–31 个样本、同数的已生成与交付画面、0 个被解码器拒绝。因此已缩小到交付画面后的图像缓冲或显示链路；仍需定位修复，重建 IPA 后重新跑发布门槛。原始截图、MP4、`ffprobe` 输出与 `video-display-rate-complete.txt` 保留于忽略的 `generated/release-2.8-checks/`。

继续用相同紫色测试帧做 20 秒对照：1280×720 横屏正常；重新编码的 720×1280 仍黑；540×960 仍黑；512×960 正常。因此问题跟画面宽度的缓冲区对齐有关，并非仅是横竖屏、原始录像码流或解码失败。临时诊断构建进一步确认 VideoToolbox 交付双平面的 NV12（`420v`）非黑像素；黑屏发生在其后的图形路径。`tools/patches/gfxstream-yuv-buffers.patch` 的 YUV DMA 大小校验按 16 字节对齐亮度行，再把色度半行按 16 字节对齐；对 512 和 1280 宽此计算等于实际 4:2:0 大小，对 540 和 720 宽则要求额外字节。待核实客体真实步长以及 gfxstream 读取方式后修正，不能简单删掉边界校验。截图为 `iphone-landscape-play.png`、`iphone-portrait-reencoded-play.png`、`iphone-540-play.png`、`iphone-512-play.png`，均在上述忽略目录中。

## 黑屏修复与真机复测（2026-12-21）

从记录的上游 gfxstream 提交 `79c2174f` 重建完整补丁栈，在 YUV DMA 拒绝处分辨缓冲区格式。540×960 视频的逐帧日志为 `format=22`（YV21）、客体提供 777600 字节、旧校验要求 783360 字节。gfxstream 的 `getYUVOffsets()` 对 YV21 使用紧密排列的 Y、U、V 平面，仅 YV12 使用 16 字节对齐的行；旧校验误把 YV12 的长度用于 YV21。修复按 YV21/NV12/NV21 的紧密布局计算必需长度，YV12 保留填充长度校验。修订后的补丁在干净源码上与其余 12 个补丁依次应用成功，iPhoneOS `gfxstream_backend` 构建成功。

重新签名并安装带修复后端的候选 App，在 iPhone 14 的 Fossify Gallery 中播放原先黑屏的 `nestvane-540x960-20s.mp4` 和 `nestvane-portrait-reencoded-20s.mp4`；第 7 秒截图均显示非黑画面，播放进度仍在前进。截图 `yuv-fixed-540-playing.png`、`yuv-fixed-720-playing.png` 留在忽略的检查目录。最终 IPA 仍需去掉临时解码诊断代码、重新打包并通过启动性能与应用回归，完成前不发布。

Pixel 10 Pro 的系统 Files 打开同一份 25 KB 测试 APK 时，系统弹出“Open with”，选 Package Installer 后显示未知来源安装警告；因此 APK 文件本身及 Pixel 的文件管理器到安装器的传递路径可用。没有改变 Pixel 的持久安装权限，也没有在 iPhone 客体中复测“从 Android 文件管理器点击 APK”，后者仍在 #9 跟踪。

补丁复核还发现旧长度守卫对每样本 16 位的 P010 只要求 8 位 4:2:0 的长度，可能把不足的 DMA 输入交给转换器。发版候选因此重新修改为按 YV12、紧密排列的 8 位格式及 P010 分别计算必需字节数；拒绝奇数宽高以及转换器尚无平面布局实现的 P210。此前 7446 毫秒的启动通过结果属于修改前候选，最终 IPA 需要重新打包、重新验证。

用同一 `RecordActivity loop` 在 Pixel 10 Pro 上参考运行，也得到 48000 Hz、96000 帧，但 RMS 仅 8、估计音调 4251 Hz；iPhone 客体上此前为 RMS 21、649 Hz。两台设备都未从扬声器回录到足够强的 1 kHz 信号，因此这项测试设计不足以判断 Nestvane 是否产生杂音。保留麦克风音质条目，待有录音文件和可控音源时复测；没有改变设备系统音量。

## 最终 2.8 IPA 复核（2026-12-21）

最终无签名 IPA 的 SHA-256 为 `689a3e4c3e32e7fa9fc0b295c0124a43f259dc9da9d309341e8747a0355422f2`。从该 IPA 解包、签名并装到 iPhone 14 后，11 次启动检查通过，应用回归 25/25。再通过应用可见的“Install APK”入口安装官方 F-Droid Gallery 1.14.3，并只授予照片和视频读取权限。Gallery 的 Movies 文件夹里，原先黑屏的 `nestvane-540x960-20s.mp4` 在播放 00:12 时显示紫色画面，`nestvane-portrait-reencoded-20s.mp4`（720×1280）在 00:16 时显示红色画面，播放进度均继续前进。原始设备截图留在忽略目录 `generated/release-2.8-checks/final3-540-playing.png` 和 `final3-720-playing.png`。

在同一最终 IPA 上，把项目的 25 KB `nestvane-media-test.apk` 放到 Android Downloads，使用 Android 自带 Files 点开。安装器先显示一次性未知应用警告，选择 Continue 后直接出现 `AAA Media Test` 的 Update 对话框；选择 Update，约 6 秒后显示 **App updated**。这一具体路径未停在“Preparing app”；截图 `final3-apk-tap.png`、`final3-apk-continue.png`、`final3-apk-done.png` 留在上述忽略目录。旧报告所用的文件管理器、APK 与版本仍未知，因此 #9 的通用兼容性跟踪继续开放。
