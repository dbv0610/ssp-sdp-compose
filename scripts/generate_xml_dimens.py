#!/usr/bin/env python3
"""Generate the XML dimen buckets of library-android (Intuit-compatible names).

    _<n>sdp = n * sw / 300 dp,  _minus<n>sdp = -n * sw / 300 dp,  _<n>ssp = n * sw / 300 sp

Buckets: default + sw300dp..sw1590dp every 30dp + sw1600dp, so every Material 3
width class edge has its own bucket: Compact <600, Medium 600, Expanded 840,
Large 1200, Extra-large 1600. Run from the repo root.
"""
import pathlib
from decimal import Decimal, ROUND_HALF_UP

REPO = pathlib.Path(__file__).resolve().parent.parent
BUCKETS = list(range(300, 1591, 30)) + [1600]


def v(n, sw):
    return str((Decimal(n) * sw / 300).quantize(Decimal("0.01"), ROUND_HALF_UP))


def write(path, entries):
    path.parent.mkdir(parents=True, exist_ok=True)
    body = "".join(f'\t<dimen name="{k}">{x}</dimen>\n' for k, x in entries)
    path.write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n' + body + "</resources>\n")


for sw in BUCKETS:
    d = f"values-sw{sw}dp"
    res = REPO / "library-android/src/main/res" / d
    write(res / "positive_sdps.xml", [(f"_{n}sdp", f"{v(n, sw)}dp") for n in range(1, 601)])
    write(res / "negative_sdps.xml", [(f"_minus{n}sdp", f"-{v(n, sw)}dp") for n in range(1, 61)])
    write(res / "positive_ssps.xml",
          [(f"_{n}ssp", f"{v(n, sw)}sp") for n in range(1, 101)])
