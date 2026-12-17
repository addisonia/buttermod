#!/usr/bin/env python3
"""Generate Part 3 expansion data (6-biome worldgen, loot tables, recipe, models, lang & 20 PNGs)."""

from __future__ import annotations

import json
import math
import random
from pathlib import Path
from PIL import Image

RES = Path("src/main/resources")
ASSETS = RES / "assets/buttermod"
DATA = RES / "data/buttermod"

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
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), "Grid must be 16x16"
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = pal[ch]
    return img


# =============================================================================
# 1. WORLDGEN: 6-BIOME DIMENSION, DENSITY FUNCTIONS, NOISE SETTINGS & FEATURES
# =============================================================================

def write_dimension_and_density() -> None:
    def biome_entry(biome_id: str, cont: list[float], temp: list[float]) -> dict:
        return {
            "biome": biome_id,
            "parameters": {
                "continentalness": cont,
                "temperature": temp,
                "humidity": [-1.0, 1.0],
                "erosion": [-1.0, 1.0],
                "weirdness": [-1.0, 1.0],
                "depth": 0.0,
                "offset": 0.0,
            },
        }

    # Seamless 6-biome partition across (continentalness, temperature)
    write_json(DATA / "dimension/butter_dimension.json", {
        "type": "buttermod:butter_dimension",
        "generator": {
            "type": "minecraft:noise",
            "settings": "buttermod:butter_dimension",
            "biome_source": {
                "type": "minecraft:multi_noise",
                "biomes": [
                    biome_entry("buttermod:deep_butter_sea", [-1.0, -0.34], [-1.0, 1.0]),
                    biome_entry("buttermod:butter_sea", [-0.34, -0.10], [-1.0, 1.0]),
                    biome_entry("buttermod:butter_bay", [-0.10, 0.14], [-1.0, 0.10]),
                    biome_entry("buttermod:butter_block", [-0.10, 0.32], [0.10, 1.0]),
                    biome_entry("buttermod:margarine_meadows", [0.14, 0.32], [-1.0, 0.10]),
                    biome_entry("buttermod:creamy_cliffs", [0.32, 1.0], [-1.0, 1.0]),
                ],
            },
        },
    })

    df = DATA / "worldgen/density_function/butter"

    write_json(df / "continents.json", {
        "type": "minecraft:flat_cache",
        "argument": {
            "type": "minecraft:noise",
            "noise": "minecraft:continentalness",
            "xz_scale": 0.45,
            "y_scale": 0.0,
        },
    })

    write_json(df / "temperature.json", {
        "type": "minecraft:flat_cache",
        "argument": {
            "type": "minecraft:noise",
            "noise": "minecraft:temperature",
            "xz_scale": 0.5,
            "y_scale": 0.0,
        },
    })

    write_json(df / "lakes.json", {
        "type": "minecraft:flat_cache",
        "argument": {
            "type": "minecraft:noise",
            "noise": "minecraft:ridge",
            "xz_scale": 0.85,
            "y_scale": 0.0,
        },
    })

    # Height profile: Deep Sea (~Y=23) -> Sea (~Y=46) -> Bay/Plains (~Y=66..78) -> Cliffs (~Y=118+)
    write_json(df / "offset.json", {
        "type": "minecraft:spline",
        "spline": {
            "coordinate": "buttermod:butter/continents",
            "points": [
                {"location": -0.65, "value": -0.82, "derivative": 0.0},
                {"location": -0.38, "value": -0.78, "derivative": 0.3},
                {"location": -0.22, "value": -0.62, "derivative": 0.6},
                {"location": -0.10, "value": -0.49, "derivative": 0.35},
                {"location": 0.04, "value": -0.46, "derivative": 0.2},
                {"location": 0.24, "value": -0.39, "derivative": 0.35},
                {"location": 0.34, "value": -0.28, "derivative": 0.9},
                {"location": 0.55, "value": -0.08, "derivative": 0.6},
                {"location": 0.85, "value": 0.06, "derivative": 0.2},
            ],
        },
    })

    # Zero peak/crag sculpting outside Creamy Cliffs so oceans, bay & butter block stay clean
    write_json(df / "peak_weight.json", {
        "type": "minecraft:spline",
        "spline": {
            "coordinate": "buttermod:butter/continents",
            "points": [
                {"location": 0.28, "value": 0.0, "derivative": 0.0},
                {"location": 0.36, "value": 0.35, "derivative": 2.5},
                {"location": 0.50, "value": 1.0, "derivative": 0.0},
            ],
        },
    })

    write_json(df / "peaks.json", {
        "type": "minecraft:mul",
        "argument1": "buttermod:butter/peak_weight",
        "argument2": {
            "type": "minecraft:mul",
            "argument1": 0.42,
            "argument2": {
                "type": "minecraft:abs",
                "argument": {
                    "type": "minecraft:noise",
                    "noise": "minecraft:ridge",
                    "xz_scale": 1.35,
                    "y_scale": 0.0,
                },
            },
        },
    })

    write_json(df / "sloped_cheese.json", {
        "type": "minecraft:mul",
        "argument1": 4.0,
        "argument2": {
            "type": "minecraft:add",
            "argument1": {
                "type": "minecraft:y_clamped_gradient",
                "from_y": -64,
                "to_y": 320,
                "from_value": 1.5,
                "to_value": -1.5,
            },
            "argument2": {
                "type": "minecraft:add",
                "argument1": "buttermod:butter/offset",
                "argument2": {
                    "type": "minecraft:add",
                    "argument1": {
                        "type": "minecraft:mul",
                        "argument1": 0.075,
                        "argument2": "buttermod:butter/lakes",
                    },
                    "argument2": "buttermod:butter/peaks",
                },
            },
        },
    })

    write_json(df / "final_density.json", {
        "type": "minecraft:interpolated",
        "argument": {
            "type": "minecraft:add",
            "argument1": "buttermod:butter/sloped_cheese",
            "argument2": {
                "type": "minecraft:mul",
                "argument1": 0.24,
                "argument2": {
                    "type": "minecraft:mul",
                    "argument1": "buttermod:butter/peak_weight",
                    "argument2": {
                        "type": "minecraft:noise",
                        "noise": "minecraft:jagged",
                        "xz_scale": 1.3,
                        "y_scale": 0.85,
                    },
                },
            },
        },
    })


