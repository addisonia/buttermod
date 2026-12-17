#!/usr/bin/env python3
"""Part 4 Final: 11 Advancements, Salty Spines, High-Elevation Milk Rivers, Toast, New Mob Textures & README."""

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
                    px[xx, yy] = shade(col, rng.randint(-6, 6))


# =============================================================================
# 1. ALL 11 ADVANCEMENTS (Minecraft 1.21.1 data/buttermod/advancement/)
# =============================================================================

def write_advancements() -> None:
    adv = DATA / "advancement"

    def make_adv(
        adv_id: str,
        title: str,
        desc: str,
        icon_id: str,
        criteria: dict,
        parent: str | None = "buttermod:big_dairy",
        frame: str = "task",
        background: str | None = None,
    ) -> None:
        display: dict = {
            "icon": {"id": icon_id},
            "title": title,
            "description": desc,
            "frame": frame,
            "show_toast": True,
            "announce_to_chat": True,
            "hidden": False,
        }
        if background:
            display["background"] = background
        obj: dict = {"display": display, "criteria": criteria}
        if parent:
            obj["parent"] = parent
        write_json(adv / f"{adv_id}.json", obj)

    impossible = {"done": {"trigger": "minecraft:impossible"}}

    # 1. Root: Big Dairy
    make_adv(
        "big_dairy",
        "Big Dairy",
        "Step through a Butter Portal and enter the Butter Dimension.",
        "buttermod:butter_block",
        {
            "entered_butter": {
                "trigger": "minecraft:changed_dimension",
                "conditions": {"to": "buttermod:butter_dimension"},
            }
        },
        parent=None,
        frame="goal",
        background="buttermod:textures/block/butter_block.png",
    )

    # 2. All Buttered Up!
    make_adv(
        "all_buttered_up",
        "All Buttered Up!",
        "Equip a full set of Butter Armor.",
        "buttermod:butter_chestplate",
        impossible,
        frame="goal",
    )

    # 3. Butter Me Pls
    make_adv(
        "butter_me_pls",
        "Butter Me Pls",
        "Have butter smeared on you with a Stick of Butter.",
        "buttermod:butter_stick",
        impossible,
    )

    # 4. squish
    make_adv(
        "squish",
        "squish",
        "Fall at least 50 blocks and land safely on Soft Butter.",
        "buttermod:soft_butter",
        impossible,
        frame="challenge",
    )

    # 5. Crustiest
    make_adv(
        "crustiest",
        "Crustiest",
        "Slay the colossal Crusty King in the Dark Butter Sea.",
        "buttermod:butter_gem",
        {
            "kill_crusty_king": {
                "trigger": "minecraft:player_killed_entity",
                "conditions": {"entity": {"type": "buttermod:crusty_king"}},
            }
        },
        frame="challenge",
    )

    # 6. If Only He Had His Laptop
    make_adv(
        "if_only_he_had_his_laptop",
        "If Only He Had His Laptop",
        "Defeat Mr. Butterman atop the Butter Mountain temple.",
        "buttermod:butter_beacon",
        {
            "kill_mr_butterman": {
                "trigger": "minecraft:player_killed_entity",
                "conditions": {"entity": {"type": "buttermod:mr_butterman"}},
            }
        },
        frame="challenge",
    )

    # 7. Fine Wine
    make_adv(
        "fine_wine",
        "Fine Wine",
        "Scoop freshly churned butter out of a cauldron.",
        "buttermod:butter_bucket",
        impossible,
    )

    # 8. Not Fine Wine
    make_adv(
        "not_fine_wine",
        "Not Fine Wine",
        "Scoop curdled spoiled milk out of a sun-baked cauldron.",
        "buttermod:spoiled_milk_bucket",
        impossible,
    )

    # 9. Extra Thick
    make_adv(
        "extra_thick",
        "Extra Thick",
        "Milk a Cream Cow with a bucket.",
        "minecraft:milk_bucket",
        impossible,
    )

    # 10. I Could Eat This All Day
    make_adv(
        "i_could_eat_this_all_day",
        "I Could Eat This All Day",
        "Eat a crispy slice of Buttered Toast.",
        "buttermod:buttered_toast",
        {
            "eat_buttered_toast": {
                "trigger": "minecraft:consume_item",
                "conditions": {"item": {"items": "buttermod:buttered_toast"}},
            }
        },
    )

    # 11. Saturated Fatty
    make_adv(
        "saturated_fatty",
        "Saturated Fatty",
        "Drown beneath a sea of Melted Butter.",
        "buttermod:melted_butter_bucket",
        impossible,
        frame="goal",
    )


# =============================================================================
# 2. FLUID & BLOCK TAGS
# =============================================================================

def write_tags() -> None:
    # Include Liquid Milk alongside Melted Butter in #minecraft:water for proper water physics
    write_json(MC_DATA / "tags/fluid/water.json", {
        "replace": False,
        "values": [
            "buttermod:melted_butter",
            "buttermod:flowing_melted_butter",
            "buttermod:liquid_milk",
            "buttermod:flowing_liquid_milk",
        ],
    })

    write_json(MC_DATA / "tags/block/saplings.json", {
        "replace": False,
        "values": ["buttermod:butter_sapling"],
    })

    # Add salted butter blocks to pickaxe & carvable tags
    pick_path = MC_DATA / "tags/block/mineable/pickaxe.json"
    pick = json.loads(pick_path.read_text(encoding="utf-8")) if pick_path.exists() else {"replace": False, "values": []}
    for b in ("buttermod:hardened_salted_butter", "buttermod:aged_salted_butter"):
        if b not in pick["values"]:
            pick["values"].append(b)
    write_json(pick_path, pick)

    carv_path = DATA / "tags/block/butter_carvable.json"
    carv = json.loads(carv_path.read_text(encoding="utf-8")) if carv_path.exists() else {"values": []}
    for b in ("buttermod:salted_butter", "buttermod:hardened_salted_butter", "buttermod:aged_salted_butter"):
        if b not in carv["values"]:
            carv["values"].append(b)
    write_json(carv_path, carv)


