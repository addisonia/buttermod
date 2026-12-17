#!/usr/bin/env python3
"""Part 3 Final: Fix #minecraft:water, add Dark Butter Sea, underground strata/ore, gear, textures & README.md."""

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
                    px[xx, yy] = shade(col, rng.randint(-7, 7))


# =============================================================================
# 1. CRITICAL FLUID & BLOCK TAGS (FIXES FISH DYING, SWIMMING, DROWNING, BOATS)
# =============================================================================

def write_tags() -> None:
    # Remove any accidentally misplaced water.json inside buttermod namespace
    bad_water = DATA / "tags/fluid/water.json"
    if bad_water.exists():
        bad_water.unlink()
        print(f"removed misplaced {bad_water}")

    # Proper vanilla water fluid tag -> fixes fish breathing/swimming, player drowning/swimming & boats floating
    write_json(MC_DATA / "tags/fluid/water.json", {
        "replace": False,
        "values": [
            "buttermod:melted_butter",
            "buttermod:flowing_melted_butter",
        ],
    })

    # Custom fluid tag used by BoatMeltedButterMixin
    write_json(DATA / "tags/fluid/melted_butter.json", {
        "replace": False,
        "values": [
            "buttermod:melted_butter",
            "buttermod:flowing_melted_butter",
        ],
    })

    # Ore replaceable tag
    write_json(DATA / "tags/block/butter_ore_replaceables.json", {
        "values": [
            "buttermod:butterstone",
            "buttermod:condensed_butter",
            "buttermod:ultra_condensed_butter",
            "buttermod:carbonized_butter",
        ],
    })

    # Update butter_carvable tag so caves carve cleanly through the new underground strata
    write_json(DATA / "tags/block/butter_carvable.json", {
        "values": [
            "buttermod:butterstone",
            "buttermod:condensed_butter",
            "buttermod:ultra_condensed_butter",
            "buttermod:carbonized_butter",
            "buttermod:butter_ore",
            "buttermod:hardened_butter",
            "buttermod:soft_butter",
            "buttermod:cracked_butter",
            "buttermod:buttercrunch",
            "buttermod:creamy_stone",
            "buttermod:margarine_soil",
            "buttermod:margarine_turf",
            "buttermod:butter_block",
        ],
    })

    # Pickaxe & tool-tier tags
    pick_path = MC_DATA / "tags/block/mineable/pickaxe.json"
    pick = json.loads(pick_path.read_text(encoding="utf-8")) if pick_path.exists() else {"replace": False, "values": []}
    for b in (
        "buttermod:butterstone",
        "buttermod:creamy_stone",
        "buttermod:buttercrunch",
        "buttermod:condensed_butter",
        "buttermod:ultra_condensed_butter",
        "buttermod:carbonized_butter",
        "buttermod:butter_ore",
    ):
        if b not in pick["values"]:
            pick["values"].append(b)
    write_json(pick_path, pick)

    write_json(MC_DATA / "tags/block/needs_stone_tool.json", {
        "replace": False,
        "values": ["buttermod:condensed_butter"],
    })
    write_json(MC_DATA / "tags/block/needs_iron_tool.json", {
        "replace": False,
        "values": [
            "buttermod:ultra_condensed_butter",
            "buttermod:carbonized_butter",
            "buttermod:butter_ore",
        ],
    })


# =============================================================================
# 2. WORLDGEN: DARK BUTTER SEA (Y=-30), UNDERGROUND STRATA & BUTTER ORE
# =============================================================================