def write_noise_settings() -> None:
    def block(name: str) -> dict:
        return {"type": "minecraft:block", "result_state": {"Name": name}}

    def cond(if_true: dict, then_run: dict) -> dict:
        return {"type": "minecraft:condition", "if_true": if_true, "then_run": then_run}

    def seq(*rules: dict) -> dict:
        return {"type": "minecraft:sequence", "sequence": list(rules)}

    def biome_cond(*biomes: str) -> dict:
        return {"type": "minecraft:biome", "biome_is": list(biomes)}

    def floor_depth(offset: int = 0, add_surface: bool = False) -> dict:
        return {
            "type": "minecraft:stone_depth",
            "offset": offset,
            "add_surface_depth": add_surface,
            "secondary_depth_range": 0,
            "surface_type": "floor",
        }

    def noise_thresh(noise: str, lo: float, hi: float) -> dict:
        return {
            "type": "minecraft:noise_threshold",
            "noise": noise,
            "min_threshold": lo,
            "max_threshold": hi,
        }

    def y_above(y: int, mult: int = 0) -> dict:
        return {
            "type": "minecraft:y_above",
            "anchor": {"absolute": y},
            "surface_depth_multiplier": mult,
            "add_stone_depth": False,
        }

    butter_bay_rule = cond(
        biome_cond("buttermod:butter_bay"),
        seq(
            cond(
                floor_depth(0, False),
                seq(
                    cond(
                        {"type": "minecraft:not", "invert": y_above(67, 1)},
                        seq(
                            cond(noise_thresh("minecraft:gravel", 0.38, 1.0), block("buttermod:buttercrunch")),
                            block("buttermod:soft_butter"),
                        ),
                    ),
                    cond(noise_thresh("minecraft:calcite", 0.36, 1.0), block("buttermod:buttercrunch")),
                    cond(noise_thresh("minecraft:surface", -0.95, -0.52), block("buttermod:butterstone")),
                    cond(noise_thresh("minecraft:surface", -0.52, -0.14), block("buttermod:cracked_butter")),
                    cond(noise_thresh("minecraft:surface_secondary", 0.38, 1.0), block("buttermod:soft_butter")),
                    block("buttermod:hardened_butter"),
                ),
            ),
            cond(
                floor_depth(0, True),
                seq(
                    cond({"type": "minecraft:not", "invert": y_above(66, 0)}, block("buttermod:soft_butter")),
                    cond(noise_thresh("minecraft:gravel", 0.42, 1.0), block("buttermod:buttercrunch")),
                    block("buttermod:hardened_butter"),
                ),
            ),
        ),
    )

    butter_block_rule = cond(
        biome_cond("buttermod:butter_block"),
        seq(
            cond(
                floor_depth(0, False),
                seq(
                    cond({"type": "minecraft:not", "invert": y_above(66, 0)}, block("buttermod:soft_butter")),
                    cond(noise_thresh("minecraft:surface", 0.25, 1.0), block("buttermod:butter_block")),
                    cond(noise_thresh("minecraft:surface", -0.60, -0.25), block("buttermod:cracked_butter")),
                    cond(noise_thresh("minecraft:calcite", 0.42, 1.0), block("buttermod:buttercrunch")),
                    block("buttermod:hardened_butter"),
                ),
            ),
            cond(floor_depth(0, True), block("buttermod:hardened_butter")),
        ),
    )

    butter_sea_rule = cond(
        biome_cond("buttermod:butter_sea"),
        seq(
            cond(
                floor_depth(0, False),
                seq(
                    cond(noise_thresh("minecraft:gravel", 0.28, 1.0), block("buttermod:buttercrunch")),
                    cond(noise_thresh("minecraft:surface", -0.80, -0.35), block("buttermod:hardened_butter")),
                    block("buttermod:soft_butter"),
                ),
            ),
            cond(floor_depth(0, True), block("buttermod:hardened_butter")),
        ),
    )

    deep_butter_sea_rule = cond(
        biome_cond("buttermod:deep_butter_sea"),
        seq(
            cond(
                floor_depth(0, False),
                seq(
                    cond(noise_thresh("minecraft:gravel", 0.32, 1.0), block("buttermod:buttercrunch")),
                    cond(noise_thresh("minecraft:surface", 0.32, 1.0), block("buttermod:cracked_butter")),
                    block("buttermod:butterstone"),
                ),
            ),
            cond(floor_depth(0, True), block("buttermod:butterstone")),
        ),
    )

    creamy_cliffs_rule = cond(
        biome_cond("buttermod:creamy_cliffs"),
        seq(
            cond(
                y_above(152, 2),
                seq(
                    cond({"type": "minecraft:steep"}, block("buttermod:creamy_stone")),
                    cond(floor_depth(2, False), block("buttermod:whipped_cream_block")),
                ),
            ),
            cond(
                y_above(106, 2),
                seq(
                    cond(
                        {"type": "minecraft:steep"},
                        cond(noise_thresh("minecraft:surface", -1.0, -0.35), block("buttermod:butterstone")),
                    ),
                    cond(floor_depth(3, False), block("buttermod:creamy_stone")),
                ),
            ),
            cond(
                {"type": "minecraft:not", "invert": {"type": "minecraft:steep"}},
                cond(
                    floor_depth(1, False),
                    seq(
                        cond(noise_thresh("minecraft:surface", -0.05, 1.0), block("buttermod:creamy_stone")),
                        block("buttermod:hardened_butter"),
                    ),
                ),
            ),
        ),
    )

    margarine_meadows_rule = cond(
        biome_cond("buttermod:margarine_meadows"),
        cond(
            {"type": "minecraft:not", "invert": {"type": "minecraft:steep"}},
            seq(
                cond(
                    floor_depth(0, False),
                    cond(
                        {
                            "type": "minecraft:water",
                            "offset": -1,
                            "surface_depth_multiplier": 0,
                            "add_stone_depth": False,
                        },
                        block("buttermod:margarine_turf"),
                    ),
                ),
                cond(floor_depth(0, True), block("buttermod:margarine_soil")),
            ),
        ),
    )

    write_json(DATA / "worldgen/noise_settings/butter_dimension.json", {
        "sea_level": 64,
        "disable_mob_generation": false_val(),
        "aquifers_enabled": False,
        "ore_veins_enabled": False,
        "legacy_random_source": False,
        "default_block": {"Name": "buttermod:butterstone"},
        "default_fluid": {"Name": "buttermod:melted_butter", "Properties": {"level": "0"}},
        "noise": {"min_y": -64, "height": 384, "size_horizontal": 1, "size_vertical": 2},
        "noise_router": {
            "barrier": 0,
            "fluid_level_floodedness": 0,
            "fluid_level_spread": 0,
            "lava": 0,
            "temperature": "buttermod:butter/temperature",
            "vegetation": 0,
            "continents": "buttermod:butter/continents",
            "erosion": 0,
            "depth": 0,
            "ridges": "buttermod:butter/lakes",
            "initial_density_without_jaggedness": "buttermod:butter/sloped_cheese",
            "final_density": "buttermod:butter/final_density",
            "vein_toggle": 0,
            "vein_ridged": 0,
            "vein_gap": 0,
        },
        "spawn_target": [{
            "temperature": [-1.0, 1.0],
            "humidity": [-1.0, 1.0],
            "continentalness": [-0.08, 0.26],
            "erosion": [-1.0, 1.0],
            "weirdness": [-1.0, 1.0],
            "depth": 0.0,
            "offset": 0.0,
        }],
        "surface_rule": seq(
            cond(
                {
                    "type": "minecraft:vertical_gradient",
                    "random_name": "minecraft:bedrock_floor",
                    "true_at_and_below": {"above_bottom": 0},
                    "false_at_and_above": {"above_bottom": 5},
                },
                block("minecraft:bedrock"),
            ),
            cond(
                {"type": "minecraft:above_preliminary_surface"},
                seq(
                    butter_bay_rule,
                    butter_block_rule,
                    butter_sea_rule,
                    deep_butter_sea_rule,
                    creamy_cliffs_rule,
                    margarine_meadows_rule,
                ),
            ),
        ),
    })


