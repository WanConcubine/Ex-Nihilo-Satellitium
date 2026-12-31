#!/usr/bin/env python3
"""Compressor block textures and models (tank compressor, 2026-12-30).

Writes into ``src/main/resources/assets/exnihilosatellitium``:

  textures/block/  (all 32x32, machine_* names)
    machine_frame_side_compressor_{fuel,electric,solar}.png  plinth tier band
    machine_compressor_bed.png          plinth top: plate + recessed die socket
    machine_compressor_gauge.png        pressure dial (pump head top face)
    machine_compressor_tank_side.png    tank flank (elevation rows 12..25)
    machine_compressor_tank_end.png     tank end cap
    machine_compressor_tank_top.png     tank top ridge
    machine_compressor_strap.png        tank straps / exhaust pipe / hub sides
    machine_compressor_pump_{fuel,electric,solar}.png  finned pump head + tier band
    machine_compressor_wheel.png        spoked belt-pulley face
    machine_compressor_wheel_rim.png    belt rim (rubber) for the tread faces
  models/block/
    fuel_compressor.json, electric_compressor.json, solar_compressor.json
    (same geometry, only the side + pump textures differ per tier; the pulley
    disc is NOT here - it is drawn by client/CompressorRenderer so it can spin
    while the machine works, only the hub stays in the block model)
  models/item/
    fuel_compressor.json, electric_compressor.json, solar_compressor.json
    (hand-written full geometry with the static pulley disc, so the item icon
    is complete; skipped by datagen via ModItemModels.HAND_MODELS)

The old press-frame geometry (recoloured hammer machine + press top) is replaced
by the tank + pump + pulley design. The pulley sits on the tank's east end:
a 10x10-unit pixel circle built from 10 stacked row boxes, face texture mapped
by the default per-box UV so every row lands on its own cell.
"""

from __future__ import annotations

import json
import math
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[3]
ASSETS = ROOT / "src/main/resources/assets/exnihilosatellitium"
TEX = ASSETS / "textures/block"
MODELS = ASSETS / "models/block"
ITEM_MODELS = ASSETS / "models/item"

EDGE = (44, 49, 54)
DARK = (70, 77, 83)
SHADOW = (58, 64, 70)
PLATE_DARK = (94, 101, 108)
PLATE = (126, 134, 141)
PLATE_LIGHT = (171, 179, 186)
LIGHT = (190, 198, 204)
BOLT = (210, 218, 224)
HI = (232, 240, 246)
NEEDLE = (198, 64, 52)

BAND = {"electric": (60, 170, 95), "fuel": (200, 110, 40), "solar": (230, 190, 60)}
BAND_HI = {"electric": (130, 224, 164), "fuel": (250, 180, 110), "solar": (255, 232, 140)}
DASH = (255, 238, 200)
TIERS = ("fuel", "electric", "solar")


def new_tex(bg=EDGE):
    img = Image.new("RGBA", (32, 32), (*bg, 255))
    return img, ImageDraw.Draw(img)


def side_elevation(tier: str) -> Image.Image:
    """Plinth side elevation (plinth y 0..3 -> rows 26..31)."""
    img, d = new_tex()
    band, bhi = BAND[tier], BAND_HI[tier]
    d.rectangle((0, 0, 31, 31), fill=PLATE)
    d.rectangle((0, 26, 31, 31), fill=band)
    d.line((0, 26, 31, 26), fill=bhi)
    d.line((0, 30, 31, 30), fill=(60, 20, 16))
    d.line((0, 31, 31, 31), fill=EDGE)
    for x in (4, 12, 20, 28):
        d.line((x, 27, x + 3, 27), fill=DASH)
        d.line((x, 28, x + 3, 28), fill=DASH)
    return img


def die_bed() -> Image.Image:
    """Plinth top: plate with a recessed die socket at block 5..11."""
    img, d = new_tex()
    d.rectangle((0, 0, 31, 31), fill=EDGE)
    d.rectangle((2, 2, 29, 29), fill=PLATE)
    d.line((2, 2, 29, 2), fill=LIGHT)
    d.line((2, 2, 2, 29), fill=LIGHT)
    d.line((29, 3, 29, 29), fill=DARK)
    d.line((3, 29, 29, 29), fill=DARK)
    for x, y in ((4, 4), (26, 4), (4, 26), (26, 26)):
        d.rectangle((x, y, x + 1, y + 1), fill=BOLT)
        d.point((x + 1, y + 1), fill=DARK)
    d.rectangle((9, 9, 22, 22), fill=EDGE)
    d.rectangle((10, 10, 21, 21), fill=SHADOW)
    d.line((10, 21, 21, 21), fill=PLATE_DARK)
    d.line((21, 10, 21, 21), fill=PLATE_DARK)
    d.rectangle((12, 12, 19, 19), fill=PLATE_DARK)
    d.rectangle((13, 13, 18, 18), fill=DARK)
    for x, y in ((10, 10), (20, 10), (10, 20), (20, 20)):
        d.point((x, y), fill=BOLT)
    return img


