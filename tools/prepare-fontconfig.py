#!/usr/bin/env python3
"""Stage one static instance of each Android font for native Fontconfig users.

Android's own font service continues to read system/fonts. Fontconfig enumerates
every named instance of a variable font, which makes VLC's first use expensive.
"""
import argparse
from pathlib import Path
import shutil

from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont


def prepare(root: Path) -> None:
    source = root / "system/fonts"
    target = root / "system/fontconfig-static"
    target.mkdir(parents=True, exist_ok=True)
    for old in target.iterdir():
        if old.is_file():
            old.unlink()
    converted = 0
    for path in sorted(source.iterdir()):
        if not path.is_file():
            continue
        destination = target / path.name
        if path.suffix.lower() == ".ttc":
            shutil.copy2(path, destination)
            continue
        font = TTFont(path)
        if "fvar" in font:
            axes = {axis.axisTag: axis.defaultValue for axis in font["fvar"].axes}
            instantiateVariableFont(font, axes, inplace=True)
            font.save(destination)
            converted += 1
        else:
            shutil.copy2(path, destination)
        font.close()
    config = root / "system/etc/fonts/fonts.conf"
    config.parent.mkdir(parents=True, exist_ok=True)
    config.write_text('<?xml version="1.0"?>\n<!DOCTYPE fontconfig SYSTEM "fonts.dtd">\n'
                      '<fontconfig><dir>/system/fontconfig-static</dir>'
                      '<cachedir>/system/var/cache/fontconfig</cachedir></fontconfig>\n')
    print(f"Fontconfig: staged {len(list(target.iterdir()))} fonts, converted {converted} variable fonts")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("root", type=Path)
    prepare(parser.parse_args().root)