def write_worldgen() -> None:
    # Underground ore & strata configured + placed features
    ore_defs = [
        (
            "ore_condensed_butter",
            "buttermod:condensed_butter",
            [{"target": {"predicate_type": "minecraft:block_match", "block": "buttermod:butterstone"},
              "state": {"Name": "buttermod:condensed_butter"}}],
            48, 12, -24, 52,
        ),
        (
            "ore_ultra_condensed_butter",
            "buttermod:ultra_condensed_butter",
            [{"target": {"predicate_type": "minecraft:tag_match", "tag": "buttermod:butter_ore_replaceables"},
              "state": {"Name": "buttermod:ultra_condensed_butter"}}],
            44, 10, -54, 14,
        ),
        (
            "ore_carbonized_butter",
            "buttermod:carbonized_butter",
            [{"target": {"predicate_type": "minecraft:tag_match", "tag": "buttermod:butter_ore_replaceables"},
              "state": {"Name": "buttermod:carbonized_butter"}}],
            40, 10, -62, -12,
        ),
        (
            "ore_butter",
            "buttermod:butter_ore",
            [{"target": {"predicate_type": "minecraft:tag_match", "tag": "buttermod:butter_ore_replaceables"},
              "state": {"Name": "buttermod:butter_ore"}}],
            8, 16, -58, 40,
        ),
    ]

    for name, _block, targets, size, count, min_y, max_y in ore_defs:
        write_json(DATA / f"worldgen/configured_feature/{name}.json", {
            "type": "minecraft:ore",
            "config": {
                "size": size,
                "discard_chance_on_air_exposure": 0.0,
                "targets": targets,
            },
        })
        write_json(DATA / f"worldgen/placed_feature/{name}.json", {
            "feature": f"buttermod:{name}",
            "placement": [
                {"type": "minecraft:count", "count": count},
                {"type": "minecraft:in_square"},
                {
                    "type": "minecraft:height_range",
                    "height": {
                        "type": "minecraft:trapezoid",
                        "min_inclusive": {"absolute": min_y},
                        "max_inclusive": {"absolute": max_y},
                    },
                },
                {"type": "minecraft:biome"},
            ],
        })

    # Update offset spline: Dark Butter Sea plunges all the way down to Y ~ -30!
    write_json(DATA / "worldgen/density_function/butter/offset.json", {
        "type": "minecraft:spline",
        "spline": {
            "coordinate": "buttermod:butter/continents",
            "points": [
                {"location": -0.72, "value": -1.23, "derivative": 0.0},
                {"location": -0.50, "value": -1.16, "derivative": 0.5},
                {"location": -0.42, "value": -0.84, "derivative": 0.6},
                {"location": -0.26, "value": -0.74, "derivative": 0.5},
                {"location": -0.14, "value": -0.60, "derivative": 0.6},
                {"location": -0.06, "value": -0.49, "derivative": 0.35},
                {"location": 0.06, "value": -0.46, "derivative": 0.2},
                {"location": 0.22, "value": -0.39, "derivative": 0.35},
                {"location": 0.32, "value": -0.28, "derivative": 0.9},
                {"location": 0.55, "value": -0.08, "derivative": 0.6},
                {"location": 0.85, "value": 0.06, "derivative": 0.2},
            ],
        },
    })

    # Update 8-biome dimension layout (adds Dark Butter Sea as the deepest ocean tier)
    def biome_entry(biome_id: str, cont: list[float], temp: list[float], depth: list[float]) -> dict:
        return {
            "biome": biome_id,
            "parameters": {
                "continentalness": cont,
                "temperature": temp,
                "humidity": [-1.0, 1.0],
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
                    biome_entry("buttermod:dark_butter_sea", [-1.0, -0.45], [-1.0, 1.0], [0.0, 0.82]),
                    biome_entry("buttermod:deep_butter_sea", [-0.45, -0.24], [-1.0, 1.0], [0.0, 0.48]),
                    biome_entry("buttermod:butter_sea", [-0.24, -0.06], [-1.0, 1.0], [0.0, 0.35]),
                    biome_entry("buttermod:butter_bay", [-0.06, 0.14], [-1.0, 0.10], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [-0.06, 0.30], [0.10, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:margarine_meadows", [0.14, 0.30], [-1.0, 0.10], [0.0, 0.22]),
                    biome_entry("buttermod:creamy_cliffs", [0.30, 1.0], [-1.0, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_caves", [-0.06, 1.0], [-1.0, 1.0], [0.22, 1.0]),
                    biome_entry("buttermod:butter_caves", [-0.24, -0.06], [-1.0, 1.0], [0.35, 1.0]),
                    biome_entry("buttermod:butter_caves", [-0.45, -0.24], [-1.0, 1.0], [0.48, 1.0]),
                    biome_entry("buttermod:butter_caves", [-1.0, -0.45], [-1.0, 1.0], [0.82, 1.0]),
                ],
            },
        },
    })

    # New Biome: Dark Butter Sea (deepest abyss down to Y=-30, dark brown visuals, Crusty King + Butteragon)
    write_json(DATA / "worldgen/biome/dark_butter_sea.json", {
        "has_precipitation": False,
        "temperature": 0.2,
        "downfall": 0.8,
        "effects": {
            "sky_color": 1970698,
            "fog_color": 2824717,
            "water_color": 3678221,
            "water_fog_color": 1510147,
            "grass_color": 4664852,
            "foliage_color": 3808782,
            "particle": {
                "options": {"type": "minecraft:ash"},
                "probability": 0.025,
            },
            "mood_sound": {
                "sound": "minecraft:ambient.underwater.loop.additions.ultra_rare",
                "tick_delay": 3200,
                "block_search_extent": 8,
                "offset": 2.0,
            },
        },
        "spawners": {
            "ambient": [],
            "axolotls": [],
            "creature": [],
            "misc": [],
            "monster": [
                {"type": "buttermod:crusty_king", "weight": 3, "minCount": 1, "maxCount": 1},
                {"type": "buttermod:butteragon", "weight": 6, "minCount": 1, "maxCount": 1},
            ],
            "underground_water_creature": [],
            "water_ambient": [
                {"type": "buttermod:butter_ocean_fish", "weight": 10, "minCount": 2, "maxCount": 4},
            ],
            "water_creature": [],
        },
        "spawn_costs": {
            "buttermod:crusty_king": {"energy_budget": 0.8, "charge": 0.7},
            "buttermod:butteragon": {"energy_budget": 0.7, "charge": 0.45},
        },
        "carvers": {},
        "features": [],
    })

    # Fix Deep Butter Sea spawners so hostile Butteragon spawns under MobCategory.MONSTER
    write_json(DATA / "worldgen/biome/deep_butter_sea.json", {
        "has_precipitation": False,
        "temperature": 0.45,
        "downfall": 0.6,
        "effects": {
            "sky_color": 12760452,
            "fog_color": 13549692,
            "water_color": 13344792,
            "water_fog_color": 6705418,
            "grass_color": 11576120,
            "foliage_color": 10392372,
            "mood_sound": {
                "sound": "minecraft:ambient.underwater.loop.additions.ultra_rare",
                "tick_delay": 4500,
                "block_search_extent": 8,
                "offset": 2.0,
            },
        },
        "spawners": {
            "ambient": [],
            "axolotls": [],
            "creature": [],
            "misc": [],
            "monster": [
                {"type": "buttermod:butteragon", "weight": 8, "minCount": 1, "maxCount": 1},
            ],
            "underground_water_creature": [],
            "water_ambient": [
                {"type": "buttermod:butter_ocean_fish", "weight": 16, "minCount": 3, "maxCount": 6},
            ],
            "water_creature": [],
        },
        "spawn_costs": {
            "buttermod:butteragon": {"energy_budget": 0.7, "charge": 0.45},
        },
        "carvers": {},
        "features": [],
    })

    # Add identical underground ore feature list at step 6 (UNDERGROUND_ORES) across ALL 8 biomes
    # (and place butter_cave_formation at step 7 UNDERGROUND_DECORATION in butter_caves to avoid any cycle)
    underground_ores = [
        "buttermod:ore_condensed_butter",
        "buttermod:ore_ultra_condensed_butter",
        "buttermod:ore_carbonized_butter",
        "buttermod:ore_butter",
    ]
    all_biomes = (
        "butter_bay", "butter_block", "margarine_meadows", "creamy_cliffs",
        "butter_sea", "deep_butter_sea", "dark_butter_sea", "butter_caves",
    )
    for bname in all_biomes:
        bpath = DATA / f"worldgen/biome/{bname}.json"
        if not bpath.exists():
            continue
        bdata = json.loads(bpath.read_text(encoding="utf-8"))
        feats = bdata.get("features", [])
        needed_len = 8 if bname == "butter_caves" else 7
        while len(feats) < needed_len:
            feats.append([])
        feats[6] = list(underground_ores)
        if bname == "butter_caves":
            feats[7] = ["buttermod:butter_cave_formation"]
        bdata["features"] = feats
        write_json(bpath, bdata)

    # Add Dark Butter Sea seabed surface rule (carbonized + ultra condensed butter) to noise_settings
    ns_path = DATA / "worldgen/noise_settings/butter_dimension.json"
    ns = json.loads(ns_path.read_text(encoding="utf-8"))

    dark_sea_rule = {
        "type": "minecraft:condition",
        "if_true": {"type": "minecraft:biome", "biome_is": ["buttermod:dark_butter_sea"]},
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
                                    "min_threshold": 0.22,
                                    "max_threshold": 1.0,
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:ultra_condensed_butter"},
                                },
                            },
                            {
                                "type": "minecraft:block",
                                "result_state": {"Name": "buttermod:carbonized_butter"},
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
                        "result_state": {"Name": "buttermod:carbonized_butter"},
                    },
                },
            ],
        },
    }

    # Insert dark_butter_sea rule inside above_preliminary_surface sequence if not already present
    for entry in ns["surface_rule"]["sequence"]:
        if entry.get("if_true", {}).get("type") == "minecraft:above_preliminary_surface":
            inner = [
                r for r in entry["then_run"]["sequence"]
                if "buttermod:dark_butter_sea" not in r.get("if_true", {}).get("biome_is", [])
            ]
            inner.append(dark_sea_rule)
            entry["then_run"]["sequence"] = inner
            break

    write_json(ns_path, ns)


