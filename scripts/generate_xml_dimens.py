#!/usr/bin/env python3
"""Generate the XML dimen buckets of library-android (Intuit-compatible names).

Values follow the same Material 3 scaling as SDPConfig (Compose), so
`@dimen/_16sdp` == `16.Sdp` == `16.sdp`:

    scale  = SDPConfig.scaleFactor(sw)         (frame 412 / 700 / 800, see SDPConfig)
    _<n>sdp       = round(n * scale, 0.5dp)
    _minus<n>sdp  = -_<n>sdp
    _<n>ssp       = n * clamp(scale, 0.9, 1.3) sp

An XML bucket `values-sw<N>dp` serves every sw in [N, next bucket), so each bucket is
computed for the middle of that range. The `values/`
default (sw < 320, a fallback: the CDD forbids it) is computed for sw320. Bucket step depends on the local slope of the scale (see BUCKETS); every
Material 3 width class edge (600, 840, 1200, 1600) has its own bucket. Keep the constants below in sync with
SDPConfig. Run from the repo root.
"""
import pathlib
from decimal import Decimal, ROUND_HALF_UP

REPO = pathlib.Path(__file__).resolve().parent.parent
# Bucket density follows how fast the scale changes with sw (see scale_factor):
#   320..480   slope 0.5/412 below 412, 1/412 above  -> every 5dp   (phones: 360, 384, 393, 411, 412, 432, 480 ...)
#   480..600   slope 0.1/412                         -> every 30dp
#   600..840   slope 0.5/700 below 700, 0.1/700 above -> every 20dp  (tablets, foldables)
#   840..1600  slope 0.1/800                         -> every 30dp, + 1600
BUCKETS = (list(range(320, 481, 5)) + list(range(510, 600, 30)) + list(range(600, 840, 20))
           + list(range(840, 1591, 30)) + [1600])

# --- SDPConfig defaults -----------------------------------------------------
COMPACT, MEDIUM, EXPANDED = 412.0, 700.0, 800.0
MEDIUM_WIDTH, EXPANDED_WIDTH = 600.0, 840.0
COMPACT_PROPORTIONAL_END = 480.0
SHRINK_RATE, GROW_RATE = 0.5, 0.1
MIN_TEXT, MAX_TEXT = 0.9, 1.3
ROUND_STEP = Decimal("0.5")


def scale_factor(sw):
    if sw < MEDIUM_WIDTH:
        base = COMPACT
    elif sw < EXPANDED_WIDTH:
        base = MEDIUM
    else:
        base = EXPANDED
    end = COMPACT_PROPORTIONAL_END if sw < MEDIUM_WIDTH else base
    bp = max(end, base)
    if sw < base:
        return 1.0 - (1.0 - sw / base) * SHRINK_RATE
    if sw <= bp:
        return sw / base
    return (bp + (sw - bp) * GROW_RATE) / base


def fmt(x):
    return str(Decimal(repr(x)).quantize(Decimal("0.01"), ROUND_HALF_UP))


def sdp(n, sw):
    d = (Decimal(repr(n * scale_factor(sw))) / ROUND_STEP).quantize(Decimal("1"), ROUND_HALF_UP) * ROUND_STEP
    return str(d.quantize(Decimal("0.01")))


def ssp(n, sw):
    return fmt(n * min(max(scale_factor(sw), MIN_TEXT), MAX_TEXT))


def write(path, entries):
    path.parent.mkdir(parents=True, exist_ok=True)
    body = "".join(f'\t<dimen name="{k}">{x}</dimen>\n' for k, x in entries)
    path.write_text('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n' + body + "</resources>\n")


# values/ only serves sw < 320dp, which the Android CDD forbids (display size can never go
# below sw320dp), so it is a pure fallback: use the lowest real width.
DEFAULT_SW = 320
TARGETS = [("values", DEFAULT_SW)]
for i, b in enumerate(BUCKETS):
    TARGETS.append((f"values-sw{b}dp", (b + BUCKETS[i + 1] - 1) // 2 if i + 1 < len(BUCKETS) else b))

import shutil
for stale in (REPO / "library-android/src/main/res").glob("values-sw*dp"):
    if stale.name not in {t[0] for t in TARGETS}:
        shutil.rmtree(stale)

for folder, sw in TARGETS:
    res = REPO / "library-android/src/main/res" / folder
    write(res / "positive_sdps.xml", [(f"_{n}sdp", f"{sdp(n, sw)}dp") for n in range(1, 601)])
    write(res / "negative_sdps.xml", [(f"_minus{n}sdp", f"-{sdp(n, sw)}dp") for n in range(1, 61)])
    write(res / "positive_ssps.xml", [(f"_{n}ssp", f"{ssp(n, sw)}sp") for n in range(1, 101)])