def false_val() -> bool:
    return False


def write_biomes_and_features() -> None:
    # Giant Butter Block feature JSONs
    write_json(DATA / "worldgen/configured_feature/giant_butter_block.json", {
        "type": "buttermod:giant_butter_block",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/giant_butter_block.json", {
        "feature": "buttermod:giant_butter_block",
        "placement": [
            {"type": "minecraft:count", "count": 1},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
            {"type": "minecraft:biome"},
        ],
    })

    # Updated Butter Bay (now spawns 12-variant Butterfish in lakes!)
    write_json(DATA / "worldgen/biome/butter_bay.json", {
        "has_precipitation": False,
        "temperature": 0.9,
        "downfall": 0.2,
        "effects": {
            "sky_color": 16574886,
            "fog_color": 16773826,
            "water_color": 16107586,
            "water_fog_color": 13210910,
            "grass_color": 15254855,
            "foliage_color": 14266939,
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
            "creature": [],
            "misc": [],
            "monster": [],
            "underground_water_creature": [],
            "water_ambient": [
                {"type": "buttermod:butterfish", "weight": 22, "minCount": 4, "maxCount": 8},
            ],
            "water_creature": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [],
    })

    # New Biome: Butter Block (giant tilted blocks of butter jutting from the earth)
    write_json(DATA / "worldgen/biome/butter_block.json", {
        "has_precipitation": False,
        "temperature": 0.95,
        "downfall": 0.1,
        "effects": {
            "sky_color": 16640392,
            "fog_color": 16772536,
            "water_color": 16171840,
            "water_fog_color": 12751120,
            "grass_color": 15650378,
            "foliage_color": 14464310,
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
                {"type": "buttermod:cream_cow", "weight": 5, "minCount": 1, "maxCount": 3},
            ],
            "misc": [],
            "monster": [],
            "underground_water_creature": [],
            "water_ambient": [],
            "water_creature": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [
            [],
            [],
            ["buttermod:giant_butter_block"],
        ],
    })

    # New Ocean Biome 1: Butter Sea
    write_json(DATA / "worldgen/biome/butter_sea.json", {
        "has_precipitation": False,
        "temperature": 0.7,
        "downfall": 0.5,
        "effects": {
            "sky_color": 15916714,
            "fog_color": 16509364,
            "water_color": 15777832,
            "water_fog_color": 11895826,
            "grass_color": 14665288,
            "foliage_color": 13548344,
            "mood_sound": {
                "sound": "minecraft:ambient.underwater.loop",
                "tick_delay": 6000,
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
            "water_ambient": [
                {"type": "buttermod:butter_ocean_fish", "weight": 18, "minCount": 3, "maxCount": 6},
                {"type": "buttermod:butterfish", "weight": 7, "minCount": 3, "maxCount": 5},
            ],
            "water_creature": [],
        },
        "spawn_costs": {},
        "carvers": {},
        "features": [],
    })

    # New Ocean Biome 2: Deep Butter Sea (home of the Butteragon + ocean fish)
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
            "monster": [],
            "underground_water_creature": [],
            "water_ambient": [
                {"type": "buttermod:butter_ocean_fish", "weight": 16, "minCount": 3, "maxCount": 6},
            ],
            "water_creature": [
                {"type": "buttermod:butteragon", "weight": 4, "minCount": 1, "maxCount": 1},
            ],
        },
        "spawn_costs": {
            "buttermod:butteragon": {
                "energy_budget": 0.7,
                "charge": 0.5,
            },
        },
        "carvers": {},
        "features": [],
    })


