#!/usr/bin/env python3
"""Generate all Butter Mod PNG textures (plus portal animation metadata)."""

from __future__ import annotations

import json
import math
import random
from pathlib import Path
from PIL import Image

BASE = Path("src/main/resources/assets/buttermod/textures")
Color = tuple[int, int, int, int]


def clamp(v: float, lo: int = 0, hi: int = 255) -> int:
    return max(lo, min(hi, int(round(v))))


def rgba(hex_str: str, alpha: int = 255) -> Color:
    h = hex_str.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), alpha)


def lerp_rgb(c1: Color, c2: Color, t: float) -> Color:
    t = max(0.0, min(1.0, t))
    return (
        clamp(c1[0] + (c2[0] - c1[0]) * t),
        clamp(c1[1] + (c2[1] - c1[1]) * t),
        clamp(c1[2] + (c2[2] - c1[2]) * t),
        clamp(c1[3] + (c2[3] - c1[3]) * t),
    )


def shade(c: Color, delta: int) -> Color:
    return (clamp(c[0] + delta), clamp(c[1] + delta), clamp(c[2] + delta), c[3])


def save(img: Image.Image, rel_path: str) -> None:
    out = BASE / rel_path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    print(f"wrote {out}")


def periodic_noise(seed: int, grid_size: int = 4, out_size: int = 16) -> list[list[float]]:
    """Seamless [0, 1] bilinear value noise wrapping cleanly across tile edges."""
    rng = random.Random(seed)
    g = [[rng.random() for _ in range(grid_size)] for _ in range(grid_size)]
    res = [[0.0] * out_size for _ in range(out_size)]
    for y in range(out_size):
        fy = (y / out_size) * grid_size
        y0 = int(math.floor(fy)) % grid_size
        y1 = (y0 + 1) % grid_size
        ty = fy - math.floor(fy)
        ty = ty * ty * (3 - 2 * ty)
        for x in range(out_size):
            fx = (x / out_size) * grid_size
            x0 = int(math.floor(fx)) % grid_size
            x1 = (x0 + 1) % grid_size
            tx = fx - math.floor(fx)
            tx = tx * tx * (3 - 2 * tx)
            top = g[y0][x0] * (1 - tx) + g[y0][x1] * tx
            bot = g[y1][x0] * (1 - tx) + g[y1][x1] * tx
            res[y][x] = top * (1 - ty) + bot * ty
    return res


def draw_grid(rows: list[str], palette: dict[str, Color]) -> Image.Image:
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), "Grid must be 16x16"
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = palette[ch]
    return img


def fill_rect(img: Image.Image, x: int, y: int, w: int, h: int, color: Color) -> None:
    px = img.load()
    for yy in range(y, y + h):
        for xx in range(x, x + w):
            px[xx, yy] = color


# --- Solid 16x16 Block Textures ---

def make_butter_block() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(101)
    n = periodic_noise(102, 4, 16)
    base, light, dark = rgba("#F8D44C"), rgba("#FFF29E"), rgba("#D9A324")
    rim_hi, rim_lo = rgba("#FFF7BD"), rgba("#C28B18")
    for y in range(16):
        for x in range(16):
            c = lerp_rgb(dark, light, 0.35 + n[y][x] * 0.45)
            # Soft diagonal glossy sheen
            if (x + y) in (7, 8, 19):
                c = lerp_rgb(c, light, 0.28)
            c = shade(c, rng.randint(-4, 4))
            # Crisp beveled edges for portal frame readability
            if x == 0 or y == 0:
                c = rim_hi if (x + y) < 16 else lerp_rgb(base, rim_lo, 0.35)
            elif x == 15 or y == 15:
                c = rim_lo
            elif x == 1 or y == 1:
                c = lerp_rgb(c, light, 0.35)
            elif x == 14 or y == 14:
                c = lerp_rgb(c, dark, 0.40)
            px[x, y] = c
    return img


