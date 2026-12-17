#!/usr/bin/env python3
"""Part 3 Final: Dry Butter Caves, Forested Fields, rare Butter Mountain + Temple, Mr. Butterman, fixed buckets/boat & README."""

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
# 1. WORLDGEN: DRY BUTTER CAVES, FORESTED FIELDS, RARE BUTTER MOUNTAIN & SPAWNS
# =============================================================================

def write_worldgen() -> None:
    # Humidity density function (feeds noise_router.vegetation -> multi_noise humidity)
    write_json(DATA / "worldgen/density_function/butter/humidity.json", {
        "type": "minecraft:flat_cache",
        "argument": {
            "type": "minecraft:noise",
            "noise": "minecraft:vegetation",
            "xz_scale": 0.45,
            "y_scale": 0.0,
        },
    })

    # Boost high-continentalness offset slightly so rare Butter Mountain peaks soar cleanly above Y=140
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
                {"location": 0.34, "value": -0.24, "derivative": 0.9},
                {"location": 0.55, "value": 0.02, "derivative": 0.55},
                {"location": 0.85, "value": 0.14, "derivative": 0.2},
            ],
        },
    })

    # Configured & Placed features for Carboniferous Butter Tree and Butter Temple
    write_json(DATA / "worldgen/configured_feature/carboniferous_butter_tree.json", {
        "type": "buttermod:carboniferous_butter_tree",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/carboniferous_butter_tree.json", {
        "feature": "buttermod:carboniferous_butter_tree",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 2},
            {"type": "minecraft:count", "count": 1},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
            {"type": "minecraft:biome"},
        ],
    })

    write_json(DATA / "worldgen/configured_feature/butter_temple.json", {
        "type": "buttermod:butter_temple",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/butter_temple.json", {
        "feature": "buttermod:butter_temple",
        "placement": [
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
    land_carvers = {
        "air": ["buttermod:butter_cave", "buttermod:butter_cave_deep"],
    }

    # New Biome 1: Forested Fields (open prehistoric fields with spaced towering Carboniferous Butter Trees)
    write_json(DATA / "worldgen/biome/forested_fields.json", {
        "has_precipitation": False,
        "temperature": 0.8,
        "downfall": 0.7,
        "creature_spawn_probability": 0.15,
        "effects": {
            "sky_color": 14676395,
            "fog_color": 15725496,
            "water_color": 15257423,
            "water_fog_color": 11574064,
            "grass_color": 11589704,
            "foliage_color": 12440122,
            "particle": {
                "options": {"type": "minecraft:spore_blossom_air"},
                "probability": 0.009,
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
                {"type": "buttermod:cream_cow", "weight": 10, "minCount": 2, "maxCount": 4},
                {"type": "buttermod:butterbee", "weight": 14, "minCount": 2, "maxCount": 4},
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
            [], [], [], [], [], [],
            underground_ores,
            [], [],
            [
                "buttermod:carboniferous_butter_tree",
                "buttermod:patch_buttergrass",
                "buttermod:patch_buttercup",
            ],
        ],
    })

    # New Biome 2: Rare Butter Mountain (crowned by the Butter Temple + Mr. Butterman)
    write_json(DATA / "worldgen/biome/butter_mountain.json", {
        "has_precipitation": False,
        "temperature": 0.5,
        "downfall": 0.25,
        "effects": {
            "sky_color": 16570224,
            "fog_color": 16768652,
            "water_color": 16171840,
            "water_fog_color": 12554008,
            "grass_color": 15254855,
            "foliage_color": 14530356,
            "particle": {
                "options": {"type": "minecraft:falling_nectar"},
                "probability": 0.014,
            },
            "mood_sound": {
                "sound": "minecraft:ambient.cave",
                "tick_delay": 5200,
                "block_search_extent": 8,
                "offset": 2.0,
            },
        },
        "spawners": {
            "ambient": [],
            "axolotls": [],
            "creature": [],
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
            ["buttermod:butter_temple"],
            [], [], [],
            underground_ores,
        ],
    })

    # Tune down Butteragon spawns & cap Crusty King strictly in Deep/Dark Butter Sea
    deep_path = DATA / "worldgen/biome/deep_butter_sea.json"
    deep = json.loads(deep_path.read_text(encoding="utf-8"))
    deep["spawners"]["monster"] = [
        {"type": "buttermod:butteragon", "weight": 2, "minCount": 1, "maxCount": 1},
    ]
    deep["spawn_costs"] = {
        "buttermod:butteragon": {"energy_budget": 0.65, "charge": 0.95},
    }
    write_json(deep_path, deep)

    dark_path = DATA / "worldgen/biome/dark_butter_sea.json"
    dark = json.loads(dark_path.read_text(encoding="utf-8"))
    dark["spawners"]["monster"] = [
        {"type": "buttermod:crusty_king", "weight": 1, "minCount": 1, "maxCount": 1},
        {"type": "buttermod:butteragon", "weight": 2, "minCount": 1, "maxCount": 1},
    ]
    dark["spawn_costs"] = {
        "buttermod:crusty_king": {"energy_budget": 0.6, "charge": 1.25},
        "buttermod:butteragon": {"energy_budget": 0.65, "charge": 0.95},
    }
    write_json(dark_path, dark)

    # Update 10-biome dimension layout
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
                    # Lowlands
                    biome_entry("buttermod:butter_bay", [-0.06, 0.14], [-1.0, 0.18], [-1.0, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [-0.06, 0.14], [0.18, 1.0], [-1.0, 1.0], [0.0, 0.22]),
                    # Midlands / Fields
                    biome_entry("buttermod:margarine_meadows", [0.14, 0.34], [-1.0, 0.18], [-1.0, 0.05], [0.0, 0.22]),
                    biome_entry("buttermod:forested_fields", [0.14, 0.34], [-1.0, 0.18], [0.05, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [0.14, 0.34], [0.18, 1.0], [-1.0, 0.20], [0.0, 0.22]),
                    biome_entry("buttermod:forested_fields", [0.14, 0.34], [0.18, 1.0], [0.20, 1.0], [0.0, 0.22]),
                    # Highlands (Butter Mountain is the rare warm peak zone)
                    biome_entry("buttermod:creamy_cliffs", [0.34, 1.0], [-1.0, 0.42], [-1.0, 1.0], [0.0, 0.22]),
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

    # Update noise_settings:
    # 1) Enable local aquifers with negative-biased floodedness so MOST Butter Caves stay DRY!
    # 2) Wire vegetation -> buttermod:butter/humidity
    # 3) Add surface rules for forested_fields & butter_mountain
    ns_path = DATA / "worldgen/noise_settings/butter_dimension.json"
    ns = json.loads(ns_path.read_text(encoding="utf-8"))

    ns["aquifers_enabled"] = True
    ns["noise_router"]["barrier"] = {
        "type": "minecraft:noise",
        "noise": "minecraft:aquifer_barrier",
        "xz_scale": 1.0,
        "y_scale": 0.5,
    }
    ns["noise_router"]["fluid_level_floodedness"] = {
        "type": "minecraft:add",
        "argument1": -0.48,
        "argument2": {
            "type": "minecraft:noise",
            "noise": "minecraft:aquifer_fluid_level_floodedness",
            "xz_scale": 1.0,
            "y_scale": 0.67,
        },
    }
    ns["noise_router"]["fluid_level_spread"] = {
        "type": "minecraft:noise",
        "noise": "minecraft:aquifer_fluid_level_spread",
        "xz_scale": 1.0,
        "y_scale": 0.7142857142857143,
    }
    ns["noise_router"]["lava"] = -1.0
    ns["noise_router"]["vegetation"] = "buttermod:butter/humidity"

    forested_fields_rule = {
        "type": "minecraft:condition",
        "if_true": {"type": "minecraft:biome", "biome_is": ["buttermod:forested_fields"]},
        "then_run": {
            "type": "minecraft:condition",
            "if_true": {"type": "minecraft:not", "invert": {"type": "minecraft:steep"}},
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
                            "type": "minecraft:condition",
                            "if_true": {
                                "type": "minecraft:water",
                                "offset": -1,
                                "surface_depth_multiplier": 0,
                                "add_stone_depth": False,
                            },
                            "then_run": {
                                "type": "minecraft:block",
                                "result_state": {"Name": "buttermod:margarine_turf"},
                            },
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
                            "result_state": {"Name": "buttermod:margarine_soil"},
                        },
                    },
                ],
            },
        },
    }

    butter_mountain_rule = {
        "type": "minecraft:condition",
        "if_true": {"type": "minecraft:biome", "biome_is": ["buttermod:butter_mountain"]},
        "then_run": {
            "type": "minecraft:sequence",
            "sequence": [
                {
                    "type": "minecraft:condition",
                    "if_true": {
                        "type": "minecraft:y_above",
                        "anchor": {"absolute": 158},
                        "surface_depth_multiplier": 2,
                        "add_stone_depth": False,
                    },
                    "then_run": {
                        "type": "minecraft:sequence",
                        "sequence": [
                            {
                                "type": "minecraft:condition",
                                "if_true": {"type": "minecraft:steep"},
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:condensed_butter"},
                                },
                            },
                            {
                                "type": "minecraft:condition",
                                "if_true": {
                                    "type": "minecraft:stone_depth",
                                    "offset": 1,
                                    "add_surface_depth": False,
                                    "secondary_depth_range": 0,
                                    "surface_type": "floor",
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:butter_block"},
                                },
                            },
                        ],
                    },
                },
                {
                    "type": "minecraft:condition",
                    "if_true": {"type": "minecraft:steep"},
                    "then_run": {
                        "type": "minecraft:block",
                        "result_state": {"Name": "buttermod:butterstone"},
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
                        "type": "minecraft:sequence",
                        "sequence": [
                            {
                                "type": "minecraft:condition",
                                "if_true": {
                                    "type": "minecraft:noise_threshold",
                                    "noise": "minecraft:surface",
                                    "min_threshold": 0.2,
                                    "max_threshold": 1.0,
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:butter_block"},
                                },
                            },
                            {
                                "type": "minecraft:block",
                                "result_state": {"Name": "buttermod:hardened_butter"},
                            },
                        ],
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
                           for b in ("buttermod:forested_fields", "buttermod:butter_mountain"))
            ]
            inner.extend([forested_fields_rule, butter_mountain_rule])
            entry["then_run"]["sequence"] = inner
            break

    write_json(ns_path, ns)


# =============================================================================
# 2. TAGS, RECIPES, LOOT TABLES, BLOCKSTATES, MODELS & LANG
# =============================================================================

def write_data_and_models() -> None:
    # Vanilla wood & tool tags for Butterwood
    write_json(MC_DATA / "tags/block/logs.json", {"replace": False, "values": ["buttermod:butter_log"]})
    write_json(MC_DATA / "tags/block/logs_that_burn.json", {"replace": False, "values": ["buttermod:butter_log"]})
    write_json(MC_DATA / "tags/item/logs.json", {"replace": False, "values": ["buttermod:butter_log"]})
    write_json(MC_DATA / "tags/block/planks.json", {"replace": False, "values": ["buttermod:butter_planks"]})
    write_json(MC_DATA / "tags/item/planks.json", {"replace": False, "values": ["buttermod:butter_planks"]})
    write_json(MC_DATA / "tags/block/leaves.json", {"replace": False, "values": ["buttermod:butter_leaves"]})
    write_json(MC_DATA / "tags/block/mineable/axe.json", {
        "replace": False,
        "values": ["buttermod:butter_log", "buttermod:butter_planks"],
    })
    write_json(MC_DATA / "tags/block/mineable/hoe.json", {
        "replace": False,
        "values": ["buttermod:butter_leaves"],
    })

    # Butter Planks recipe (1 Butter Log -> 4 Butter Planks)
    write_json(DATA / "recipe/butter_planks.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "building",
        "group": "planks",
        "ingredients": [{"item": "buttermod:butter_log"}],
        "result": {"id": "buttermod:butter_planks", "count": 4},
    })

    # Block Loot Tables
    for bname in ("butter_log", "butter_planks"):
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

    write_json(DATA / "loot_table/blocks/butter_leaves.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{
                "type": "minecraft:alternatives",
                "children": [
                    {
                        "type": "minecraft:item",
                        "name": "buttermod:butter_leaves",
                        "conditions": [{
                            "condition": "minecraft:any_of",
                            "terms": [
                                {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}},
                                {
                                    "condition": "minecraft:match_tool",
                                    "predicate": {
                                        "predicates": {
                                            "minecraft:enchantments": [{
                                                "enchantments": "minecraft:silk_touch",
                                                "levels": {"min": 1},
                                            }]
                                        }
                                    },
                                },
                            ],
                        }],
                    },
                    {
                        "type": "minecraft:item",
                        "name": "minecraft:stick",
                        "conditions": [{"condition": "minecraft:random_chance", "chance": 0.12}],
                    },
                ],
            }],
        }],
        "random_sequence": "buttermod:blocks/butter_leaves",
    })

    write_json(DATA / "loot_table/blocks/butter_splash.json", {
        "type": "minecraft:block",
        "pools": [],
        "random_sequence": "buttermod:blocks/butter_splash",
    })

    # Mr. Butterman Boss Loot Table
    def loot_inc(lo: float, hi: float) -> dict:
        return {
            "function": "minecraft:enchanted_count_increase",
            "enchantment": "minecraft:looting",
            "count": {"type": "minecraft:uniform", "min": lo, "max": hi},
        }

    write_json(DATA / "loot_table/entities/mr_butterman.json", {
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
                         "count": {"type": "minecraft:uniform", "min": 5.0, "max": 9.0}},
                        loot_inc(1.0, 2.0),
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
                    "name": "buttermod:butter_stick",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 8.0, "max": 16.0}},
                        loot_inc(2.0, 4.0),
                    ],
                }],
            },
        ],
        "random_sequence": "buttermod:entities/mr_butterman",
    })

    # Blockstates & Block/Item Models
    write_json(ASSETS / "blockstates/butter_log.json", {
        "variants": {
            "axis=x": {"model": "buttermod:block/butter_log_horizontal", "x": 90, "y": 90},
            "axis=y": {"model": "buttermod:block/butter_log"},
            "axis=z": {"model": "buttermod:block/butter_log_horizontal", "x": 90},
        },
    })
    write_json(ASSETS / "models/block/butter_log.json", {
        "parent": "minecraft:block/cube_column",
        "textures": {"end": "buttermod:block/butter_log_top", "side": "buttermod:block/butter_log"},
    })
    write_json(ASSETS / "models/block/butter_log_horizontal.json", {
        "parent": "minecraft:block/cube_column_horizontal",
        "textures": {"end": "buttermod:block/butter_log_top", "side": "buttermod:block/butter_log"},
    })
    write_json(ASSETS / "models/item/butter_log.json", {"parent": "buttermod:block/butter_log"})

    for bname, parent in (("butter_planks", "minecraft:block/cube_all"), ("butter_leaves", "minecraft:block/leaves")):
        write_json(ASSETS / f"blockstates/{bname}.json", {"variants": {"": {"model": f"buttermod:block/{bname}"}}})
        write_json(ASSETS / f"models/block/{bname}.json", {
            "parent": parent,
            "textures": {"all": f"buttermod:block/{bname}"},
        })
        write_json(ASSETS / f"models/item/{bname}.json", {"parent": f"buttermod:block/{bname}"})

    # Thin gooey Butter Splash block model
    write_json(ASSETS / "blockstates/butter_splash.json", {
        "variants": {"": {"model": "buttermod:block/butter_splash"}},
    })
    write_json(ASSETS / "models/block/butter_splash.json", {
        "ambientocclusion": False,
        "textures": {"particle": "buttermod:block/butter_splash", "splash": "buttermod:block/butter_splash"},
        "elements": [{
            "from": [0, 0.25, 0],
            "to": [16, 1.25, 16],
            "faces": {
                "up": {"uv": [0, 0, 16, 16], "texture": "#splash"},
                "down": {"uv": [0, 0, 16, 16], "texture": "#splash"},
            },
        }],
    })
    write_json(ASSETS / "models/item/butter_splash.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "buttermod:block/butter_splash"},
    })
    write_json(ASSETS / "models/item/mr_butterman_spawn_egg.json", {
        "parent": "minecraft:item/template_spawn_egg",
    })

    # Language file updates
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "block.buttermod.butter_log": "Butter Log",
        "block.buttermod.butter_planks": "Butter Planks",
        "block.buttermod.butter_leaves": "Butter Leaves",
        "block.buttermod.butter_splash": "Butter Splash",
        "item.buttermod.mr_butterman_spawn_egg": "Mr. Butterman Spawn Egg",
        "entity.buttermod.mr_butterman": "Mr. Butterman",
        "entity.buttermod.butter_missile": "Butter Missile",
        "biome.buttermod.forested_fields": "Forested Fields",
        "biome.buttermod.butter_mountain": "Butter Mountain",
    })
    write_json(lang_path, lang)


