#!/usr/bin/env python3
"""Generate the ore-chain textures that datagen cannot express.

Datagen owns every vanilla-typed file (`./gradlew runData`): blockstates, block and
item models, recipes, loot tables and tags. This script only writes what is left:

  assets/exnihilosatellitium/textures/item/<m>_<stage>.png   (copied from art/items)
  assets/exnihilosatellitium/textures/item/<m>_ingot.png     (own ingots only)
  data/exnihilosatellitium/hammer/<m>_ore_<kind>.json        (hammer crush table)
  data/exnihilosatellitium/hammer/<m>_ore_natural.json       (natural ore -> broken)
  lang entries merged into en_us.json / zh_cn.json

`materials.json` stays the single input; adding a material still needs a restart
(the table decides registration too). `--target` picks the common tag namespace:
`c:` for 1.21.1 (default) and `forge:` for 1.20.1.

    python3 scripts/generate_ore_variants.py [--target 1.20.1] [--out DIR]
"""

import argparse
import importlib.util
import json
import shutil
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import data_target  # noqa: E402  (scripts/ is not a package)

ROOT = Path(__file__).resolve().parents[1]
# Read-only inputs (materials, art). Writes go to RES; --out redirects them.
SOURCE = ROOT / "src/main/resources"
RES = SOURCE
ASSETS = RES / "assets/exnihilosatellitium"
ART_ITEMS = ROOT / "art/items/ore_pieces"
ART_INGOTS = ROOT / "art/items/ingots"
MOD_ID = "exnihilosatellitium"

TARGET = data_target.get(data_target.DEFAULT)
MATERIALS = [m for m in json.load(open(SOURCE / f"{MOD_ID}/materials.json", encoding="utf-8"))["materials"]
             if m.get("enabled", True)]
STAGES = ("broken", "crushed", "powdered")
KINDS = ("gravel", "sand", "dust")
STAGE_ZH = {"broken": "破碎", "crushed": "粉碎", "powdered": "粉末"}
KIND_ZH = {"gravel": "沙砾", "sand": "沙子", "dust": "粉尘"}
STAGE_TO_KIND = {"broken": "gravel", "crushed": "sand", "powdered": "dust"}

_spec = importlib.util.spec_from_file_location("ore_pieces", ART_ITEMS / "generate.py")
_pieces = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(_pieces)
_pieces.PALETTES.setdefault("osmium", ("#26313D", "#3F5B78", "#608FC4", "#8FB4DC", "#C4DCF4"))



def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def ensure_item_texture(mid, stage):
    src = ART_ITEMS / f"{mid}_{stage}.png"
    dst = ASSETS / "textures/item" / f"{mid}_{stage}.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    if src.exists():
        shutil.copyfile(src, dst)
    else:  # osmium 等在 art/ 里还没有的，用同一套面具现生成并落回 art/
        img = getattr(_pieces, stage)(mid)
        img.save(src)
        img.save(dst)


def ensure_ingot_texture(mid):
    src = ART_INGOTS / f"{mid}_ingot.png"
    dst = ASSETS / "textures/item" / f"{mid}_ingot.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(src, dst)


def clear_own_ingot_assets(mid):
    """A material switched to an existing ingot: drop the now-unused icon."""
    (ASSETS / f"textures/item/{mid}_ingot.png").unlink(missing_ok=True)


def clear_own_gem_assets(mid):
    """A material is no longer a gem: drop the now-unused mineral icon."""
    (ASSETS / f"textures/item/{mid}.png").unlink(missing_ok=True)


def own_product_reachable(material):
    """Whether our own ``<id>_ingot`` can ever be the smelting result.

    Gem/mineral entries (``gems``) never own a fallback item, so they are not
    reachable here.  An explicit ``ingot`` means we never register one; an
    unconditional ``ingots`` candidate always wins too.
    """
    if "gems" in material:
        return False
    explicit = material.get("ingot")
    if explicit and not explicit.startswith("#"):
        return False
    for candidate in material.get("ingots", []):
        if isinstance(candidate, dict) and candidate.get("item") and candidate.get("mod") is None:
            return False
    return True


def gem_mod(material):
    """The supporting mod for a `gems` material, or None for metals."""
    if "gems" not in material:
        return None
    return next((c.get("mod") for c in material.get("gems", []) if c.get("mod")), None)


def hammer_table(mid, kind, mod=None):
    """The hand-written hammer crush rule: gravel/sand drop 4-6 pieces, dust itself.

    Mod-gated `gems` entries carry a root `mod`: the block does not exist without
    that mod, so the hammer table must be skipped instead of logging an unknown item.
    """
    if kind == "gravel":
        table = {"input": f"{MOD_ID}:{mid}_ore_gravel",
                 "result": f"{MOD_ID}:{mid}_crushed", "min": 4, "max": 6}
    elif kind == "sand":
        table = {"input": f"{MOD_ID}:{mid}_ore_sand",
                 "result": f"{MOD_ID}:{mid}_powdered", "min": 4, "max": 6}
    else:
        # Hammering ore dust does not refine it further: the block simply drops
        # itself instead of being lost to a wrong tool.
        table = {"input": f"{MOD_ID}:{mid}_ore_dust", "result": f"{MOD_ID}:{mid}_ore_dust"}
    if mod:
        table["mod"] = mod
    return table