def make_hardened_butter() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(201)
    n1 = periodic_noise(202, 4, 16)
    n2 = periodic_noise(203, 8, 16)
    lo, mid, hi = rgba("#DFB94A"), rgba("#F0D16B"), rgba("#FAE391")
    for y in range(16):
        band = 0.08 * math.sin(y * math.pi / 4.0)
        for x in range(16):
            v = n1[y][x] * 0.65 + n2[y][x] * 0.35 + band
            c = lerp_rgb(lo, mid, v * 2.0) if v < 0.5 else lerp_rgb(mid, hi, (v - 0.5) * 2.0)
            px[x, y] = shade(c, rng.randint(-5, 5))
    return img


def make_soft_butter() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(301)
    n = periodic_noise(302, 4, 16)
    lo, hi = rgba("#F2D272"), rgba("#FFF3B8")
    for y in range(16):
        for x in range(16):
            swirl = 0.5 + 0.5 * math.sin((x + y * 0.5 + n[y][x] * 4.5) * math.pi / 4.0)
            c = lerp_rgb(lo, hi, 0.25 + swirl * 0.60)
            px[x, y] = shade(c, rng.randint(-3, 3))
    return img


def make_cracked_butter() -> Image.Image:
    img = make_hardened_butter()
    px = img.load()
    rng = random.Random(401)
    # Slightly warmer/drier base
    for y in range(16):
        for x in range(16):
            px[x, y] = lerp_rgb(px[x, y], rgba("#D4A437"), 0.25)
    # Periodic Voronoi edge cracks (distance between 1st and 2nd nearest site)
    sites = [(rng.uniform(0, 16), rng.uniform(0, 16)) for _ in range(5)]
    crack_dark, crack_edge = rgba("#946614"), rgba("#FCE89A")
    crack_mask = [[False] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dists = []
            for sx, sy in sites:
                dx = min(abs(x - sx), 16 - abs(x - sx))
                dy = min(abs(y - sy), 16 - abs(y - sy))
                dists.append(math.hypot(dx, dy))
            dists.sort()
            if dists[1] - dists[0] < 0.58:
                crack_mask[y][x] = True
                px[x, y] = shade(crack_dark, rng.randint(-8, 8))
    for y in range(16):
        for x in range(16):
            if not crack_mask[y][x] and (crack_mask[(y - 1) % 16][x] or crack_mask[y][(x - 1) % 16]):
                px[x, y] = lerp_rgb(px[x, y], crack_edge, 0.45)
    return img


def make_butterstone() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(501)
    n1 = periodic_noise(502, 4, 16)
    n2 = periodic_noise(503, 8, 16)
    palette = [rgba("#A88335"), rgba("#BC9642"), rgba("#CFA952"), rgba("#DEC06C"), rgba("#EAD188")]
    for y in range(16):
        strata = 0.14 * math.sin((y + 0.5) * math.pi / 2.5)
        for x in range(16):
            # Subtle horizontal stone streaking
            v = n1[y][(x // 2) % 16] * 0.5 + n2[y][x] * 0.5 + strata
            idx = clamp(v * (len(palette) - 1), 0, len(palette) - 1)
            px[x, y] = shade(palette[idx], rng.randint(-6, 6))
    return img


def make_buttercrunch() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(601)
    n = periodic_noise(602, 8, 16)
    lo, hi = rgba("#C98A2E"), rgba("#E8B454")
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(lerp_rgb(lo, hi, n[y][x]), rng.randint(-8, 8))
    # Angular caramelized toffee and sugar-crunch nuggets (wrapping mod 16)
    nugget_colors = [rgba("#7D4210"), rgba("#9E5818"), rgba("#F7D47A"), rgba("#FFE8A6"), rgba("#B56A1B")]
    for _ in range(18):
        cx, cy = rng.randrange(16), rng.randrange(16)
        col = rng.choice(nugget_colors)
        w, h = rng.randint(2, 3), rng.randint(1, 3)
        for dy in range(h):
            for dx in range(w):
                if rng.random() < 0.85:
                    delta = 14 if (dx == 0 and dy == 0) else (-12 if (dx == w - 1 and dy == h - 1) else 0)
                    px[(cx + dx) % 16, (cy + dy) % 16] = shade(col, delta)
    return img


def make_creamy_stone() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(701)
    n = periodic_noise(702, 4, 16)
    n2 = periodic_noise(703, 8, 16)
    lo, mid, hi = rgba("#D4BF94"), rgba("#EBDEC0"), rgba("#FBF5E6")
    for y in range(16):
        for x in range(16):
            vein = abs(math.sin((x + y + n[y][x] * 5.0) * math.pi / 8.0))
            v = vein * 0.65 + n2[y][x] * 0.35
            c = lerp_rgb(lo, mid, v * 2.0) if v < 0.45 else lerp_rgb(mid, hi, (v - 0.45) / 0.55)
            px[x, y] = shade(c, rng.randint(-4, 4))
    return img


def make_whipped_cream_block() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(801)
    n = periodic_noise(802, 4, 16)
    lo, hi = rgba("#E8DFC8"), rgba("#FFFDF7")
    for y in range(16):
        for x in range(16):
            puff = 0.5 + 0.5 * math.cos((x * 0.7 - y * 0.7 + n[y][x] * 4.0) * math.pi / 4.0)
            c = lerp_rgb(lo, hi, 0.35 + puff * 0.65)
            px[x, y] = shade(c, rng.randint(-3, 3))
    return img


def make_margarine_soil() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(901)
    n = periodic_noise(902, 8, 16)
    lo, hi = rgba("#8F6A30"), rgba("#C9A05B")
    for y in range(16):
        for x in range(16):
            c = shade(lerp_rgb(lo, hi, n[y][x]), rng.randint(-8, 8))
            r = rng.random()
            if r < 0.07:
                c = rgba("#E3C788")
            elif r < 0.14:
                c = rgba("#6E4F20")
            px[x, y] = c
    return img


def make_margarine_turf_top() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random(1001)
    n1 = periodic_noise(1002, 4, 16)
    n2 = periodic_noise(1003, 8, 16)
    lo, mid, hi = rgba("#8BA629"), rgba("#B5CF44"), rgba("#D7E663")
    for y in range(16):
        for x in range(16):
            v = n1[y][x] * 0.55 + n2[y][x] * 0.45
            c = lerp_rgb(lo, mid, v * 2.0) if v < 0.5 else lerp_rgb(mid, hi, (v - 0.5) * 2.0)
            if rng.random() < 0.06:
                c = rgba("#F2DF63")  # subtle butter-pollen fleck
            px[x, y] = shade(c, rng.randint(-6, 6))
    return img


def make_margarine_turf_side(soil: Image.Image) -> Image.Image:
    img = soil.copy()
    px = img.load()
    rng = random.Random(1101)
    depths = [4, 5, 3, 4, 6, 5, 3, 4, 5, 6, 4, 3, 5, 4, 6, 3]
    lo, mid, hi = rgba("#8BA629"), rgba("#B5CF44"), rgba("#D4E35F")
    for x, depth in enumerate(depths):
        for y in range(depth):
            t = 1.0 - (y / max(1, depth))
            c = lerp_rgb(lo, hi, 0.25 + t * 0.70)
            px[x, y] = shade(c, rng.randint(-6, 6))
        if depth < 16:
            px[x, depth] = shade(px[x, depth], -26)  # crisp drop shadow under overhang
    return img


# --- Plants & Items (16x16 Pixel Art) ---

def make_buttergrass() -> tuple[Image.Image, Image.Image, Image.Image]:
    # Stalks anchor at columns 4, 8, and 12 so bottom -> middle -> top stack seamlessly.
    pal = {
        "d": rgba("#5E7A1D"),
        "g": rgba("#7FA12A"),
        "l": rgba("#A9C73E"),
        "h": rgba("#D2E35D"),
        "y": rgba("#F7DD57"),
        "w": rgba("#FFF3A1"),
    }
    bottom = draw_grid([
        "....g...g...g...",
        "...gl...gl..gl..",
        "....g..lg...g...",
        "..lgd...gd..gd..",
        ".l..g...gl..g.l.",
        "....gl..g...gl..",
        "...dgl..gl.lg...",
        "..l.g..dg...g.l.",
        ".g..gd..gd..gd.g",
        "....g...gl..g...",
        "..lgd..lgd..gd..",
        ".g..g...g...g.l.",
        "g..dgl.dgl.dgl.g",
        "...dg...dg..dg..",
        "..dgg..dgg..dgg.",
        "..ddg..ddd..ddg.",
    ], pal)
    middle = draw_grid([
        "....g...g...g...",
        "...lg...gl..gl..",
        "....gl..g...g.h.",
        "..hlg..lgd..gd..",
        ".l..g...gl..gl..",
        "....gd..g...g...",
        "...lg...glh.lg..",
        "..l.gl..g...g.l.",
        "....g..hlg..gd..",
        "...dg...gl..gl..",
        "..l.g...g...g.h.",
        "....gl..gd.lg...",
        "...lg..lg...g...",
        "....g...gl..gl..",
        "...gl...g...g...",
        "....g...g...g...",
    ], pal)
    top = draw_grid([
        "................",
        "........w.......",
        ".......wyw......",
        "...w...hyh...w..",
        "..wy....l...wy..",
        "..hy...hlh..hy..",
        "...l..h.l.h..l..",
        "...hl...g...lh..",
        "....l..hgl..l...",
        "...hl...gl..hl..",
        "....g..lg...g...",
        "...lg...gl..g.h.",
        "....gl..g..lg...",
        "...hl...gl..g...",
        "....g...g...gl..",
        "....g...g...g...",
    ], pal)
    return bottom, middle, top


def make_buttercup() -> Image.Image:
    pal = {
        "d": rgba("#4E731D"),
        "g": rgba("#6E992A"),
        "l": rgba("#96BF3B"),
        "c": rgba("#D98612"),
        "y": rgba("#FFD93B"),
        "w": rgba("#FFF39E"),
    }
    return draw_grid([
        "................",
        "................",
        ".......wy.......",
        "......wycy......",
        ".......yy.......",
        "...wy..g..yw....",
        "..wycy.g.ycyw...",
        "...yy..g..yy....",
        "....g..g..g.....",
        "....g.lg.lg.....",
        ".....g.g.g......",
        ".....g.d.g......",
        "....l.ddd.l.....",
        "......dgd.......",
        ".......d........",
        ".......d........",
    ], pal)


def make_butter_stick() -> Image.Image:
    pal = {
        "o": rgba("#6B470C"),
        "d": rgba("#C98F16"),
        "m": rgba("#F2BE2C"),
        "y": rgba("#FFE05C"),
        "h": rgba("#FFF4A6"),
        "p": rgba("#FFF9E6"),
        "s": rgba("#DDD0B0"),
    }
    return draw_grid([
        "................",
        "................",
        "................",
        ".........oooo...",
        ".......oohyyyo..",
        ".....oohhyyyyo..",
        "....ohhyyyppymo.",
        "...ohyyyppspmmo.",
        "..ohyyyppspmmdo.",
        "..oyyymppsmmdo..",
        "..oymmmpsmdoo...",
        "..ommmmmddo.....",
        "..odmdddoo......",
        "...ooooo........",
        "................",
        "................",
    ], pal)


def make_melted_butter_bucket() -> Image.Image:
    pal = {
        "o": rgba("#383C42"),
        "d": rgba("#6F757D"),
        "m": rgba("#9EA5AE"),
        "l": rgba("#CDD3DB"),
        "w": rgba("#ECEFF2"),
        "b": rgba("#E09E12"),
        "y": rgba("#FFD83B"),
        "h": rgba("#FFF39C"),
    }
    return draw_grid([
        "................",
        "................",
        "................",
        "....oooooooo....",
        "..oolhhhyybloo..",
        ".olhyyyyyhhbblo.",
        ".omobyyyyyybomo.",
        ".omloybbyybolmo.",
        "..omloymooolmo..",
        "..omloymmmmlmo..",
        "..odmlmmmmmdmo..",
        "...odlmmmmdmo...",
        "...oddlmmdddo...",
        "....ooddddoo....",
        "......oooo......",
        "................",
    ], pal)


# --- Animated Portal Texture (16x128, 8 frames) ---

def make_butter_portal() -> Image.Image:
    frames = 8
    img = Image.new("RGBA", (16, 16 * frames), (0, 0, 0, 0))
    px = img.load()
    deep, mid, bright = rgba("#D98E0E"), rgba("#FFD43B"), rgba("#FFF7BD")
    for f in range(frames):
        phase = (f / frames) * math.tau
        for y in range(16):
            for x in range(16):
                dx = (x - 7.5) / 7.5
                dy = (y - 7.5) / 7.5
                r = math.hypot(dx, dy)
                ang = math.atan2(dy, dx)
                swirl = 0.5 + 0.5 * math.sin(ang * 3.0 + r * 6.5 - phase)
                wave = 0.5 + 0.5 * math.cos(x * math.pi / 4.0 + phase + math.sin(y * math.pi / 4.0 - phase))
                v = swirl * 0.65 + wave * 0.35
                c = lerp_rgb(deep, mid, v * 2.0) if v < 0.5 else lerp_rgb(mid, bright, (v - 0.5) * 2.0)
                alpha = clamp(150 + v * 75, 135, 228)
                px[x, f * 16 + y] = (c[0], c[1], c[2], alpha)
    return img


# --- Entity Textures ---

def make_butterbee(angry: bool = False, nectar: bool = False) -> Image.Image:
    """64x64 texture matching vanilla 1.21.1 BeeModel UVs (body 7x7x10 at 0,0)."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(2000 + int(angry) * 10 + int(nectar))

    gold_hi, gold, gold_lo = rgba("#FFF08A"), rgba("#FAD246"), rgba("#E0AD24")
    stripe_hi, stripe_lo = rgba("#B87D24"), rgba("#8A5612")
    pollen = rgba("#FFFBE0")

    def band_color(z_front: int, y_h: int) -> Color:
        is_stripe = z_front in (3, 4, 6, 7, 9)
        if is_stripe:
            c = lerp_rgb(stripe_hi, stripe_lo, y_h / 6.0)
        else:
            c = lerp_rgb(gold_hi, gold_lo, y_h / 6.0)
        if nectar and y_h >= 4 and rng.random() < 0.32:
            return pollen
        return shade(c, rng.randint(-6, 6))

    # Top (10, 0, 7x10: y=9 is front, y=0 is rear)
    for z in range(10):
        for x in range(7):
            c = band_color(z, 1 if 1 <= x <= 5 else 2)
            if nectar and rng.random() < 0.14:
                c = pollen
            px[10 + x, 9 - z] = c

    # Bottom / belly (17, 0, 7x10: y=0 is front, y=9 is rear)
    for z in range(10):
        for x in range(7):
            c = band_color(z, 6)
            if nectar and rng.random() < 0.40:
                c = pollen
            px[17 + x, z] = c

    # Right side (0, 10, 10x7: x=9 is front) & Left side (17, 10, 10x7: x=17 is front)
    for z in range(10):
        for y in range(7):
            px[9 - z, 10 + y] = band_color(z, y)
            px[17 + z, 10 + y] = band_color(z, y)

    # Front face (10, 10, 7x7)
    for y in range(7):
        for x in range(7):
            c = lerp_rgb(gold_hi, gold, y / 6.0)
            if y >= 4 and x in (1, 2, 4, 5):
                c = lerp_rgb(c, rgba("#FFF7C2"), 0.35)
            px[10 + x, 10 + y] = shade(c, rng.randint(-4, 4))

    # Back / rear face (27, 10, 7x7)
    for y in range(7):
        for x in range(7):
            c = lerp_rgb(stripe_hi, stripe_lo, y / 6.0)
            if nectar and y >= 3 and rng.random() < 0.28:
                c = pollen
            px[27 + x, 10 + y] = shade(c, rng.randint(-5, 5))

    # Eyes (wrap 1px onto side faces like vanilla bees)
    eye_dark = rgba("#D91E1E") if angry else rgba("#2E1D0C")
    eye_glint = rgba("#FF8A8A") if angry else rgba("#7EE8FA")
    for yy in (12, 13, 14):
        px[10, yy] = eye_dark
        px[9, yy] = eye_dark
        px[16, yy] = eye_dark
        px[17, yy] = eye_dark
    px[10, 12] = eye_glint
    px[16, 12] = eye_glint

    # Antennae (2..9, 0..7) & stinger (26..29, 9)
    fill_rect(img, 2, 0, 8, 8, rgba("#6E410C"))
    fill_rect(img, 26, 9, 4, 1, rgba("#5C3408"))

    # Legs (3 pairs: front at v=1, mid at v=3, back at v=5)
    leg_col = rgba("#6E410C")
    for v in (1, 3, 5):
        for dx in (2, 4):
            fill_rect(img, 26 + dx, v, 1, 2, leg_col)
            fill_rect(img, 33 + dx, v, 1, 2, leg_col)

    # Wings (opaque for cutout rendering: top at 6,18 9x6; bottom at 15,18 9x6)
    wing_art = [
        "..eeeee..",
        ".ewwwwwe.",
        "ewwvwwvwe",
        "ewwwvwwwe",
        ".ewwwwwe.",
        "..eeeee..",
    ]
    wpal = {"e": rgba("#D9CCA8"), "w": rgba("#FFFDF5"), "v": rgba("#EFE6CC")}
    for wy, row in enumerate(wing_art):
        for wx, ch in enumerate(row):
            if ch != ".":
                px[6 + wx, 18 + wy] = wpal[ch]
                px[15 + (8 - wx), 18 + wy] = wpal[ch]

    return img


def make_cream_cow() -> Image.Image:
    """64x32 texture matching vanilla 1.21.1 CowModel UVs."""
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    px = img.load()
    rng = random.Random(3001)

    cream = rgba("#FFF6DE")
    cream_lo = rgba("#EFE0BC")
    spot = rgba("#E8BA4A")
    spot_lo = rgba("#D4A130")
    horn = rgba("#C9A56B")
    snout = rgba("#F7D4BE")
    udder = rgba("#F5C4B8")
    hoof = rgba("#8F6A3A")

    def paint_fur(x: int, y: int, w: int, h: int, shade_bias: float = 0.0) -> None:
        base = lerp_rgb(cream, cream_lo, shade_bias)
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                px[xx, yy] = shade(base, rng.randint(-6, 6))

    def paint_spot(cx: int, cy: int, rx: float, ry: float, bounds: tuple[int, int, int, int]) -> None:
        bx, by, bw, bh = bounds
        for yy in range(by, by + bh):
            for xx in range(bx, bx + bw):
                d = ((xx - cx) / rx) ** 2 + ((yy - cy) / ry) ** 2
                if d <= 1.0:
                    c = lerp_rgb(spot, spot_lo, max(0.0, d - 0.35))
                    px[xx, yy] = shade(c, rng.randint(-6, 6))

    # Head (texOffs 0,0; 8x8x6)
    head_faces = [(6, 0, 8, 6), (14, 0, 8, 6), (0, 6, 6, 8), (6, 6, 8, 8), (14, 6, 6, 8), (20, 6, 8, 8)]
    for fx, fy, fw, fh in head_faces:
        paint_fur(fx, fy, fw, fh)
    paint_spot(8, 7, 2.2, 2.0, (6, 6, 8, 8))
    paint_spot(2, 9, 2.0, 2.5, (0, 6, 6, 8))
    paint_spot(17, 10, 2.0, 2.2, (14, 6, 6, 8))
    # Face: eyes + soft blush snout + nostrils
    fill_rect(img, 7, 11, 6, 3, snout)
    for xx in range(7, 13):
        px[xx, 13] = shade(snout, -14)
    px[8, 11] = rgba("#5C3B28")
    px[11, 11] = rgba("#5C3B28")
    px[6, 9] = rgba("#2E1D0E")
    px[7, 9] = rgba("#FFFFFF")
    px[12, 9] = rgba("#FFFFFF")
    px[13, 9] = rgba("#2E1D0E")

    # Horns (texOffs 22,0; 1x3x1)
    fill_rect(img, 22, 0, 4, 4, horn)

    # Body (texOffs 18,4; 12x18x10)
    body_faces = [
        (28, 4, 12, 10, 0.10),   # chest
        (40, 4, 12, 10, 0.10),   # rump
        (18, 14, 10, 18, 0.05),  # right flank
        (28, 14, 12, 18, 0.22),  # belly
        (40, 14, 10, 18, 0.05),  # left flank
        (50, 14, 12, 18, 0.00),  # back / spine
    ]
    for fx, fy, fw, fh, bias in body_faces:
        paint_fur(fx, fy, fw, fh, bias)

    # Butter-gold Holstein patches across back & flanks
    paint_spot(23, 19, 3.6, 3.8, (18, 14, 10, 18))
    paint_spot(21, 27, 2.8, 3.0, (18, 14, 10, 18))
    paint_spot(45, 22, 3.5, 4.2, (40, 14, 10, 18))
    paint_spot(42, 16, 2.2, 2.4, (40, 14, 10, 18))
    paint_spot(54, 18, 3.8, 3.5, (50, 14, 12, 18))
    paint_spot(58, 26, 3.4, 3.6, (50, 14, 12, 18))
    paint_spot(46, 8, 3.0, 2.6, (40, 4, 12, 10))

    # Udder (texOffs 52,0; 4x6x1)
    fill_rect(img, 52, 0, 10, 7, udder)
    for xx in (53, 56, 59):
        px[xx, 5] = shade(udder, -18)

    # Legs (texOffs 0,16; 4x12x4)
    paint_fur(4, 16, 4, 4, 0.15)
    fill_rect(img, 8, 16, 4, 4, hoof)
    paint_fur(0, 20, 16, 9, 0.08)
    paint_spot(2, 24, 1.8, 2.2, (0, 20, 16, 9))
    paint_spot(10, 23, 1.8, 2.0, (0, 20, 16, 9))
    fill_rect(img, 0, 29, 16, 3, hoof)
    for xx in range(16):
        px[xx, 29] = shade(hoof, 14)

    return img


def main() -> None:
    save(make_butter_block(), "block/butter_block.png")
    save(make_hardened_butter(), "block/hardened_butter.png")
    save(make_soft_butter(), "block/soft_butter.png")
    save(make_cracked_butter(), "block/cracked_butter.png")
    save(make_butterstone(), "block/butterstone.png")
    save(make_buttercrunch(), "block/buttercrunch.png")
    save(make_creamy_stone(), "block/creamy_stone.png")
    save(make_whipped_cream_block(), "block/whipped_cream_block.png")

    soil = make_margarine_soil()
    save(soil, "block/margarine_soil.png")
    save(make_margarine_turf_top(), "block/margarine_turf_top.png")
    save(make_margarine_turf_side(soil), "block/margarine_turf_side.png")

    bg_bot, bg_mid, bg_top = make_buttergrass()
    save(bg_bot, "block/buttergrass_bottom.png")
    save(bg_mid, "block/buttergrass_middle.png")
    save(bg_top, "block/buttergrass_top.png")
    save(make_buttercup(), "block/buttercup.png")

    save(make_butter_portal(), "block/butter_portal.png")
    mcmeta = BASE / "block/butter_portal.png.mcmeta"
    mcmeta.write_text(json.dumps({"animation": {"frametime": 2, "interpolate": True}}, indent=2) + "\n")
    print(f"wrote {mcmeta}")

    save(make_butter_stick(), "item/butter_stick.png")
    save(make_melted_butter_bucket(), "item/melted_butter_bucket.png")

    save(make_butterbee(False, False), "entity/butterbee/butterbee.png")
    save(make_butterbee(False, True), "entity/butterbee/butterbee_nectar.png")
    save(make_butterbee(True, False), "entity/butterbee/butterbee_angry.png")
    save(make_butterbee(True, True), "entity/butterbee/butterbee_angry_nectar.png")
    save(make_cream_cow(), "entity/cream_cow.png")
    print("Done! Generated 23 PNGs and 1 portal .mcmeta.")


if __name__ == "__main__":
    main()