def gauge_face() -> Image.Image:
    """Pressure dial mapped onto the whole pump head top face."""
    img, d = new_tex()
    d.rectangle((0, 0, 31, 31), fill=EDGE)
    d.rectangle((1, 1, 30, 30), fill=PLATE)
    d.line((1, 1, 30, 1), fill=LIGHT)
    d.line((1, 1, 1, 30), fill=LIGHT)
    d.line((30, 2, 30, 30), fill=DARK)
    d.line((2, 30, 30, 30), fill=DARK)
    for x, y in ((3, 3), (27, 27)):
        d.rectangle((x, y, x + 1, y + 1), fill=BOLT)
    d.ellipse((4, 4, 27, 27), fill=EDGE)
    d.ellipse((5, 5, 26, 26), fill=PLATE_DARK)
    d.ellipse((6, 6, 25, 25), fill=PLATE_LIGHT)
    d.ellipse((7, 7, 24, 24), fill=BOLT)
    cx = cy = 15.5
    for i in range(12):
        a = math.radians(i * 30)
        d.line((cx + math.cos(a) * 6.4, cy + math.sin(a) * 6.4,
                cx + math.cos(a) * 7.8, cy + math.sin(a) * 7.8), fill=DARK)
    a = math.radians(-55)
    d.line((cx, cy, cx + math.cos(a) * 6.6, cy + math.sin(a) * 6.6), fill=NEEDLE, width=2)
    d.rectangle((15, 15, 16, 16), fill=EDGE)
    return img


def tank_side() -> Image.Image:
    """Tank flank: shaded cylinder bands, rows 12..25 (tank y 3..10)."""
    img, d = new_tex()
    grad = {12: HI, 13: LIGHT, 14: PLATE_LIGHT, 15: PLATE_LIGHT, 16: PLATE_LIGHT,
            17: PLATE, 18: PLATE, 19: PLATE, 20: PLATE, 21: PLATE_DARK,
            22: PLATE_DARK, 23: SHADOW, 24: SHADOW, 25: (48, 53, 58)}
    for row, color in grad.items():
        d.line((0, row, 31, row), fill=color)
    for x in range(6, 32, 8):
        d.point((x, 13), fill=PLATE_LIGHT)
    return img


def tank_end() -> Image.Image:
    """End cap: plate + bolted round cover (west/east faces, u 1.5..14.5)."""
    img, d = new_tex()
    d.rectangle((3, 12, 28, 25), fill=PLATE)
    d.line((3, 12, 28, 12), fill=LIGHT)
    d.line((3, 12, 3, 25), fill=LIGHT)
    d.line((28, 13, 28, 25), fill=DARK)
    d.line((4, 25, 28, 25), fill=SHADOW)
    cx, cy = 16.0, 19.0
    for y in range(12, 26):
        for x in range(4, 29):
            r = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if r <= 7.6:
                color = EDGE
            elif r <= 6.6:
                color = PLATE_DARK
            elif r <= 5.4:
                color = BOLT
            elif r <= 3.2:
                color = PLATE_LIGHT
            elif r <= 1.6:
                color = PLATE_DARK
            else:
                color = PLATE
            d.point((x, y), fill=color)
    for x, y in ((5, 14), (26, 14), (5, 23), (26, 23)):
        d.point((x, y), fill=BOLT)
    return img


def tank_top() -> Image.Image:
    """Top ridge centred on z=8 (v=8 -> px row 16)."""
    img, d = new_tex()
    d.rectangle((0, 0, 31, 31), fill=PLATE)
    for row in range(3, 30):
        dist = abs(row - 16)
        if dist <= 3:
            color = HI
        elif dist <= 6:
            color = LIGHT
        elif dist <= 9:
            color = PLATE_LIGHT
        elif dist <= 11:
            color = PLATE
        else:
            color = PLATE_DARK
        d.line((0, row, 31, row), fill=color)
    return img


def strap_tex() -> Image.Image:
    img, d = new_tex()
    d.rectangle((0, 0, 31, 31), fill=DARK)
    for x in (3, 9, 15, 21, 27):
        d.line((x, 0, x, 31), fill=EDGE)
    d.line((0, 0, 31, 0), fill=PLATE_LIGHT)
    d.line((0, 31, 31, 31), fill=EDGE)
    return img