def natural_hammer_table(mid, mod=None, tag=None):
    """A world-generated ore block crushes into 4-6 broken pieces of our chain.

    The input is the loader's common ore tag (`c:ores/<id>` / `forge:ores/<id>`),
    so vanilla iron/gold/copper and every mod that tags its ores are covered
    without naming blocks. Our own ore gravel/sand/dust blocks are in the same
    tag; they already have a concrete rule, and a concrete rule always wins over
    a tag (see HammerRecipes.putIfAbsent), so they keep their own outputs.
    """
    table = {"input": "#" + TARGET.common_ref(f"ores/{tag or mid}"),
             "result": f"{MOD_ID}:{mid}_broken", "min": 4, "max": 6}
    if mod:
        table["mod"] = mod
    return table


# Extreme Reactors spells its yellorium ore "yellorite": the blocks live in
# `ores/yellorite`, not `ores/yellorium` (our own blocks use the material id), so
# also read the alias tag. Its stone variant is tagged as uranium as well, and the
# 1.20.1 build does not tag the deepslate variant at all. Concrete rules beat
# tags, so pin both ores to the yellorium chain instead of letting file order or a
# missing tag decide.
TAG_ALIASES = {"yellorium": ("yellorite",)}
YELLORITE_PINS = (
    ("bigreactors_yellorite_ore", "bigreactors:yellorite_ore"),
    ("bigreactors_deepslate_yellorite_ore", "bigreactors:deepslate_yellorite_ore"),
)


def yellorite_pin(block):
    return {
        "input": block,
        "result": f"{MOD_ID}:yellorium_broken",
        "min": 4,
        "max": 6,
        "mod": "bigreactors",
    }


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--out", type=Path, default=None,
                        help="write the resource tree here instead of src/main/resources")
    parser.add_argument("--target", choices=data_target.TARGETS, default=data_target.DEFAULT,
                        help="common tag namespace: c: (1.21.1) / forge: (1.20.1)")
    args = parser.parse_args(argv)

    global RES, ASSETS, TARGET
    TARGET = data_target.get(args.target)
    if args.out is not None:
        RES = args.out
        ASSETS = RES / "assets/exnihilosatellitium"

    # Language files are hand-edited copy: merge on top of the source file.
    lang_dir = SOURCE / "assets" / MOD_ID / "lang"
    lang_en = json.load(open(lang_dir / "en_us.json", encoding="utf-8"))
    lang_zh = json.load(open(lang_dir / "zh_cn.json", encoding="utf-8"))

    for material in MATERIALS:
        mid, en = material["id"], material["name"]["en_us"]
        zh = material["name"].get("zh_cn", en)
        for stage in STAGES:
            ensure_item_texture(mid, stage)
            lang_en.setdefault(f"item.exnihilosatellitium.{mid}_{stage}", f"{en} {stage.capitalize()} Ore")
            lang_zh.setdefault(f"item.exnihilosatellitium.{mid}_{stage}", f"{STAGE_ZH[stage]}{zh}矿")

        if "gems" in material:
            # Gem/mineral entries are mod-only: no own item, no own icon, no
            # "<id>" lang key.  This also cleans up a previous fallback.
            clear_own_ingot_assets(mid)
            clear_own_gem_assets(mid)
            lang_en.pop(f"item.exnihilosatellitium.{mid}", None)
            lang_zh.pop(f"item.exnihilosatellitium.{mid}", None)
            lang_en.pop(f"item.exnihilosatellitium.{mid}_ingot", None)
            lang_zh.pop(f"item.exnihilosatellitium.{mid}_ingot", None)
        elif own_product_reachable(material):
            ensure_ingot_texture(mid)
            lang_en.setdefault(f"item.exnihilosatellitium.{mid}_ingot", f"{en} Ingot")
            lang_zh.setdefault(f"item.exnihilosatellitium.{mid}_ingot", f"{zh}锭")
            clear_own_gem_assets(mid)
            lang_en.pop(f"item.exnihilosatellitium.{mid}", None)
            lang_zh.pop(f"item.exnihilosatellitium.{mid}", None)
        else:
            clear_own_ingot_assets(mid)
            clear_own_gem_assets(mid)
            lang_en.pop(f"item.exnihilosatellitium.{mid}_ingot", None)
            lang_zh.pop(f"item.exnihilosatellitium.{mid}_ingot", None)
            lang_en.pop(f"item.exnihilosatellitium.{mid}", None)
            lang_zh.pop(f"item.exnihilosatellitium.{mid}", None)

        mod = gem_mod(material)
        for kind in KINDS:
            write_json(RES / f"data/{MOD_ID}/hammer/{mid}_ore_{kind}.json",
                       hammer_table(mid, kind, mod))
            lang_en.setdefault(f"block.exnihilosatellitium.{mid}_ore_{kind}",
                               f"{en} Ore {kind.capitalize()}")
            lang_zh.setdefault(f"block.exnihilosatellitium.{mid}_ore_{kind}",
                               f"{zh}矿{KIND_ZH[kind]}")
        # A natural (world-generated) ore block, not one of our ore blocks: the
        # input is the loader's common ore tag, so no new lang key is needed.
        write_json(RES / f"data/{MOD_ID}/hammer/{mid}_ore_natural.json",
                   natural_hammer_table(mid, mod))
        for alias in TAG_ALIASES.get(mid, ()):
            write_json(RES / f"data/{MOD_ID}/hammer/{mid}_ore_natural_{alias}.json",
                       natural_hammer_table(mid, mod, tag=alias))

    for name, block in YELLORITE_PINS:
        write_json(RES / f"data/{MOD_ID}/hammer/{name}.json", yellorite_pin(block))
    write_json(ASSETS / "lang/en_us.json", dict(sorted(lang_en.items())))
    write_json(ASSETS / "lang/zh_cn.json", dict(sorted(lang_zh.items())))
    print(f"generated textures, hammer tables and lang for {len(MATERIALS)} materials")


if __name__ == "__main__":
    main()