# =============================================================================
# 3. WORLDGEN: SALTY SPINES BIOME, HIGH-ELEVATION MILK RIVERS & NEW MOB SPAWNS
# =============================================================================

def write_worldgen() -> None:
    # Salty Spine configured + placed feature
    write_json(DATA / "worldgen/configured_feature/salty_spine.json", {
        "type": "buttermod:salty_spine",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/salty_spine.json", {
        "feature": "buttermod:salty_spine",
        "placement": [
            {"type": "minecraft:count", "count": 2},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
            {"type": "minecraft:biome"},
        ],
    })

    # High-Elevation Flowing Milk Rivers & Mini Ponds (Y >= 82 enforced in Java)
    write_json(DATA / "worldgen/configured_feature/high_elevation_milk.json", {
        "type": "buttermod:high_elevation_milk",
        "config": {},
    })
    write_json(DATA / "worldgen/placed_feature/high_elevation_milk.json", {
        "feature": "buttermod:high_elevation_milk",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 3},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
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

    # New Biome #11: Salty Spines
    write_json(DATA / "worldgen/biome/salty_spines.json", {
        "has_precipitation": False,
        "temperature": 0.25,
        "downfall": 0.15,
        "effects": {
            "sky_color": 15725548,
            "fog_color": 16514284,
            "water_color": 15590822,
            "water_fog_color": 12036478,
            "grass_color": 14933942,
            "foliage_color": 13881252,
            "particle": {
                "options": {"type": "minecraft:white_ash"},
                "probability": 0.018,
            },
            "mood_sound": {
                "sound": "minecraft:ambient.cave",
                "tick_delay": 5800,
                "block_search_extent": 8,
                "offset": 2.0,
            },
        },
        "spawners": {
            "ambient": [],
            "axolotls": [],
            "creature": [
                {"type": "buttermod:butter_slug", "weight": 4, "minCount": 1, "maxCount": 2},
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
            ["buttermod:salty_spine"],
            [], [], [],
            underground_ores,
            [],
            ["buttermod:high_elevation_milk"],
        ],
    })

    # Helper to cleanly update existing biome spawners + step 8 high-elevation milk rivers
    def patch_biome(
        bname: str,
        extra_creatures: list[dict] | None = None,
        extra_monsters: list[dict] | None = None,
        add_high_milk: bool = False,
    ) -> None:
        bpath = DATA / f"worldgen/biome/{bname}.json"
        if not bpath.exists():
            return
        b = json.loads(bpath.read_text(encoding="utf-8"))
        if extra_creatures:
            existing = [e for e in b["spawners"].get("creature", [])
                        if e["type"] not in {x["type"] for x in extra_creatures}]
            existing.extend(extra_creatures)
            b["spawners"]["creature"] = existing
        if extra_monsters:
            existing = [e for e in b["spawners"].get("monster", [])
                        if e["type"] not in {x["type"] for x in extra_monsters}]
            existing.extend(extra_monsters)
            b["spawners"]["monster"] = existing
        if add_high_milk:
            feats = b.get("features", [])
            while len(feats) <= 8:
                feats.append([])
            if "buttermod:high_elevation_milk" not in feats[8]:
                feats[8].append("buttermod:high_elevation_milk")
            b["features"] = feats
        write_json(bpath, b)

    # Butter Bay (default plains-like biome): primary home of Butter Slugs
    patch_biome("butter_bay", extra_creatures=[
        {"type": "buttermod:butter_slug", "weight": 16, "minCount": 2, "maxCount": 4},
    ])
    # Margarine Meadows: some Butter Slugs + high-elevation milk ponds
    patch_biome("margarine_meadows", extra_creatures=[
        {"type": "buttermod:butter_slug", "weight": 5, "minCount": 1, "maxCount": 2},
    ], add_high_milk=True)
    # Forested Fields: Slimers (small & large) + some Butter Slugs + high-elevation milk ponds
    patch_biome("forested_fields", extra_creatures=[
        {"type": "buttermod:slimer", "weight": 14, "minCount": 2, "maxCount": 4},
        {"type": "buttermod:butter_slug", "weight": 6, "minCount": 1, "maxCount": 2},
    ], add_high_milk=True)
    # Creamy Cliffs & Butter Mountain: high-elevation flowing milk rivers & ponds!
    patch_biome("creamy_cliffs", add_high_milk=True)
    patch_biome("butter_mountain", add_high_milk=True)
    # Butter Caves: rare deep-cave Mega Slimer (Y <= 18 enforced in spawn placement)
    patch_biome("butter_caves", extra_monsters=[
        {"type": "buttermod:mega_slimer", "weight": 12, "minCount": 1, "maxCount": 1},
    ])

    # Update 11-biome dimension layout to include Salty Spines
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
                    # Midlands / Fields / Salty Spines
                    biome_entry("buttermod:salty_spines", [0.14, 0.34], [-1.0, -0.18], [-1.0, 0.10], [0.0, 0.22]),
                    biome_entry("buttermod:margarine_meadows", [0.14, 0.34], [-0.18, 0.18], [-1.0, 0.05], [0.0, 0.22]),
                    biome_entry("buttermod:forested_fields", [0.14, 0.34], [-1.0, 0.18], [0.05, 1.0], [0.0, 0.22]),
                    biome_entry("buttermod:butter_block", [0.14, 0.34], [0.18, 1.0], [-1.0, 0.20], [0.0, 0.22]),
                    biome_entry("buttermod:forested_fields", [0.14, 0.34], [0.18, 1.0], [0.20, 1.0], [0.0, 0.22]),
                    # Highlands (Salty Spines on cold ridge, Creamy Cliffs mid, rare Butter Mountain warm peak)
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

    # Add Salty Spines surface rule to noise_settings/butter_dimension.json
    ns_path = DATA / "worldgen/noise_settings/butter_dimension.json"
    ns = json.loads(ns_path.read_text(encoding="utf-8"))

    salty_rule = {
        "type": "minecraft:condition",
        "if_true": {"type": "minecraft:biome", "biome_is": ["buttermod:salty_spines"]},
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
                                    "result_state": {"Name": "buttermod:aged_salted_butter"},
                                },
                            },
                            {
                                "type": "minecraft:condition",
                                "if_true": {
                                    "type": "minecraft:noise_threshold",
                                    "noise": "minecraft:surface",
                                    "min_threshold": -0.25,
                                    "max_threshold": 0.28,
                                },
                                "then_run": {
                                    "type": "minecraft:block",
                                    "result_state": {"Name": "buttermod:salted_butter"},
                                },
                            },
                            {
                                "type": "minecraft:block",
                                "result_state": {"Name": "buttermod:hardened_salted_butter"},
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
                        "result_state": {"Name": "buttermod:hardened_salted_butter"},
                    },
                },
            ],
        },
    }

    for entry in ns["surface_rule"]["sequence"]:
        if entry.get("if_true", {}).get("type") == "minecraft:above_preliminary_surface":
            inner = [
                r for r in entry["then_run"]["sequence"]
                if "buttermod:salty_spines" not in r.get("if_true", {}).get("biome_is", [])
            ]
            inner.append(salty_rule)
            entry["then_run"]["sequence"] = inner
            break

    write_json(ns_path, ns)