# =============================================================================
# 2. ENTITY LOOT TABLES, RECIPE, ITEM MODELS & LANGUAGE FILE
# =============================================================================

def looting_func(lo: float = 0.0, hi: float = 1.0) -> dict:
    return {
        "function": "minecraft:enchanted_count_increase",
        "enchantment": "minecraft:looting",
        "count": {"type": "minecraft:uniform", "min": lo, "max": hi},
    }


def write_loot_tables_and_recipe() -> None:
    # Cream Cow: vanilla cow drops (leather + beef/steak) + Butterball
    write_json(DATA / "loot_table/entities/cream_cow.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "minecraft:leather",
                    "functions": [
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 0.0, "max": 2.0},
                        },
                        looting_func(0.0, 1.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "minecraft:beef",
                    "functions": [
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 1.0, "max": 3.0},
                        },
                        {
                            "function": "minecraft:furnace_smelt",
                            "conditions": [{
                                "condition": "minecraft:entity_properties",
                                "entity": "this",
                                "predicate": {"flags": {"is_on_fire": True}},
                            }],
                        },
                        looting_func(0.0, 1.0),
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
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0},
                        },
                        looting_func(0.0, 1.0),
                    ],
                }],
            },
        ],
        "random_sequence": "buttermod:entities/cream_cow",
    })

    # Butterfish
    write_json(DATA / "loot_table/entities/butterfish.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "buttermod:raw_butterfish"}],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "conditions": [{"condition": "minecraft:random_chance", "chance": 0.35}],
                "entries": [{"type": "minecraft:item", "name": "buttermod:butterball"}],
            },
        ],
        "random_sequence": "buttermod:entities/butterfish",
    })

    # Butter Ocean Fish
    write_json(DATA / "loot_table/entities/butter_ocean_fish.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:raw_butterfish",
                    "functions": [
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0},
                        },
                        looting_func(0.0, 1.0),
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
        "random_sequence": "buttermod:entities/butter_ocean_fish",
    })

    # Butteragon
    write_json(DATA / "loot_table/entities/butteragon.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:butter_block",
                    "functions": [
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 3.0, "max": 6.0},
                        },
                        looting_func(0.0, 2.0),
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
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 4.0, "max": 8.0},
                        },
                        looting_func(1.0, 2.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:raw_butterfish",
                    "functions": [
                        {
                            "function": "minecraft:set_count",
                            "add": False,
                            "count": {"type": "minecraft:uniform", "min": 2.0, "max": 5.0},
                        },
                        looting_func(0.0, 1.0),
                    ],
                }],
            },
        ],
        "random_sequence": "buttermod:entities/butteragon",
    })

    # Recipe: 4 Butterballs -> 1 Stick of Butter (works in 2x2 inventory grid & crafting table)
    write_json(DATA / "recipe/butter_stick_from_butterballs.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [
            {"item": "buttermod:butterball"},
            {"item": "buttermod:butterball"},
            {"item": "buttermod:butterball"},
            {"item": "buttermod:butterball"},
        ],
        "result": {"id": "buttermod:butter_stick", "count": 1},
    })


def write_models_and_lang() -> None:
    for item in ("butterball", "raw_butterfish"):
        write_json(ASSETS / f"models/item/{item}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"buttermod:item/{item}"},
        })

    for egg in ("butterfish_spawn_egg", "butter_ocean_fish_spawn_egg", "butteragon_spawn_egg"):
        write_json(ASSETS / f"models/item/{egg}.json", {
            "parent": "minecraft:item/template_spawn_egg",
        })

    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "item.buttermod.butterball": "Butterball",
        "item.buttermod.raw_butterfish": "Raw Butterfish",
        "item.buttermod.butterfish_spawn_egg": "Butterfish Spawn Egg",
        "item.buttermod.butter_ocean_fish_spawn_egg": "Butter Ocean Fish Spawn Egg",
        "item.buttermod.butteragon_spawn_egg": "Butteragon Spawn Egg",
        "entity.buttermod.butterfish": "Butterfish",
        "entity.buttermod.butter_ocean_fish": "Butter Ocean Fish",
        "entity.buttermod.butteragon": "Butteragon",
        "biome.buttermod.butter_block": "Butter Block",
        "biome.buttermod.butter_sea": "Butter Sea",
        "biome.buttermod.deep_butter_sea": "Deep Butter Sea",
    })
    write_json(lang_path, lang)


# =============================================================================
# 3. PIXEL-ART TEXTURE GENERATION (ITEMS, 12 LAKE FISH, 5 OCEAN FISH, BUTTERAGON)
# =============================================================================