def pump_tex(tier: str) -> Image.Image:
    """Finned pump head sides; rows 6..11 are what the 3-tall pump shows."""
    img, d = new_tex()
    d.rectangle((0, 0, 31, 31), fill=PLATE_DARK)
    for x in range(0, 32, 4):
        d.line((x, 0, x, 31), fill=EDGE)
        d.line((x + 1, 0, x + 1, 31), fill=PLATE)
        d.line((x + 2, 0, x + 2, 31), fill=PLATE_LIGHT)
        d.line((x + 3, 0, x + 3, 31), fill=PLATE)
    d.line((0, 10, 31, 10), fill=BAND_HI[tier])
    d.line((0, 11, 31, 11), fill=BAND[tier])
    return img


# ---------------- belt pulley: 10x10-unit pixel circle centred (8, 8) -------
def wheel_cells() -> set[tuple[int, int]]:
    return {
        (zi, yi)
        for yi in range(3, 13)
        for zi in range(3, 13)
        if math.hypot(zi + 0.5 - 8.0, yi + 0.5 - 8.0) <= 5.0
    }


def wheel_rows() -> list[tuple[int, int, int, int]]:
    """Merge the pixel-circle mask into (y0, y1, z0, z1) row boxes."""
    cells = wheel_cells()
    rows: list[tuple[int, int, int, int]] = []
    for yi in range(3, 13):
        zs = sorted(zi for (zi, y) in cells if y == yi)
        if not zs:
            continue
        start = prev = zs[0]
        for z in zs[1:]:
            if z == prev + 1:
                prev = z
                continue
            rows.append((yi, yi + 1, start, prev + 1))
            start = prev = z
        rows.append((yi, yi + 1, start, prev + 1))
    return rows


def wheel_face() -> Image.Image:
    """Spoked pulley face; each cell fills its 2 px block (default UV mapping)."""
    img, d = new_tex()
    mask = set()
    for zi, yi in wheel_cells():
        for px in (30 - 2 * zi, 31 - 2 * zi):
            for py in (30 - 2 * yi, 31 - 2 * yi):
                mask.add((px, py))
    for y in range(32):
        for x in range(32):
            if (x, y) not in mask:
                d.point((x, y), fill=EDGE)
                continue
            dx = x + 0.5 - 16.0
            dy = y + 0.5 - 16.0
            r = math.hypot(dx, dy)
            if r >= 9.3:
                color = EDGE
            elif r >= 7.9:
                color = PLATE
                if dx + dy < -3.2:
                    color = LIGHT
                elif dx + dy > 4.2:
                    color = PLATE_DARK
            elif r >= 6.7:
                color = SHADOW
            else:
                color = (50, 55, 60)
                if (abs(dx) <= 1.0 and abs(dy) <= 6.4) or (abs(dy) <= 1.0 and abs(dx) <= 6.4):
                    color = PLATE_LIGHT
                    if dx + dy < -0.8:
                        color = HI
                if r <= 2.5:
                    color = BOLT
                if r <= 1.1:
                    color = EDGE
            d.point((x, y), fill=color)
    return img


def wheel_rim() -> Image.Image:
    """Rubber belt surface for the pulley tread faces."""
    img, d = new_tex(bg=(36, 40, 44))
    d.rectangle((0, 0, 31, 7), fill=(88, 95, 102))
    d.rectangle((0, 8, 31, 23), fill=(44, 49, 54))
    d.rectangle((0, 24, 31, 31), fill=(28, 32, 36))
    for y in (12, 18):
        d.line((0, y, 31, y), fill=(64, 70, 77))
    return img


# ------------------------------------------------------------------ models
def box(f, t, faces):
    return {"from": f, "to": t,
            "faces": {k: ({"texture": v} if isinstance(v, str) else v)
                      for k, v in faces.items()}}


def all6(name):
    return {d: name for d in ("down", "up", "north", "south", "west", "east")}


def side4(name):
    return {d: name for d in ("north", "south", "west", "east")}


