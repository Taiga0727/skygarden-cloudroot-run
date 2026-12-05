"""Craft cohesive 32-bit-shaded pixel-art sprites for Skygarden's Final Polish:
4 Biomes (Meadow, Overgrown Canopy, Sunset Terrace, Volcanic Lair), animated Lava,
hanging Vines, 3 Bosses, refined Fire Dragon, glamorous Princess Flora, Elder Keeper,
ornate UI filigree, alert emblem, and botanical signposts."""

import math
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "resources" / "assets"
NEAREST = Image.Resampling.NEAREST

# Skygarden core palette (rich 5-tone ramps for 32-bit depth)
INK = (29, 28, 42, 255)
PLUM_DEEP = (52, 20, 48, 255)
PLUM_DARK = (78, 30, 64, 255)
CRIMSON_DEEP = (96, 24, 52, 255)
CRIMSON_DARK = (134, 34, 62, 255)
CRIMSON = (188, 52, 74, 255)
CRIMSON_HI = (234, 96, 98, 255)
CRIMSON_RIM = (255, 152, 126, 255)
BRASS_DEEP = (112, 72, 34, 255)
BRASS_DARK = (158, 106, 48, 255)
BRASS = (220, 166, 78, 255)
GOLD = (248, 208, 122, 255)
CREAM = (255, 242, 206, 255)
FIRE_RED = (224, 62, 46, 255)
FIRE_ORANGE = (255, 118, 52, 255)
FIRE_YELLOW = (255, 214, 92, 255)
EMERALD_DEEP = (20, 62, 52, 255)
EMERALD_DARK = (34, 102, 76, 255)
EMERALD = (72, 174, 116, 255)
MINT = (163, 236, 190, 255)
TEAL_DARK = (24, 68, 76, 255)
TEAL = (56, 134, 136, 255)
TEAL_HI = (102, 184, 174, 255)
WOOD_DARK = (84, 48, 38, 255)
WOOD = (128, 78, 54, 255)
WOOD_HI = (168, 112, 76, 255)
SKIN_DEEP = (204, 148, 122, 255)
SKIN_SHADE = (236, 188, 158, 255)
SKIN = (255, 224, 196, 255)
SKIN_HI = (255, 238, 220, 255)
HAIR_DEEP = (128, 72, 28, 255)
HAIR_DARK = (172, 106, 42, 255)
HAIR = (228, 172, 78, 255)
HAIR_HI = (255, 228, 146, 255)
CORAL = (255, 122, 134, 255)
LIP_ROSE = (226, 78, 102, 255)


def add_outline(img: Image.Image, outline_color=INK) -> Image.Image:
    w, h = img.size
    out = img.copy()
    src = img.load()
    dst = out.load()
    for y in range(h):
        for x in range(w):
            if src[x, y][3] == 0:
                for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                    if 0 <= nx < w and 0 <= ny < h and src[nx, ny][3] > 200:
                        dst[x, y] = outline_color
                        break
    return out


def draw_crown(draw: ImageDraw.ImageDraw, cx: int, y: int) -> None:
    draw.rectangle([cx - 4, y + 3, cx + 4, y + 5], fill=BRASS_DARK)
    draw.rectangle([cx - 4, y + 2, cx + 4, y + 3], fill=GOLD)
    for px in (cx - 4, cx, cx + 4):
        draw.rectangle([px, y, px, y + 2], fill=GOLD)
        draw.point((px, y), fill=CREAM)
    draw.point((cx, y + 3), fill=CRIMSON_HI)


def draw_star(draw: ImageDraw.ImageDraw, cx: int, cy: int, color=GOLD) -> None:
    draw.point((cx, cy), fill=CREAM)
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        draw.point((cx + dx, cy + dy), fill=color)