def make_butterball_item() -> Image.Image:
    pal = {
        "o": rgba("#784E0D"),
        "d": rgba("#CC931B"),
        "m": rgba("#F2C438"),
        "y": rgba("#FFE466"),
        "h": rgba("#FFF7B5"),
        "w": rgba("#FFFCE0"),
    }
    return draw_grid([
        "................",
        "................",
        "................",
        ".....oooooo.....",
        "....oohhhhyo....",
        "...ohhwwhyyyo...",
        "..ohhhwhyyymmo..",
        "..ohhyyyyyymmo..",
        "..oyyyyyymmmmo..",
        "..oyyyymmmmmmo..",
        "..oommmmmmmmdo..",
        "...ommmmmdddo...",
        "....oodddddo....",
        ".....oooooo.....",
        "................",
        "................",
    ], pal)


def make_raw_butterfish_item() -> Image.Image:
    pal = {
        "o": rgba("#6B420B"),
        "d": rgba("#C48114"),
        "m": rgba("#F0B82B"),
        "y": rgba("#FFE059"),
        "h": rgba("#FFF5AB"),
        "f": rgba("#E8932C"),
        "e": rgba("#1F1810"),
    }
    return draw_grid([
        "................",
        "................",
        ".........oo.....",
        "........offo....",
        "......oohyyoo...",
        ".....ohhyyyymo..",
        "...ooohhyyyymmo.",
        "..offoyyeeymmmo.",
        "..ofmmooyymmmfo.",
        "..ofmmommmmdffo.",
        "..oooodmmddooo..",
        "......odddo.....",
        ".......ooo......",
        "................",
        "................",
        "................",
    ], pal)


def paint_box_uv(img: Image.Image, u: int, v: int, w: int, h: int, d: int,
                 top_c: Color, bot_c: Color, side_c: Color, rng: random.Random) -> None:
    """Paint a standard Minecraft cuboid UV net with subtle pixel noise."""
    px = img.load()
    faces = [
        (u + d, v, w, d, top_c),          # top
        (u + d + w, v, w, d, bot_c),      # bottom
        (u, v + d, d, h, side_c),         # right
        (u + d, v + d, w, h, side_c),     # front
        (u + d + w, v + d, d, h, side_c), # left
        (u + 2 * d + w, v + d, w, h, side_c),  # back
    ]
    for fx, fy, fw, fh, col in faces:
        for yy in range(fy, fy + fh):
            for xx in range(fx, fx + fw):
                if 0 <= xx < img.width and 0 <= yy < img.height:
                    px[xx, yy] = shade(col, rng.randint(-7, 7))


def make_butterfish_texture(idx: int, spec: dict) -> Image.Image:
    """32x32 texture matching ButterfishModel UVs."""
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(5000 + idx)

    body_hi = rgba(spec["top"])
    body_mid = rgba(spec["mid"])
    body_lo = rgba(spec["belly"])
    accent = rgba(spec["accent"])
    fin_col = rgba(spec["fin"])
    eye_col = rgba(spec.get("eye", "#1B1712"))
    pattern = spec["pattern"]

    # Body (0,0) w=3, h=4, d=7
    paint_box_uv(img, 0, 0, 3, 4, 7, body_hi, body_lo, body_mid, rng)
    # Apply vertical gradient + distinct variant pattern across both sides (0,7,7x4 and 10,7,7x4)
    for sx in (0, 10):
        for y in range(4):
            row_col = lerp(body_hi, body_lo, y / 3.0)
            for x in range(7):
                c = shade(row_col, rng.randint(-6, 6))
                if pattern == "stripes" and x in (1, 3, 5):
                    c = shade(accent, rng.randint(-5, 5))
                elif pattern == "lateral" and y in (1, 2):
                    c = shade(accent, rng.randint(-4, 4))
                elif pattern == "spots" and (x + y * 2) % 3 == 0 and y < 3:
                    c = shade(accent, rng.randint(-6, 6))
                elif pattern == "swirl" and (x + y) % 3 == 1:
                    c = shade(accent, rng.randint(-5, 5))
                elif pattern == "koi" and ((x in (1, 2) and y in (0, 1)) or (x in (4, 5) and y in (1, 2))):
                    c = shade(accent, rng.randint(-5, 5))
                elif pattern == "bicolor" and x >= 3:
                    c = lerp(accent, body_lo, y / 3.0)
                elif pattern == "speckle" and rng.random() < 0.35:
                    c = accent
                px[sx + x, 7 + y] = c

    # Accent along dorsal back (top face 7,0,3x7)
    for z in range(7):
        if pattern in ("stripes", "swirl", "koi") and z % 2 == 1:
            for x in range(3):
                px[7 + x, z] = shade(accent, rng.randint(-5, 5))

    # Head (20,0) w=2, h=3, d=2
    paint_box_uv(img, 20, 0, 2, 3, 2, body_hi, body_lo, body_mid, rng)
    px[21, 3] = eye_col
    px[24, 3] = eye_col
    px[20, 3] = rgba("#FFFDF0")
    px[25, 3] = rgba("#FFFDF0")

    # Fins (dorsal 0,12 0x2x5; ventral 12,12 0x1x3; right 20,6 2x0x2; left 20,9 2x0x2; tail 0,20 0x5x4)
    for x in range(10):
        for y in range(2):
            px[x, 17 + y] = shade(fin_col, -12 if y == 0 else 6)
    px[0, 17] = (0, 0, 0, 0)
    px[5, 17] = (0, 0, 0, 0)

    fill_rect(img, 12, 15, 6, 1, fin_col)
    fill_rect(img, 22, 6, 4, 2, fin_col)
    fill_rect(img, 22, 9, 4, 2, fin_col)

    # Forked tail fin (sides at 0,24 4x5 and 4,24 4x5)
    for tx in (0, 4):
        for dy in range(5):
            for dx in range(4):
                if dx == 3 and dy == 2:
                    continue  # crisp fork notch
                if dx == 0 and dy in (0, 4):
                    continue
                col = lerp(fin_col, accent, dx / 3.0)
                px[tx + dx, 24 + dy] = shade(col, rng.randint(-6, 6))

    return img


