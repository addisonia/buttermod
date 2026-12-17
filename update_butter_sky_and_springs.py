#!/usr/bin/env python3
"""Part 4 Final: Locatable Butter Temple, Hot Creams, Floaters, Deep Fried, Bird/Food/Bottle Textures & README.md."""

from __future__ import annotations

import json
import random
from pathlib import Path
from PIL import Image

ROOT = Path(".")
RES = Path("src/main/resources")
ASSETS = RES / "assets/buttermod"
DATA = RES / "data/buttermod"
MC_DATA = RES / "data/minecraft"

Color = tuple[int, int, int, int]
FENCE = "`" * 3


def write_json(path: Path, obj: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
    print(f"wrote {path}")


def save_png(img: Image.Image, rel_path: str) -> None:
    out = ASSETS / "textures" / rel_path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    print(f"wrote {out}")


def clamp(v: float, lo: int = 0, hi: int = 255) -> int:
    return max(lo, min(hi, int(round(v))))


def rgba(hex_str: str, alpha: int = 255) -> Color:
    h = hex_str.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), alpha)


def lerp(c1: Color, c2: Color, t: float) -> Color:
    t = max(0.0, min(1.0, t))
    return (
        clamp(c1[0] + (c2[0] - c1[0]) * t),
        clamp(c1[1] + (c2[1] - c1[1]) * t),
        clamp(c1[2] + (c2[2] - c1[2]) * t),
        clamp(c1[3] + (c2[3] - c1[3]) * t),
    )


def shade(c: Color, delta: int) -> Color:
    return (clamp(c[0] + delta), clamp(c[1] + delta), clamp(c[2] + delta), c[3])


def fill_rect(img: Image.Image, x: int, y: int, w: int, h: int, color: Color) -> None:
    px = img.load()
    iw, ih = img.size
    for yy in range(max(0, y), min(ih, y + h)):
        for xx in range(max(0, x), min(iw, x + w)):
            px[xx, yy] = color


def draw_grid(rows: list[str], pal: dict[str, Color]) -> Image.Image:
    h = len(rows)
    w = len(rows[0])
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = pal[ch]
    return img


def paint_box_uv(img: Image.Image, u: int, v: int, w: int, h: int, d: int,
                 top_c: Color, bot_c: Color, side_c: Color, rng: random.Random) -> None:
    px = img.load()
    faces = [
        (u + d, v, w, d, top_c),
        (u + d + w, v, w, d, bot_c),
        (u, v + d, d, h, side_c),
        (u + d, v + d, w, h, side_c),
        (u + d + w, v + d, d, h, side_c),
        (u + 2 * d + w, v + d, w, h, side_c),
    ]
    for fx, fy, fw, fh, col in faces:
        for yy in range(fy, fy + fh):
            for xx in range(fx, fx + fw):
                if 0 <= xx < img.width and 0 <= yy < img.height:
                    px[xx, yy] = shade(col, rng.randint(-6, 6))


# =============================================================================
# 1. DIMENSION TYPE (BED NAUSEA), FLUID TAGS & DEEP FRIED ADVANCEMENT
# =============================================================================

def write_dimension_type_tags_and_advancement() -> None:
    # Ensure bed_works is true so players can lie down for 3s before waking up nauseous
    dt_path = DATA / "dimension_type/butter_dimension.json"
    if dt_path.exists():
        dt = json.loads(dt_path.read_text(encoding="utf-8"))
        dt["bed_works"] = True
        write_json(dt_path, dt)

    # Fluid tags (include Hot Cream & Whole Milk in #minecraft:water for smooth swimming)
    write_json(MC_DATA / "tags/fluid/water.json", {
        "replace": False,
        "values": [
            "buttermod:melted_butter",
            "buttermod:flowing_melted_butter",
            "buttermod:liquid_milk",
            "buttermod:flowing_liquid_milk",
            "buttermod:hot_cream",
            "buttermod:flowing_hot_cream",
        ],
    })
    write_json(DATA / "tags/fluid/whole_milk.json", {
        "replace": False,
        "values": ["buttermod:liquid_milk", "buttermod:flowing_liquid_milk"],
    })
    write_json(DATA / "tags/fluid/hot_cream.json", {
        "replace": False,
        "values": ["buttermod:hot_cream", "buttermod:flowing_hot_cream"],
    })

    # Advancement #12: "Deep Fried" (triggered when jumping into a Hot Creams spring)
    write_json(DATA / "advancement/deep_fried.json", {
        "parent": "buttermod:big_dairy",
        "display": {
            "icon": {"id": "buttermod:deep_fried_chicken"},
            "title": "Deep Fried",
            "description": "Jump straight into a steaming Hot Creams spring.",
            "frame": "task",
            "show_toast": True,
            "announce_to_chat": True,
            "hidden": False,
        },
        "criteria": {
            "done": {"trigger": "minecraft:impossible"},
        },
    })


# =============================================================================
# 2. LOCATABLE BUTTER TEMPLE STRUCTURE + HOT CREAMS & FLOATERS BIOMES
# =============================================================================