# =============================================================================
# 4. RECIPES, LOOT TABLES, BLOCKSTATES, MODELS & LANG
# =============================================================================

def write_recipes_loot_models_lang() -> None:
    # Bread + Butterknife -> 4 Sliced Bread (works in 2x2 inventory grid & crafting table)
    write_json(DATA / "recipe/sliced_bread.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [
            {"item": "minecraft:bread"},
            {"item": "buttermod:butterknife"},
        ],
        "result": {"id": "buttermod:sliced_bread", "count": 4},
    })

    # Sliced Bread -> Toast (Furnace, Smoker & Campfire)
    write_json(DATA / "recipe/toast_from_smelting.json", {
        "type": "minecraft:smelting",
        "category": "food",
        "cookingtime": 200,
        "experience": 0.35,
        "ingredient": {"item": "buttermod:sliced_bread"},
        "result": {"id": "buttermod:toast"},
    })
    write_json(DATA / "recipe/toast_from_smoking.json", {
        "type": "minecraft:smoking",
        "category": "food",
        "cookingtime": 100,
        "experience": 0.35,
        "ingredient": {"item": "buttermod:sliced_bread"},
        "result": {"id": "buttermod:toast"},
    })
    write_json(DATA / "recipe/toast_from_campfire.json", {
        "type": "minecraft:campfire_cooking",
        "category": "food",
        "cookingtime": 600,
        "experience": 0.35,
        "ingredient": {"item": "buttermod:sliced_bread"},
        "result": {"id": "buttermod:toast"},
    })

    # Toast + Butterball -> Buttered Toast
    write_json(DATA / "recipe/buttered_toast.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [
            {"item": "buttermod:toast"},
            {"item": "buttermod:butterball"},
        ],
        "result": {"id": "buttermod:buttered_toast", "count": 1},
    })

    # Block Loot Tables
    for bname in ("salted_butter", "hardened_salted_butter", "aged_salted_butter", "butter_sapling"):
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

    # Updated Butter Leaves loot table: drops Butter Sapling (8%+) and Sticks!
    write_json(DATA / "loot_table/blocks/butter_leaves.json", {
        "type": "minecraft:block",
        "pools": [
            {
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
                            "name": "buttermod:butter_sapling",
                            "conditions": [{
                                "condition": "minecraft:table_bonus",
                                "enchantment": "minecraft:fortune",
                                "chances": [0.08, 0.10, 0.14, 0.20],
                            }],
                        },
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "conditions": [{
                    "condition": "minecraft:inverted",
                    "term": {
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
                    },
                }],
                "entries": [{
                    "type": "minecraft:item",
                    "name": "minecraft:stick",
                    "conditions": [{"condition": "minecraft:random_chance", "chance": 0.08}],
                }],
            },
        ],
        "random_sequence": "buttermod:blocks/butter_leaves",
    })

    def loot_inc(lo: float, hi: float) -> dict:
        return {
            "function": "minecraft:enchanted_count_increase",
            "enchantment": "minecraft:looting",
            "count": {"type": "minecraft:uniform", "min": lo, "max": hi},
        }

    # Updated Mr. Butterman Loot Table: GUARANTEED Butter Beacon weapon drop!
    write_json(DATA / "loot_table/entities/mr_butterman.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "buttermod:butter_beacon"}],
            },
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
        ],
        "random_sequence": "buttermod:entities/mr_butterman",
    })

    # New Mob Loot Tables
    write_json(DATA / "loot_table/entities/butter_slug.json", {
        "type": "minecraft:entity",
        "pools": [{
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
        }],
        "random_sequence": "buttermod:entities/butter_slug",
    })

    write_json(DATA / "loot_table/entities/slimer.json", {
        "type": "minecraft:entity",
        "pools": [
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
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "conditions": [{"condition": "minecraft:random_chance", "chance": 0.5}],
                "entries": [{"type": "minecraft:item", "name": "minecraft:slime_ball"}],
            },
        ],
        "random_sequence": "buttermod:entities/slimer",
    })

    write_json(DATA / "loot_table/entities/mega_slimer.json", {
        "type": "minecraft:entity",
        "pools": [
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:butterball",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 4.0, "max": 8.0}},
                        loot_inc(1.0, 2.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "minecraft:slime_ball",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 2.0, "max": 5.0}},
                        loot_inc(0.0, 2.0),
                    ],
                }],
            },
            {
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{
                    "type": "minecraft:item",
                    "name": "buttermod:butter_gem",
                    "functions": [
                        {"function": "minecraft:set_count", "add": False,
                         "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}},
                        loot_inc(0.0, 1.0),
                    ],
                }],
            },
        ],
        "random_sequence": "buttermod:entities/mega_slimer",
    })

    # Blockstates & Block/Item Models
    for bname in ("salted_butter", "hardened_salted_butter", "aged_salted_butter"):
        write_json(ASSETS / f"blockstates/{bname}.json", {
            "variants": {"": {"model": f"buttermod:block/{bname}"}},
        })
        write_json(ASSETS / f"models/block/{bname}.json", {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"buttermod:block/{bname}"},
        })
        write_json(ASSETS / f"models/item/{bname}.json", {"parent": f"buttermod:block/{bname}"})

    write_json(ASSETS / "blockstates/butter_sapling.json", {
        "variants": {"": {"model": "buttermod:block/butter_sapling"}},
    })
    write_json(ASSETS / "models/block/butter_sapling.json", {
        "parent": "minecraft:block/cross",
        "textures": {"cross": "buttermod:block/butter_sapling"},
    })
    write_json(ASSETS / "models/item/butter_sapling.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "buttermod:block/butter_sapling"},
    })

    write_json(ASSETS / "blockstates/liquid_milk.json", {
        "variants": {"": {"model": "buttermod:block/liquid_milk"}},
    })
    write_json(ASSETS / "models/block/liquid_milk.json", {
        "textures": {"particle": "buttermod:block/milk_still"},
    })

    for item in ("sliced_bread", "toast", "buttered_toast"):
        write_json(ASSETS / f"models/item/{item}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"buttermod:item/{item}"},
        })

    write_json(ASSETS / "models/item/butter_beacon.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "buttermod:item/butter_beacon"},
    })

    for egg in ("butter_slug_spawn_egg", "slimer_spawn_egg", "mega_slimer_spawn_egg"):
        write_json(ASSETS / f"models/item/{egg}.json", {
            "parent": "minecraft:item/template_spawn_egg",
        })

    # Language file updates
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "block.buttermod.salted_butter": "Salted Butter",
        "block.buttermod.hardened_salted_butter": "Hardened Salted Butter",
        "block.buttermod.aged_salted_butter": "Aged Salted Butter",
        "block.buttermod.butter_sapling": "Butter Sapling",
        "block.buttermod.liquid_milk": "Milk",
        "item.buttermod.sliced_bread": "Sliced Bread",
        "item.buttermod.toast": "Toast",
        "item.buttermod.buttered_toast": "Buttered Toast",
        "item.buttermod.butter_beacon": "Butter Beacon",
        "item.buttermod.butter_slug_spawn_egg": "Butter Slug Spawn Egg",
        "item.buttermod.slimer_spawn_egg": "Slimer Spawn Egg",
        "item.buttermod.mega_slimer_spawn_egg": "Mega Slimer Spawn Egg",
        "entity.buttermod.butter_slug": "Butter Slug",
        "entity.buttermod.slimer": "Slimer",
        "entity.buttermod.mega_slimer": "Mega Slimer",
        "biome.buttermod.salty_spines": "Salty Spines",
    })
    write_json(lang_path, lang)


