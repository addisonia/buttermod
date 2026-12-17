#!/usr/bin/env python3
"""Generate Butter Caves worldgen, carvers, Butterknife recipes, Butter Bug loot, models, lang & PNGs."""

from __future__ import annotations

import json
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


def shade(c: Color, delta: int) -> Color:
    return (clamp(c[0] + delta), clamp(c[1] + delta), clamp(c[2] + delta), c[3])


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
# 1. BUTTER CAVES WORLDGEN (3D DEPTH BIOME, CARVERS, FEATURES & SURFACE RULES)
# =============================================================================

def write_caves_worldgen() -> None:
    # Block tag of terrain blocks that Butter Cave carvers can tunnel through
    write_json(DATA / "tags/block/butter_carvable.json", {
        "values": [
            "buttermod:butterstone",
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

    # Custom configured carvers (uses plain float constants for 100% 1.21.1 compatibility)
    write_json(DATA / "worldgen/configured_carver/butter_cave.json", {
        "type": "minecraft:cave",
        "config": {
            "probability": 0.24,
            "y": {
                "type": "minecraft:uniform",
                "min_inclusive": {"above_bottom": 12},
                "max_inclusive": {"absolute": 56},
            },
            "yScale": 0.85,
            "lava_level": {"above_bottom": 0},
            "replaceable": "#buttermod:butter_carvable",
            "horizontal_radius_multiplier": 1.35,
            "vertical_radius_multiplier": 1.15,
            "floor_level": -0.65,
        },
    })

    write_json(DATA / "worldgen/configured_carver/butter_cave_deep.json", {
        "type": "minecraft:cave",
        "config": {
            "probability": 0.16,
            "y": {
                "type": "minecraft:uniform",
                "min_inclusive": {"above_bottom": 10},
                "max_inclusive": {"absolute": 28},
            },
            "yScale": 1.0,
            "lava_level": {"above_bottom": 0},
            "replaceable": "#buttermod:butter_carvable",
            "horizontal_radius_multiplier": 1.75,
            "vertical_radius_multiplier": 1.35,
            "floor_level": -0.75,
        },
    })

    # Depth density function: 0.0 at Y>=64, rising to 1.0 at Y=-64
    write_json(DATA / "worldgen/density_function/butter/depth.json", {
        "type": "minecraft:y_clamped_gradient",
        "from_y": -64,
        "to_y": 64,
        "from_value": 1.0,
        "to_value": 0.0,
    })

    # Stalactites & stalagmites feature
    write_json(DATA / "worldgen/configured_feature/butter_cave_formation.json", {
        "type": "buttermod:butter_cave_formation",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/butter_cave_formation.json", {
        "feature": "buttermod:butter_cave_formation",
        "placement": [
            {"type": "minecraft:count", "count": 28},
            {"type": "minecraft:in_square"},
            {
                "type": "minecraft:height_range",
                "height": {
                    "type": "minecraft:uniform",
                    "min_inclusive": {"above_bottom": 12},
                    "max_inclusive": {"absolute": 52},
                },
            },
            {"type": "minecraft:biome"},
        ],
    })

    # New Biome: Butter Caves (underground biome with Butter Bugs & dripping butter formations)
    write_json(DATA / "worldgen/biome/butter_caves.json", {
        "has_precipitation": False,
        "temperature": 0.75,
        "downfall": 0.4,
        "effects": {
            "sky_color": 13677380,
            "fog_color": 12096818,
            "water_color": 15447348,
            "water_fog_color": 10121226,
            "grass_color": 13414468,
            "foliage_color": 12232510,
            "particle": {
                "options": {"type": "minecraft:falling_honey"},
                "probability": 0.015,
            },
            "mood_sound": {
                "sound": "minecraft:ambient.cave",
                "tick_delay": 4200,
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
                {"type": "buttermod:butter_bug", "weight": 95, "minCount": 2, "maxCount": 4},
            ],
            "underground_water_creature": [],
            "water_ambient": [],
            "water_creature": [],
        },
        "spawn_costs": {},
        "carvers": {
            "air": [
                "buttermod:butter_cave",
                "buttermod:butter_cave_deep",
            ],
        },
        "features": [
            [],
            [],
            [],
            [],
            [],
            [],
            ["buttermod:butter_cave_formation"],
        ],
    })

    # Enable Butter Cave carvers on all 4 land biomes so surface entrances lead down into Butter Caves
    for land_biome in ("butter_bay", "butter_block", "margarine_meadows", "creamy_cliffs"):
        bpath = DATA / f"worldgen/biome/{land_biome}.json"
        if bpath.exists():
            bdata = json.loads(bpath.read_text(encoding="utf-8"))
            bdata["carvers"] = {
                "air": [
                    "buttermod:butter_cave",
                    "buttermod:butter_cave_deep",
                ],
            }
            write_json(bpath, bdata)

    # Update dimension biome layout to include 3D underground Butter Caves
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
                    biome_entry("buttermod:deep_butter_sea", [-1.0, -0.34], [-1.0, 1.0], [0.0, 0.45]),
                    biome_entry("buttermod:butter_sea", [-0.34, -0.10], [-1.0, 1.0], [0.0, 0.45]),
                    biome_entry("buttermod:butter_bay", [-0.10, 0.14], [-1.0, 0.10], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [-0.10, 0.32], [0.10, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:margarine_meadows", [0.14, 0.32], [-1.0, 0.10], [0.0, 0.22]),
                    biome_entry("buttermod:creamy_cliffs", [0.32, 1.0], [-1.0, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_caves", [-0.10, 1.0], [-1.0, 1.0], [0.22, 1.0]),
                    biome_entry("buttermod:butter_caves", [-1.0, -0.10], [-1.0, 1.0], [0.45, 1.0]),
                ],
            },
        },
    })

    # Wire depth router + underground Butter Caves surface rules into noise_settings
    ns_path = DATA / "worldgen/noise_settings/butter_dimension.json"
    ns = json.loads(ns_path.read_text(encoding="utf-8"))
    ns["noise_router"]["depth"] = "buttermod:butter/depth"

    def block(name: str) -> dict:
        return {"type": "minecraft:block", "result_state": {"Name": name}}

    def cond(if_true: dict, then_run: dict) -> dict:
        return {"type": "minecraft:condition", "if_true": if_true, "then_run": then_run}

    def seq(*rules: dict) -> dict:
        return {"type": "minecraft:sequence", "sequence": list(rules)}

    def noise_thresh(noise: str, lo: float, hi: float) -> dict:
        return {
            "type": "minecraft:noise_threshold",
            "noise": noise,
            "min_threshold": lo,
            "max_threshold": hi,
        }

    butter_caves_surface_rule = cond(
        {"type": "minecraft:biome", "biome_is": ["buttermod:butter_caves"]},
        seq(
            # Cave floor coating
            cond(
                {
                    "type": "minecraft:stone_depth",
                    "offset": 0,
                    "add_surface_depth": False,
                    "secondary_depth_range": 0,
                    "surface_type": "floor",
                },
                seq(
                    cond(noise_thresh("minecraft:surface", 0.35, 1.0), block("buttermod:butter_block")),
                    cond(noise_thresh("minecraft:surface", -0.10, 0.35), block("buttermod:soft_butter")),
                    cond(noise_thresh("minecraft:surface_secondary", 0.25, 1.0), block("buttermod:cracked_butter")),
                    block("buttermod:hardened_butter"),
                ),
            ),
            # Cave ceiling coating
            cond(
                {
                    "type": "minecraft:stone_depth",
                    "offset": 0,
                    "add_surface_depth": False,
                    "secondary_depth_range": 0,
                    "surface_type": "ceiling",
                },
                seq(
                    cond(noise_thresh("minecraft:surface", 0.25, 1.0), block("buttermod:soft_butter")),
                    cond(noise_thresh("minecraft:surface", -0.25, 0.25), block("buttermod:hardened_butter")),
                    block("buttermod:butter_block"),
                ),
            ),
            # Sub-floor hardened butter layer
            cond(
                {
                    "type": "minecraft:stone_depth",
                    "offset": 1,
                    "add_surface_depth": False,
                    "secondary_depth_range": 0,
                    "surface_type": "floor",
                },
                block("buttermod:hardened_butter"),
            ),
        ),
    )

    # Keep bedrock + existing above_preliminary_surface rules, then append Butter Caves rule (runs underground)
    top_seq = [
        rule for rule in ns["surface_rule"]["sequence"]
        if not (
            rule.get("type") == "minecraft:condition"
            and rule.get("if_true", {}).get("type") == "minecraft:biome"
            and "buttermod:butter_caves" in rule.get("if_true", {}).get("biome_is", [])
        )
    ]
    top_seq.append(butter_caves_surface_rule)
    ns["surface_rule"]["sequence"] = top_seq
    write_json(ns_path, ns)


# =============================================================================
# 2. BUTTERKNIFE RECIPES, BUTTER BUG LOOT, ITEM MODELS & LANGUAGE
# =============================================================================

def write_recipes_loot_models_lang() -> None:
    # Butterknife: 1 Cobblestone/Stone-tool material over 1 Stick
    write_json(DATA / "recipe/butterknife.json", {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": [
            "#",
            "|",
        ],
        "key": {
            "#": {"tag": "minecraft:stone_tool_materials"},
            "|": {"item": "minecraft:stick"},
        },
        "result": {"id": "buttermod:butterknife", "count": 1},
    })

    # Also allow smelted smooth Stone over 1 Stick
    write_json(DATA / "recipe/butterknife_from_stone.json", {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": [
            "#",
            "|",
        ],
        "key": {
            "#": {"item": "minecraft:stone"},
            "|": {"item": "minecraft:stick"},
        },
        "result": {"id": "buttermod:butterknife", "count": 1},
    })

    # Butter Bug loot table
    write_json(DATA / "loot_table/entities/butter_bug.json", {
        "type": "minecraft:entity",
        "pools": [{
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
                    {
                        "function": "minecraft:enchanted_count_increase",
                        "enchantment": "minecraft:looting",
                        "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0},
                    },
                ],
            }],
        }],
        "random_sequence": "buttermod:entities/butter_bug",
    })

    # Models
    write_json(ASSETS / "models/item/butterknife.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "buttermod:item/butterknife"},
    })
    write_json(ASSETS / "models/item/butter_bug_spawn_egg.json", {
        "parent": "minecraft:item/template_spawn_egg",
    })

    # Language updates
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "item.buttermod.butterknife": "Butterknife",
        "item.buttermod.butter_bug_spawn_egg": "Butter Bug Spawn Egg",
        "entity.buttermod.butter_bug": "Butter Bug",
        "effect.buttermod.buttered": "Buttered",
        "biome.buttermod.butter_caves": "Butter Caves",
    })
    write_json(lang_path, lang)