def make_ocean_fish_texture(idx: int, spec: dict) -> Image.Image:
    """64x32 texture matching ButterOceanFishModel UVs."""
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(6000 + idx)

    top_c = rgba(spec["top"])
    mid_c = rgba(spec["mid"])
    belly_c = rgba(spec["belly"])
    accent = rgba(spec["accent"])
    fin_c = rgba(spec["fin"])
    eye_c = rgba(spec.get("eye", "#121212"))
    pattern = spec["pattern"]

    # Body (0,0) w=4, h=5, d=10
    paint_box_uv(img, 0, 0, 4, 5, 10, top_c, belly_c, mid_c, rng)
    for sx in (0, 14):
        for y in range(5):
            base = lerp(top_c, belly_c, y / 4.0)
            for x in range(10):
                c = shade(base, rng.randint(-6, 6))
                if pattern == "bars" and x in (2, 4, 6, 8) and y < 4:
                    c = shade(accent, rng.randint(-6, 6))
                elif pattern == "chevron" and (x + abs(y - 2)) % 3 == 0:
                    c = shade(accent, rng.randint(-5, 5))
                elif pattern == "glow_spots" and y == 2 and x in (2, 5, 8):
                    c = accent
                elif pattern == "manta" and y <= 2 and (x + y) % 2 == 0:
                    c = shade(accent, rng.randint(-5, 5))
                elif pattern == "snapper" and y <= 1:
                    c = shade(accent, rng.randint(-6, 6))
                px[sx + x, 10 + y] = c

    # Head (28,0) w=3, h=4, d=3
    paint_box_uv(img, 28, 0, 3, 4, 3, top_c, belly_c, mid_c, rng)
    px[29, 4] = eye_c
    px[35, 4] = eye_c
    px[28, 4] = rgba("#FFF6CC")
    px[36, 4] = rgba("#FFF6CC")

    # Tail base (44,0) w=2, h=3, d=4
    paint_box_uv(img, 44, 0, 2, 3, 4, top_c, belly_c, mid_c, rng)

    # Dorsal fin (0,16 0x3x7 -> sides 0,23 7x3 and 7,23 7x3)
    for sx in (0, 7):
        for y in range(3):
            for x in range(7):
                if y == 0 and x in (0, 6):
                    continue
                px[sx + x, 23 + y] = shade(lerp(accent, fin_c, y / 2.0), rng.randint(-5, 5))

    # Pelvic fin (16,16 0x2x4 -> sides 16,20 4x2 and 20,20 4x2)
    fill_rect(img, 16, 20, 8, 2, fin_c)

    # Pectoral fins (right 28,8 4x0x3; left 28,12 4x0x3)
    fill_rect(img, 31, 8, 8, 3, fin_c)
    fill_rect(img, 31, 12, 8, 3, fin_c)

    # Sweeping crescent tail fin (44,8 0x8x5 -> sides 44,13 5x8 and 49,13 5x8)
    for sx in (44, 49):
        for y in range(8):
            for x in range(5):
                dist_mid = abs(y - 3.5)
                if x == 4 and dist_mid < 2.0:
                    continue
                if x == 3 and dist_mid < 1.0:
                    continue
                if x == 0 and dist_mid > 2.6:
                    continue
                col = lerp(fin_c, accent, x / 4.0)
                px[sx + x, 13 + y] = shade(col, rng.randint(-6, 6))

    return img


