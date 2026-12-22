# iPhone 14 microphone capture investigation

Status: reproducible defect, root cause not yet fixed. Test device: iPhone 14
`00008110-001650202E81401E`. Public baseline: v2.8.6. The diagnostic builds
used the same guest image and a manually signed executable with counters gated
by `NESTVANE_MIC_TRACE=1`.

## Reproduction

The `fixtures/mic` Android app requests microphone permission, records a two
second warmup followed by five seconds of 48 kHz mono signed 16-bit PCM, and
saves a WAV in Android Downloads. It can select `MIC` or `UNPROCESSED`.

Three WAVs recorded on the published v2.8.6 build had 54.0–56.3% exact-zero
samples, with about 50 silence runs of at least 10 ms per five-second WAV.
The longest silence run was 80 ms. `UNPROCESSED` had the same pattern. This is
independent of room quietness: exact zeros appear in long, periodic runs.

## Localization

With diagnostic counters, the iOS input tap supplied about 48,000 frames/s
with zero exact-zero frames in steady state. The AVAudioConverter output and
the guest microphone ring read had roughly 1–2% exact zeros. The guest capture
`READI_FRAMES` path returned about 48,000 frames/s, yet the Android WAV had
about 55% zeros. The packaged ranchu HAL logged 236 instances of
`TinyalsaSource::read:156 producerThread was late delivering frames, inserting
... us of silence` during the recording, totalling 3.472 seconds of inserted
silence over the logged interval. This confirms where the WAV zeros are added.

The iOS tap and converter trace is in ignored local files under
`generated/aurora-evaluation/mic-ring-rates.txt`; the HAL warning log is in
`generated/aurora-evaluation/mic-tinyalsa-boot5.txt`. Those files include
device specific diagnostics and are not committed. The count above can be
reproduced with `rg -c 'producerThread was late'` on the log.

## Experiments ruled out

- Returning `EAGAIN` instead of a short nonblocking capture read produced
  a fully silent WAV.
- Padding a short nonblocking capture read to the requested size still
  produced about 55% zeros.
- Lowering `NESTVANE_HOST_WAIT_MAX_US` from 10000 to 2000 did not change
  the result (54.3% zeros in the test WAV).
- Waking capture `poll` with any available frame produced 59.7% zeros.
- Changing the diagnostic guest HAL's `period_size_multiplier` from 2 to 1
  produced 56.7% zeros.

All experimental changes above were removed from source. The fixture and
gated counters remain to support a measured fix. A release must show the WAV
silence runs disappear, then pass the existing app and iPhone 14 boot gates.

The public [AOSP Goldfish HAL change](https://android.googlesource.com/device/generic/goldfish/+/refs/tags/platform-tools-30.0.5%5E1..refs/tags/platform-tools-30.0.5/)
shows the producer thread, ring buffer, and late-producer silence branch.
It is reference source; the device log above establishes that the packaged
HAL reached the same branch.