def build_biome_tiles() -> None:
    base_grass = Image.open(ASSETS / "grass.png").convert("RGBA")
    base_soil = Image.open(ASSETS / "soil.png").convert("RGBA")

    # Biome 2 — Overgrown Canopy
    canopy_grass = base_grass.copy()
    canopy_soil = base_soil.copy()
    for tile, is_top in ((canopy_grass, True), (canopy_soil, False)):
        px = tile.load()
        for y in range(32):
            for x in range(32):
                r, g, b, a = px[x, y]
                if g > r + 15:
                    px[x, y] = (max(12, r - 10), min(255, g + 16), min(255, b + 24), a)
                else:
                    px[x, y] = (max(14, int(r * 0.72)), min(255, int(g * 1.15) + 12), min(255, int(b * 0.95) + 8), a)
        d = ImageDraw.Draw(tile)
        if is_top:
            for mx in (3, 11, 19, 27):
                d.rectangle([mx, 6, mx + 2, 10 + (mx % 3)], fill=EMERALD_DARK)
                d.rectangle([mx, 5, mx + 1, 8 + (mx % 2)], fill=EMERALD)
                d.point((mx, 5), fill=MINT)
            d.point((7, 2), fill=GOLD)
            d.point((23, 3), fill=GOLD)
        else:
            d.line([(5, 4), (7, 14), (6, 24)], fill=EMERALD_DARK)
            d.point((7, 14), fill=EMERALD)
    canopy_grass.save(ASSETS / "grass-canopy.png")
    canopy_soil.save(ASSETS / "soil-canopy.png")

    # Biome 3 — Sunset Terrace
    terrace_grass = base_grass.copy()
    terrace_soil = base_soil.copy()
    for tile, is_top in ((terrace_grass, True), (terrace_soil, False)):
        px = tile.load()
        for y in range(32):
            for x in range(32):
                r, g, b, a = px[x, y]
                if g > r + 15:
                    px[x, y] = (min(255, int(g * 1.25) + 32), min(255, int(g * 0.88) + 12), max(28, int(b * 0.65)), a)
                else:
                    lum = (r + g + b) / 3.0
                    px[x, y] = (min(255, int(lum * 1.45) + 26), min(255, int(lum * 0.88) + 10), max(24, int(lum * 0.72) + 8), a)
        if is_top:
            d = ImageDraw.Draw(tile)
            for px_i in (5, 16, 26):
                d.point((px_i, 2), fill=CORAL)
                d.point((px_i + 1, 3), fill=GOLD)
    terrace_grass.save(ASSETS / "grass-terrace.png")
    terrace_soil.save(ASSETS / "soil-terrace.png")

    # Biome 4 — Volcanic Dragon Lair
    volc_grass = base_grass.copy()
    volc_soil = base_soil.copy()
    for tile, is_top in ((volc_grass, True), (volc_soil, False)):
        px = tile.load()
        for y in range(32):
            for x in range(32):
                r, g, b, a = px[x, y]
                if g > r + 15:
                    if y <= 2:
                        px[x, y] = (min(255, g + 85), min(255, int(g * 0.65) + 24), 38, a)
                    else:
                        px[x, y] = (min(255, int(g * 0.85) + 30), max(22, int(g * 0.30)), 36, a)
                else:
                    lum = (r + g + b) / 3.0
                    px[x, y] = (max(22, int(lum * 0.82) + 10), max(16, int(lum * 0.56) + 4), max(24, int(lum * 0.72) + 8), a)
        d = ImageDraw.Draw(tile)
        if is_top:
            for gx in (4, 13, 22, 29):
                d.point((gx, 1), fill=FIRE_YELLOW)
                d.point((gx + 1, 2), fill=FIRE_ORANGE)
            d.line([(9, 7), (12, 13), (10, 19)], fill=FIRE_RED)
            d.point((11, 12), fill=FIRE_ORANGE)
        else:
            d.line([(6, 5), (14, 14), (21, 19), (26, 28)], fill=FIRE_RED)
            d.line([(13, 13), (18, 17)], fill=FIRE_ORANGE)
            d.point((15, 15), fill=FIRE_YELLOW)
    volc_grass.save(ASSETS / "grass-volcanic.png")
    volc_soil.save(ASSETS / "soil-volcanic.png")

    # Hanging Vines
    vines = Image.new("RGBA", (32, 48))
    vd = ImageDraw.Draw(vines)
    for vx, length in ((5, 38), (15, 45), (25, 30)):
        for y in range(length):
            sway = int(round(math.sin(y / 6.0 + vx) * 1.4))
            vd.point((vx + sway, y), fill=EMERALD_DEEP)
            vd.point((vx + sway + 1, y), fill=EMERALD_DARK)
            if y % 6 == 2:
                side = 2 if (y // 6) % 2 == 0 else -2
                vd.rectangle([vx + sway + side, y, vx + sway + side + 2, y + 2], fill=EMERALD)
                vd.point((vx + sway + side, y), fill=MINT)
            if y == length - 2 and vx == 15:
                vd.rectangle([vx + sway - 1, y, vx + sway + 1, y + 2], fill=GOLD)
    vines.save(ASSETS / "vines.png")

    # 4-frame Animated Bubbling Lava
    lava_atlas = Image.new("RGBA", (32 * 4, 32))
    for f in range(4):
        tile = Image.new("RGBA", (32, 32))
        ld = ImageDraw.Draw(tile)
        ld.rectangle([0, 6, 31, 31], fill=FIRE_RED)
        ld.rectangle([0, 14, 31, 31], fill=CRIMSON_DARK)
        for x in range(32):
            wave = int(round(math.sin((x / 32.0) * 2.0 * math.pi + f * math.pi / 2.0) * 2.2))
            top_y = 5 + wave
            ld.line([(x, top_y), (x, top_y + 3)], fill=FIRE_YELLOW)
            ld.line([(x, top_y + 3), (x, top_y + 7)], fill=FIRE_ORANGE)
            if (x + f * 4) % 8 < 3:
                ld.point((x, top_y), fill=CREAM)
        bx = (6 + f * 8) % 28 + 2
        by = 18 - f * 2
        ld.ellipse([bx - 3, by - 2, bx + 3, by + 2], fill=FIRE_ORANGE)
        ld.ellipse([bx - 2, by - 1, bx + 1, by + 1], fill=FIRE_YELLOW)
        ld.point((bx - 1, by - 1), fill=CREAM)
        sx = (20 + f * 6) % 28 + 2
        sy = max(0, 4 - (f % 3) * 2)
        ld.point((sx, sy), fill=FIRE_YELLOW)
        ld.point((sx, sy + 1), fill=FIRE_ORANGE)
        lava_atlas.paste(tile, (f * 32, 0), tile)
    lava_atlas.save(ASSETS / "lava-frames.png")


def build_stag_king() -> None:
    sheet = Image.open(ASSETS / "beetle-frames.png").convert("RGBA")
    atlas = Image.new("RGBA", (56 * 2, 46))
    for idx, src_col in enumerate((3, 2)):
        cell = sheet.crop((src_col * 40, 0, (src_col + 1) * 40, 32))
        recolored = cell.copy()
        px = recolored.load()
        for y in range(recolored.height):
            for x in range(recolored.width):
                r, g, b, a = px[x, y]
                if a < 128:
                    continue
                if g > r + 15 and g > b + 10:
                    px[x, y] = (min(255, int(g * 1.35)), min(255, int(g * 1.05)), max(40, int(b * 0.6)), a)
                elif r > 110 and b > 100 and g < 85:
                    px[x, y] = (min(255, r + 28), max(24, g - 4), max(45, b - 12), a)
        scaled = recolored.resize((50, 40), NEAREST)
        frame = Image.new("RGBA", (56, 46))
        frame.paste(scaled, (3, 6), scaled)
        draw = ImageDraw.Draw(frame)
        if idx == 0:
            draw_crown(draw, 34, 10)
            draw_star(draw, 48, 12, FIRE_ORANGE)
        else:
            draw_crown(draw, 28, 7)
            draw_star(draw, 16, 6, GOLD)
            draw_star(draw, 28, 2, FIRE_YELLOW)
            draw_star(draw, 42, 7, GOLD)
        frame = add_outline(frame)
        atlas.paste(frame, (idx * 56, 0), frame)
    atlas.save(ASSETS / "boss-stag-frames.png")


def build_solar_valkyrie() -> None:
    sheet = Image.open(ASSETS / "hawk-frames.png").convert("RGBA")
    atlas = Image.new("RGBA", (60 * 2, 50))
    for idx, src_col in enumerate((2, 3)):
        cell = sheet.crop((src_col * 44, 0, (src_col + 1) * 44, 38))
        recolored = cell.copy()
        px = recolored.load()
        for y in range(recolored.height):
            for x in range(recolored.width):
                r, g, b, a = px[x, y]
                if a < 128:
                    continue
                if g > r + 12 and g > b + 8:
                    if y < 14 or x < 14:
                        px[x, y] = (min(255, int(g * 1.45)), min(255, int(g * 1.15)), max(50, int(b * 0.65)), a)
                    else:
                        px[x, y] = (min(255, r + 20), min(255, g + 16), b, a)
        scaled = recolored.resize((54, 46), NEAREST)
        frame = Image.new("RGBA", (60, 50))
        frame.paste(scaled, (3, 4), scaled)
        draw = ImageDraw.Draw(frame)
        if idx == 0:
            draw_crown(draw, 36, 13)
            draw_star(draw, 12, 10, GOLD)
            draw_star(draw, 50, 12, FIRE_YELLOW)
        else:
            draw_crown(draw, 42, 17)
            draw_star(draw, 10, 16, FIRE_ORANGE)
            draw_star(draw, 18, 32, GOLD)
        frame = add_outline(frame)
        atlas.paste(frame, (idx * 60, 0), frame)
    atlas.save(ASSETS / "boss-valkyrie-frames.png")


def build_ember_dragon() -> None:
    """High-detail 5-tone 32-bit Emberroot Fire Dragon (4 frames x 68x56, facing LEFT) with glowing magma chest veins & wing talons."""
    w, h = 68, 56
    atlas = Image.new("RGBA", (w * 4, h))

    for idx in range(4):
        canvas = Image.new("RGBA", (w, h))
        d = ImageDraw.Draw(canvas)
        body_y = 24 + (2 if idx == 1 else (4 if idx == 3 else 0))

        # 1. Back wing with brass talons & emerald veining
        if idx == 0 or idx == 2:
            d.polygon([(34, body_y), (44, 5), (57, 3), (59, 17), (48, 23)], fill=EMERALD_DEEP)
            d.polygon([(37, body_y - 2), (45, 8), (55, 6), (54, 16), (45, 20)], fill=EMERALD_DARK)
            d.polygon([(40, body_y - 4), (46, 10), (53, 9), (51, 15)], fill=EMERALD)
            d.line([(45, 8), (52, 16)], fill=MINT)
            d.line([(35, body_y), (44, 5), (57, 3)], fill=BRASS_DARK, width=3)
            d.line([(35, body_y - 1), (44, 5), (56, 3)], fill=GOLD, width=1)
            d.point((44, 3), fill=CREAM)
            d.point((57, 2), fill=CREAM)
        elif idx == 1:
            d.polygon([(34, body_y), (48, 17), (63, 26), (54, 39), (40, 33)], fill=EMERALD_DEEP)
            d.polygon([(38, body_y + 2), (49, 20), (59, 27), (52, 35)], fill=EMERALD_DARK)
            d.polygon([(41, body_y + 3), (50, 22), (55, 28), (50, 32)], fill=EMERALD)
            d.line([(35, body_y), (48, 17), (63, 26)], fill=GOLD, width=2)
        else:
            d.polygon([(34, body_y), (48, 22), (58, 36), (44, 42)], fill=EMERALD_DEEP)
            d.polygon([(38, body_y + 2), (48, 25), (54, 34), (44, 38)], fill=EMERALD_DARK)
            d.line([(35, body_y), (48, 22), (58, 36)], fill=BRASS_DARK, width=2)

        # 2. Armored tail with spear tip
        d.polygon([(44, body_y + 9), (56, body_y + 13), (63, body_y + 7), (60, body_y + 19), (46, body_y + 17)], fill=CRIMSON_DEEP)
        d.line([(46, body_y + 12), (58, body_y + 13)], fill=CRIMSON, width=3)
        d.line([(47, body_y + 11), (57, body_y + 11)], fill=CRIMSON_HI, width=1)
        d.polygon([(60, body_y + 8), (66, body_y + 3), (64, body_y + 12)], fill=BRASS)
        d.polygon([(61, body_y + 7), (66, body_y + 3), (63, body_y + 9)], fill=GOLD)
        d.point((65, 4 + body_y), fill=CREAM)

        # 3. Torso + scale dithering + glowing fiery chest furnace!
        d.ellipse([25, body_y - 3, 51, body_y + 19], fill=CRIMSON_DEEP)
        d.ellipse([26, body_y - 2, 49, body_y + 16], fill=CRIMSON_DARK)
        d.ellipse([28, body_y - 2, 47, body_y + 11], fill=CRIMSON)
        d.arc([28, body_y - 2, 47, body_y + 10], 200, 340, fill=CRIMSON_HI)
        for sx, sy in ((30, body_y + 2), (34, body_y + 4), (38, body_y + 2), (42, body_y + 5), (33, body_y + 8)):
            d.point((sx, sy), fill=CRIMSON_HI)
            d.point((sx + 1, sy + 1), fill=CRIMSON_DEEP)

        d.ellipse([27, body_y + 7, 44, body_y + 18], fill=BRASS_DEEP)
        d.ellipse([28, body_y + 6, 43, body_y + 16], fill=BRASS)
        for bx in (30, 34, 38):
            d.line([(bx, body_y + 7), (bx + 2, body_y + 15)], fill=FIRE_ORANGE if idx == 2 else BRASS_DEEP)
            d.line([(bx + 1, body_y + 8), (bx + 2, body_y + 13)], fill=FIRE_YELLOW if idx == 2 else GOLD)
        for sx, sy in ((32, body_y - 3), (38, body_y - 4), (44, body_y - 2)):
            d.polygon([(sx, sy + 3), (sx + 2, sy - 3), (sx + 4, sy + 3)], fill=BRASS)
            d.line([(sx + 2, sy - 3), (sx + 2, sy + 1)], fill=GOLD)
            d.point((sx + 2, sy - 3), fill=CREAM)

        # 4. Claws
        for lx in (29, 40):
            d.rectangle([lx, body_y + 15, lx + 5, body_y + 22], fill=CRIMSON_DEEP)
            d.rectangle([lx + 1, body_y + 15, lx + 4, body_y + 20], fill=CRIMSON_DARK)
            d.line([(lx - 2, body_y + 22), (lx + 5, body_y + 22)], fill=GOLD)
            d.point((lx - 2, body_y + 22), fill=CREAM)

        # 5. Fierce Dragon Head
        head_y = body_y - 8 + (5 if idx == 3 else 0)
        d.polygon([(19, head_y + 6), (32, body_y), (32, body_y + 11), (19, head_y + 14)], fill=CRIMSON_DARK)
        d.polygon([(20, head_y + 5), (31, body_y), (31, body_y + 6), (20, head_y + 10)], fill=CRIMSON)
        d.polygon([(7, head_y + 4), (24, head_y - 1), (29, head_y + 10), (13, head_y + 12)], fill=CRIMSON_DARK)
        d.polygon([(8, head_y + 4), (23, head_y), (27, head_y + 8), (12, head_y + 9)], fill=CRIMSON)
        d.polygon([(9, head_y + 4), (22, head_y + 1), (24, head_y + 4), (11, head_y + 6)], fill=CRIMSON_HI)
        d.line([(10, head_y + 3), (20, head_y + 1)], fill=CRIMSON_RIM)
        d.point((10, head_y + 6), fill=FIRE_ORANGE)

        d.polygon([(20, head_y + 1), (29, head_y - 9), (27, head_y - 2), (23, head_y + 3)], fill=BRASS)
        d.line([(21, head_y), (29, head_y - 9)], fill=GOLD)
        d.point((29, head_y - 9), fill=CREAM)
        d.polygon([(23, head_y + 2), (33, head_y - 6), (30, head_y), (25, head_y + 4)], fill=BRASS_DARK)
        d.line([(24, head_y + 1), (32, head_y - 5)], fill=BRASS)

        if idx == 2:
            d.polygon([(7, head_y + 13), (22, head_y + 11), (22, head_y + 17), (9, head_y + 18)], fill=CRIMSON_DEEP)
            d.polygon([(4, head_y + 7), (18, head_y + 8), (18, head_y + 13), (5, head_y + 14)], fill=FIRE_RED)
            d.ellipse([2, head_y + 6, 15, head_y + 15], fill=FIRE_ORANGE)
            d.ellipse([4, head_y + 7, 12, head_y + 13], fill=FIRE_YELLOW)
            d.ellipse([5, head_y + 8, 9, head_y + 12], fill=CREAM)
            d.point((10, head_y + 11), fill=CREAM)
            d.point((14, head_y + 11), fill=CREAM)
        elif idx == 3:
            d.polygon([(10, head_y + 11), (21, head_y + 10), (20, head_y + 15), (11, head_y + 15)], fill=PLUM_DEEP)
            draw_star(d, 9, head_y - 4, GOLD)
            draw_star(d, 20, head_y - 7, FIRE_YELLOW)
            draw_star(d, 29, head_y - 2, GOLD)
        else:
            d.polygon([(10, head_y + 10), (23, head_y + 9), (22, head_y + 14), (12, head_y + 14)], fill=CRIMSON_DEEP)
            d.point((12, head_y + 10), fill=CREAM)
            d.point((16, head_y + 10), fill=CREAM)

        eye_color = FIRE_YELLOW if idx != 3 else CORAL
        d.line([(14, head_y + 3), (20, head_y + 4)], fill=INK)
        d.rectangle([15, head_y + 4, 19, head_y + 7], fill=INK)
        d.rectangle([16, head_y + 4, 18, head_y + 6], fill=eye_color)
        d.point((16, head_y + 4), fill=CREAM)

        # 6. Front wing
        if idx == 0 or idx == 2:
            d.polygon([(36, body_y + 3), (48, 9), (62, 10), (56, 23), (43, 25)], fill=CRIMSON_DEEP)
            d.polygon([(39, body_y + 3), (49, 12), (58, 13), (53, 21)], fill=EMERALD_DARK)
            d.polygon([(41, body_y + 4), (49, 14), (55, 14), (51, 19)], fill=EMERALD)
            d.line([(49, 12), (52, 20)], fill=MINT)
            d.line([(36, body_y + 3), (48, 9), (62, 10)], fill=GOLD, width=2)
        elif idx == 1:
            d.polygon([(36, body_y + 3), (48, 26), (59, 43), (44, 43), (38, 30)], fill=CRIMSON_DEEP)
            d.polygon([(39, body_y + 5), (48, 28), (55, 39), (45, 39)], fill=EMERALD_DARK)
            d.polygon([(41, body_y + 7), (48, 29), (52, 36), (46, 36)], fill=EMERALD)
            d.line([(36, body_y + 3), (48, 26), (59, 43)], fill=GOLD, width=2)

        canvas = add_outline(canvas)
        atlas.paste(canvas, (idx * w, 0), canvas)
    atlas.save(ASSETS / "dragon-frames.png")


def build_princess_and_cage() -> None:
    """Glamorous, shapely JRPG Botanical Princess Flora (3 frames x 36x48):
    Long cascading golden waves, winged emerald eyes, off-shoulder emerald-silk & brass
    corset gown, sculpted waist, elegant high-slit skirt with golden heels, blowing a kiss!"""
    w, h = 36, 48
    atlas = Image.new("RGBA", (w * 3, h))
    for idx in range(3):
        c = Image.new("RGBA", (w, h))
        d = ImageDraw.Draw(c)
        bob = -1 if idx == 2 else 0
        cx = 18

        # 1. Lush long cascading golden waves behind shoulders & waist!
        d.ellipse([cx - 10, 8 + bob, cx + 10, 29 + bob], fill=HAIR_DEEP)
        d.polygon([(cx - 9, 14 + bob), (cx + 9, 14 + bob), (cx + 11, 31 + bob), (cx - 11, 31 + bob)], fill=HAIR_DARK)
        d.polygon([(cx - 8, 12 + bob), (cx + 8, 12 + bob), (cx + 9, 28 + bob), (cx - 9, 28 + bob)], fill=HAIR)
        d.line([(cx - 7, 15 + bob), (cx - 8, 27 + bob)], fill=HAIR_HI)
        d.line([(cx + 7, 15 + bob), (cx + 8, 27 + bob)], fill=HAIR_HI)

        # 2. Sleek shapely legs & golden heeled sandals (peeking through elegant high-slit gown!)
        # Left leg (partially draped) & right leg (gracefully stepped forward through slit)
        d.rectangle([cx - 4, 33 + bob, cx - 1, 44], fill=SKIN_SHADE)
        d.polygon([(cx + 1, 31 + bob), (cx + 5, 31 + bob), (cx + 6, 44), (cx + 2, 44)], fill=SKIN)
        d.line([(cx + 3, 32 + bob), (cx + 4, 43)], fill=SKIN_HI)
        # Golden strapped heels
        d.rectangle([cx - 5, 44, cx - 1, 46], fill=GOLD)
        d.rectangle([cx + 2, 44, cx + 7, 46], fill=GOLD)
        d.line([(cx + 2, 42), (cx + 5, 42)], fill=BRASS)

        # 3. Flowing emerald-silk high-slit skirt (draping dramatically left & behind right leg)
        d.polygon([(cx - 5, 28 + bob), (cx + 5, 28 + bob), (cx + 9, 43), (cx + 5, 44),
                   (cx + 3, 32 + bob), (cx + 1, 44), (cx - 9, 44)], fill=EMERALD_DEEP)
        d.polygon([(cx - 4, 28 + bob), (cx + 4, 28 + bob), (cx + 7, 42), (cx + 5, 42),
                   (cx + 2, 31 + bob), (cx, 43), (cx - 7, 43)], fill=EMERALD_DARK)
        d.polygon([(cx - 4, 29 + bob), (cx, 29 + bob), (cx - 1, 42), (cx - 6, 42)], fill=EMERALD)
        # Shimmering gold trim along the slit & hem!
        d.line([(cx - 8, 43), (cx, 43)], fill=GOLD)
        d.line([(cx + 1, 43), (cx + 2, 31 + bob), (cx + 6, 42)], fill=GOLD)
        d.line([(cx - 3, 30 + bob), (cx - 4, 41)], fill=MINT)

        # 4. Bare graceful neck, collarbones & off-shoulder sweetheart corset bodice!
        d.rectangle([cx - 2, 18 + bob, cx + 2, 22 + bob], fill=SKIN_SHADE)
        d.rectangle([cx - 1, 18 + bob, cx + 1, 21 + bob], fill=SKIN)
        # Bare shoulders & decollete
        d.ellipse([cx - 6, 20 + bob, cx + 6, 25 + bob], fill=SKIN)
        d.line([(cx - 4, 21 + bob), (cx + 4, 21 + bob)], fill=SKIN_HI)
        # Sculpted emerald-gold sweetheart corset (hourglass waist taper!)
        d.polygon([(cx - 5, 22 + bob), (cx, 23 + bob), (cx + 5, 22 + bob),
                   (cx + 4, 26 + bob), (cx + 3, 29 + bob), (cx - 3, 29 + bob), (cx - 4, 26 + bob)],
                  fill=EMERALD_DARK)
        d.polygon([(cx - 4, 23 + bob), (cx, 24 + bob), (cx + 4, 23 + bob),
                   (cx + 3, 28 + bob), (cx - 3, 28 + bob)], fill=EMERALD)
        # Gold corset trim, waist belt & ruby-emerald centerpiece brooch
        d.line([(cx - 5, 22 + bob), (cx, 23 + bob), (cx + 5, 22 + bob)], fill=GOLD)
        d.rectangle([cx - 3, 27 + bob, cx + 3, 29 + bob], fill=BRASS)
        d.line([(cx - 3, 28 + bob), (cx + 3, 28 + bob)], fill=GOLD)
        d.point((cx, 24 + bob), fill=MINT)
        d.point((cx, 28 + bob), fill=CORAL)

        # 5. Graceful arms with golden armlets (posing differently per frame!)
        if idx == 0:
            # Trapped: hands gently clasped at waist looking pleadingly
            d.line([(cx - 6, 22 + bob), (cx - 7, 27 + bob), (cx - 3, 28 + bob)], fill=SKIN, width=2)
            d.line([(cx + 6, 22 + bob), (cx + 7, 27 + bob), (cx + 3, 28 + bob)], fill=SKIN, width=2)
            d.point((cx - 6, 24 + bob), fill=GOLD)
            d.point((cx + 6, 24 + bob), fill=GOLD)
        elif idx == 1:
            # Rescued Pose A: confident hand on hip + graceful wave!
            d.line([(cx - 6, 22 + bob), (cx - 10, 17 + bob), (cx - 11, 13 + bob)], fill=SKIN, width=2)
            d.line([(cx + 6, 22 + bob), (cx + 9, 26 + bob), (cx + 5, 29 + bob)], fill=SKIN, width=2)
            d.point((cx - 8, 19 + bob), fill=GOLD)
            d.point((cx + 8, 25 + bob), fill=GOLD)
        else:
            # Rescued Pose B: playful wink blowing a kiss with twin floating hearts!
            d.line([(cx - 6, 22 + bob), (cx - 9, 18 + bob), (cx - 5, 16 + bob)], fill=SKIN, width=2)
            d.line([(cx + 6, 22 + bob), (cx + 9, 27 + bob), (cx + 5, 30 + bob)], fill=SKIN, width=2)
            d.point((cx - 8, 20 + bob), fill=GOLD)
            d.point((cx + 8, 25 + bob), fill=GOLD)

        # 6. Expressive anime-style face with winged emerald eyes & rosy lips!
        d.ellipse([cx - 5, 9 + bob, cx + 5, 19 + bob], fill=SKIN_SHADE)
        d.ellipse([cx - 5, 9 + bob, cx + 4, 18 + bob], fill=SKIN)
        d.point((cx - 1, 11 + bob), fill=SKIN_HI)
        # Sweeping golden bangs & side locks framing face
        d.polygon([(cx - 6, 8 + bob), (cx + 6, 8 + bob), (cx + 6, 13 + bob),
                   (cx + 2, 10 + bob), (cx - 2, 11 + bob), (cx - 6, 13 + bob)], fill=HAIR_HI)
        d.line([(cx - 5, 11 + bob), (cx - 6, 18 + bob)], fill=HAIR)
        d.line([(cx + 5, 11 + bob), (cx + 6, 18 + bob)], fill=HAIR)

        # Winged lashes + emerald jewel eyes (playful wink on Frame 2!)
        d.line([(cx - 4, 13 + bob), (cx - 2, 13 + bob)], fill=INK)
        d.rectangle([cx - 4, 14 + bob, cx - 2, 16 + bob], fill=INK)
        d.point((cx - 3, 14 + bob), fill=MINT)
        d.point((cx - 3, 15 + bob), fill=EMERALD)
        if idx == 2:
            # Playful wink!
            d.line([(cx + 1, 15 + bob), (cx + 4, 14 + bob)], fill=INK)
        else:
            d.line([(cx + 2, 13 + bob), (cx + 4, 13 + bob)], fill=INK)
            d.rectangle([cx + 2, 14 + bob, cx + 4, 16 + bob], fill=INK)
            d.point((cx + 2, 14 + bob), fill=MINT)
            d.point((cx + 2, 15 + bob), fill=EMERALD)

        # Rosy blush & coral lips
        d.point((cx - 4, 16 + bob), fill=CORAL)
        d.point((cx + 4, 16 + bob), fill=CORAL)
        if idx == 0:
            d.point((cx, 17 + bob), fill=LIP_ROSE)
        else:
            d.line([(cx - 1, 17 + bob), (cx + 1, 17 + bob)], fill=LIP_ROSE)

        # Ornate Floral Golden Tiara Crown
        draw_crown(d, cx, 3 + bob)
        d.point((cx - 5, 6 + bob), fill=CORAL)
        d.point((cx + 5, 6 + bob), fill=MINT)

        # Twin floating coral-gold hearts on Frame 2!
        if idx == 2:
            for hx, hy in ((cx - 12, 9), (cx + 11, 5)):
                d.rectangle([hx - 2, hy, hx + 2, hy + 2], fill=CORAL)
                d.point((hx - 1, hy - 1), fill=CORAL)
                d.point((hx + 1, hy - 1), fill=CORAL)
                d.point((hx, hy + 3), fill=CORAL)
                d.point((hx - 1, hy), fill=CREAM)

        c = add_outline(c)
        atlas.paste(c, (idx * w, 0), c)
    atlas.save(ASSETS / "princess-frames.png")

    # Taller Ornate Art Nouveau Crystal-Vine Cage (48x58) framing the glamorous princess!
    cage = Image.new("RGBA", (48, 58))
    cd = ImageDraw.Draw(cage)
    cd.rounded_rectangle([4, 8, 43, 54], radius=16, fill=(132, 232, 200, 40), outline=BRASS_DARK, width=3)
    cd.rounded_rectangle([5, 9, 42, 53], radius=15, outline=GOLD, width=1)
    for bx in (13, 24, 35):
        cd.line([(bx, 10), (bx, 53)], fill=BRASS_DARK, width=2)
        cd.line([(bx - 1, 11), (bx - 1, 52)], fill=GOLD, width=1)
    cd.rectangle([2, 52, 45, 56], fill=BRASS_DEEP, outline=INK)
    cd.line([(4, 53), (43, 53)], fill=GOLD)
    cd.ellipse([20, 1, 28, 9], fill=GOLD, outline=INK)
    cd.point((23, 3), fill=CREAM)
    cd.line([(5, 22), (17, 28), (31, 21), (43, 29)], fill=EMERALD, width=2)
    cd.line([(5, 40), (19, 36), (33, 42), (43, 38)], fill=EMERALD_DARK, width=2)
    for lx, ly in ((10, 24), (26, 22), (38, 27), (15, 37), (30, 41)):
        cd.rectangle([lx, ly, lx + 2, ly + 2], fill=MINT)
    cage.save(ASSETS / "cage.png")


def build_elder_keeper() -> None:
    c = Image.new("RGBA", (36, 38))
    d = ImageDraw.Draw(c)
    d.rectangle([10, 32, 15, 36], fill=PLUM_DEEP)
    d.rectangle([19, 32, 24, 36], fill=PLUM_DEEP)
    d.rounded_rectangle([8, 20, 26, 33], radius=4, fill=TEAL_DARK)
    d.rounded_rectangle([10, 21, 24, 31], radius=3, fill=TEAL)
    d.line([(12, 21), (12, 30)], fill=TEAL_HI)
    d.line([(17, 21), (17, 32)], fill=GOLD, width=2)
    d.rectangle([8, 19, 26, 22], fill=BRASS)
    d.rectangle([6, 21, 11, 26], fill=GOLD)
    d.rounded_rectangle([8, 7, 26, 20], radius=3, fill=BRASS)
    d.rounded_rectangle([9, 8, 25, 19], radius=2, fill=CREAM)
    d.rectangle([11, 10, 23, 17], fill=INK)
    d.rectangle([13, 12, 15, 15], fill=MINT)
    d.rectangle([19, 12, 21, 15], fill=MINT)
    d.ellipse([18, 11, 22, 16], outline=GOLD)
    d.ellipse([7, 3, 27, 9], fill=EMERALD_DEEP)
    d.ellipse([9, 2, 25, 7], fill=EMERALD)
    d.line([(17, 2), (20, 0)], fill=MINT, width=2)
    d.line([(25, 24), (30, 22)], fill=BRASS, width=2)
    d.rectangle([28, 23, 33, 29], fill=GOLD)
    d.rectangle([29, 24, 32, 28], fill=CREAM)
    c = add_outline(c)
    c.save(ASSETS / "elder.png")


def build_fireball_frames() -> None:
    w, h = 26, 18
    atlas = Image.new("RGBA", (w * 2, h))
    for idx in range(2):
        c = Image.new("RGBA", (w, h))
        d = ImageDraw.Draw(c)
        ty = 0 if idx == 0 else 1
        d.polygon([(10, 3), (24, 5 + ty), (18, 9), (25, 13 - ty), (10, 15)], fill=FIRE_RED)
        d.polygon([(9, 4), (21, 7 + ty), (16, 9), (20, 12 - ty), (9, 14)], fill=FIRE_ORANGE)
        d.ellipse([2, 3, 15, 15], fill=FIRE_ORANGE)
        d.ellipse([3, 4, 13, 14], fill=FIRE_YELLOW)
        d.ellipse([4, 6, 10, 12], fill=CREAM)
        d.point((22, 3 if idx == 0 else 15), fill=FIRE_YELLOW)
        d.point((19, 15 if idx == 0 else 2), fill=CREAM)
        c = add_outline(c)
        atlas.paste(c, (idx * w, 0), c)
    atlas.save(ASSETS / "fireball-frames.png")


def build_world_and_ui_ornaments() -> None:
    """Forge cohesive pixel-art Botanical Signpost, Alert '!' Emblem, and Art Nouveau HUD Corner Filigree."""
    # 1. Botanical Brass & Timber Signpost (14x30)
    post = Image.new("RGBA", (14, 30))
    pd = ImageDraw.Draw(post)
    pd.rectangle([5, 6, 8, 28], fill=WOOD_DARK)
    pd.rectangle([6, 6, 7, 27], fill=WOOD)
    pd.line([(6, 6), (6, 26)], fill=WOOD_HI)
    # Brass finial top + base bracket
    pd.rectangle([4, 2, 9, 6], fill=BRASS)
    pd.point((6, 1), fill=GOLD)
    pd.point((7, 1), fill=CREAM)
    pd.rectangle([3, 26, 10, 28], fill=BRASS_DARK)
    pd.line([(4, 26), (9, 26)], fill=GOLD)
    # Small curling vine sprout on post
    pd.line([(4, 18), (2, 16), (4, 14)], fill=EMERALD)
    pd.point((2, 15), fill=MINT)
    pd.line([(9, 21), (11, 19)], fill=EMERALD_DARK)
    pd.point((11, 18), fill=EMERALD)
    post = add_outline(post)
    post.save(ASSETS / "sign-post.png")

    # 2. Pixel-Art Alert '!' Diamond Emblem (18x20)
    alert = Image.new("RGBA", (18, 20))
    ad = ImageDraw.Draw(alert)
    ad.polygon([(9, 1), (16, 10), (9, 18), (2, 10)], fill=BRASS_DARK)
    ad.polygon([(9, 2), (15, 10), (9, 17), (3, 10)], fill=FIRE_RED)
    ad.polygon([(9, 4), (13, 10), (9, 15), (5, 10)], fill=FIRE_ORANGE)
    # Crisp pixel '!'
    ad.rectangle([8, 5, 10, 11], fill=CREAM)
    ad.rectangle([8, 13, 10, 14], fill=CREAM)
    ad.point((9, 2), fill=GOLD)
    alert = add_outline(alert)
    alert.save(ASSETS / "alert-icon.png")

    # 3. Art Nouveau Brass & Emerald Leaf Corner Filigree (14x14, top-left orientation — mirror for all 4 corners!)
    corner = Image.new("RGBA", (14, 14))
    cd = ImageDraw.Draw(corner)
    cd.line([(1, 5), (5, 1), (12, 1)], fill=BRASS_DARK, width=2)
    cd.line([(1, 12), (1, 5)], fill=BRASS_DARK, width=2)
    cd.line([(2, 5), (5, 2), (12, 2)], fill=GOLD)
    cd.line([(2, 11), (2, 5)], fill=GOLD)
    # Tiny glowing emerald corner bud
    cd.rectangle([3, 3, 5, 5], fill=EMERALD)
    cd.point((4, 4), fill=MINT)
    cd.point((5, 2), fill=CREAM)
    corner.save(ASSETS / "ui-corner.png")


def main() -> None:
    ASSETS.mkdir(parents=True, exist_ok=True)
    build_biome_tiles()
    build_stag_king()
    build_solar_valkyrie()
    build_ember_dragon()
    build_princess_and_cage()
    build_elder_keeper()
    build_fireball_frames()
    build_world_and_ui_ornaments()
    print("Built all final-polish assets (glamorous Princess Flora, refined Dragon, 4 biomes, ornaments, signposts)!")


if __name__ == "__main__":
    main()