# =============================================================================
# 5. ALL NEW PIXEL-ART TEXTURES (BLOCKS, FOODS, BEACON & 4 ENTITIES)
# =============================================================================

def make_block_and_item_textures() -> None:
    # 1. Salted Butter (creamy gold studded with crisp white salt crystals)
    rng = random.Random(301)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [rgba("#F5D86E"), rgba("#ECD060"), rgba("#FCE283"), rgba("#DFBE4B")]
    for y in range(16):
        for x in range(16):
            c = shade(rng.choice(base), rng.randint(-6, 6))
            if rng.random() < 0.14:
                c = rgba("#FFFDF7")
            elif rng.random() < 0.08:
                c = rgba("#E8E6DE")
            px[x, y] = c
    save_png(img, "block/salted_butter.png")

    # 2. Hardened Salted Butter (pale crystalline butterstone crusted in salt veins)
    rng = random.Random(302)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [rgba("#D9C58B"), rgba("#C9B375"), rgba("#E3D3A1"), rgba("#B8A163")]
    for y in range(16):
        for x in range(16):
            c = shade(rng.choice(base), rng.randint(-7, 7))
            if (x + y * 2) % 7 == 0:
                c = rgba("#FAF8F0")
            elif (x * 3 - y) % 11 == 0:
                c = rgba("#8F7C47")
            px[x, y] = c
    save_png(img, "block/hardened_salted_butter.png")

    # 3. Aged Salted Butter (ancient weathered pale-ochre salt crust with deep dark fissures)
    rng = random.Random(303)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [rgba("#B5A78A"), rgba("#A39578"), rgba("#C7B99B"), rgba("#8F8166")]
    for y in range(16):
        for x in range(16):
            c = shade(rng.choice(base), rng.randint(-7, 7))
            if (x % 5 == 0 and y % 4 in (1, 2)) or (y % 6 == 0 and x % 3 == 1):
                c = rgba("#F2EFE6")
            elif (x + y) % 9 == 0:
                c = rgba("#6B5F47")
            px[x, y] = c
    save_png(img, "block/aged_salted_butter.png")

    # 4. Butter Sapling (miniature Carboniferous scale-tree sprout with golden butter droplets)
    sap_pal = {
        "b": rgba("#6B4B1C"),
        "w": rgba("#9C7230"),
        "g": rgba("#6E9424"),
        "l": rgba("#A6C738"),
        "y": rgba("#FFE04F"),
        "d": rgba("#F2B81D"),
    }
    save_png(draw_grid([
        "................",
        "......llll......",
        "....llggggll....",
        "...lgylgglygl...",
        "...lggggggggl...",
        "....llgbggll....",
        "....y..bw..y....",
        "....d..bw.......",
        ".......bw...d...",
        ".......bw.......",
        ".......bw.......",
        "......bbww......",
        ".....bb..ww.....",
        "....bb....ww....",
        "................",
        "................",
    ], sap_pal), "block/butter_sapling.png")

    # 5. Sliced Bread, Toast & Buttered Toast
    bread_pal = {
        "o": rgba("#6E4419"),
        "c": rgba("#A86B2B"),
        "m": rgba("#E8CE9B"),
        "l": rgba("#F5E2B8"),
        "d": rgba("#D1B177"),
    }
    save_png(draw_grid([
        "................",
        "................",
        "....oooooooo....",
        "..ooccccccccoo..",
        ".occllllllllcco.",
        ".ocllmmmmmmmlco.",
        ".oclmmdmmmmlmco.",
        "..ocmmmmmmmmco..",
        "..ocmmmdmmmmco..",
        "..ocmmmmmdmmco..",
        "..ocmmmmmmmmco..",
        "..ocddmmmmddco..",
        "..occcccccccco..",
        "...oooooooooo...",
        "................",
        "................",
    ], bread_pal), "item/sliced_bread.png")

    toast_pal = {
        "o": rgba("#47260A"),
        "c": rgba("#784315"),
        "m": rgba("#B8762E"),
        "l": rgba("#D49342"),
        "d": rgba("#965A1D"),
    }
    save_png(draw_grid([
        "................",
        "................",
        "....oooooooo....",
        "..ooccccccccoo..",
        ".occllllllllcco.",
        ".ocllmmmmmmmlco.",
        ".oclmmdmmmmlmco.",
        "..ocmmmmmmmmco..",
        "..ocmmmdmmmmco..",
        "..ocmmmmmdmmco..",
        "..ocmmmmmmmmco..",
        "..ocddmmmmddco..",
        "..occcccccccco..",
        "...oooooooooo...",
        "................",
        "................",
    ], toast_pal), "item/toast.png")

    btoast_pal = {
        **toast_pal,
        "b": rgba("#F7D44A"),
        "h": rgba("#FFF7B5"),
        "y": rgba("#DF9E18"),
    }
    save_png(draw_grid([
        "................",
        "................",
        "....oooooooo....",
        "..ooccccccccoo..",
        ".occllllllllcco.",
        ".oclmhhbbmmlmco.",
        ".oclmhbbbbblmco.",
        "..ocmhbbbbbcco..",
        "..ocmbbbbbymco..",
        "..ocmmybbyymco..",
        "..ocmmmymmmmco..",
        "..ocddmmmmddco..",
        "..occcccccccco..",
        "...oooooooooo...",
        "................",
        "................",
    ], btoast_pal), "item/buttered_toast.png")

    # 6. Butter Beacon Weapon Item (ornate golden beacon cannon with glowing core)
    beacon_pal = {
        "o": rgba("#472D09"),
        "d": rgba("#A66D12"),
        "g": rgba("#E8B024"),
        "y": rgba("#FFE04F"),
        "h": rgba("#FFF9C4"),
        "w": rgba("#FFFFFF"),
        "c": rgba("#7AF5FF"),
        "s": rgba("#5E6670"),
    }
    save_png(draw_grid([
        "................",
        "...........ooo..",
        "..........ohwyo.",
        ".........ohcwgyo",
        "........ohwccgyo",
        ".......ooygwwdo.",
        "......oggydggo..",
        ".....oggyddgo...",
        "....oggyddgo....",
        "...oggsddgo.....",
        "..ooosssgo......",
        "..osddsoo.......",
        ".osddo..........",
        ".osdo...........",
        "..oo............",
        "................",
    ], beacon_pal), "item/butter_beacon.png")


