#!/usr/bin/env python3
"""Generate Survival loot tables plus cauldron/bucket JSONs and textures."""

from __future__ import annotations

import json
import random
from pathlib import Path
from PIL import Image

RES = Path("src/main/resources")
ASSETS = RES / "assets/buttermod"
DATA = RES / "data/buttermod"
MC_DATA = RES / "data/minecraft"


def write_json(path: Path, obj: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
    print(f"wrote {path}")


def simple_drop(item_id: str, seq_name: str) -> dict:
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": item_id}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": f"buttermod:blocks/{seq_name}",
    }


def write_loot_tables() -> None:
    self_drops = [
        "butter_block", "hardened_butter", "soft_butter", "cracked_butter",
        "butterstone", "buttercrunch", "creamy_stone", "whipped_cream_block",
        "margarine_soil", "buttergrass", "buttercup",
    ]
    for name in self_drops:
        write_json(DATA / f"loot_table/blocks/{name}.json", simple_drop(f"buttermod:{name}", name))

    write_json(DATA / "loot_table/blocks/margarine_turf.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{
                "type": "minecraft:alternatives",
                "children": [
                    {
                        "type": "minecraft:item",
                        "name": "buttermod:margarine_turf",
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
                        "name": "buttermod:margarine_soil",
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                    },
                ],
            }],
        }],
        "random_sequence": "buttermod:blocks/margarine_turf",
    })

    for name in ("milk_cauldron", "butter_cauldron", "spoiled_milk_cauldron"):
        write_json(DATA / f"loot_table/blocks/{name}.json", simple_drop("minecraft:cauldron", name))


def write_recipe_and_tags() -> None:
    write_json(DATA / "recipe/butter_stick_from_butter_bucket.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [{"item": "buttermod:butter_bucket"}],
        "result": {"id": "buttermod:butter_stick", "count": 4},
    })

    cauldrons = [
        "buttermod:milk_cauldron",
        "buttermod:butter_cauldron",
        "buttermod:spoiled_milk_cauldron",
    ]
    write_json(MC_DATA / "tags/block/cauldrons.json", {"replace": False, "values": cauldrons})

    pick_path = MC_DATA / "tags/block/mineable/pickaxe.json"
    pick = json.loads(pick_path.read_text(encoding="utf-8")) if pick_path.exists() else {"replace": False, "values": []}
    for cid in cauldrons:
        if cid not in pick["values"]:
            pick["values"].append(cid)
    write_json(pick_path, pick)


def write_models_and_lang() -> None:
    contents = {
        "milk_cauldron": "buttermod:block/milk_still",
        "butter_cauldron": "buttermod:block/soft_butter",
        "spoiled_milk_cauldron": "buttermod:block/spoiled_milk_still",
    }
    for name, content_tex in contents.items():
        write_json(ASSETS / f"blockstates/{name}.json", {
            "variants": {"": {"model": f"buttermod:block/{name}"}}
        })
        write_json(ASSETS / f"models/block/{name}.json", {
            "parent": "minecraft:block/template_cauldron_full",
            "textures": {
                "content": content_tex,
                "inside": "minecraft:block/cauldron_inner",
                "particle": "minecraft:block/cauldron_side",
                "top": "minecraft:block/cauldron_top",
                "bottom": "minecraft:block/cauldron_bottom",
                "side": "minecraft:block/cauldron_side",
            },
        })

    for item in ("butter_bucket", "spoiled_milk_bucket"):
        write_json(ASSETS / f"models/item/{item}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"buttermod:item/{item}"},
        })

    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}
    lang.update({
        "block.buttermod.milk_cauldron": "Milk Cauldron",
        "block.buttermod.butter_cauldron": "Butter Cauldron",
        "block.buttermod.spoiled_milk_cauldron": "Spoiled Milk Cauldron",
        "item.buttermod.butter_bucket": "Bucket of Butter",
        "item.buttermod.spoiled_milk_bucket": "Bucket of Spoiled Milk",
    })
    write_json(lang_path, lang)


def rgba(h: str) -> tuple[int, int, int, int]:
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


def draw_grid(rows: list[str], pal: dict[str, tuple[int, int, int, int]]) -> Image.Image:
    assert len(rows) == 16 and all(len(r) == 16 for r in rows)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = pal[ch]
    return img


def save_png(img: Image.Image, rel: str) -> None:
    out = ASSETS / "textures" / rel
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    print(f"wrote {out}")


def write_textures() -> None:
    # Smooth milk surface
    rng = random.Random(41)
    milk = Image.new("RGBA", (16, 16))
    px = milk.load()
    for y in range(16):
        for x in range(16):
            d = rng.randint(-6, 4)
            px[x, y] = (248 + d, 246 + d, 238 + d, 255)
    save_png(milk, "block/milk_still.png")

    # Curdled spoiled milk surface
    rng = random.Random(42)
    spoiled = Image.new("RGBA", (16, 16))
    px = spoiled.load()
    palette = [rgba("#B8C97A"), rgba("#A4B865"), rgba("#D7DF9E"), rgba("#8EA150"), rgba("#E6E8B7")]
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choice(palette[:3])
    for _ in range(16):
        cx, cy = rng.randrange(16), rng.randrange(16)
        col = rng.choice(palette[2:])
        for dy in range(2):
            for dx in range(2):
                px[(cx + dx) % 16, (cy + dy) % 16] = col
    save_png(spoiled, "block/spoiled_milk_still.png")

    iron = {
        "o": rgba("#383C42"), "d": rgba("#6F757D"),
        "m": rgba("#9EA5AE"), "l": rgba("#CDD3DB"),
    }

    butter_rows = [
        "................",
        "................",
        "......oooo......",
        "....oohhyyoo....",
        "..oolhhyyybboo..",
        ".olhyyyhhybbbbo.",
        ".omloyyyyybolmo.",
        ".omloybbbbolmmo.",
        "..omlooooolmmo..",
        "..omlmmmmmmlmo..",
        "..odmlmmmmmdmo..",
        "...odlmmmmdmo...",
        "...oddlmmdddo...",
        "....ooddddoo....",
        "......oooo......",
        "................",
    ]
    save_png(draw_grid(butter_rows, {
        **iron, "h": rgba("#FFF6B3"), "y": rgba("#F7D452"), "b": rgba("#D9A123"),
    }), "item/butter_bucket.png")

    spoiled_rows = [
        "................",
        "................",
        "................",
        "....oooooooo....",
        "..oolhgycghboo..",
        ".olgyyhggcyybbo.",
        ".omobgycgggbomo.",
        ".omloybbggbolmo.",
        "..omlooooolmmo..",
        "..omlmmmmmmlmo..",
        "..odmlmmmmmdmo..",
        "...odlmmmmdmo...",
        "...oddlmmdddo...",
        "....ooddddoo....",
        "......oooo......",
        "................",
    ]
    save_png(draw_grid(spoiled_rows, {
        **iron,
        "h": rgba("#E6E8B7"), "y": rgba("#D7DF9E"),
        "g": rgba("#A4B865"), "c": rgba("#8EA150"), "b": rgba("#6E8039"),
    }), "item/spoiled_milk_bucket.png")


def main() -> None:
    write_loot_tables()
    write_recipe_and_tags()
    write_models_and_lang()
    write_textures()
    print("Done! Survival loot tables and milk-cauldron assets generated.")


if __name__ == "__main__":
    main()