def write_worldgen() -> None:
    # Locatable Butter Temple Structure (/locate structure buttermod:butter_temple)
    write_json(DATA / "tags/worldgen/biome/has_structure/butter_temple.json", {
        "values": ["buttermod:butter_mountain"],
    })
    write_json(DATA / "worldgen/structure/butter_temple.json", {
        "type": "buttermod:butter_temple",
        "biomes": "#buttermod:has_structure/butter_temple",
        "step": "surface_structures",
        "spawn_overrides": {},
    })
    write_json(DATA / "worldgen/structure_set/butter_temple.json", {
        "structures": [
            {"structure": "buttermod:butter_temple", "weight": 1},
        ],
        "placement": {
            "type": "minecraft:random_spread",
            "salt": 84729104,
            "spacing": 14,
            "separation": 6,
        },
    })

    # Configured & Placed features for Hot Springs and Floating Butter Islands
    write_json(DATA / "worldgen/configured_feature/hot_spring.json", {
        "type": "buttermod:hot_spring",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/hot_spring.json", {
        "feature": "buttermod:hot_spring",
        "placement": [
            {"type": "minecraft:count", "count": 2},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
            {"type": "minecraft:biome"},
        ],
    })

    write_json(DATA / "worldgen/configured_feature/floating_butter_island.json", {
        "type": "buttermod:floating_butter_island",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/floating_butter_island.json", {
        "feature": "buttermod:floating_butter_island",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 2},
            {"type": "minecraft:count", "count": 1},
            {"type": "minecraft:biome"},
        ],
    })

    underground_ores = [
        "buttermod:ore_condensed_butter",
        "buttermod:ore_ultra_condensed_butter",
        "buttermod:ore_carbonized_butter",
        "buttermod:ore_butter",
    ]
    land_carvers = {"air": ["buttermod:butter_cave", "buttermod:butter_cave_deep"]}

    # New Biome #12: Hot Creams (steaming hot-springs terraces where meat deep-fries)
    write_json(DATA / "worldgen/biome/hot_creams.json", {
        "has_precipitation": False,
        "temperature": 1.4,
        "downfall": 0.4,
        "effects": {
            "sky_color": 16565134,
            "fog_color": 16769994,
            "water_color": 16771496,
            "water_fog_color": 14533500,
            "grass_color": 15254855,
            "foliage_color": 14530356,
            "particle": {
                "options": {"type": "minecraft:white_ash"},
                "probability": 0.022,
            },
            "mood_sound": {
                "sound": "minecraft:ambient.cave",
                "tick_delay": 5500,
                "block_search_extent": 8,
                "offset": 2.0,
            },
        },
        "spawners": {
            "ambient": [],
            "axolotls": [],
            "creature": [
                {"type": "buttermod:cream_cow", "weight": 6, "minCount": 1, "maxCount": 3},
                {"type": "buttermod:butter_slug", "weight": 6, "minCount": 1, "maxCount": 3},
            ],
            "misc": [],
            "monster": [],
            "underground_water_creature": [],
            "water_ambient": [],
            "water_creature": [],
        },
        "spawn_costs": {},
        "carvers": land_carvers,
        "features": [
            [],
            ["buttermod:hot_spring"],
            [], [], [], [],
            underground_ores,
        ],
    })

    # New Biome #13: Floaters (Avatar/Aether-like floating butter chunks + melted butter waterfalls)
    write_json(DATA / "worldgen/biome/floaters.json", {
        "has_precipitation": False,
        "temperature": 0.6,
        "downfall": 0.5,
        "effects": {
            "sky_color": 13493496,
            "fog_color": 15987930,
            "water_color": 16171840,
            "water_fog_color": 12751120,
            "grass_color": 13231720,
            "foliage_color": 13885016,
            "particle": {
                "options": {"type": "minecraft:spore_blossom_air"},
                "probability": 0.015,
            },
            "mood_sound": {
                "sound": "minecraft:ambient.cave",
                "tick_delay": 6000,
                "block_search_extent": 8,
                "offset": 2.0,
            },
        },
        "spawners": {
            "ambient": [],
            "axolotls": [],
            "creature": [
                {"type": "buttermod:fatty_falcon", "weight": 10, "minCount": 1, "maxCount": 2},
                {"type": "buttermod:butterbee", "weight": 10, "minCount": 2, "maxCount": 4},
            ],
            "misc": [],
            "monster": [],
            "underground_water_creature": [],
            "water_ambient": [],
            "water_creature": [],
        },
        "spawn_costs": {},
        "carvers": land_carvers,
        "features": [
            [], [],
            ["buttermod:floating_butter_island"],
            [], [], [],
            underground_ores,
        ],
    })

    # Update Butter Mountain: remove old butter_temple feature (now a locatable structure!), add Cream Crows & Fatty Falcons
    bm_path = DATA / "worldgen/biome/butter_mountain.json"
    if bm_path.exists():
        bm = json.loads(bm_path.read_text(encoding="utf-8"))
        bm["spawners"]["creature"] = [
            {"type": "buttermod:cream_crow", "weight": 16, "minCount": 2, "maxCount": 5},
            {"type": "buttermod:fatty_falcon", "weight": 6, "minCount": 1, "maxCount": 2},
        ]
        feats = bm.get("features", [])
        if len(feats) > 2:
            feats[2] = [f for f in feats[2] if f != "buttermod:butter_temple"]
        bm["features"] = feats
        write_json(bm_path, bm)

    # Add Fatty Falcon spawns to open sky biomes where they soar and prey on Butter Slugs
    for bname, weight in (
        ("butter_bay", 6),
        ("margarine_meadows", 6),
        ("forested_fields", 6),
        ("creamy_cliffs", 7),
        ("salty_spines", 5),
    ):
        bpath = DATA / f"worldgen/biome/{bname}.json"
        if not bpath.exists():
            continue
        b = json.loads(bpath.read_text(encoding="utf-8"))
        creatures = [e for e in b["spawners"].get("creature", []) if e["type"] != "buttermod:fatty_falcon"]
        creatures.append({"type": "buttermod:fatty_falcon", "weight": weight, "minCount": 1, "maxCount": 2})
        b["spawners"]["creature"] = creatures
        write_json(bpath, b)

    # Update 13-biome dimension layout seamlessly across (continentalness, temperature, humidity, depth)
    def biome_entry(biome_id: str, cont: list[float], temp: list[float],
                    hum: list[float], depth: list[float]) -> dict:
        return {
            "biome": biome_id,
            "parameters": {
                "continentalness": cont,
                "temperature": temp,
                "humidity": hum,
                "erosion": [-1.0, 1.0],
                "weirdness": [-1.0, 1.0],
                "depth": depth,
                "offset": 0.0,
            },
        }

    write_json(DATA / "dimension/butter_dimension.json", {
        "type": "buttermod:butter_dimension",
        "generator": {
            "type": "minecraft:noise",
            "settings": "buttermod:butter_dimension",
            "biome_source": {
                "type": "minecraft:multi_noise",
                "biomes": [
                    # Oceans
                    biome_entry("buttermod:dark_butter_sea", [-1.0, -0.45], [-1.0, 1.0], [-1.0, 1.0], [0.0, 0.82]),
                    biome_entry("buttermod:deep_butter_sea", [-0.45, -0.24], [-1.0, 1.0], [-1.0, 1.0], [0.0, 0.48]),
                    biome_entry("buttermod:butter_sea", [-0.24, -0.06], [-1.0, 1.0], [-1.0, 1.0], [0.0, 0.35]),
                    # Lowlands: Butter Bay, Butter Block, Floaters (humid lowlands -> dramatic sky islands above lakes)
                    biome_entry("buttermod:butter_bay", [-0.06, 0.14], [-1.0, 0.18], [-1.0, 0.28], [0.0, 0.22]),
                    biome_entry("buttermod:floaters", [-0.06, 0.14], [-1.0, 0.18], [0.28, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [-0.06, 0.14], [0.18, 1.0], [-1.0, 0.28], [0.0, 0.22]),
                    biome_entry("buttermod:hot_creams", [-0.06, 0.14], [0.18, 1.0], [0.28, 1.0], [0.0, 0.22]),
                    # Midlands: Salty Spines, Margarine Meadows, Forested Fields, Butter Block, Hot Creams, Floaters
                    biome_entry("buttermod:salty_spines", [0.14, 0.34], [-1.0, -0.20], [-1.0, 0.20], [0.0, 0.22]),
                    biome_entry("buttermod:floaters", [0.14, 0.34], [-1.0, -0.20], [0.20, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:margarine_meadows", [0.14, 0.34], [-0.20, 0.18], [-1.0, 0.05], [0.0, 0.22]),
                    biome_entry("buttermod:forested_fields", [0.14, 0.34], [-0.20, 0.18], [0.05, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [0.14, 0.34], [0.18, 1.0], [-1.0, 0.12], [0.0, 0.22]),
                    biome_entry("buttermod:hot_creams", [0.14, 0.34], [0.18, 1.0], [0.12, 1.0], [0.0, 0.22]),
                    # Highlands: Salty Spines, Creamy Cliffs, rare Butter Mountain (with locatable Butter Temple)
                    biome_entry("buttermod:salty_spines", [0.34, 1.0], [-1.0, -0.22], [-1.0, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:creamy_cliffs", [0.34, 1.0], [-0.22, 0.42], [-1.0, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_mountain", [0.34, 1.0], [0.42, 1.0], [-1.0, 1.0], [0.0, 0.22]),
                    # Underground Butter Caves beneath everything
                    biome_entry("buttermod:butter_caves", [-0.06, 1.0], [-1.0, 1.0], [-1.0, 1.0], [0.22, 1.0]),
                    biome_entry("buttermod:butter_caves", [-0.24, -0.06], [-1.0, 1.0], [-1.0, 1.0], [0.35, 1.0]),
                    biome_entry("buttermod:butter_caves", [-0.45, -0.24], [-1.0, 1.0], [-1.0, 1.0], [0.48, 1.0]),
                    biome_entry("buttermod:butter_caves", [-1.0, -0.45], [-1.0, 1.0], [-1.0, 1.0], [0.82, 1.0]),
                ],
            },
        },
    })

    # Add Hot Creams & Floaters surface rules to noise_settings/butter_dimension.json
    ns_path = DATA / "worldgen/noise_settings/butter_dimension.json"
    ns = json.loads(ns_path.read_text(encoding="utf-8"))

    hot_creams_rule = {
        "type": "minecraft:condition",
        "if_true": {"type": "minecraft:biome", "biome_is": ["buttermod:hot_creams"]},
        "then_run": {
            "type": "minecraft:sequence",
            "sequence": [
                {
                    "type": "minecraft:condition",
                    "if_true": {
                        "type": "minecraft:stone_depth",
                        "offset": 0,
                        "add_surface_depth": False,
                        "secondary_depth_range": 0,
                        "surface_type": "floor",
                    },
                    "then_run": {
                        "type": "minecraft:sequence",
                        "sequence": [
                            {
                                "type": "minecraft:condition",
                                "if_true": {
                                    "type": "minecraft:noise_threshold",
                                    "noise": "minecraft:surface",
                                    "min_threshold": 0.28,
                                    "max_threshold": 1.0,
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:whipped_cream_block"},
                                },
                            },
                            {
                                "type": "minecraft:condition",
                                "if_true": {
                                    "type": "minecraft:noise_threshold",
                                    "noise": "minecraft:surface",
                                    "min_threshold": -0.22,
                                    "max_threshold": 0.28,
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:creamy_stone"},
                                },
                            },
                            {
                                "type": "minecraft:block",
                                "result_state": {"Name": "buttermod:soft_butter"},
                            },
                        ],
                    },
                },
                {
                    "type": "minecraft:condition",
                    "if_true": {
                        "type": "minecraft:stone_depth",
                        "offset": 0,
                        "add_surface_depth": True,
                        "secondary_depth_range": 0,
                        "surface_type": "floor",
                    },
                    "then_run": {
                        "type": "minecraft:block",
                        "result_state": {"Name": "buttermod:creamy_stone"},
                    },
                },
            ],
        },
    }

    floaters_rule = {
        "type": "minecraft:condition",
        "if_true": {"type": "minecraft:biome", "biome_is": ["buttermod:floaters"]},
        "then_run": {
            "type": "minecraft:sequence",
            "sequence": [
                {
                    "type": "minecraft:condition",
                    "if_true": {
                        "type": "minecraft:stone_depth",
                        "offset": 0,
                        "add_surface_depth": False,
                        "secondary_depth_range": 0,
                        "surface_type": "floor",
                    },
                    "then_run": {
                        "type": "minecraft:sequence",
                        "sequence": [
                            {
                                "type": "minecraft:condition",
                                "if_true": {
                                    "type": "minecraft:noise_threshold",
                                    "noise": "minecraft:surface",
                                    "min_threshold": 0.15,
                                    "max_threshold": 1.0,
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:margarine_turf"},
                                },
                            },
                            {
                                "type": "minecraft:block",
                                "result_state": {"Name": "buttermod:soft_butter"},
                            },
                        ],
                    },
                },
                {
                    "type": "minecraft:condition",
                    "if_true": {
                        "type": "minecraft:stone_depth",
                        "offset": 0,
                        "add_surface_depth": True,
                        "secondary_depth_range": 0,
                        "surface_type": "floor",
                    },
                    "then_run": {
                        "type": "minecraft:block",
                        "result_state": {"Name": "buttermod:hardened_butter"},
                    },
                },
            ],
        },
    }

    for entry in ns["surface_rule"]["sequence"]:
        if entry.get("if_true", {}).get("type") == "minecraft:above_preliminary_surface":
            inner = [
                r for r in entry["then_run"]["sequence"]
                if not any(b in r.get("if_true", {}).get("biome_is", [])
                           for b in ("buttermod:hot_creams", "buttermod:floaters"))
            ]
            inner.extend([hot_creams_rule, floaters_rule])
            entry["then_run"]["sequence"] = inner
            break

    write_json(ns_path, ns)


# =============================================================================
# 3. LOOT TABLES, BLOCKSTATES, MODELS & LANG
# =============================================================================

def write_loot_models_and_lang() -> None:
    def loot_inc(lo: float, hi: float) -> dict:
        return {
            "function": "minecraft:enchanted_count_increase",
            "enchantment": "minecraft:looting",
            "count": {"type": "minecraft:uniform", "min": lo, "max": hi},
        }

    # Cream Crow & Fatty Falcon loot tables
    write_json(DATA / "loot_table/entities/cream_crow.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "minecraft:feather",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}},
                        loot_inc(0.0, 1.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "conditions": [{"condition": "minecraft:random_chance", "chance": 0.5}],
                "entries": [{"type": "minecraft:item", "name": "buttermod:butterball"}],
            },
        ],
        "random_sequence": "buttermod:entities/cream_crow",
    })

    write_json(DATA / "loot_table/entities/fatty_falcon.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "minecraft:feather",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0}},
                        loot_inc(0.0, 1.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:butterball",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}},
                        loot_inc(0.0, 1.0),
                    ],
                }],
            },
        ],
        "random_sequence": "buttermod:entities/fatty_falcon",
    })

    # Hot Cream liquid blockstate & particle model
    write_json(ASSETS / "blockstates/hot_cream.json", {
        "variants": {"": {"model": "buttermod:block/hot_cream"}},
    })
    write_json(ASSETS / "models/block/hot_cream.json", {
        "textures": {"particle": "buttermod:block/hot_cream_still"},
    })

    # Item models
    gen_items = (
        "whole_milk_bucket",
        "hot_cream_bucket",
        "butter_bottle",
        "deep_fried_beef",
        "deep_fried_porkchop",
        "deep_fried_chicken",
        "deep_fried_mutton",
        "deep_fried_rabbit",
        "deep_fried_fish",
        "deep_fried_butterfish",
    )
    for item in gen_items:
        write_json(ASSETS / f"models/item/{item}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"buttermod:item/{item}"},
        })

    for egg in ("cream_crow_spawn_egg", "fatty_falcon_spawn_egg"):
        write_json(ASSETS / f"models/item/{egg}.json", {
            "parent": "minecraft:item/template_spawn_egg",
        })

    # Language updates
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "block.buttermod.liquid_milk": "Whole Milk",
        "block.buttermod.hot_cream": "Hot Cream",
        "item.buttermod.whole_milk_bucket": "Bucket of Whole Milk",
        "item.buttermod.hot_cream_bucket": "Bucket of Hot Cream",
        "item.buttermod.butter_bottle": "Bottle of Butter",
        "item.buttermod.deep_fried_beef": "Deep Fried Steak",
        "item.buttermod.deep_fried_porkchop": "Deep Fried Porkchop",
        "item.buttermod.deep_fried_chicken": "Deep Fried Chicken",
        "item.buttermod.deep_fried_mutton": "Deep Fried Mutton",
        "item.buttermod.deep_fried_rabbit": "Deep Fried Rabbit",
        "item.buttermod.deep_fried_fish": "Deep Fried Fish",
        "item.buttermod.deep_fried_butterfish": "Deep Fried Butterfish",
        "item.buttermod.cream_crow_spawn_egg": "Cream Crow Spawn Egg",
        "item.buttermod.fatty_falcon_spawn_egg": "Fatty Falcon Spawn Egg",
        "entity.buttermod.cream_crow": "Cream Crow",
        "entity.buttermod.fatty_falcon": "Fatty Falcon",
        "entity.buttermod.thrown_butterball": "Butterball",
        "biome.buttermod.hot_creams": "Hot Creams",
        "biome.buttermod.floaters": "Floaters",
    })
    write_json(lang_path, lang)