# =============================================================================
# 3. RECIPES, LOOT TABLES, BLOCKSTATES, MODELS & LANG
# =============================================================================

def write_recipes_and_loot() -> None:
    # Butter Boat: standard boat planks with 3 Sticks of Butter underneath
    write_json(DATA / "recipe/butter_boat.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": [
            "P P",
            "PPP",
            "BBB",
        ],
        "key": {
            "P": {"tag": "minecraft:planks"},
            "B": {"item": "buttermod:butter_stick"},
        },
        "result": {"id": "buttermod:butter_boat", "count": 1},
    })

    # Butter Tools (from Butter Gem + Sticks)
    tool_recipes = {
        "butter_sword": ["G", "G", "|"],
        "butter_pickaxe": ["GGG", " | ", " | "],
        "butter_axe": ["GG", "G|", " |"],
        "butter_shovel": ["G", "|", "|"],
        "butter_hoe": ["GG", " |", " |"],
    }
    for name, pattern in tool_recipes.items():
        write_json(DATA / f"recipe/{name}.json", {
            "type": "minecraft:crafting_shaped",
            "category": "equipment",
            "pattern": pattern,
            "key": {
                "G": {"item": "buttermod:butter_gem"},
                "|": {"item": "minecraft:stick"},
            },
            "result": {"id": f"buttermod:{name}", "count": 1},
        })

    # Butter Armor (from Butter Gem)
    armor_recipes = {
        "butter_helmet": ["GGG", "G G"],
        "butter_chestplate": ["G G", "GGG", "GGG"],
        "butter_leggings": ["GGG", "G G", "G G"],
        "butter_boots": ["G G", "G G"],
    }
    for name, pattern in armor_recipes.items():
        write_json(DATA / f"recipe/{name}.json", {
            "type": "minecraft:crafting_shaped",
            "category": "equipment",
            "pattern": pattern,
            "key": {"G": {"item": "buttermod:butter_gem"}},
            "result": {"id": f"buttermod:{name}", "count": 1},
        })

    # Smelting & Blasting Silk-Touched Butter Ore -> Butter Gem
    write_json(DATA / "recipe/butter_gem_from_smelting_butter_ore.json", {
        "type": "minecraft:smelting",
        "category": "misc",
        "cookingtime": 200,
        "experience": 1.0,
        "ingredient": {"item": "buttermod:butter_ore"},
        "result": {"id": "buttermod:butter_gem"},
    })
    write_json(DATA / "recipe/butter_gem_from_blasting_butter_ore.json", {
        "type": "minecraft:blasting",
        "category": "misc",
        "cookingtime": 100,
        "experience": 1.0,
        "ingredient": {"item": "buttermod:butter_ore"},
        "result": {"id": "buttermod:butter_gem"},
    })

    # Block Loot Tables: 3 new underground stones
    for bname in ("condensed_butter", "ultra_condensed_butter", "carbonized_butter"):
        write_json(DATA / f"loot_table/blocks/{bname}.json", {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": f"buttermod:{bname}"}],
                "conditions": [{"condition": "minecraft:survives_explosion"}],
            }],
            "random_sequence": f"buttermod:blocks/{bname}",
        })

    # Butter Ore Loot Table (Silk Touch -> Ore, else Butter Gem with Fortune!)
    write_json(DATA / "loot_table/blocks/butter_ore.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{
                "type": "minecraft:alternatives",
                "children": [
                    {
                        "type": "minecraft:item",
                        "name": "buttermod:butter_ore",
                        "conditions": [{
                            "condition": "minecraft:match_tool",
                            "predicate": {
                                "predicates": {
                                    "minecraft:enchantments": [{
                                        "enchantments": "minecraft:silk_touch",
                                        "levels": {"min": 1},
                                    }]
                                }
                            },
                        }],
                    },
                    {
                        "type": "minecraft:item",
                        "name": "buttermod:butter_gem",
                        "functions": [
                            {
                                "function": "minecraft:apply_bonus",
                                "enchantment": "minecraft:fortune",
                                "formula": "minecraft:ore_drops",
                            },
                            {"function": "minecraft:explosion_decay"},
                        ],
                    },
                ],
            }],
        }],
        "random_sequence": "buttermod:blocks/butter_ore",
    })

    # Crusty King Boss Loot Table
    def loot_inc(lo: float, hi: float) -> dict:
        return {
            "function": "minecraft:enchanted_count_increase",
            "enchantment": "minecraft:looting",
            "count": {"type": "minecraft:uniform", "min": lo, "max": hi},
        }

    write_json(DATA / "loot_table/entities/crusty_king.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:butter_gem",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 6.0, "max": 12.0}},
                        loot_inc(1.0, 3.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:butter_block",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 8.0, "max": 16.0}},
                        loot_inc(2.0, 4.0),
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
                         "count": {"type": "minecraft:uniform", "min": 10.0, "max": 16.0}},
                        loot_inc(2.0, 4.0),
                    ],
                }],
            },
        ],
        "random_sequence": "buttermod:entities/crusty_king",
    })