def make_butteragon_texture() -> Image.Image:
    """256x256 texture matching ButteragonModel UVs: rancid-butter megalodon / goblin-shark / whale-shark."""
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(7777)

    skin_dark = rgba("#635927")      # murky olive-rancid butter back
    skin_mid = rgba("#8E7B34")       # bruised butter-ochre flanks
    skin_belly = rgba("#D8C287")     # sickly curdled cream underbelly
    goblin_pink = rgba("#C98587")    # raw translucent goblin-shark snout flesh
    goblin_deep = rgba("#9E545A")    # inflamed gums & snout underside
    gill_red = rgba("#781B24")       # deep bloody gill slits
    cyst_col = rgba("#C7AE4A")       # blubber lump / rancid pustule
    spot_col = rgba("#F2E5A8")       # whale-shark pale butter spots & lines
    fin_dark = rgba("#544A20")       # scarred dark megalodon fins
    tooth_ivory = rgba("#FFF6D1")    # jagged yellowing fangs
    tooth_root = rgba("#B89F58")

    def paint_skinned_box(u: int, v: int, w: int, h: int, d: int,
                          top_c: Color, bot_c: Color, side_c: Color,
                          whale_spots: bool = False) -> None:
        paint_box_uv(img, u, v, w, h, d, top_c, bot_c, side_c, rng)
        if not whale_spots:
            return
        # Paint whale-shark pale grid stripes & blotches on top and side faces
        # Top: (u+d, v, w, d)
        for yy in range(v, v + d):
            for xx in range(u + d, u + d + w):
                if (yy % 5 == 2 and xx % 4 == 1) or (yy % 5 == 0 and xx % 6 == 3):
                    px[xx, yy] = spot_col
                    if xx + 1 < u + d + w:
                        px[xx + 1, yy] = lerp(px[xx + 1, yy], spot_col, 0.55)
        # Right & Left sides: vertical gradient to belly + whale-shark spots on upper half
        for fx in (u, u + d + w):
            for dy in range(h):
                grad = lerp(top_c, bot_c, dy / max(1, h - 1))
                for dx in range(d):
                    c = shade(grad, rng.randint(-7, 7))
                    if dy < int(h * 0.62) and ((dx % 5 == 2 and dy % 4 == 1) or (dx % 7 == 4 and dy % 3 == 0)):
                        c = spot_col
                    px[fx + dx, v + d + dy] = c

    # Main whale-shark-width torso, dorsal hump & sagging belly
    paint_skinned_box(0, 0, 26, 20, 34, skin_dark, skin_belly, skin_mid, whale_spots=True)
    paint_skinned_box(0, 56, 18, 3, 22, skin_dark, skin_mid, skin_dark, whale_spots=True)
    paint_skinned_box(0, 84, 22, 4, 24, skin_mid, skin_belly, skin_belly, whale_spots=False)

    # Disgusting asymmetrical blubber cysts with dark bruise rims
    for cu, cv, cw, ch, cd in ((122, 0, 3, 6, 8), (122, 16, 3, 5, 7)):
        paint_box_uv(img, cu, cv, cw, ch, cd, cyst_col, goblin_pink, cyst_col, rng)
        # Gross curdled center dots
        for yy in range(cv + cd, cv + cd + ch):
            for xx in range(cu, cu + 2 * cd + 2 * cw):
                if rng.random() < 0.22:
                    px[xx, yy] = rgba("#E8DC82")
                elif rng.random() < 0.14:
                    px[xx, yy] = goblin_deep

    # Flared crimson-slit gills (left & right)
    for gu, gv in ((148, 0), (148, 22)):
        paint_box_uv(img, gu, gv, 2, 9, 10, skin_mid, skin_belly, goblin_pink, rng)
        for side_x in (gu, gu + 12):
            for sx in range(1, 9, 2):
                for sy in range(1, 8):
                    px[side_x + sx, gv + 10 + sy] = gill_red

    # Wide skull + fleshy goblin-shark blade snout + brow ridges
    paint_skinned_box(96, 56, 24, 11, 14, skin_dark, goblin_pink, skin_mid, whale_spots=True)
    paint_box_uv(img, 96, 84, 10, 4, 20, goblin_pink, goblin_deep, goblin_pink, rng)
    paint_box_uv(img, 160, 84, 6, 3, 7, goblin_pink, goblin_deep, goblin_deep, rng)
    # Add sickly mottling on snout
    for yy in range(84, 108):
        for xx in range(96, 186):
            if px[xx, yy][3] > 0 and rng.random() < 0.18:
                px[xx, yy] = lerp(px[xx, yy], skin_belly, 0.35)

    # Heavy brow ridges + dead milky-yellow goblin-shark eyes on head sides
    paint_box_uv(img, 176, 0, 4, 3, 5, skin_dark, skin_mid, skin_dark, rng)
    paint_box_uv(img, 176, 10, 4, 3, 5, skin_dark, skin_mid, skin_dark, rng)
    for eye_x in (100, 138):
        fill_rect(img, eye_x, 73, 4, 3, rgba("#2B1818"))
        fill_rect(img, eye_x + 1, 73, 2, 2, rgba("#F2F5B8"))
        px[eye_x + 1, 74] = rgba("#120909")  # tiny pinpoint black pupil

    # Upper & lower fleshy jaws (goblin-shark inflamed gums)
    paint_box_uv(img, 0, 116, 19, 4, 14, goblin_deep, goblin_pink, goblin_deep, rng)
    paint_box_uv(img, 0, 140, 18, 5, 15, goblin_deep, skin_belly, goblin_pink, rng)

    # Serrated cutout fangs (alpha=0 gaps between triangular teeth!)
    def paint_teeth_box(u: int, v: int, w: int, h: int, d: int, point_down: bool) -> None:
        # Leave top/bottom transparent, paint jagged teeth on vertical faces
        v_start = v + d
        total_w = 2 * d + 2 * w
        for dx in range(total_w):
            tooth_col = dx % 3
            for dy in range(h):
                if tooth_col == 2:
                    continue  # cutout gap between fangs
                # Taper tip of each fang
                is_tip = (dy == h - 1) if point_down else (dy == 0)
                if is_tip and tooth_col == 1:
                    continue
                t = (dy / max(1, h - 1)) if point_down else (1.0 - dy / max(1, h - 1))
                px[u + dx, v_start + dy] = shade(lerp(tooth_root, tooth_ivory, t), rng.randint(-6, 6))

    paint_teeth_box(68, 116, 16, 4, 2, point_down=True)
    paint_teeth_box(68, 124, 2, 3, 11, point_down=True)
    paint_teeth_box(96, 124, 2, 3, 11, point_down=True)
    paint_teeth_box(68, 140, 15, 3, 2, point_down=False)
    paint_teeth_box(68, 148, 2, 3, 10, point_down=False)
    paint_teeth_box(94, 148, 2, 3, 10, point_down=False)

    # Towering megalodon dorsal fin + tattered notches
    paint_box_uv(img, 180, 22, 3, 17, 11, fin_dark, fin_dark, skin_dark, rng)
    paint_box_uv(img, 210, 22, 2, 7, 7, fin_dark, fin_dark, fin_dark, rng)
    # Battle scars on dorsal fin
    for sx in (180, 194):
        fill_rect(img, sx + 2, 38, 4, 1, goblin_pink)
        fill_rect(img, sx + 5, 43, 3, 1, spot_col)

    # Huge sweeping whale-shark pectoral fins (spotted upper surfaces, pale undersides)
    paint_skinned_box(130, 116, 24, 3, 13, fin_dark, skin_belly, skin_dark, whale_spots=True)
    paint_skinned_box(130, 136, 24, 3, 13, fin_dark, skin_belly, skin_dark, whale_spots=True)

    # Rear tail body, secondary dorsal, pelvic fins & giant shark tail fin
    paint_skinned_box(0, 166, 18, 15, 18, skin_dark, skin_belly, skin_mid, whale_spots=True)
    paint_box_uv(img, 74, 166, 2, 5, 6, fin_dark, fin_dark, skin_dark, rng)
    paint_box_uv(img, 74, 180, 9, 2, 7, skin_dark, skin_belly, skin_mid, rng)
    paint_box_uv(img, 74, 192, 9, 2, 7, skin_dark, skin_belly, skin_mid, rng)
    paint_skinned_box(112, 166, 10, 9, 14, skin_dark, skin_belly, skin_mid, whale_spots=True)
    paint_box_uv(img, 166, 166, 3, 24, 10, fin_dark, fin_dark, skin_dark, rng)
    paint_box_uv(img, 196, 166, 3, 14, 8, fin_dark, fin_dark, skin_mid, rng)

    return img


