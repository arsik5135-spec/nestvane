#!/usr/bin/env bash
# Generate a Fontconfig 2.13 cache for VLC's Android arm64 build.
# usage: prepare-fontconfig-cache.sh <staged guest root>
set -euo pipefail
cd "$(dirname "$0")/.."
root="${1:?guest root}"
system="$(cd "$root/system" && pwd)"
fonts="$system/fontconfig-static"
cache="$system/var/cache/fontconfig"
rm -f "$fonts/.uuid"
rm -rf "$cache"
mkdir -p "$cache"
docker build --platform linux/arm64 -q -f tools/fontconfig-cache.Dockerfile -t nestvane-fontconfig-cache:2.13.1 tools >/dev/null
docker run --rm --platform linux/arm64 --user "$(id -u):$(id -g)" -e HOME=/tmp \
    -v "$system:/system" nestvane-fontconfig-cache:2.13.1 fc-cache -f -v
python3 - "$fonts" "$cache" <<'PY'
import hashlib
from pathlib import Path
import sys

fonts, cache = map(Path, sys.argv[1:])
files = list(cache.glob("*-le64.cache-7"))
if len(files) != 1:
    raise SystemExit(f"Expected one Linux arm64 Fontconfig cache, found {files}")
data = bytearray(files[0].read_bytes())
if (len(data) < 100000 or data[:8] != bytes.fromhex("04fc02fc07000000")
        or not data[0x40:].startswith(b"/system/fontconfig-static\0")):
    raise SystemExit("Unexpected Fontconfig cache format")
# Nestvane's read-only guest directories report mtime 0. Fontconfig 2.13
# compares that value to the cache header, so make the prebuilt entry agree.
data[0x30:0x40] = bytes(16)
# The container hashes its .uuid; the guest does not use that file. Its cache
# lookup hashes the absolute font directory path and uses Android's arch name.
name = hashlib.md5(b"/system/fontconfig-static").hexdigest() + "-aarch64.cache-7"
(cache / name).write_bytes(data)
files[0].unlink()
(fonts / ".uuid").unlink(missing_ok=True)
print(f"Guest Fontconfig cache: {name}, {len(data)} bytes")
PY