# =============================================================================
# 3. PIXEL ART: EXACT VANILLA BUCKETS, CHUNKY BOAT, WOOD, SPLASH, MR. BUTTERMAN
# =============================================================================

def make_exact_vanilla_bucket(c1: str, c2: str, c3: str, c4: str) -> Image.Image:
    """Matches vanilla Minecraft's exact 16x16 iron bucket geometry (12px wide x 13px tall)."""
    pal = {
        "o": rgba("#434343"),  # vanilla dark iron rim
        "s": rgba("#6B6B6B"),  # shaded iron
        "m": rgba("#9E9E9E"),  # mid iron
        "l": rgba("#D0D0D0"),  # bright iron
        "w": rgba("#F2F2F2"),  # specular highlight
        "1": rgba(c1),         # top highlight fill
        "2": rgba(c2),         # main fill
        "3": rgba(c3),         # deep fill
        "4": rgba(c4),         # shadow edge fill
    }
    return draw_grid([
        "................",
        ".....oooooo.....",
        "...oollmmddoo...".replace("d", "s"),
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


def make_chunky_butter_boat_item() -> Image.Image:
    """Chunky vanilla-style boat item with deep oak hull, golden butter bottom & twin diagonal oars."""
    pal = {
        "o": rgba("#3B230E"),  # outline
        "d": rgba("#6E4B26"),  # dark oak
        "w": rgba("#9C6E3B"),  # mid oak
        "l": rgba("#C29258"),  # light oak
        "r": rgba("#855B2E"),  # oar shaft
        "p": rgba("#D6A769"),  # oar paddle highlight
        "b": rgba("#F7D44A"),  # bright butter coating
        "h": rgba("#FFF5AB"),  # butter highlight
        "g": rgba("#C98E16"),  # butter shadow
    }
    return draw_grid([
        "................",
        "................",
        "......oo...oo...",
        ".....opr..opr...",
        "....opr..opr....",
        "...o.r..o.r.....",
        "..o..r....r..o..",
        ".olwooooooooowdo",
        ".owllwwwwwwdddo.",
        ".owllwwwwwwdddo.",
        "..ohbbbbbbbbgo..",
        "..ohbbbbbbbbgo..",
        "...obbbbbbbgo...",
        "....oggggggo....",
        ".....oooooo.....",
        "................",
    ], pal)


def make_butterwood_and_splash_textures() -> None:
    # Butter Log side: Carboniferous Lepidodendron diamond-scaled golden-brown bark
    rng = random.Random(1010)
    log = Image.new("RGBA", (16, 16))
    px = log.load()
    bark_hi = rgba("#9E7735")
    bark_mid = rgba("#7D5B24")
    bark_dark = rgba("#543A14")
    resin = rgba("#E8BD46")
    for y in range(16):
        for x in range(16):
            # Interlocking diamond scale pattern
            d = abs((x % 4) - 2) + abs((y % 4) - 2)
            if d == 2:
                c = bark_dark
            elif d == 0:
                c = resin if rng.random() < 0.25 else bark_hi
            else:
                c = bark_mid
            px[x, y] = shade(c, rng.randint(-7, 7))
    save_png(log, "block/butter_log.png")

    # Butter Log top: concentric golden butter heartwood rings
    top = Image.new("RGBA", (16, 16))
    tpx = top.load()
    for y in range(16):
        for x in range(16):
            r = max(abs(x - 7.5), abs(y - 7.5))
            if r >= 6.8:
                c = bark_dark
            elif r >= 5.6:
                c = bark_mid
            elif int(r) % 2 == 0:
                c = rgba("#F2CC59")
            else:
                c = rgba("#D4A135")
            tpx[x, y] = shade(c, rng.randint(-6, 6))
    save_png(top, "block/butter_log_top.png")

    # Butter Planks: warm creamy-gold wooden boards
    planks = Image.new("RGBA", (16, 16))
    ppx = planks.load()
    board_cols = [rgba("#E8BE4D"), rgba("#DCAE3C"), rgba("#F0C95E"), rgba("#D4A333")]
    for y in range(16):
        row_c = board_cols[(y // 4) % 4]
        for x in range(16):
            if y % 4 == 3:
                c = rgba("#996F1C")
            elif (y // 4 == 0 and x == 8) or (y // 4 == 1 and x == 3) or (y // 4 == 2 and x == 12) or (y // 4 == 3 and x == 6):
                c = rgba("#996F1C")
            else:
                c = shade(row_c, rng.randint(-7, 7))
            ppx[x, y] = c
    save_png(planks, "block/butter_planks.png")

    # Butter Leaves: prehistoric golden-chartreuse fronds with crisp cutout gaps
    leaves = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    lpx = leaves.load()
    leaf_pal = [rgba("#82A62E"), rgba("#A8C43B"), rgba("#D6D645"), rgba("#63821F"), rgba("#E8D858")]
    for y in range(16):
        for x in range(16):
            if (x * 5 + y * 3) % 7 == 0 and rng.random() < 0.72:
                continue  # airy cutout holes
            lpx[x, y] = shade(rng.choice(leaf_pal), rng.randint(-8, 8))
    save_png(leaves, "block/butter_leaves.png")

    # Butter Splash: glossy melted puddle splatter
    splash_pal = {
        "o": rgba("#B87E14", 230),
        "m": rgba("#F2C230", 235),
        "y": rgba("#FFE259", 240),
        "h": rgba("#FFF8C2", 245),
    }
    save_png(draw_grid([
        "................",
        "......oo........",
        ".....oymo...oo..",
        "....ooyymoooymo.",
        "..oooyhyyyymmmo.",
        ".oymyhhyyyymmoo.",
        ".oyyyyyyyymmmo..",
        "..oyyhyyymmmmo..",
        "..oyyyyyymmmmoo.",
        "...oyyyymmmmymo.",
        "..ooyyymmmmmooo.",
        ".oymyymmmmoo....",
        "..ooommmoo..oo..",
        ".....ooo...oymo.",
        "............oo..",
        "................",
    ], splash_pal), "block/butter_splash.png")


def make_mr_butterman_and_missile_textures() -> None:
    # 128x128 Mr. Butterman boss texture
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(2026)

    b_hi = rgba("#FFF294")
    b_mid = rgba("#FAD03E")
    b_low = rgba("#D99F1A")
    hat_blk = rgba("#1E1E24")
    hat_hi = rgba("#353540")
    hat_gold = rgba("#F2BD24")
    stache = rgba("#472C12")
    bowtie = rgba("#B81D24")
    bowtie_hi = rgba("#E0363E")

    # Main slab body (0,0) w=14, h=22, d=10
    paint_box_uv(img, 0, 0, 14, 22, 10, b_hi, b_low, b_mid, rng)
    # Glossy sheen stripes on butter slab front (10,10,14x22)
    fill_rect(img, 11, 11, 2, 16, b_hi)
    # Mischievous boss eyes + eyebrows on front face (10,10)
    fill_rect(img, 12, 14, 4, 1, stache)
    fill_rect(img, 18, 14, 4, 1, stache)
    fill_rect(img, 13, 15, 3, 3, rgba("#FFFFFF"))
    fill_rect(img, 18, 15, 3, 3, rgba("#FFFFFF"))
    fill_rect(img, 14, 16, 2, 2, rgba("#141210"))
    fill_rect(img, 18, 16, 2, 2, rgba("#141210"))
    # Cheeky grin beneath mustache
    fill_rect(img, 14, 21, 6, 1, rgba("#78480A"))

    # Handlebar mustache (50,0) w=10, h=2, d=2
    paint_box_uv(img, 50, 0, 10, 2, 2, stache, rgba("#2E1B0A"), stache, rng)

    # Crimson bowtie (86,20) w=6, h=3, d=2
    paint_box_uv(img, 86, 20, 6, 3, 2, bowtie_hi, bowtie, bowtie, rng)
    fill_rect(img, 90, 22, 2, 3, rgba("#FFD642"))  # golden knot

    # Dapper top hat brim (0,34) w=18, h=2, d=14 & crown (0,52) w=12, h=10, d=10
    paint_box_uv(img, 0, 34, 18, 2, 14, hat_hi, hat_blk, hat_blk, rng)
    paint_box_uv(img, 0, 52, 12, 10, 10, hat_hi, hat_blk, hat_blk, rng)
    # Golden ribbon band around the base of the top hat crown
    fill_rect(img, 0, 69, 44, 2, hat_gold)

    # Melting drip base (50,52) w=10, h=6, d=6
    paint_box_uv(img, 50, 52, 10, 6, 6, b_mid, b_low, b_mid, rng)

    # Floating butter-stick arms (50,8 & 68,8) w=4, h=12, d=4
    paint_box_uv(img, 50, 8, 4, 12, 4, b_hi, b_low, b_mid, rng)
    paint_box_uv(img, 68, 8, 4, 12, 4, b_hi, b_low, b_mid, rng)

    # Orbiting mini butter sticks (86,8) w=2, h=6, d=2
    paint_box_uv(img, 86, 8, 2, 6, 2, b_hi, b_mid, b_hi, rng)

    save_png(img, "entity/mr_butterman.png")

    # 32x32 Butter Missile texture (4x4x12 stick with crisp wrapper band)
    missile = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    paint_box_uv(missile, 0, 0, 4, 4, 12, b_hi, b_low, b_mid, rng)
    # Cream & blue butter-paper wrapper band around center of missile
    fill_rect(missile, 4, 12, 4, 4, rgba("#FFFBF0"))
    fill_rect(missile, 20, 12, 4, 4, rgba("#FFFBF0"))
    fill_rect(missile, 12, 4, 4, 4, rgba("#FFFBF0"))
    fill_rect(missile, 16, 4, 4, 4, rgba("#FFFBF0"))
    fill_rect(missile, 5, 13, 2, 2, rgba("#3366CC"))
    fill_rect(missile, 21, 13, 2, 2, rgba("#3366CC"))
    save_png(missile, "entity/butter_missile.png")


# =============================================================================
# 4. UPDATED README.MD (FULL 10-BIOME + MR. BUTTERMAN GUIDE)
# =============================================================================

README_CONTENT = """# Butter Mod (`buttermod`)

A **Minecraft 1.21.1 (Fabric)** mod that introduces the **Butter Dimension** — a 10-biome realm spanning golden lakes, towering Carboniferous butter forests, subterranean Butter Caves, whipped-cream cliffs, rare temple-crowned Butter Mountains ruled by **Mr. Butterman**, and a pitch-dark abyssal ocean ruled by the 1,000 HP **Crusty King**.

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
2. Right-click the inside of the frame with a **Bucket of Milk** — it lights the **Butter Portal** and returns an empty **Bucket**.
3. Step through to arrive in the **Butter Dimension**.

---

## Biomes (10 Total)

| Biome | ID | Terrain & Highlights | Wildlife / Bosses |
| :--- | :--- | :--- | :--- |
| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter dotted with **Melted Butter** lakes and Buttercrunch shores. | 12-variant **Butterfish** |
| **Butter Block** | `buttermod:butter_block` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting from the earth. | **Cream Cows** |
| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous-style rolling hills of Margarine Turf, 3–5 block tall **Buttergrass**, **Buttercups**, and drifting pollen. | **Butterbees**, **Cream Cows** |
| **Forested Fields** | `buttermod:forested_fields` | Wide prehistoric fields punctuated by spaced-out **22–36 block tall Carboniferous Butter Trees** (`Butter Log` & `Butter Leaves`), Buttergrass, and Buttercups. | **Butterbees**, **Cream Cows** |
| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges and grounded fluted **Cream Spires** capped with **Whipped Cream**. | — |
| **Butter Mountain** *(Rare)* | `buttermod:butter_mountain` | Lofty golden alpine peaks crowned by the **Butter Temple** sanctuary at the summit. | **Mr. Butterman** *(Boss)* |
| **Butter Caves** | `buttermod:butter_caves` | Mostly dry underground caverns beneath all biomes lined with butter floors/ceilings, hanging stalactites, floor stalagmites, and occasional melted-butter pools. | **Butter Bugs** |
| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ≈ 48`) over Soft Butter and Buttercrunch seabeds. | 5-variant **Butter Ocean Fish**, **Butterfish** |
| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep golden ocean (`Y ≈ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |
| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight fades to blackness. | **Crusty King** *(1 per sea)*, **Butteragon**, **Butter Ocean Fish** |

---

## Mobs & Bosses

| Mob | Health | Behavior | Habitat | Drops |
| :--- | :---: | :--- | :--- | :--- |
| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Margarine Meadows, Forested Fields | — |
| **Cream Cow** | 14 HP | Passive; breedable with Wheat, Buttergrass, or Buttercups | Margarine Meadows, Forested Fields, Butter Block | Leather, Beef/Steak + **Butterballs** |
| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish (Golden, Salted, Honey, Garlic Herb, Cinnamon Swirl, Whipped Fantail, Browned Loach, Margarine Neon, Ghee Goldfish, Buttermilk Koi, Maple Glaze, Sweet Cream) | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |
| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish (Churn Tuna, Ghee Mackerel, Brine Snapper, Cream Rayfish, Abyssal Lardfish) | Butter Sea, Deep & Dark Butter Sea | 1–2 Raw Butterfish, chance of Butterball |
| **Butter Bug** | 10 HP | Neutral until provoked; tempted by Butterballs & Sticks; bites apply 5s of **Buttered** | Butter Caves | 1–2 Butterballs |
| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator with protruding jaw strike (10 dmg + Slowness/Nausea); capped to 1 per 72-block radius | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |
| **Mr. Butterman** *(Boss)* | **450 HP** | **Hostile** hovering top-hatted butter boss crowning the **Butter Temple**. Orbits overhead firing zero-gravity **Butter Stick Missiles** (8 dmg) and 5-missile fan volleys that leave temporary slowing **Butter Splash** puddles | Butter Mountain (Butter Temple) | 5–9 **Butter Gems**, 6–12 Blocks of Butter, 8–16 Sticks of Butter |
| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine (strictly 1 per sea basin). Deals **14 melee damage** and fires a **10-damage abyssal Sonar Blast** (34-block range + Darkness & Buttered) | Dark Butter Sea | 6–12 **Butter Gems**, 8–16 Blocks of Butter, 10–16 Butterballs |

---

## Blocks, Fall Cushioning & Underground Strata

### Fall-Damage Mitigation & Sounds
| Block Category | Fall Damage Reduced | Damage Taken | Special Effect |
| :--- | :---: | :---: | :--- |
| **Soft Butter** | **90%** | 10% | Plays a juicy **squish sound** scaled to fall height on landing |
| **Block of Butter** | **40%** | 60% | — |
| **All Hard Butters & Butterstones** *(Hardened Butter, Cracked Butter, Butterstone, Condensed Butter, Ultra Condensed Butter, Carbonized Butter, Buttercrunch, Creamy Stone)* | **25%** | 75% | — |

### Underground Strata, Ore & Wood
* **Butterstone** — Primary underground stone layer.
* **Condensed Butter** (`Y = -24` to `52`, requires Stone Pickaxe) — Compressed amber-gold strata.
* **Ultra Condensed Butter** (`Y = -54` to `14`, requires Iron Pickaxe) — Deep orange crystalline strata.
* **Carbonized Butter** (`Y = -62` to `-12`, requires Iron Pickaxe) — Charred basalt-like butter layer and Dark Butter Sea floor.
* **Butter Ore** (`Y = -58` to `40`, requires Iron Pickaxe) — Drops **Butter Gems** (supports **Fortune** & **Silk Touch**; Silk-Touched ore can also be smelted or blasted).
* **Butterwood** (`Butter Log`, `Butter Planks`, `Butter Leaves`) — Harvested from towering Carboniferous Butter Trees in Forested Fields; functions as standard vanilla logs and planks.

---

## Items, Tools, Armor & Mechanics

### Key Mechanics
* **Melted Butter Fluid:** Matches vanilla water swimming, drowning, and fish survival. Standard wooden boats float on it at reduced speed (`0.6×`), while a **Butter Boat** glides across Melted Butter at **`1.5×` vanilla water boat speed**.
* **Butterknife:** Crafted with 1 Cobblestone or Stone directly above 1 Stick. Deals 4 attack damage (slightly less than a Stone Sword). **Right-click a Block of Butter or Soft Butter** to shave off a **Butterball** at the cost of 1 durability.
* **Buttered Status Effect (Slippery):** **Right-click any player or mob with a Stick of Butter** (or **Sneak + Right-click air** to butter yourself) to consume 1 stick and apply **30 seconds of Buttered**, making every surface as slippery as Blue Ice with dripping butter particles.
* **Butter Tools & Armor:** Crafted from **Butter Gems** in standard tool/armor patterns. Offers **Diamond-tier stats** (mining speed, attack damage, 20 armor, 2.0 toughness) paired with **Iron-tier durability** (250 tool uses; Iron armor durability multiplier).

### Crafting Recipes Quick Reference
| Output | Recipe |
| :--- | :--- |
| **Stick of Butter (×4)** | 1 Bucket of Butter (shapeless; returns Bucket) |
| **Stick of Butter (×1)** | 4 Butterballs (shapeless) |
| **Block of Butter** | 9 Sticks of Butter (3×3) |
| **Butter Planks (×4)** | 1 Butter Log |
| **Butterknife** | 1 Cobblestone or Stone over 1 Stick |
| **Butter Boat** | Standard Boat planks (`P P` / `PPP`) + **3 Sticks of Butter** along the bottom row (`BBB`) |
| **Butter Tools & Armor** | Standard vanilla tool/armor shapes using **Butter Gems** |

---

## Useful Testing Commands
```mcfunction
# Enter the Butter Dimension directly
/execute in buttermod:butter_dimension run tp @s 0 110 0

# Locate any of the 10 biomes
/locate biome buttermod:butter_bay
/locate biome buttermod:butter_block
/locate biome buttermod:margarine_meadows
/locate biome buttermod:forested_fields
/locate biome buttermod:creamy_cliffs
/locate biome buttermod:butter_mountain
/locate biome buttermod:butter_caves
/locate biome buttermod:butter_sea
/locate biome buttermod:deep_butter_sea
/locate biome buttermod:dark_butter_sea

# Summon bosses & mobs
/summon buttermod:mr_butterman
/summon buttermod:crusty_king
/summon buttermod:butteragon
/summon buttermod:butter_bug

Development & Building the .jar
Requirements: Minecraft 1.21.1, Fabric Loader >=0.16.0, Fabric API (0.116.19+1.21.1), Java 21+ (or JDK 25 if running Gradle 9 / Loom 1.20).

Run dev client: ./gradlew runClient (Windows: .\\gradlew.bat runClient)

Build playable .jar: ./gradlew build → grab build/libs/buttermod-1.0.0.jar (ignore -sources.jar) and drop it into .minecraft/mods/ alongside Fabric API for 1.21.1.
"""

def main() -> None:
    write_worldgen()
    write_data_and_models()

    # Redraw all 3 buckets in exact vanilla Minecraft bucket shape
    save_png(make_exact_vanilla_bucket("#FFF9C4", "#F7D44A", "#DDA520", "#B07B10"), "item/butter_bucket.png")
    save_png(make_exact_vanilla_bucket("#FFF3A6", "#F5BE28", "#DA9314", "#AD6D09"), "item/melted_butter_bucket.png")
    save_png(make_exact_vanilla_bucket("#E9EBC0", "#B8C97A", "#8EA150", "#687834"), "item/spoiled_milk_bucket.png")

    # Redraw Butter Boat item icon with chunky hull + twin paddles
    save_png(make_chunky_butter_boat_item(), "item/butter_boat.png")

    make_butterwood_and_splash_textures()
    make_mr_butterman_and_missile_textures()

readme_path = ROOT / "README.md"
readme_path.write_text(README_CONTENT.lstrip("\n"), encoding="utf-8")
print(f"wrote {readme_path}")
print("\nDone! Dry Butter Caves, Forested Fields, Butter Mountain + Temple, Mr. Butterman, fixed art & README.md generated.")

if __name__ == "__main__":
    main()