def write_models_and_lang() -> None:
    for bname in ("condensed_butter", "ultra_condensed_butter", "carbonized_butter", "butter_ore"):
        write_json(ASSETS / f"blockstates/{bname}.json", {
            "variants": {"": {"model": f"buttermod:block/{bname}"}},
        })
        write_json(ASSETS / f"models/block/{bname}.json", {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"buttermod:block/{bname}"},
        })
        write_json(ASSETS / f"models/item/{bname}.json", {
            "parent": f"buttermod:block/{bname}",
        })

    for item in ("butter_gem", "butter_boat", "butter_helmet", "butter_chestplate", "butter_leggings", "butter_boots"):
        write_json(ASSETS / f"models/item/{item}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"buttermod:item/{item}"},
        })

    for tool in ("butter_sword", "butter_pickaxe", "butter_axe", "butter_shovel", "butter_hoe"):
        write_json(ASSETS / f"models/item/{tool}.json", {
            "parent": "minecraft:item/handheld",
            "textures": {"layer0": f"buttermod:item/{tool}"},
        })

    write_json(ASSETS / "models/item/crusty_king_spawn_egg.json", {
        "parent": "minecraft:item/template_spawn_egg",
    })

    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "block.buttermod.condensed_butter": "Condensed Butter",
        "block.buttermod.ultra_condensed_butter": "Ultra Condensed Butter",
        "block.buttermod.carbonized_butter": "Carbonized Butter",
        "block.buttermod.butter_ore": "Butter Ore",
        "item.buttermod.butter_gem": "Butter Gem",
        "item.buttermod.butter_boat": "Butter Boat",
        "item.buttermod.butter_sword": "Butter Sword",
        "item.buttermod.butter_pickaxe": "Butter Pickaxe",
        "item.buttermod.butter_axe": "Butter Axe",
        "item.buttermod.butter_shovel": "Butter Shovel",
        "item.buttermod.butter_hoe": "Butter Hoe",
        "item.buttermod.butter_helmet": "Butter Helmet",
        "item.buttermod.butter_chestplate": "Butter Chestplate",
        "item.buttermod.butter_leggings": "Butter Leggings",
        "item.buttermod.butter_boots": "Butter Boots",
        "item.buttermod.crusty_king_spawn_egg": "Crusty King Spawn Egg",
        "entity.buttermod.crusty_king": "Crusty King",
        "entity.buttermod.butter_boat": "Butter Boat",
        "biome.buttermod.dark_butter_sea": "Dark Butter Sea",
    })
    write_json(lang_path, lang)


# =============================================================================
# 4. ALL TEXTURES (VANILLA-SHAPE BUCKETS, BLOCKS, GEAR, ARMOR, BOAT, CRUSTY KING)
# =============================================================================

def make_vanilla_bucket(fill_hi: str, fill_mid: str, fill_lo: str, fill_rim: str) -> Image.Image:
    """Exact classic vanilla Minecraft 16x16 bucket silhouette (not squished!)."""
    pal = {
        "o": rgba("#373B40"),  # dark outline
        "d": rgba("#6B7078"),  # iron shadow
        "m": rgba("#9AA0A8"),  # iron mid
        "l": rgba("#D1D6DE"),  # iron bright
        "w": rgba("#EEF2F7"),  # iron specular
        "1": rgba(fill_hi),
        "2": rgba(fill_mid),
        "3": rgba(fill_lo),
        "4": rgba(fill_rim),
    }
    return draw_grid([
        "................",
        "................",
        ".....oooooo.....",
        "...oollmmddoo...",
        "..ol11222233lo..",
        ".ol1222122334lo.",
        ".omw22333344dmo.",
        ".omlww3444ddmmo.",
        "..omllwwwwddmo..",
        "..odmlmmmmmdmo..",
        "..odmlmmmmmdmo..",
        "...odmlmmmdmo...",
        "...oddlmmdddo...",
        "....ooddddoo....",
        "......oooo......",
        "................",
    ], pal)