# =============================================================================
# 3. TEXTURES: BUTTERKNIFE (16x16), BUTTERED ICON (18x18), BUTTER BUG (64x32)
# =============================================================================

def make_butterknife_texture() -> Image.Image:
    pal = {
        "o": rgba("#383838"),
        "d": rgba("#6E6E6E"),
        "s": rgba("#9A9A9A"),
        "l": rgba("#C8C8C8"),
        "b": rgba("#F7D348"),
        "h": rgba("#FFF3A6"),
        "w": rgba("#6E4924"),
        "k": rgba("#472C12"),
    }
    return draw_grid([
        "................",
        "...........ooo..",
        "..........ohbbo.",
        ".........olhbo..",
        "........ollsbo..",
        ".......ollsdo...",
        "......ollsdo....",
        ".....ollsdo.....",
        "....ollsdo......",
        "....ooddo.......",
        "....okwo........",
        "...okwo.........",
        "..okwo..........",
        ".okwo...........",
        ".oko............",
        "................",
    ], pal)


def make_buttered_effect_icon() -> Image.Image:
    """18x18 HUD status effect icon for Buttered."""
    pal = {
        "o": rgba("#704709"),
        "d": rgba("#C48A18"),
        "m": rgba("#F2C230"),
        "y": rgba("#FFE261"),
        "h": rgba("#FFF8C2"),
        "s": rgba("#FFFCE0"),
    }
    return draw_grid([
        "..................",
        "..................",
        "......oooooo......",
        "....oohhhhhhoo....",
        "...ohhsyyyyyyoo...",
        "..oohyyymmmmmmmo..",
        "..oyyymmmmmmmmmo..",
        "..oymmmmmmmmmddo..",
        "..oommmmmmmddddo..",
        "...oooddddddmoo...",
        "....ommooooomo....",
        "....omdo...odo....",
        "....omdo....oo....",
        "....odo...........",
        ".....o....oo......",
        ".........oydo.....",
        "..........oo......",
        "..................",
    ], pal)