# =============================================================================
# 4. PIXEL ART: BUCKETS, BOTTLE, DEEP-FRIED MEATS, FLUID PARTICLES & BIRDS
# =============================================================================

def make_exact_vanilla_bucket(c1: str, c2: str, c3: str, c4: str) -> Image.Image:
    pal = {
        "o": rgba("#434343"),
        "s": rgba("#6B6B6B"),
        "m": rgba("#9E9E9E"),
        "l": rgba("#D0D0D0"),
        "w": rgba("#F2F2F2"),
        "1": rgba(c1),
        "2": rgba(c2),
        "3": rgba(c3),
        "4": rgba(c4),
    }
    return draw_grid([
        "................",
        ".....oooooo.....",
        "...oollmmssso...",
        "..ol11122223so..",
        ".ol1122223334so.",
        ".omw22233344smo.",
        ".omlw33444ssmo..",
        "..omllwwwwssmo..",
        "..osmlmmmmmsmo..",
        "..osmlmmmmmsmo..",
        "..osmlmmmmmsmo..",
        "...osmlmmmsmo...",
        "...osmlmmmsmo...",
        "....osmmmsso....",
        ".....oooooo.....",
        "................",
    ], pal)


def make_textures() -> None:
    # Fluid particle textures (prevents missing-texture warnings for liquid_milk & hot_cream)
    rng = random.Random(501)
    for fname, base_cols in (
        ("block/milk_still.png", [rgba("#FFFDF5"), rgba("#F7F3E6"), rgba("#FFFFFF")]),
        ("block/hot_cream_still.png", [rgba("#FFF0BE"), rgba("#FFE296"), rgba("#FFF7D6")]),
    ):
        img = Image.new("RGBA", (16, 16))
        px = img.load()
        for y in range(16):
            for x in range(16):
                px[x, y] = shade(rng.choice(base_cols), rng.randint(-4, 4))
        save_png(img, fname)

    # Whole Milk Bucket & Hot Cream Bucket (exact vanilla bucket silhouette)
    save_png(make_exact_vanilla_bucket("#FFFFFF", "#F7F4E8", "#E6DFCB", "#CFC5AE"), "item/whole_milk_bucket.png")
    save_png(make_exact_vanilla_bucket("#FFFBE0", "#FFE9A8", "#F0CA73", "#CFA148"), "item/hot_cream_bucket.png")

    # Bottle of Butter (classic Minecraft glass bottle + wooden cork + glossy golden butter)
    bot_pal = {
        "o": rgba("#4D565E"),
        "g": rgba("#B8D3E6"),
        "w": rgba("#EBF5FC"),
        "c": rgba("#8C5D30"),
        "k": rgba("#5E3A1A"),
        "h": rgba("#FFF7B5"),
        "y": rgba("#FFE04F"),
        "m": rgba("#EDA91D"),
        "d": rgba("#BA7A10"),
    }
    save_png(draw_grid([
        "................",
        "......cccc......",
        "......kkkk......",
        ".....oggggo.....",
        "......oggo......",
        ".....ogwwgo.....",
        "....oghyyygo....",
        "...oghyyyymgo...",
        "...ogyyyymmgo...",
        "...ogyyymmmgo...",
        "...ogymmmmmgo...",
        "...ogmmmmddgo...",
        "....ogmdddgo....",
        ".....oggggo.....",
        "......oooo......",
        "................",
    ], bot_pal), "item/butter_bottle.png")

    # Crispy golden-battered Deep Fried Meats (7 distinct silhouettes)
    fry = {
        "o": rgba("#5E3108"),  # dark fried crust outline
        "d": rgba("#9C5210"),  # deep golden-brown batter
        "m": rgba("#CC7719"),  # golden crisp batter
        "l": rgba("#EB9F28"),  # bright crispy highlight
        "h": rgba("#FFD359"),  # glistening butter-fried crunch
        "b": rgba("#F5ECD8"),  # bone
        "k": rgba("#C9BEAA"),  # bone shadow
    }
    save_png(draw_grid([
        "................",
        "................",
        ".....oooooo.....",
        "...oollhllmoo...",
        "..ollhllmmmdmo..",
        "..olllmmmmmddo..",
        ".oolmmhmmmmmdoo.",
        ".olmmmmlmmmmddo.",
        ".ommmmmmmmmmddo.",
        "..ommmmmmmdddo..",
        "..oommmmmdddoo..",
        "...ooddddddoo...",
        ".....oooooo.....",
        "................",
        "................",
        "................",
    ], fry), "item/deep_fried_beef.png")

    save_png(draw_grid([
        "................",
        "................",
        "......ooooo.....",
        "....oollhlloo...",
        "...ollhllmmmdo..",
        "..oolllmmmmmdo..",
        "..olmmmmmmmddo..",
        ".oolmmhmmmdddo..",
        ".olmmmmmmddoo...",
        ".ommmmmmddo.....",
        "..ommmmddo......",
        "...oodddo.......",
        ".....ooo........",
        "................",
        "................",
        "................",
    ], fry), "item/deep_fried_porkchop.png")

    save_png(draw_grid([
        "................",
        "................",
        ".......ooooo....",
        ".....oolhllmoo..",
        "....ollhllmmmdo.",
        "....olllmmmmmdo.",
        "....ommmhmmmddo.",
        ".....ommmmmddo..",
        ".....oommmddo...",
        "....obbooddo....",
        "...obkb.ooo.....",
        "..obkb..........",
        "..okk...........",
        "................",
        "................",
        "................",
    ], fry), "item/deep_fried_chicken.png")

    save_png(draw_grid([
        "................",
        "................",
        "....oooooo......",
        "...ollhllmoo....",
        "..ollhllmmmdo...",
        "..olllmmmmmdo...",
        "...ommmmmmmddo..",
        "...oommhhmmddo..",
        ".....ommmmmddo..",
        "......oommddbo..",
        "........oobkbo..",
        "..........okk...",
        "................",
        "................",
        "................",
        "................",
    ], fry), "item/deep_fried_mutton.png")

    save_png(draw_grid([
        "................",
        "................",
        ".....oooo.......",
        "....ollhloo.....",
        "...ollhllmmo....",
        "...olllmmmdo....",
        "....ommmmddo....",
        "....oommmdbo....",
        ".....oomdbko....",
        ".......obko.....",
        ".......oko......",
        "................",
        "................",
        "................",
        "................",
        "................",
    ], fry), "item/deep_fried_rabbit.png")

    save_png(draw_grid([
        "................",
        "................",
        "................",
        "........oooo....",
        "......oolhlloo..",
        "..oo.ollhllmmmo.",
        ".olmolllmmmmmmdo",
        ".ommmmmmhmmmmddo",
        ".odmmmmmmmmmddo.",
        "..oooodmmmddoo..",
        "......oodddo....",
        "........ooo.....",
        "................",
        "................",
        "................",
        "................",
    ], fry), "item/deep_fried_fish.png")

    bfry = {**fry, "h": rgba("#FFF394"), "l": rgba("#F7BE36")}
    save_png(draw_grid([
        "................",
        "................",
        ".........oo.....",
        ".......oollo....",
        ".....oolhhlloo..",
        "..oo.olhhllmmmo.",
        ".olmolhllmmmmmdo",
        ".omhmmmmhhmmmddo",
        ".odmmmmmmmmmddo.",
        "..oooodmmmddoo..",
        "......oodddo....",
        "........ooo.....",
        "................",
        "................",
        "................",
        "................",
    ], bfry), "item/deep_fried_butterfish.png")

    # Cream Crow (64x32 matching CreamCrowModel: pure white crow with golden beak & feet)
    crow = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    rng = random.Random(505)
    w_hi = rgba("#FFFFFF")
    w_mid = rgba("#F7F2E4")
    w_sh = rgba("#E3D9C1")
    gold_hi = rgba("#FFE04F")
    gold_lo = rgba("#D99B16")

    paint_box_uv(crow, 0, 0, 5, 5, 8, w_hi, w_sh, w_mid, rng)
    paint_box_uv(crow, 28, 0, 4, 4, 4, w_hi, w_sh, w_mid, rng)
    # Glossy black crow eyes on sides of head (28,4 4x4 & 36,4 4x4)
    crow.putpixel((29, 5), rgba("#161412"))
    crow.putpixel((38, 5), rgba("#161412"))
    crow.putpixel((29, 4), rgba("#FFFFFF"))
    crow.putpixel((38, 4), rgba("#FFFFFF"))
    # Bright golden beak (46,0 2x2x3)
    paint_box_uv(crow, 46, 0, 2, 2, 3, gold_hi, gold_lo, gold_hi, rng)
    # Tail & wings (white with subtle creamy feather tips)
    paint_box_uv(crow, 28, 10, 4, 1, 5, w_hi, w_sh, w_mid, rng)
    paint_box_uv(crow, 0, 15, 6, 1, 5, w_hi, w_sh, w_mid, rng)
    paint_box_uv(crow, 24, 18, 6, 1, 5, w_hi, w_sh, w_mid, rng)
    # Golden crow legs (48,10 & 54,10)
    paint_box_uv(crow, 48, 10, 1, 3, 1, gold_hi, gold_lo, gold_lo, rng)
    paint_box_uv(crow, 54, 10, 1, 3, 1, gold_hi, gold_lo, gold_lo, rng)
    save_png(crow, "entity/cream_crow.png")

    # Fatty Falcon (128x64 matching FattyFalconModel: gray & yellowish golden-eagle raptor)
    fal = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
    px = fal.load()
    rng = random.Random(506)
    g_dk = rgba("#5E5C54")       # slate eagle gray
    g_mid = rgba("#827F73")      # warm feather gray
    y_gold = rgba("#EBC244")     # golden-eagle crown & yellow wing bars
    y_pale = rgba("#F7DF86")     # yellowish chubby chest & underbelly
    beak_y = rgba("#F5C42F")     # yellow cere / beak base
    beak_dk = rgba("#3A3832")    # dark hooked raptor tip

    # Plump torso (0,0 10x8x16): gray back fading into yellowish-cream belly
    paint_box_uv(fal, 0, 0, 10, 8, 16, g_dk, y_pale, g_mid, rng)
    for fx in (0, 26):
        for dy in range(8):
            row = lerp(g_dk, y_pale, dy / 7.0)
            for dx in range(16):
                c = shade(row, rng.randint(-6, 6))
                if dy in (3, 4) and dx % 3 == 0:
                    c = y_gold
                px[fx + dx, 16 + dy] = c

    # Golden-eagle head (54,0 7x6x6): golden nape/crown + dark piercing raptor eyes
    paint_box_uv(fal, 54, 0, 7, 6, 6, y_gold, y_pale, g_mid, rng)
    # Fierce eagle eyes on head sides (54,6 6x6 & 67,6 6x6)
    fill_rect(fal, 55, 8, 2, 2, rgba("#1C1A16"))
    fill_rect(fal, 70, 8, 2, 2, rgba("#1C1A16"))
    px[55, 8] = rgba("#FFE84D")
    px[71, 8] = rgba("#FFE84D")
    # Hooked beak (82,0 3x3x4 & tip 98,0 2x2x2)
    paint_box_uv(fal, 82, 0, 3, 3, 4, beak_y, beak_y, beak_y, rng)
    paint_box_uv(fal, 98, 0, 2, 2, 2, beak_dk, beak_dk, beak_dk, rng)

    # Broad barred tail (54,14 9x2x10)
    paint_box_uv(fal, 54, 14, 9, 2, 10, g_dk, y_pale, g_mid, rng)
    fill_rect(fal, 64, 17, 9, 2, y_gold)
    fill_rect(fal, 64, 21, 9, 2, rgba("#3D3B35"))

    # Two-segment gray & yellow barred eagle wings
    for wu, wv, ww, wh, wd in (
        (0, 26, 14, 2, 10), (50, 28, 12, 2, 8),
        (0, 40, 14, 2, 10), (50, 40, 12, 2, 8),
    ):
        paint_box_uv(fal, wu, wv, ww, wh, wd, g_dk, y_pale, g_mid, rng)
        # Golden-yellow wing-covert stripes on upper surface (wu+wd, wv, ww, wd)
        for yy in range(wv, wv + wd):
            for xx in range(wu + wd, wu + wd + ww):
                if yy == wv + 2 or yy == wv + 3:
                    px[xx, yy] = shade(y_gold, rng.randint(-6, 6))
                elif yy >= wv + wd - 2 and xx % 2 == 0:
                    px[xx, yy] = rgba("#3D3B35")

    # Heavy golden talons (94,28 & 94,38)
    paint_box_uv(fal, 94, 28, 3, 4, 4, y_gold, beak_dk, beak_y, rng)
    paint_box_uv(fal, 94, 38, 3, 4, 4, y_gold, beak_dk, beak_y, rng)
    save_png(fal, "entity/fatty_falcon.png")