def build_model(tier: str, with_wheel: bool = True) -> dict:
    side = f"exnihilosatellitium:block/machine_frame_side_compressor_{tier}"
    tex = {
        "particle": side,
        "side": side,
        "bed": "exnihilosatellitium:block/machine_compressor_bed",
        "gauge": "exnihilosatellitium:block/machine_compressor_gauge",
        "tank": "exnihilosatellitium:block/machine_compressor_tank_side",
        "tank_end": "exnihilosatellitium:block/machine_compressor_tank_end",
        "tank_top": "exnihilosatellitium:block/machine_compressor_tank_top",
        "strap": "exnihilosatellitium:block/machine_compressor_strap",
        "pump": f"exnihilosatellitium:block/machine_compressor_pump_{tier}",
        "wheel": "exnihilosatellitium:block/machine_compressor_wheel",
        "wheel_rim": "exnihilosatellitium:block/machine_compressor_wheel_rim",
    }
    rim = lambda: {"texture": "#wheel_rim", "uv": [0, 0, 16, 16]}
    elements = [
        # tier plinth (14x14 footprint, 3 tall)
        box([1, 0, 1], [15, 3, 15], {**side4("#side"), "up": "#bed", "down": "#side"}),
        # horizontal tank, larger than the first draft: x 1..13.5, y 3..10, z 1.5..14.5
        # (no down face: the plinth top at y=3 is already there, avoids coplanar faces)
        box([1, 3, 1.5], [13.5, 10, 14.5],
            {"north": "#tank", "south": "#tank", "west": "#tank_end",
             "east": "#tank_end", "up": "#tank_top"}),
        # straps wrap the tank (non-integer x so nothing is coplanar with pump/exhaust)
        box([3.1, 2.6, 1.1], [3.9, 10.4, 14.9], all6("#strap")),
        box([10.1, 2.6, 1.1], [10.9, 10.4, 14.9], all6("#strap")),
        # pump head: gauge dial on top; bottom omitted (rests on the tank top)
        {"from": [5, 10, 5], "to": [11, 13, 11], "faces": {
            "north": {"texture": "#pump"}, "south": {"texture": "#pump"},
            "west": {"texture": "#pump"}, "east": {"texture": "#pump"},
            "up": {"texture": "#gauge", "uv": [0, 0, 16, 16]}}},
        # exhaust stub: bottom on the tank top, top under the flange (both omitted)
        {"from": [3, 10, 3], "to": [5, 13, 5], "faces": {
            "north": {"texture": "#strap"}, "south": {"texture": "#strap"},
            "west": {"texture": "#strap"}, "east": {"texture": "#strap"}}},
        box([2.7, 13, 2.7], [5.3, 14, 5.3], all6("#strap")),
    ]
    # belt pulley disc on the east tank end: static copy only in the item model;
    # the block model leaves it to CompressorRenderer so it can spin.
    # (the hub below stays in the block model as the fixed axle cap)
    if with_wheel:
        for y0, y1, z0, z1 in wheel_rows():
            faces = {"east": "#wheel",
                     "north": rim(), "south": rim(), "up": rim(), "down": rim()}
            if y0 <= 3:
                # lowest row sits on the plinth top: skip its down face
                del faces["down"]
            if y0 >= 10:
                # rows above the tank top expose their west side
                faces["west"] = "#wheel"
            elements.append(box([13.5, y0, z0], [14.8, y1, z1], faces))
    # hub / axle stub; west face omitted (against the tank end)
    elements.append({
        "from": [13.5, 7, 7], "to": [15, 9, 9], "faces": {
            "east": {"texture": "#wheel"},
            "north": {"texture": "#strap"}, "south": {"texture": "#strap"},
            "up": {"texture": "#strap"}, "down": {"texture": "#strap"},
        },
    })
    return {"parent": "minecraft:block/block", "textures": tex, "elements": elements}


def main() -> None:
    stale = TEX / "machine_compressor_top.png"
    if stale.exists():
        stale.unlink()
    for tier in TIERS:
        side_elevation(tier).save(TEX / f"machine_frame_side_compressor_{tier}.png")
        pump_tex(tier).save(TEX / f"machine_compressor_pump_{tier}.png")
        (MODELS / f"{tier}_compressor.json").write_text(
            json.dumps(build_model(tier, with_wheel=False), indent=2) + "\n",
            encoding="utf-8")
        (ITEM_MODELS / f"{tier}_compressor.json").write_text(
            json.dumps(build_model(tier, with_wheel=True), indent=2) + "\n",
            encoding="utf-8")
    die_bed().save(TEX / "machine_compressor_bed.png")
    gauge_face().save(TEX / "machine_compressor_gauge.png")
    tank_side().save(TEX / "machine_compressor_tank_side.png")
    tank_end().save(TEX / "machine_compressor_tank_end.png")
    tank_top().save(TEX / "machine_compressor_tank_top.png")
    strap_tex().save(TEX / "machine_compressor_strap.png")
    wheel_face().save(TEX / "machine_compressor_wheel.png")
    wheel_rim().save(TEX / "machine_compressor_wheel_rim.png")
    print("compressor textures + models generated")


if __name__ == "__main__":
    main()
