#!/usr/bin/env python3
"""Report exact-zero runs in a 16-bit PCM microphone fixture WAV."""

import argparse
import struct
import wave


def analyze(path):
    with wave.open(path, "rb") as audio:
        if audio.getsampwidth() != 2 or audio.getnchannels() != 1:
            raise ValueError("expected mono 16-bit PCM WAV")
        rate = audio.getframerate()
        count = audio.getnframes()
        samples = struct.unpack("<" + "h" * count, audio.readframes(count))
    zeros = sum(sample == 0 for sample in samples)
    runs = []
    length = 0
    for sample in samples:
        if sample == 0:
            length += 1
        elif length:
            runs.append(length)
            length = 0
    if length:
        runs.append(length)
    long_runs = [run for run in runs if run * 1000 >= rate * 10]
    print(f"{path}: {count / rate:.3f}s, {zeros / count:.1%} exact zeros, "
          f"{len(long_runs)} gaps >=10ms, "
          f"longest {max(runs, default=0) * 1000 / rate:.1f}ms")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("wav", nargs="+", help="WAV files saved by fixtures/mic")
    for path in parser.parse_args().wav:
        analyze(path)


if __name__ == "__main__":
    main()