# =============================================================================
# 5. COMPLETE UPDATED README.MD (13 BIOMES, 12 ADVANCEMENTS, LOCATABLE TEMPLE)
# =============================================================================

def build_readme() -> str:
    return (
        "# Butter Mod (`buttermod`)\n\n"
        "A **Minecraft 1.21.1 (Fabric)** mod introducing the **Butter Dimension** — a 13-biome dairy realm featuring golden lakes, "
        "high-elevation flowing Whole Milk rivers, steaming Hot Creams springs, Avatar/Aether-like floating butter islands, towering "
        "dripping Carboniferous Butter Trees, Salty Spines, subterranean Butter Caves, rare temple-crowned Butter Mountains ruled by "
        "**Mr. Butterman**, and a pitch-dark abyssal ocean ruled by the 1,000 HP **Crusty King**.\n\n"
        "---\n\n"
        "## Getting Started (Survival Guide)\n\n"
        "### 1. Churning Butter in a Cauldron\n"
        "1. Right-click an empty **Cauldron** with a **Milk Bucket** or **Bucket of Whole Milk** to fill a **Milk Cauldron**.\n"
        "2. Leave it **indoors, in shade, at night, or in rain** for **60 seconds** -> it churns into a **Butter Cauldron**. "
        "Scoop with an empty Bucket for a **Bucket of Butter** (`Fine Wine` advancement), then craft into **4 Sticks of Butter**.\n"
        "3. Leave it in **direct daytime sunlight** for **60 seconds** -> it turns into a **Spoiled Milk Cauldron**. "
        "Scooping grants `Not Fine Wine` and yields a drinkable **Bucket of Spoiled Milk** (Nausea & Poison).\n"
        "4. Craft **9 Sticks of Butter** into a **Block of Butter**.\n\n"
        "### 2. Entering the Butter Dimension\n"
        "1. Build a Nether-style portal frame out of **Blocks of Butter** (minimum 4x5 outer / 2x3 interior, up to 21x21 interior).\n"
        "2. Right-click the inside of the frame with a **Milk Bucket** or **Bucket of Whole Milk** — it lights the **Butter Portal** and returns an empty **Bucket**.\n"
        "3. Step through to unlock **`Big Dairy`** and enter the **Butter Dimension**.\n"
        "4. *Sleeping Warning:* Trying to sleep in a bed inside the Butter Dimension lets you lie down for 3 seconds before waking you up with **Nausea**.\n\n"
        "---\n\n"
        "## Biomes (13 Total)\n\n"
        "| Biome | ID | Terrain & Highlights | Wildlife / Bosses |\n"
        "| :--- | :--- | :--- | :--- |\n"
        "| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter with low-elevation **Melted Butter** lakes & rivers. | 12-variant **Butterfish**, **Butter Slugs**, **Fatty Falcons** |\n"
        "| **Butter Block** | `buttermod:butter_block` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting from the earth. | **Cream Cows** |\n"
        "| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous rolling hills of Margarine Turf, 3-5 block tall **Buttergrass**, **Buttercups**, and high-elevation **Whole Milk Ponds**. | **Butterbees**, **Cream Cows**, **Butter Slugs**, **Fatty Falcons** |\n"
        "| **Forested Fields** | `buttermod:forested_fields` | Wide prehistoric fields with spaced-out **22-36 block tall dripping Carboniferous Butter Trees** (`Butter Log`, `Butter Leaves`, `Butter Sapling`). | **Slimers** *(Small tree-climbers & Large)*, **Butterbees**, **Cream Cows**, **Butter Slugs**, **Fatty Falcons** |\n"
        "| **Salty Spines** | `buttermod:salty_spines` | Pale crystalline flats & ridges bristling with **Salted Butter**, **Hardened Salted Butter**, and **Aged Salted Butter** spines + high-elevation **Whole Milk Streams**. | **Butter Slugs**, **Fatty Falcons** |\n"
        "| **Hot Creams** | `buttermod:hot_creams` | Steaming terraced hot-springs pools filled with **Hot Cream** fluid that **deep-fries** thrown raw meats and grants `Deep Fried` when you jump in. | **Cream Cows**, **Butter Slugs** |\n"
        "| **Floaters** | `buttermod:floaters` | Avatar/Aether-inspired floating butter islands suspended high in the air with cascading **Melted Butter waterfalls**. | **Fatty Falcons**, **Butterbees** |\n"
        "| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges, grounded fluted **Cream Spires** capped with **Whipped Cream**, and high-elevation **Whole Milk Rivers**. | **Fatty Falcons** |\n"
        "| **Butter Mountain** *(Rare)* | `buttermod:butter_mountain` | Lofty golden alpine peaks crowned by the locatable **Butter Temple** structure (`/locate structure buttermod:butter_temple`). | **Mr. Butterman** *(Boss)*, **Cream Crows**, **Fatty Falcons** |\n"
        "| **Butter Caves** | `buttermod:butter_caves` | Mostly dry underground caverns beneath all biomes lined with butter floors/ceilings, stalactites, stalagmites, and occasional melted-butter pools. | **Butter Bugs**, **Mega Slimers** *(deep caves Y <= 18)* |\n"
        "| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ~ 48`) over Soft Butter and Buttercrunch. | 5-variant **Butter Ocean Fish**, **Butterfish** |\n"
        "| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep golden ocean (`Y ~ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |\n"
        "| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight drops to blackness. | **Crusty King** *(1 per sea)*, **Butteragon**, **Butter Ocean Fish** |\n\n"
        "---\n\n"
        "## Mobs & Bosses\n\n"
        "| Mob | Health | Behavior | Habitat | Drops |\n"
        "| :--- | :---: | :--- | :--- | :--- |\n"
        "| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Margarine Meadows, Forested Fields, Floaters | -- |\n"
        "| **Cream Cow** | 14 HP | Passive; milkable (`Extra Thick`); breedable with Wheat, Buttergrass, or Buttercups | Margarine Meadows, Forested Fields, Butter Block, Hot Creams | Leather, Beef/Steak + **Butterballs** |\n"
        "| **Butter Slug** | 8 HP | Passive plump butter slug leaving faint butter drips | Butter Bay *(common)*, Meadows, Fields, Salty Spines, Hot Creams | 1-2 Butterballs |\n"
        "| **Cream Crow** | 8 HP | Passive white mountain crow with a golden beak | Butter Mountain | 1-2 Feathers, chance of Butterball |\n"
        "| **Fatty Falcon** | 22 HP | High-soaring gray-and-yellow golden-eagle raptor that glides overhead and occasionally dives to hunt **Butter Slugs** | Skies over Floaters, Mountain, Cliffs, Bay, Meadows, Fields, Spines | 2-4 Feathers, 1-2 Butterballs |\n"
        "| **Slimer** *(Small & Large)* | 14 HP | Passive 1.8-block banana-slug / above-ground eel; **Small Slimers** actively climb Butter Trees | Forested Fields | 1-2 Butterballs, chance of Slimeball |\n"
        "| **Mega Slimer** | 140 HP | **Hostile** 7-block-long deep-cave banana-slug monster; moves very slowly but hits for **18 damage** | Deep Butter Caves (`Y <= 18`) | 4-8 Butterballs, 2-5 Slimeballs, 1-2 Butter Gems |\n"
        "| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |\n"
        "| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish | Butter Sea, Deep & Dark Butter Sea | 1-2 Raw Butterfish, chance of Butterball |\n"
        "| **Butter Bug** | 10 HP | Neutral cave beetle; bites apply 5s of **Buttered** | Butter Caves | 1-2 Butterballs |\n"
        "| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator (10 dmg; max 1 per 72 blocks) | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |\n"
        "| **Mr. Butterman** *(Boss)* | **450 HP** | **Hostile** towering top-hatted, mustachioed butter humanoid dripping with butter and physically holding **Sticks of Butter**. Fires butter missiles & splashes; at **<= 50% HP**, slowly deploys his **Butter Beacon** (10s charge -> 4s wide beam @ **10 dmg/sec**) | Butter Mountain (**Butter Temple**) | **Butter Beacon** *(weapon)*, 5-9 Butter Gems, 6-12 Blocks of Butter |\n"
        "| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine (1 per sea basin). Deals **14 melee damage** + **10-damage abyssal Sonar Blast** | Dark Butter Sea | 6-12 Butter Gems, 8-16 Blocks of Butter, 10-16 Butterballs |\n\n"
        "---\n\n"
        "## Advancements (12 Total)\n\n"
        "| Advancement | How to Unlock |\n"
        "| :--- | :--- |\n"
        "| **Big Dairy** | Enter the Butter Dimension |\n"
        "| **All Buttered Up!** | Equip a full set of Butter Armor |\n"
        "| **Butter Me Pls** | Have butter applied to you with a Stick of Butter |\n"
        "| **squish** | Fall from 50+ blocks and land on Soft Butter |\n"
        "| **Deep Fried** | Jump into a steaming Hot Creams spring |\n"
        "| **Crustiest** | Kill the Crusty King |\n"
        "| **If Only He Had His Laptop** | Kill Mr. Butterman |\n"
        "| **Fine Wine** | Take butter out of a Butter Cauldron |\n"
        "| **Not Fine Wine** | Take spoiled milk out of a Spoiled Milk Cauldron |\n"
        "| **Extra Thick** | Milk a Cream Cow |\n"
        "| **I Could Eat This All Day** | Eat Buttered Toast |\n"
        "| **Saturated Fatty** | Drown in Melted Butter |\n\n"
        "---\n\n"
        "## Items, Fluids, Armor & Mechanics\n\n"
        "* **Full Butter Armor Set Bonus:** Crafted from **Butter Gems** (Diamond defense/toughness, Iron durability). Wearing all 4 pieces **reduces all butter attacks by 50%** and makes you **immune to sticky & slimy butter splatter effects**.\n"
        "* **Butter Beacon Weapon:** Dropped by **Mr. Butterman**. Hold right-click to spray a wide golden butter beam (up to 4s, **10 damage/second**), followed by a **10-second cooldown**.\n"
        "* **Throwable Butterballs:** Right-click to hurl a **Butterball** — deals **0.5 hearts** on hit, applies **Buttered**, and creates a **Butter Splash** on impact (also crafts 4 -> 1 Stick of Butter).\n"
        "* **Bottle of Butter:** Right-click **Melted Butter** with an empty **Glass Bottle** to scoop a drinkable **Bottle of Butter**.\n"
        "* **Whole Milk & Hot Cream Fluids:** Scoop high-elevation **Whole Milk** streams with a Bucket (`Bucket of Whole Milk` — also lights Butter Portals and fills Cauldrons). Scoop **Hot Cream** from Hot Creams springs, or toss any raw meat/fish into a hot spring to fry it into **Deep Fried Steak, Porkchop, Chicken, Mutton, Rabbit, Fish, or Butterfish**.\n"
        "* **Sliced Bread, Toast & Buttered Toast:** Craft `Bread` + `Butterknife` -> **4 Sliced Bread** (uses 1 durability) -> cook in Furnace/Smoker/Campfire for **Toast** -> combine with a **Butterball** for **Buttered Toast**.\n"
        "* **Butterknife:** 1 Cobblestone/Stone over 1 Stick; shaves **Butterballs** from Block of Butter or Soft Butter (1 durability) and slices Bread.\n"
        "* **Buttered Status Effect:** Right-click any player or mob with a **Stick of Butter** (or Sneak + right-click air) for 30s of Blue-Ice slipperiness.\n"
        "* **Butter Boat:** Standard Boat planks over **3 Sticks of Butter** along the bottom row — glides across Melted Butter at **1.5x vanilla water boat speed**.\n"
        "* **Fall-Damage Mitigation:** **Soft Butter** reduces fall damage by **90%** (with fall-scaled squish sound), **Block of Butter** & **Salted Butter** by **40%**, and all **Hard Butters / Butterstones** by **25%**.\n"
        "* **Underground Strata & Ore:** `Butterstone`, `Condensed Butter`, `Ultra Condensed Butter`, `Carbonized Butter`, and `Butter Ore` (Fortune/Silk Touch -> **Butter Gems**).\n\n"
        "---\n\n"
        "## Useful Testing Commands\n"
        f"{FENCE}mcfunction\n"
        "# Teleport straight into the Butter Dimension\n"
        "/execute in buttermod:butter_dimension run tp @s 0 110 0\n\n"
        "# Locate the Butter Temple (Mr. Butterman's arena)\n"
        "/locate structure buttermod:butter_temple\n\n"
        "# Locate biomes\n"
        "/locate biome buttermod:hot_creams\n"
        "/locate biome buttermod:floaters\n"
        "/locate biome buttermod:butter_mountain\n"
        "/locate biome buttermod:salty_spines\n"
        "/locate biome buttermod:forested_fields\n"
        "/locate biome buttermod:dark_butter_sea\n\n"
        "# Summon new birds & bosses\n"
        "/summon buttermod:cream_crow\n"
        "/summon buttermod:fatty_falcon\n"
        "/summon buttermod:mr_butterman\n"
        f"{FENCE}\n\n"
        "## Building the `.jar`\n"
        "Run `.\\gradlew.bat build` and copy **`build/libs/buttermod-1.0.0.jar`** into `.minecraft/mods/` alongside Fabric Loader and Fabric API for Minecraft `1.21.1`.\n"
    )


def main() -> None:
    write_dimension_type_tags_and_advancement()
    write_worldgen()
    write_loot_models_and_lang()
    make_textures()

    readme_path = ROOT / "README.md"
    readme_path.write_text(build_readme(), encoding="utf-8")
    print(f"wrote {readme_path}")
    print("\nDone! Locatable Butter Temple, Hot Creams, Floaters, Deep Fried, all textures & README.md generated.")


if __name__ == "__main__":
    main()