def make_entity_textures() -> None:
    # 1. Player-like Mr. Butterman (128x128 matching redesigned MrButtermanModel)
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(4001)

    b_hi = rgba("#FFF49E")
    b_mid = rgba("#FAD03E")
    b_low = rgba("#D49818")
    suit_blk = rgba("#222229")
    suit_hi = rgba("#373742")
    shirt_wht = rgba("#FFFDF2")
    hat_gold = rgba("#F2BD24")
    stache_dk = rgba("#4A2B0E")
    stache_hi = rgba("#6E4218")
    bowtie_red = rgba("#C41E28")
    beacon_core = rgba("#FFFBC2")

    # Head (0,0) w=8, h=8, d=8
    paint_box_uv(img, 0, 0, 8, 8, 8, b_hi, b_low, b_mid, rng)
    # Player-like confident boss eyes on front face (8,8, 8x8)
    fill_rect(img, 9, 10, 2, 1, stache_dk)
    fill_rect(img, 13, 10, 2, 1, stache_dk)
    fill_rect(img, 9, 11, 2, 2, rgba("#FFFFFF"))
    fill_rect(img, 13, 11, 2, 2, rgba("#FFFFFF"))
    px[10, 11] = rgba("#141210")
    px[13, 11] = rgba("#141210")
    px[10, 12] = rgba("#141210")
    px[13, 12] = rgba("#141210")
    # Smug smirk under mustache
    fill_rect(img, 10, 14, 4, 1, rgba("#7D4D0C"))

    # Top hat brim (34,0 12x2x12) & crown (84,0 8x8x8)
    paint_box_uv(img, 34, 0, 12, 2, 12, suit_hi, suit_blk, suit_blk, rng)
    paint_box_uv(img, 84, 0, 8, 8, 8, suit_hi, suit_blk, suit_blk, rng)
    fill_rect(img, 84, 14, 32, 2, hat_gold)  # golden ribbon band

    # Epic handlebar mustache (0,18 8x2x2; 22,18 4x3x2; 36,18 4x3x2)
    paint_box_uv(img, 0, 18, 8, 2, 2, stache_hi, stache_dk, stache_dk, rng)
    paint_box_uv(img, 22, 18, 4, 3, 2, stache_hi, stache_dk, stache_dk, rng)
    paint_box_uv(img, 36, 18, 4, 3, 2, stache_hi, stache_dk, stache_dk, rng)

    # Melting butter drips on head rim (50,18 9x3x9) — cutout ragged lower edge!
    paint_box_uv(img, 50, 18, 9, 3, 9, b_hi, b_mid, b_hi, rng)
    for xx in range(50, 86):
        if xx % 3 == 0:
            px[xx, 29] = (0, 0, 0, 0)
        if xx % 4 == 1:
            px[xx, 28] = (0, 0, 0, 0)

    # Torso (0,32 8x14x4): butter-drenched tuxedo jacket with crisp white shirt V & golden buttons
    paint_box_uv(img, 0, 32, 8, 14, 4, b_hi, suit_blk, suit_blk, rng)
    fill_rect(img, 6, 36, 4, 6, shirt_wht)   # shirt front (front face starts at 4,36 8x14)
    fill_rect(img, 7, 42, 2, 1, hat_gold)    # gold vest buttons
    fill_rect(img, 7, 45, 2, 1, hat_gold)
    # Dripping butter streaks over shoulders
    fill_rect(img, 4, 36, 2, 4, b_mid)
    fill_rect(img, 10, 36, 2, 5, b_mid)

    # Bowtie (26,32 5x2x1) & dripping waist butter (26,38 9x4x5)
    paint_box_uv(img, 26, 32, 5, 2, 1, bowtie_red, rgba("#8A1218"), bowtie_red, rng)
    paint_box_uv(img, 26, 38, 9, 4, 5, b_hi, b_low, b_mid, rng)
    for xx in range(26, 54):
        if xx % 3 == 1:
            px[xx, 46] = (0, 0, 0, 0)

    # Arms (0,54 & 18,54 4x13x4): tuxedo sleeves + golden butter hands
    for ax in (0, 18):
        paint_box_uv(img, ax, 54, 4, 13, 4, b_mid, b_low, suit_blk, rng)
        fill_rect(img, ax, 67, 16, 4, b_mid)   # butter hands at bottom of arms
        fill_rect(img, ax, 66, 16, 1, shirt_wht)  # crisp white cuffs

    # Legs (36,54 & 54,54 4x13x4): dark trousers with dripping butter sheen
    for lx in (36, 54):
        paint_box_uv(img, lx, 54, 4, 13, 4, suit_hi, b_low, suit_blk, rng)
        fill_rect(img, lx, 68, 16, 3, b_mid)  # butter-coated boots

    # Physically held Sticks of Butter in both hands (72,54 & 96,54 2x2x9)
    for sx in (72, 96):
        paint_box_uv(img, sx, 54, 2, 2, 9, b_hi, b_low, b_mid, rng)
        fill_rect(img, sx + 3, 63, 3, 2, shirt_wht)  # butter paper wrapper band
        fill_rect(img, sx + 14, 63, 3, 2, shirt_wht)

    # Phase-2 Butter Beacon Cannon (0,76 6x6x14; 44,76 8x8x6; 76,76 8x8x3)
    paint_box_uv(img, 0, 76, 6, 6, 14, b_hi, b_low, hat_gold, rng)
    paint_box_uv(img, 44, 76, 8, 8, 6, beacon_core, rgba("#7AF5FF"), beacon_core, rng)
    paint_box_uv(img, 76, 76, 8, 8, 3, suit_hi, suit_blk, hat_gold, rng)
    fill_rect(img, 80, 80, 6, 6, beacon_core)  # glowing front emitter lens

    save_png(img, "entity/mr_butterman.png")

    # 2. Butter Slug (64x32 matching ButterSlugModel)
    slug = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    rng = random.Random(4002)
    s_hi = rgba("#FFF294")
    s_mid = rgba("#F7CF3E")
    s_bot = rgba("#E0A824")
    s_dot = rgba("#C48414")
    paint_box_uv(slug, 0, 0, 6, 4, 9, s_hi, s_bot, s_mid, rng)
    paint_box_uv(slug, 32, 0, 5, 4, 4, s_hi, s_bot, s_mid, rng)
    paint_box_uv(slug, 0, 16, 4, 3, 4, s_mid, s_bot, s_mid, rng)
    paint_box_uv(slug, 18, 16, 1, 3, 1, rgba("#1A140C"), s_mid, s_dot, rng)
    paint_box_uv(slug, 24, 16, 1, 3, 1, rgba("#1A140C"), s_mid, s_dot, rng)
    # Soft caramel spots along back
    for sx, sy in ((10, 2), (13, 4), (11, 6), (14, 7)):
        slug.putpixel((sx, sy), s_dot)
    save_png(slug, "entity/butter_slug.png")

    # 3. Slimer (64x64 matching SlimerModel — banana-slug eel!)
    slimer = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    rng = random.Random(4003)
    ban_hi = rgba("#F7E84A")
    ban_mid = rgba("#DEC628")
    ban_belly = rgba("#FFF6AD")
    ban_spot = rgba("#635912")
    crest = rgba("#C4D936")

    def paint_banana_seg(u: int, v: int, w: int, h: int, d: int) -> None:
        paint_box_uv(slimer, u, v, w, h, d, ban_hi, ban_belly, ban_mid, rng)
        pxs = slimer.load()
        for yy in range(v, v + d + h):
            for xx in range(u, u + 2 * d + 2 * w):
                if 0 <= xx < 64 and 0 <= yy < 64 and pxs[xx, yy][3] > 0:
                    if (xx * 3 + yy * 5) % 11 == 0:
                        pxs[xx, yy] = shade(ban_spot, rng.randint(-5, 5))

    paint_banana_seg(0, 0, 5, 4, 6)
    paint_box_uv(slimer, 24, 0, 1, 3, 1, rgba("#14120A"), ban_mid, ban_spot, rng)
    paint_box_uv(slimer, 30, 0, 1, 3, 1, rgba("#14120A"), ban_mid, ban_spot, rng)
    paint_banana_seg(0, 12, 6, 5, 7)
    paint_box_uv(slimer, 28, 12, 1, 2, 6, crest, ban_mid, crest, rng)
    paint_banana_seg(0, 26, 5, 5, 7)
    paint_box_uv(slimer, 26, 26, 1, 2, 6, crest, ban_mid, crest, rng)
    paint_banana_seg(0, 40, 4, 4, 6)
    paint_banana_seg(22, 40, 3, 3, 5)
    save_png(slimer, "entity/slimer.png")

    # 4. Mega Slimer (128x128 matching MegaSlimerModel — colossal 7-block cave banana-slug beast)
    mega = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    rng = random.Random(4004)
    m_hi = rgba("#B5A626")
    m_mid = rgba("#827416")
    m_belly = rgba("#C9BC6D")
    m_spot = rgba("#382E0B")
    m_crest = rgba("#E8D63B")
    m_gum = rgba("#78222B")

    def paint_mega_seg(u: int, v: int, w: int, h: int, d: int) -> None:
        paint_box_uv(mega, u, v, w, h, d, m_hi, m_belly, m_mid, rng)
        pxm = mega.load()
        for yy in range(v, v + d + h):
            for xx in range(u, u + 2 * d + 2 * w):
                if 0 <= xx < 128 and 0 <= yy < 128 and pxm[xx, yy][3] > 0:
                    if (xx % 5 in (1, 2) and yy % 6 in (1, 2)) and rng.random() < 0.65:
                        pxm[xx, yy] = shade(m_spot, rng.randint(-6, 6))

    paint_mega_seg(0, 0, 12, 7, 10)
    # Glowing ominous eyes on cave predator's stalks (46,0 & 56,0 2x6x2)
    paint_box_uv(mega, 46, 0, 2, 6, 2, rgba("#FFE838"), m_mid, m_spot, rng)
    paint_box_uv(mega, 56, 0, 2, 6, 2, rgba("#FFE838"), m_mid, m_spot, rng)
    fill_rect(mega, 46, 2, 8, 2, rgba("#FF5A2E"))
    fill_rect(mega, 56, 2, 8, 2, rgba("#FF5A2E"))
    # Gaping toothed jaw (66,0 10x3x9)
    paint_box_uv(mega, 66, 0, 10, 3, 9, m_gum, m_belly, m_mid, rng)
    for tx in range(75, 85, 2):
        mega.putpixel((tx, 9), rgba("#FFF6CC"))

    paint_mega_seg(0, 20, 13, 10, 11)
    paint_box_uv(mega, 50, 20, 2, 4, 9, m_crest, m_mid, m_hi, rng)
    paint_mega_seg(0, 44, 12, 9, 11)
    paint_box_uv(mega, 48, 44, 2, 4, 9, m_crest, m_mid, m_hi, rng)
    paint_mega_seg(0, 68, 10, 8, 10)
    paint_box_uv(mega, 42, 68, 2, 3, 8, m_crest, m_mid, m_hi, rng)
    paint_mega_seg(0, 88, 8, 6, 9)
    paint_mega_seg(38, 88, 5, 4, 7)
    save_png(mega, "entity/mega_slimer.png")


