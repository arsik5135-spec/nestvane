# Updated optional store cleanup on 2.8.6

Device: iPhone 14, iOS 17.3.1. The published 2.8.5 IPA and a signed 2.8.6 (build 60) candidate were tested on the same device. Local screenshots and guest command output are under ignored `generated/aurora-evaluation/`.

## Reproducer on 2.8.5

I enabled Google services and updated the bundled F-Droid-signed Aurora Store 4.8.4 (version code 76) to 4.8.6 (78) using F-Droid's `com.aurora.store_78.apk`. The downloaded APK SHA-256 was `83ead2873f1615e4ac87eafcba80dfb3f8c3969849f05faf1bcebeb9c1be2267`. Android's APK signature verifier reported certificate SHA-256 `5c83c7672b929955dc0a1db89a5e6ae4389e2eae7ec939956041694e5815f532` for both the new APK and Nestvane's bundled Aurora APK. `pm install -r -S 10000518` returned `Success`; `dumpsys package` reported `versionName=4.8.6`.

After I turned Google services off and restarted Android, Aurora **still appeared in the app drawer** (`restored-drawer.png`). The host had hidden `/product/app/AuroraStore`, but Android retained the updated package under `/data/app`. `pm uninstall com.aurora.store` returned `Success` and removed it (`fully-restored.png`). The switch's stated removal behavior therefore failed for an updated optional system app.

## Aurora 4.8.6 interrupted-install check

While 4.8.6 was installed for the above test, I used its anonymous login to download VLC 3.7.2. Android showed **Install this app?**. I sent a controlled `SIGKILL` to the Nestvane host before confirming, then restarted. Aurora's Downloads page retained VLC as **Waiting for confirmation** (`after-interruption-downloads.png`), rather than clearing it automatically. Tapping the job offered **Clear / Install / Export** (`after-interruption-jobtap.png`); **Install** reopened Android's confirmation (`retry-from-queue.png`), but confirming did not install VLC in this run: its detail page still showed **Install** (`vlc-detail-after-retry.png`) and `pm list packages org.videolan.vlc` returned no package. **Clear** removed the stale entry (`job-cleared.png`). Thus 4.8.6 is not a proven fix for #11's abandoned-session problem or its original unexplained iOS exit. The tested 2.8.6 Nestvane candidate continues bundling Aurora 4.8.4.

## Fix and device verification

`fixtures/android17-stores.sh` now checks whether the optional microG system APK is present. If the setting is off, it uses Android's own package-path query to find any remaining `/data/app` updates for microG Services, microG Companion, and Aurora Store, and uninstalls those packages. The script runs once after `sys.boot_completed=1`; F-Droid is excluded.

`sh -n fixtures/android17-stores.sh` passed. The signed 2.8.6 candidate built successfully, and the embedded `stores.sh` SHA-256 matched the source at `1df22ebd59b899c3fbaa03402c2836c70b17c8fe7b6bcb05aa00e9ac612b6b6f`. On that candidate, I again enabled Google services, updated Aurora to 4.8.6 (`pm install` returned `Success`, `versionName=4.8.6`), turned the setting off, and restarted Android. After boot, `pm list packages` returned **no package** for `com.aurora.store`, `com.google.android.gms`, or `com.android.vending` (`v286-off-output.txt`); Aurora and microG were absent from the app drawer (`v286-off-drawer.png`). This checks the previously failing update path on the target device.

The exact unsigned IPA, full app regression, required 11-start iPhone 14 boot gate, and publication are recorded in [release-2.8.6-progress.md](release-2.8.6-progress.md). This fix does not establish the cause of #11's original iOS foreground exit.