def write_all_textures() -> None:
    save_png(make_butterball_item(), "item/butterball.png")
    save_png(make_raw_butterfish_item(), "item/raw_butterfish.png")

    butterfish_variants = [
        ("golden_butterfish",    {"top": "#E8B01E", "mid": "#FAD446", "belly": "#FFF4B0", "accent": "#FFF9D6", "fin": "#F2BD30", "pattern": "lateral"}),
        ("salted_darter",        {"top": "#C9B88B", "mid": "#E8DCB8", "belly": "#FFFDF2", "accent": "#FFFFFF", "fin": "#D4C294", "pattern": "speckle"}),
        ("honey_butterfish",     {"top": "#C46B10", "mid": "#E89B25", "belly": "#FCD97E", "accent": "#8F4106", "fin": "#F2AA2E", "pattern": "stripes"}),
        ("garlic_herb_minnow",   {"top": "#6D8C32", "mid": "#A9BD59", "belly": "#EBE7B7", "accent": "#49661E", "fin": "#C9D66B", "pattern": "spots"}),
        ("cinnamon_swirl",       {"top": "#8A411B", "mid": "#C97538", "belly": "#F5D7A8", "accent": "#5E260C", "fin": "#D98A48", "pattern": "swirl"}),
        ("whipped_fantail",      {"top": "#EFE6D1", "mid": "#FFF9EB", "belly": "#FFFFFF", "accent": "#F7D97E", "fin": "#FFFDF7", "pattern": "bicolor"}),
        ("browned_butter_loach", {"top": "#6E4314", "mid": "#A66A24", "belly": "#DEC07A", "accent": "#4A2A09", "fin": "#BA7C30", "pattern": "stripes"}),
        ("margarine_neon",       {"top": "#82A61E", "mid": "#B8DB3B", "belly": "#F2F79E", "accent": "#FFE838", "fin": "#D2ED5A", "pattern": "lateral"}),
        ("ghee_goldfish",        {"top": "#D96F0B", "mid": "#F59C1D", "belly": "#FFE36E", "accent": "#FFF09C", "fin": "#FFBA3B", "pattern": "bicolor"}),
        ("buttermilk_koi",       {"top": "#FAF4E6", "mid": "#FFFDF5", "belly": "#F2E9D5", "accent": "#E8821C", "fin": "#FFF5DB", "pattern": "koi"}),
        ("maple_glaze",          {"top": "#7D2C10", "mid": "#BA551E", "belly": "#F0B967", "accent": "#F7D274", "fin": "#D46E2A", "pattern": "swirl"}),
        ("sweet_cream_perch",    {"top": "#D9A89C", "mid": "#F7D2C6", "belly": "#FFF5EB", "accent": "#F5C656", "fin": "#FFE4C9", "pattern": "spots"}),
    ]
    for idx, (name, spec) in enumerate(butterfish_variants):
        save_png(make_butterfish_texture(idx, spec), f"entity/butterfish/{name}.png")

    ocean_fish_variants = [
        ("churn_tuna",       {"top": "#576E7A", "mid": "#B0B596", "belly": "#F5E9BD", "accent": "#E8C446", "fin": "#7E8E87", "pattern": "chevron"}),
        ("ghee_mackerel",    {"top": "#B87A14", "mid": "#E8B32E", "belly": "#FFF3B0", "accent": "#7A4809", "fin": "#F2C649", "pattern": "bars"}),
        ("brine_snapper",    {"top": "#B5482E", "mid": "#E08053", "belly": "#FCE3B8", "accent": "#F7D154", "fin": "#E89B5A", "pattern": "snapper"}),
        ("cream_rayfish",    {"top": "#9C8F73", "mid": "#D6CAAE", "belly": "#FFFBF0", "accent": "#FFF3C4", "fin": "#E6D9B8", "pattern": "manta"}),
        ("abyssal_lardfish", {"top": "#3B3726", "mid": "#635A3B", "belly": "#9E9165", "accent": "#7BF7E8", "fin": "#4D462F", "eye": "#FFF066", "pattern": "glow_spots"}),
    ]
    for idx, (name, spec) in enumerate(ocean_fish_variants):
        save_png(make_ocean_fish_texture(idx, spec), f"entity/butter_ocean_fish/{name}.png")

    save_png(make_butteragon_texture(), "entity/butteragon.png")


def main() -> None:
    write_dimension_and_density()
    write_noise_settings()
    write_biomes_and_features()
    write_loot_tables_and_recipe()
    write_models_and_lang()
    write_all_textures()
    print("\nDone! Part 3 expansion worldgen, loot tables, recipe, models, lang, and 20 PNGs generated.")


if __name__ == "__main__":
    main()