# =============================================================================
# 6. UPDATED README.MD (COMPLETE 11-BIOME, 11-ADVANCEMENT GUIDE)
# =============================================================================

README_CONTENT = """# Butter Mod (`buttermod`)

A **Minecraft 1.21.1 (Fabric)** mod introducing the **Butter Dimension** — an 11-biome dairy realm featuring golden lakes, high-elevation flowing Milk Rivers, towering dripping Carboniferous Butter Trees, Salty Spines, subterranean Butter Caves, rare temple-crowned Butter Mountains ruled by **Mr. Butterman**, and a pitch-dark abyssal sea ruled by the 1,000 HP **Crusty King**.

---

## Getting Started (Survival Guide)

### 1. Churning Butter in a Cauldron
1. Right-click an empty **Cauldron** with a **Milk Bucket** to fill a **Milk Cauldron**.
2. Leave it **indoors, in shade, at night, or in rain** for **60 seconds** → it churns into a **Butter Cauldron**. Scoop with an empty Bucket for a **Bucket of Butter** (`Fine Wine` advancement), then craft into **4 Sticks of Butter**.
3. Leave it in **direct daytime sunlight** for **60 seconds** → it becomes a **Spoiled Milk Cauldron**. Scooping it grants `Not Fine Wine` and yields a drinkable **Bucket of Spoiled Milk** (Nausea & Poison).
4. Craft **9 Sticks of Butter** into a **Block of Butter**.

### 2. Entering the Butter Dimension
1. Build a Nether-style portal frame out of **Blocks of Butter** (minimum 4×5 outer / 2×3 interior, up to 21×21 interior).
2. Right-click the inside of the frame with a **Bucket of Milk** — it lights the **Butter Portal** and returns an empty **Bucket**.
3. Step through to earn **`Big Dairy`** and enter the **Butter Dimension**.

---

## Biomes (11 Total)

| Biome | ID | Terrain & Highlights | Wildlife / Bosses |
| :--- | :--- | :--- | :--- |
| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter with low-elevation **Melted Butter** lakes and rivers. | 12-variant **Butterfish**, **Butter Slugs** |
| **Butter Block** | `buttermod:butter_block` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting from the earth. | **Cream Cows** |
| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous rolling hills of Margarine Turf, 3–5 block tall **Buttergrass**, **Buttercups**, and high-elevation **Milk Ponds**. | **Butterbees**, **Cream Cows**, **Butter Slugs** |
| **Forested Fields** | `buttermod:forested_fields` | Wide prehistoric fields with spaced-out **22–36 block tall dripping Carboniferous Butter Trees** (`Butter Log`, `Butter Leaves`, `Butter Sapling`) and high-elevation **Milk Ponds**. | **Slimers** *(Small tree-climbers & Large)*, **Butterbees**, **Cream Cows**, **Butter Slugs** |
| **Salty Spines** | `buttermod:salty_spines` | Pale crystalline flats & highlands bristling with jagged **Salted Butter**, **Hardened Salted Butter**, and **Aged Salted Butter** spines, plus flowing **Milk Streams**. | **Butter Slugs** |
| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges, grounded fluted **Cream Spires** capped with **Whipped Cream**, and high-elevation **Milk Rivers & Ponds**. | — |
| **Butter Mountain** *(Rare)* | `buttermod:butter_mountain` | Lofty golden alpine peaks with **Milk Streams** and the summit **Butter Temple**. | **Mr. Butterman** *(Boss)* |
| **Butter Caves** | `buttermod:butter_caves` | Mostly dry underground caverns beneath all biomes lined with butter floors/ceilings, stalactites, stalagmites, and occasional melted-butter pools. | **Butter Bugs**, **Mega Slimers** *(deep caves Y ≤ 18)* |
| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ≈ 48`) over Soft Butter and Buttercrunch. | 5-variant **Butter Ocean Fish**, **Butterfish** |
| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep golden ocean (`Y ≈ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |
| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight drops to blackness. | **Crusty King** *(1 per sea)*, **Butteragon**, **Butter Ocean Fish** |

---

## Mobs & Bosses

| Mob | Health | Behavior | Habitat | Drops |
| :--- | :---: | :--- | :--- | :--- |
| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Margarine Meadows, Forested Fields | — |
| **Cream Cow** | 14 HP | Passive; milkable (`Extra Thick`); breedable with Wheat, Buttergrass, or Buttercups | Margarine Meadows, Forested Fields, Butter Block | Leather, Beef/Steak + **Butterballs** |
| **Butter Slug** | 8 HP | Passive plump butter slug leaving faint butter drips | Butter Bay *(common)*, Margarine Meadows, Forested Fields, Salty Spines | 1–2 Butterballs |
| **Slimer** *(Small & Large)* | 14 HP | Passive 1.8-block banana-slug / above-ground eel; **Small Slimers** actively climb Butter Trees | Forested Fields | 1–2 Butterballs, chance of Slimeball |
| **Mega Slimer** | 140 HP | **Hostile** 7-block-long deep-cave banana-slug monster; moves very slowly but strikes for **18 damage** | Deep Butter Caves (`Y ≤ 18`) | 4–8 Butterballs, 2–5 Slimeballs, 1–2 Butter Gems |
| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |
| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish | Butter Sea, Deep & Dark Butter Sea | 1–2 Raw Butterfish, chance of Butterball |
| **Butter Bug** | 10 HP | Neutral cave beetle; bites apply 5s of **Buttered** | Butter Caves | 1–2 Butterballs |
| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator (10 dmg; max 1 per 72 blocks) | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |
| **Mr. Butterman** *(Boss)* | **450 HP** | **Hostile** towering top-hatted, mustachioed butter humanoid dripping with butter and physically wielding **Sticks of Butter**. Fires butter missiles & splash puddles; at **≤ 50% HP**, deploys his **Butter Beacon** (10s charge-up → 4s wide beam dealing **10 dmg/sec**) | Butter Mountain (Butter Temple) | **Butter Beacon** *(weapon)*, 5–9 Butter Gems, 6–12 Blocks of Butter |
| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine (strictly 1 per sea basin). Deals **14 melee damage** + **10-damage abyssal Sonar Blast** | Dark Butter Sea | 6–12 Butter Gems, 8–16 Blocks of Butter, 10–16 Butterballs |

---

## Advancements (11 Total)

| Advancement | How to Unlock |
| :--- | :--- |
| **Big Dairy** | Enter the Butter Dimension |
| **All Buttered Up!** | Equip a full set of Butter Armor |
| **Butter Me Pls** | Have butter applied to you with a Stick of Butter |
| **squish** | Fall from 50+ blocks and land on Soft Butter |
| **Crustiest** | Kill the Crusty King |
| **If Only He Had His Laptop** | Kill Mr. Butterman |
| **Fine Wine** | Take butter out of a Butter Cauldron |
| **Not Fine Wine** | Take spoiled milk out of a Spoiled Milk Cauldron |
| **Extra Thick** | Milk a Cream Cow |
| **I Could Eat This All Day** | Eat Buttered Toast |
| **Saturated Fatty** | Drown in Melted Butter |

---

## Gear, Food, Blocks & Mechanics

* **Full Butter Armor Set Bonus:** Crafted from **Butter Gems** (Diamond defense/toughness, Iron durability). Wearing all 4 pieces **reduces all butter attacks by 50%** and makes you **completely immune to sticky/slimy butter splatters and debuffs**.
* **Butter Beacon Weapon:** Dropped by **Mr. Butterman**. Hold right-click to fire a wide golden spray beam dealing **10 damage/second** (384 durability).
* **Sliced Bread, Toast & Buttered Toast:**
  * `Bread` + `Butterknife` (anywhere in crafting grid) → **4 Sliced Bread** (uses 1 knife durability).
  * Cook **Sliced Bread** in a Furnace, Smoker, or Campfire → **Toast**.
  * `Toast` + `Butterball` → **Buttered Toast** (8 hunger, high saturation; unlocks `I Could Eat This All Day`).
* **Butterknife:** 1 Cobblestone/Stone above 1 Stick. Shaves **Butterballs** from Block of Butter or Soft Butter on right-click (1 durability) and slices Bread in crafting.
* **Buttered Status Effect:** Right-click any player or mob with a **Stick of Butter** (or Sneak + right-click air) for 30s of Blue-Ice slipperiness.
* **Butter Boat:** Standard Boat planks over **3 Sticks of Butter** along the bottom row — glides across Melted Butter at **1.5× vanilla water boat speed** (normal boats float at 0.6×).
* **Fall-Damage Mitigation:** **Soft Butter** mitigates **90%** (with fall-scaled squish sound), **Block of Butter** & **Salted Butter** mitigate **40%**, and all **Hard Butters / Butterstones** mitigate **25%**.
* **Underground Strata & Ore:** `Butterstone`, `Condensed Butter`, `Ultra Condensed Butter`, `Carbonized Butter`, and `Butter Ore` (Fortune/Silk Touch → **Butter Gems**).
* **Dripping Butter Trees:** Harvest `Butter Log`, `Butter Planks`, `Butter Leaves` (gently drips butter), and `Butter Sapling` to grow towering Carboniferous Butter Trees anywhere.

---

## Useful Testing Commands
```mcfunction
/execute in buttermod:butter_dimension run tp @s 0 110 0
/locate biome buttermod:salty_spines
/locate biome buttermod:forested_fields
/locate biome buttermod:butter_mountain
/locate biome buttermod:dark_butter_sea
/summon buttermod:mr_butterman
/summon buttermod:butter_slug
/summon buttermod:slimer
/summon buttermod:mega_slimer
Building the .jar
Run .\\gradlew.bat build and copy build/libs/buttermod-1.0.0.jar into .minecraft/mods/ alongside Fabric Loader and Fabric API for Minecraft 1.21.1.
"""

def main() -> None:
    write_advancements()
    write_tags()
    write_worldgen()
    write_recipes_loot_models_lang()
    make_block_and_item_textures()
    make_entity_textures()

readme_path = ROOT / "README.md"
readme_path.write_text(README_CONTENT.lstrip("\n"), encoding="utf-8")
print(f"wrote {readme_path}")
print("\nDone! All 11 advancements, Salty Spines, Milk Rivers, Toast, new mobs, textures & README generated.")

if __name__ == "__main__":
    main()