def make_block_textures() -> None:
    # 1. Condensed Butter (dense stratified deep-gold butterstone)
    rng = random.Random(901)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [rgba("#C99728"), rgba("#BA861E"), rgba("#D6A73A"), rgba("#A67517")]
    for y in range(16):
        band = base[(y // 2) % len(base)]
        for x in range(16):
            c = shade(band, rng.randint(-10, 10))
            if (x + y * 3) % 7 == 0:
                c = shade(c, -18)
            px[x, y] = c
    save_png(img, "block/condensed_butter.png")

    # 2. Ultra Condensed Butter (heavily compressed amber-orange crystal veins)
    rng = random.Random(902)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [rgba("#9E5E12"), rgba("#874C0B"), rgba("#B5701B"), rgba("#703B07")]
    for y in range(16):
        for x in range(16):
            c = shade(base[(x // 4 + y // 2) % len(base)], rng.randint(-9, 9))
            if (x * 2 + y) % 9 == 0:
                c = rgba("#DB9526")
            px[x, y] = c
    save_png(img, "block/ultra_condensed_butter.png")

    # 3. Carbonized Butter (dark charred browned-butter basalt with golden burnt flecks)
    rng = random.Random(903)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [rgba("#362518"), rgba("#2B1D12"), rgba("#422D1C"), rgba("#21160D")]
    for y in range(16):
        for x in range(16):
            c = shade(rng.choice(base), rng.randint(-6, 6))
            if (x + y) % 8 == 0 and rng.random() < 0.35:
                c = rgba("#6E481A")
            elif rng.random() < 0.05:
                c = rgba("#A87324")
            px[x, y] = c
    save_png(img, "block/carbonized_butter.png")

    # 4. Butter Ore (butterstone embedded with luminous golden butter crystals)
    rng = random.Random(904)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    stone = [rgba("#B89E5C"), rgba("#A68D4E"), rgba("#C7AF6D"), rgba("#967E44")]
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(rng.choice(stone), rng.randint(-7, 7))
    clusters = [(3, 3), (10, 2), (6, 8), (11, 10), (2, 11)]
    for cx, cy in clusters:
        for dx, dy, col in (
            (0, 0, "#FFF9B8"), (1, 0, "#FFE047"), (0, 1, "#F5B81D"),
            (1, 1, "#C9850E"), (2, 1, "#8A5608"), (-1, 0, "#A66A0C"),
        ):
            px[(cx + dx) % 16, (cy + dy) % 16] = rgba(col)
    save_png(img, "block/butter_ore.png")


def make_item_textures() -> None:
    # Fixed vanilla-shaped buckets!
    save_png(make_vanilla_bucket("#FFF6B3", "#F7D44A", "#DFAA24", "#B57F12"), "item/butter_bucket.png")
    save_png(make_vanilla_bucket("#FFF099", "#F5C231", "#DE9B18", "#B3740B"), "item/melted_butter_bucket.png")
    save_png(make_vanilla_bucket("#E6E8B7", "#B8C97A", "#8EA150", "#687834"), "item/spoiled_milk_bucket.png")

    gem_pal = {
        "o": rgba("#784908"),
        "d": rgba("#C47D0E"),
        "m": rgba("#F2B822"),
        "y": rgba("#FFE04F"),
        "h": rgba("#FFF8BF"),
        "w": rgba("#FFFFFF"),
    }
    save_png(draw_grid([
        "................",
        "................",
        "......oooo......",
        "....oohhhyoo....",
        "...ohhwwhyyyo...",
        "..ohhwyyyyymmo..",
        "..ohyyyyyyymmo..",
        "..oyyyyyymmmmo..",
        "..oyyyymmmmmmo..",
        "..oommmmmmmddo..",
        "...ommmmmdddo...",
        "....oommddoo....",
        "......oooo......",
        "................",
        "................",
        "................",
    ], gem_pal), "item/butter_gem.png")

    tool_pal = {
        "o": rgba("#6E4409"),
        "d": rgba("#BA7A10"),
        "m": rgba("#EDA91D"),
        "y": rgba("#FFD942"),
        "h": rgba("#FFF6B5"),
        "w": rgba("#6E4822"),
        "k": rgba("#472C12"),
    }
    save_png(draw_grid([
        "................",
        ".............oo.",
        "............ohyo",
        "...........ohymo",
        "..........ohymdo",
        ".........ohymdo.",
        "........ohymdo..",
        ".......ohymdo...",
        "...oo.ohymdo....",
        "....oohymdo.....",
        ".....oymmo......",
        "....okwyo.......",
        "...okw.oo.......",
        "..okw...........",
        "..oo............",
        "................",
    ], tool_pal), "item/butter_sword.png")

    save_png(draw_grid([
        "................",
        "......oooooo....",
        "....oohhyyyymo..",
        "...ohhyyoooomdo.",
        "....ooo....omdo.",
        "..........owmdo.",
        ".........okwmo..",
        "........okw.oo..",
        ".......okw......",
        "......okw.......",
        ".....okw........",
        "....okw.........",
        "...okw..........",
        "..okw...........",
        "..oo............",
        "................",
    ], tool_pal), "item/butter_pickaxe.png")

    save_png(draw_grid([
        "................",
        ".......ooooo....",
        "......ohhyyyo...",
        ".....ohhyyyymo..",
        ".....ohyyyymdo..",
        "......oooymdo...",
        ".........owoo...",
        "........okw.....",
        ".......okw......",
        "......okw.......",
        ".....okw........",
        "....okw.........",
        "...okw..........",
        "..okw...........",
        "..oo............",
        "................",
    ], tool_pal), "item/butter_axe.png")

    save_png(draw_grid([
        "................",
        "...........ooo..",
        "..........ohhyo.",
        ".........ohyyymo",
        ".........oyyymdo",
        ".........oommdo.",
        ".........owooo..",
        "........okw.....",
        ".......okw......",
        "......okw.......",
        ".....okw........",
        "....okw.........",
        "...okw..........",
        "..okw...........",
        "..oo............",
        "................",
    ], tool_pal), "item/butter_shovel.png")

    save_png(draw_grid([
        "................",
        "......oooooo....",
        ".....ohhyyyyo...",
        ".....oooomydo...",
        "..........wmo...",
        ".........okw....",
        "........okw.....",
        ".......okw......",
        "......okw.......",
        ".....okw........",
        "....okw.........",
        "...okw..........",
        "..okw...........",
        "..oo............",
        "................",
        "................",
    ], tool_pal), "item/butter_hoe.png")

    # Armor item icons
    save_png(draw_grid([
        "................",
        "................",
        "................",
        "....oooooooo....",
        "...ohhyyyyyyo...",
        "..ohhyyyymmmmo..",
        "..ohyyymmmmmmo..",
        "..oyyymmmmmmmo..",
        "..oymmooooomdo..",
        "..oymo....omdo..",
        "..oymo....omdo..",
        "..oomo....omoo..",
        "...oo......oo...",
        "................",
        "................",
        "................",
    ], tool_pal), "item/butter_helmet.png")

    save_png(draw_grid([
        "................",
        "................",
        "..oooo....oooo..",
        ".ohhyyo..oymmmo.",
        ".ohyyyo..oymmmo.",
        ".ohyyyooooymmmo.",
        "..ohyyyyyymmmo..",
        "...oyyyyymmdo...",
        "...oyyyymmmmo...",
        "...oyyymmmmmo...",
        "...oyymmmmmmo...",
        "...oymmmmmddo...",
        "...ommmmmdddo...",
        "...oooooooooo...",
        "................",
        "................",
    ], tool_pal), "item/butter_chestplate.png")

    save_png(draw_grid([
        "................",
        "................",
        "...oooooooooo...",
        "...ohhyyyyymo...",
        "...oyyyyymmmo...",
        "...oyyymmmmmo...",
        "...oymmoommmo...",
        "...oymo..ommo...",
        "...oymo..ommo...",
        "...oymo..ommo...",
        "...oymo..omdo...",
        "...oymo..omdo...",
        "...omdo..oddo...",
        "...oooo..oooo...",
        "................",
        "................",
    ], tool_pal), "item/butter_leggings.png")

    save_png(draw_grid([
        "................",
        "................",
        "................",
        "................",
        "................",
        "...oooo..oooo...",
        "...ohyo..oymo...",
        "...oymo..ommo...",
        "...oymo..ommo...",
        "..ooymo..ommoo..",
        ".ohyyyo..oymmmo.",
        ".oymmmo..omdddo.",
        ".oooooo..oooooo.",
        "................",
        "................",
        "................",
    ], tool_pal), "item/butter_boots.png")

    # Butter Boat item icon (warm oak boat with golden butter hull coating)
    boat_pal = {
        "o": rgba("#4A2E14"),
        "w": rgba("#9E7442"),
        "l": rgba("#BD9059"),
        "d": rgba("#78552E"),
        "b": rgba("#F7D44A"),
        "h": rgba("#FFF4A8"),
        "g": rgba("#CC931B"),
    }
    save_png(draw_grid([
        "................",
        "................",
        "................",
        "................",
        "................",
        "..oo........oo..",
        ".olwo......owdo.",
        ".owllooooooowdo.",
        ".owllwwwwwwdddo.",
        "..ohbbbbbbbbgo..",
        "..obbbbbbbbbgo..",
        "...ogbbbbbbgo...",
        "....ooggggoo....",
        "......oooo......",
        "................",
        "................",
    ], boat_pal), "item/butter_boat.png")


def make_armor_layers() -> None:
    """64x32 worn armor textures: butter_layer_1.png (helm/chest/boots) & butter_layer_2.png (legs)."""
    rng = random.Random(910)
    hi = rgba("#FFE463")
    mid = rgba("#F0B829")
    dark = rgba("#B87B12")
    trim = rgba("#FFF7BD")

    # Layer 1: Helmet (0,0 8x8x8), Boots (0,16 4x12x4), Chestplate (16,16 8x12x4), Sleeves (40,16 4x12x4)
    l1 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint_box_uv(l1, 0, 0, 8, 8, 8, hi, dark, mid, rng)
    # Cut open face visor on helmet front (8,8 8x8)
    fill_rect(l1, 9, 11, 6, 4, (0, 0, 0, 0))
    fill_rect(l1, 8, 10, 8, 1, trim)  # brow trim
    # Chestplate & sleeves & boots
    paint_box_uv(l1, 16, 16, 8, 12, 4, hi, dark, mid, rng)
    fill_rect(l1, 21, 21, 6, 2, trim)  # chest emblem
    paint_box_uv(l1, 40, 16, 4, 12, 4, hi, dark, mid, rng)
    paint_box_uv(l1, 0, 16, 4, 12, 4, hi, dark, mid, rng)
    fill_rect(l1, 0, 16, 16, 9, (0, 0, 0, 0))  # keep only lower boot section
    fill_rect(l1, 0, 25, 16, 1, trim)
    save_png(l1, "models/armor/butter_layer_1.png")

    # Layer 2: Leggings waistband (16,16 8x12x4) + legs (0,16 4x12x4)
    l2 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint_box_uv(l2, 16, 16, 8, 12, 4, hi, dark, mid, rng)
    fill_rect(l2, 16, 20, 24, 2, trim)  # belt
    paint_box_uv(l2, 0, 16, 4, 12, 4, hi, dark, mid, rng)
    fill_rect(l2, 0, 29, 16, 3, (0, 0, 0, 0))  # leave room for boots
    save_png(l2, "models/armor/butter_layer_2.png")


def make_butter_boat_entity_texture() -> None:
    """128x64 vanilla BoatModel texture: oak planks coated in slick golden butter keel."""
    rng = random.Random(920)
    img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
    px = img.load()
    wood_hi = rgba("#BA8E56")
    wood_mid = rgba("#9E7442")
    wood_dark = rgba("#78542C")
    butter_hi = rgba("#FFE466")
    butter_mid = rgba("#F2BD2E")

    # Fill boat hull wood planks with subtle grain
    for y in range(64):
        for x in range(128):
            plank = wood_hi if (y % 4 == 0) else (wood_dark if (y % 4 == 3) else wood_mid)
            px[x, y] = shade(plank, rng.randint(-6, 6))

    # Golden slick butter hull bottom (0,0..76,28) and butter-rimmed side rails
    for y in range(28):
        for x in range(76):
            c = butter_hi if ((x + y) % 5 == 0) else butter_mid
            px[x, y] = shade(c, rng.randint(-7, 7))
    # Butter paddle blades (62,0..90,40)
    for y in range(0, 40):
        for x in range(62, 92):
            if y % 8 in (0, 1, 2):
                px[x, y] = shade(butter_hi, rng.randint(-5, 5))

    save_png(img, "entity/boat/butter_boat.png")


def make_crusty_king_texture() -> None:
    """512x256 texture matching CrustyKingModel: abyssal moray + whale shark + wobbegong + golden butter head spine."""
    img = Image.new("RGBA", (512, 256), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(9999)

    skin_abyss = rgba("#332312")     # deep dark-brown abyssal crust
    skin_mid = rgba("#543A1C")       # mottled wobbegong carpet brown
    skin_belly = rgba("#9E804B")     # pale curdled tan underside
    wob_ring = rgba("#78572A")       # wobbegong saddle blotches
    whale_dot = rgba("#E3C76B")      # pale golden whale-shark constellation spots
    spine_hi = rgba("#FFF28A")       # bright golden butter spine crest on head
    spine_mid = rgba("#F2BA26")
    spine_base = rgba("#B57810")
    fin_dark = rgba("#291B0C")       # ragged moray dorsal ribbon fin
    fin_edge = rgba("#A37C2A")
    gum_flesh = rgba("#7D2E35")      # cavernous moray inner mouth
    fang_ivory = rgba("#FFF6CC")     # translucent needle moray fangs

    def paint_abyss_box(u: int, v: int, w: int, h: int, d: int,
                        top_c: Color, bot_c: Color, side_c: Color, spotted: bool = True) -> None:
        paint_box_uv(img, u, v, w, h, d, top_c, bot_c, side_c, rng)
        if not spotted:
            return
        # Top face: wobbegong carpet rings + whale-shark golden spots
        for yy in range(v, v + d):
            for xx in range(u + d, u + d + w):
                if ((xx + yy) % 7 == 0 and (xx - yy) % 5 == 0):
                    px[xx, yy] = whale_dot
                elif (yy % 6 in (1, 2)) and ((xx // 4 + yy // 6) % 2 == 0):
                    px[xx, yy] = shade(wob_ring, rng.randint(-6, 6))
        # Left & right flanks: dark crust fading to belly with spots
        for fx in (u, u + d + w):
            for dy in range(h):
                row_col = lerp(top_c, bot_c, dy / max(1, h - 1))
                for dx in range(d):
                    c = shade(row_col, rng.randint(-7, 7))
                    if dy < int(h * 0.65) and (dx % 5 == 2 and dy % 4 == 1):
                        c = whale_dot
                    elif dy < int(h * 0.5) and (dx % 6 in (0, 1)):
                        c = shade(wob_ring, rng.randint(-5, 5))
                    px[fx + dx, v + d + dy] = c

    def paint_teeth(u: int, v: int, w: int, h: int, d: int, down: bool) -> None:
        v0 = v + d
        total_w = 2 * d + 2 * w
        for dx in range(total_w):
            col_mod = dx % 3
            for dy in range(h):
                if col_mod == 2:
                    continue
                tip = (dy == h - 1) if down else (dy == 0)
                if tip and col_mod == 1:
                    continue
                px[u + dx, v0 + dy] = shade(fang_ivory, rng.randint(-8, 8))

    # Head & snout
    paint_abyss_box(0, 0, 36, 12, 26, skin_abyss, skin_belly, skin_mid, True)
    paint_abyss_box(128, 0, 28, 7, 14, skin_abyss, gum_flesh, skin_mid, True)

    # Glowing sinister yellow moray eyes on sides of skull
    for ex in (4, 68):
        fill_rect(img, ex, 29, 5, 4, rgba("#1A0D05"))
        fill_rect(img, ex + 1, 30, 3, 2, rgba("#FFE83B"))
        px[ex + 2, 30] = rgba("#120804")

    # Wobbegong fleshy fringed mouth barbels (cutout fringe notches!)
    for bu, bv, bw, bh, bd in ((216, 0, 8, 2, 16), (268, 0, 8, 2, 16), (320, 0, 22, 2, 6)):
        paint_box_uv(img, bu, bv, bw, bh, bd, wob_ring, skin_belly, wob_ring, rng)
        for xx in range(bu + bd, bu + bd + bw):
            for yy in range(bv, bv + bd):
                if (xx + yy) % 3 == 0:
                    px[xx, yy] = (0, 0, 0, 0)

    # Towering golden Butter Spine crest on its head!
    paint_box_uv(img, 0, 42, 6, 5, 22, spine_mid, spine_base, spine_base, rng)
    paint_box_uv(img, 60, 42, 4, 12, 5, spine_hi, spine_base, spine_mid, rng)
    paint_box_uv(img, 82, 42, 5, 16, 6, spine_hi, spine_base, spine_mid, rng)
    paint_box_uv(img, 108, 42, 4, 11, 6, spine_hi, spine_base, spine_mid, rng)

    # Jaws, inner pharyngeal moray jaw & needle fangs
    paint_abyss_box(132, 26, 26, 6, 24, gum_flesh, skin_belly, skin_mid, False)
    paint_box_uv(img, 288, 26, 12, 6, 12, gum_flesh, gum_flesh, rgba("#A63842"), rng)
    paint_teeth(236, 26, 22, 4, 2, down=True)
    paint_teeth(236, 36, 20, 4, 2, down=False)

    # Trunk + dorsal ribbon + sweeping whale-shark pectorals
    paint_abyss_box(0, 74, 34, 18, 30, skin_abyss, skin_belly, skin_mid, True)
    paint_box_uv(img, 132, 74, 3, 12, 28, fin_edge, fin_dark, fin_dark, rng)
    paint_abyss_box(200, 74, 26, 3, 18, skin_abyss, skin_belly, skin_mid, True)
    paint_abyss_box(200, 100, 26, 3, 18, skin_abyss, skin_belly, skin_mid, True)

    # 5 long serpentine moray body segments + continuous dorsal ribbon + pelvic fins + tail
    paint_abyss_box(0, 126, 28, 16, 28, skin_abyss, skin_belly, skin_mid, True)
    paint_box_uv(img, 116, 126, 2, 11, 28, fin_edge, fin_dark, fin_dark, rng)
    paint_abyss_box(380, 44, 14, 2, 12, skin_abyss, skin_belly, skin_mid, True)
    paint_abyss_box(380, 62, 14, 2, 12, skin_abyss, skin_belly, skin_mid, True)

    paint_abyss_box(180, 126, 24, 14, 28, skin_abyss, skin_belly, skin_mid, True)
    paint_box_uv(img, 288, 126, 2, 10, 28, fin_edge, fin_dark, fin_dark, rng)

    paint_abyss_box(352, 126, 20, 12, 28, skin_abyss, skin_belly, skin_mid, True)
    paint_box_uv(img, 380, 0, 2, 9, 28, fin_edge, fin_dark, fin_dark, rng)

    paint_abyss_box(0, 174, 16, 10, 28, skin_abyss, skin_belly, skin_mid, True)
    paint_box_uv(img, 92, 174, 2, 8, 28, fin_edge, fin_dark, fin_dark, rng)

    paint_abyss_box(156, 174, 12, 8, 28, skin_abyss, skin_belly, skin_mid, True)
    paint_box_uv(img, 240, 174, 2, 7, 28, fin_edge, fin_dark, fin_dark, rng)

    paint_box_uv(img, 304, 174, 2, 18, 34, fin_edge, fin_dark, fin_dark, rng)

    save_png(img, "entity/crusty_king.png")


# =============================================================================
# 5. COMPLETE README.MD MOD GUIDE & REFERENCE
# =============================================================================

README_CONTENT = """# Butter Mod (`buttermod`)

A **Minecraft 1.21.1 (Fabric)** mod that introduces the **Butter Dimension** — a golden, cholesterol-rich realm with 8 biomes (from towering whipped-cream spires and subterranean Butter Caves to a pitch-dark abyssal sea ruled by the 1,000 HP **Crusty King**), custom dairy crafting, fall-cushioning blocks, fast Butter Boats, Butter Ore tools & armor, and custom aquatic & land wildlife.

---

## Getting Started (Survival Guide)

### 1. Churning Butter in a Cauldron
1. Right-click an empty **Cauldron** with a **Milk Bucket** to fill a **Milk Cauldron**.
2. Leave it **indoors, in shade, at night, or in rain** for **60 seconds** → it churns into a **Butter Cauldron**.
   * *Warning:* Leaving a Milk Cauldron in **direct daytime sunlight** for 60 seconds turns it into a **Spoiled Milk Cauldron** (drifts warning smoke). Scooping it yields a drinkable **Bucket of Spoiled Milk** that inflicts Nausea & Poison.
3. Scoop the Butter Cauldron with an empty **Bucket** to get a **Bucket of Butter**, then craft it into **4 Sticks of Butter** (returns your empty bucket).
4. Craft **9 Sticks of Butter** into a **Block of Butter**.

### 2. Entering the Butter Dimension
1. Build a Nether-style portal frame out of **Blocks of Butter** (minimum 4×5 outer / 2×3 interior, up to 21×21 interior).
2. Right-click the inside of the frame with a **Bucket of Milk** — it lights the **Butter Portal** and hands back an empty **Bucket**.
3. Step through to arrive in the **Butter Dimension** (a safe landing ledge is automatically placed if you arrive over Melted Butter).

---

## Biomes (8 Total)

| Biome | ID | Terrain & Highlights | Wildlife |
| :--- | :--- | :--- | :--- |
| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter dotted with **Melted Butter** lakes and Buttercrunch shores. | 12-variant **Butterfish** |
| **Butter Block** | `buttermod:butter_block` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting out of the ground. | **Cream Cows** |
| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous-style rolling hills of Margarine Turf, 3–5 block tall **Buttergrass**, **Buttercups**, and floating pollen. | **Butterbees**, **Cream Cows** |
| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges and grounded fluted **Cream Spires** capped with **Whipped Cream**. | — |
| **Butter Caves** | `buttermod:butter_caves` | Underground caverns below all biomes lined with butter floors/ceilings, hanging stalactites, and floor stalagmites. | **Butter Bugs** |
| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ≈ 48`) over Soft Butter and Buttercrunch seabeds. | 5-variant **Butter Ocean Fish**, **Butterfish** |
| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep murky golden ocean (`Y ≈ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |
| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight drops to zero. | **Crusty King**, **Butteragon**, **Butter Ocean Fish** |

---

## Mobs & Bosses

| Mob | Health | Behavior | Habitat | Drops |
| :--- | :---: | :--- | :--- | :--- |
| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Margarine Meadows | — |
| **Cream Cow** | 14 HP | Passive; breedable with Wheat, Buttergrass, or Buttercups | Margarine Meadows, Butter Block | Leather, Beef/Steak + **Butterballs** |
| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish (Golden, Salted, Honey, Garlic Herb, Cinnamon Swirl, Whipped Fantail, Browned Loach, Margarine Neon, Ghee Goldfish, Buttermilk Koi, Maple Glaze, Sweet Cream) | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |
| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish (Churn Tuna, Ghee Mackerel, Brine Snapper, Cream Rayfish, Abyssal Lardfish) | Butter Sea, Deep & Dark Butter Sea | 1–2 Raw Butterfish, chance of Butterball |
| **Butter Bug** | 10 HP | Neutral until provoked; tempted by Butterballs & Sticks; bites apply 5s of **Buttered** | Butter Caves | 1–2 Butterballs |
| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator with protruding jaw strike (10 dmg + Slowness/Nausea) | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |
| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine and boss bar. Deals **14 melee damage** and fires a **10-damage abyssal Sonar Blast** (34-block range + Darkness & Buttered) | Dark Butter Sea | 6–12 **Butter Gems**, 8–16 Blocks of Butter, 10–16 Butterballs |

---

## Blocks, Fall Cushioning & Underground Strata

### Fall-Damage Mitigation
| Block Category | Fall Damage Reduced | Damage Taken |
| :--- | :---: | :---: |
| **Soft Butter** | **90%** | 10% |
| **Block of Butter** | **40%** | 60% |
| **All Hard Butters & Butterstones** *(Hardened Butter, Cracked Butter, Butterstone, Condensed Butter, Ultra Condensed Butter, Carbonized Butter, Buttercrunch, Creamy Stone)* | **25%** | 75% |

### Underground Strata & Ore
Digging beneath the Butter Dimension reveals layered butter geology:
* **Butterstone** — Primary stone layer.
* **Condensed Butter** (`Y = -24` to `52`, requires Stone Pickaxe) — Compressed amber-gold strata.
* **Ultra Condensed Butter** (`Y = -54` to `14`, requires Iron Pickaxe) — Deep orange crystalline strata.
* **Carbonized Butter** (`Y = -62` to `-12`, requires Iron Pickaxe) — Dark charred basalt-like butter layer and Dark Butter Sea floor.
* **Butter Ore** (`Y = -58` to `40`, requires Iron Pickaxe) — Drops **Butter Gems** (supports **Fortune** & **Silk Touch**; Silk-Touched ore can also be smelted or blasted).

---

## Items, Tools, Armor & Mechanics

### Key Mechanics
* **Melted Butter Fluid:** Behaves like water for swimming, drowning, and fish survival. Standard wooden boats float on it at reduced speed (`0.6×`), while a **Butter Boat** glides across Melted Butter at **`1.5×` vanilla water boat speed**.
* **Butterknife:** Crafted with 1 Stone or Cobblestone directly above 1 Stick. Deals 4 attack damage (slightly less than a Stone Sword). **Right-click a Block of Butter or Soft Butter** to shave off a **Butterball** at the cost of 1 durability.
* **Buttered Status Effect (Slippery):** **Right-click any player or mob with a Stick of Butter** (or **Sneak + Right-click air** to butter yourself) to consume 1 stick and apply **30 seconds of Buttered**, making every surface as slippery as Blue Ice with dripping butter particles.
* **Butter Tools & Armor:** Crafted from **Butter Gems** in standard tool/armor patterns. Offers **Diamond-tier stats** (mining speed, attack damage, 20 armor, 2.0 toughness) paired with **Iron-tier durability** (250 uses for tools; Iron durability multiplier for armor).

### Crafting Recipes Quick Reference
| Output | Recipe |
| :--- | :--- |
| **Stick of Butter (×4)** | 1 Bucket of Butter (shapeless; returns Bucket) |
| **Stick of Butter (×1)** | 4 Butterballs (shapeless) |
| **Block of Butter** | 9 Sticks of Butter (3×3) |
| **Butterknife** | 1 Cobblestone or Stone over 1 Stick |
| **Butter Boat** | Standard Boat planks (`P P` / `PPP`) + **3 Sticks of Butter** along the bottom row (`BBB`) |
| **Butter Tools & Armor** | Standard vanilla tool/armor shapes using **Butter Gems** |

---

## Useful Testing Commands
```mcfunction
# Enter the Butter Dimension directly
/execute in buttermod:butter_dimension run tp @s 0 110 0

# Locate any biome
/locate biome buttermod:butter_bay
/locate biome buttermod:butter_block
/locate biome buttermod:margarine_meadows
/locate biome buttermod:creamy_cliffs
/locate biome buttermod:butter_caves
/locate biome buttermod:butter_sea
/locate biome buttermod:deep_butter_sea
/locate biome buttermod:dark_butter_sea

# Summon bosses & mobs
/summon buttermod:butteragon
/summon buttermod:crusty_king
/summon buttermod:butter_bug

Development & Building the .jar
Requirements: Minecraft 1.21.1, Fabric Loader >=0.16.0, Fabric API (0.116.19+1.21.1), Java 21+ (or JDK 25 if running Gradle 9 / Loom 1.20).

Run dev client: ./gradlew runClient (Windows: .\\gradlew.bat runClient)

Build playable .jar: ./gradlew build → grab build/libs/buttermod-1.0.0.jar (ignore -sources.jar) and drop it into .minecraft/mods/ alongside Fabric API for 1.21.1.
"""

def main() -> None:
    write_tags()
    write_worldgen()
    write_recipes_and_loot()
    write_models_and_lang()
    make_block_textures()
    make_item_textures()
    make_armor_layers()
    make_butter_boat_entity_texture()
    make_crusty_king_texture()

readme_path = ROOT / "README.md"
readme_path.write_text(README_CONTENT.lstrip("\n"), encoding="utf-8")
print(f"wrote {readme_path}")
print("\nDone! Fluid fix, Dark Butter Sea, underground strata & ore, recipes, textures, and README.md generated.")

if __name__ == "__main__":
    main()