def make_butter_bug_texture() -> Image.Image:
    """64x32 texture matching ButterBugModel UVs."""
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(8842)

    shell_hi = rgba("#FFE46B")
    shell_mid = rgba("#F0BD2E")
    shell_dark = rgba("#B87E14")
    shell_belly = rgba("#D9A63B")
    head_col = rgba("#8F5A12")
    leg_col = rgba("#59370B")
    stripe = rgba("#9E6810")
    eye_col = rgba("#1A120A")
    eye_glint = rgba("#FFF6CC")

    # Main carapace (0,0) w=9, h=5, d=9
    paint_box_uv(img, 0, 0, 9, 5, 9, shell_hi, shell_belly, shell_mid, rng)
    # Center wing-case seam & transverse butter-shell segments on top (9,0,9x9)
    for z in range(9):
        px[13, z] = stripe
        if z in (3, 6):
            for x in range(9):
                px[9 + x, z] = shade(stripe, rng.randint(-5, 5))
    # Glossy highlights on carapace
    for gx, gy in ((11, 1), (11, 2), (15, 1), (15, 2), (10, 4), (16, 4)):
        px[gx, gy] = rgba("#FFF8C4")

    # Upper dome ridge (0,15) w=7, h=2, d=7
    paint_box_uv(img, 0, 15, 7, 2, 7, shell_hi, shell_mid, shell_mid, rng)
    for z in range(7):
        px[10, 15 + z] = stripe

    # Rear abdomen segment (28,15) w=7, h=4, d=3
    paint_box_uv(img, 28, 15, 7, 4, 3, shell_mid, shell_belly, shell_dark, rng)

    # Head (36,0) w=6, h=4, d=4
    paint_box_uv(img, 36, 0, 6, 4, 4, head_col, leg_col, head_col, rng)
    # Eyes on front face of head (40,4,6x4)
    px[41, 5] = eye_col
    px[44, 5] = eye_col
    px[41, 4] = eye_glint
    px[44, 4] = eye_glint

    # Mandibles (36,8) and (44,8)
    paint_box_uv(img, 36, 8, 2, 1, 2, shell_hi, shell_dark, shell_mid, rng)
    paint_box_uv(img, 44, 8, 2, 1, 2, shell_hi, shell_dark, shell_mid, rng)

    # Antennae (0,25) & (12,25)
    paint_box_uv(img, 0, 25, 1, 1, 4, leg_col, leg_col, head_col, rng)
    paint_box_uv(img, 12, 25, 1, 1, 4, leg_col, leg_col, head_col, rng)

    # Legs (24,25) & (36,25)
    paint_box_uv(img, 24, 25, 4, 2, 2, head_col, leg_col, leg_col, rng)
    paint_box_uv(img, 36, 25, 4, 2, 2, head_col, leg_col, leg_col, rng)

    return img


def main() -> None:
    write_caves_worldgen()
    write_recipes_loot_models_lang()
    save_png(make_butterknife_texture(), "item/butterknife.png")
    save_png(make_buttered_effect_icon(), "mob_effect/buttered.png")
    save_png(make_butter_bug_texture(), "entity/butter_bug.png")
    print("\nDone! Butter Caves worldgen, Butterknife recipes, Butter Bug loot, models, lang & PNGs generated.")


if __name__ == "__main__":
    main()