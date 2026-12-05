"""Crop and clean original ImageGen sheets into the runtime PNG resources."""

from collections import deque
from pathlib import Path
from PIL import Image, ImageOps

ROOT = Path(__file__).resolve().parents[1]
ORIGINALS = ROOT / "art" / "originals"
ASSETS = ROOT / "resources" / "assets"
NEAREST = Image.Resampling.NEAREST


def remove_white_bg(image: Image.Image, remove_cavities: bool = True,
                    cavity_min_pixels: int = 16) -> Image.Image:
    """Key out solid white background via border flood-fill plus optional enclosed cavity removal."""
    rgba = image.convert("RGBA")
    w, h = rgba.size
    px = rgba.load()

    def is_bg_white(r: int, g: int, b: int, a: int, tol: int = 236, sat: int = 18) -> bool:
        if a < 128:
            return True
        return r >= tol and g >= tol and b >= tol and (max(r, g, b) - min(r, g, b)) <= sat

    visited = [[False] * w for _ in range(h)]
    queue: deque[tuple[int, int]] = deque()
    for x in range(w):
        for y in (0, h - 1):
            if not visited[y][x] and is_bg_white(*px[x, y]):
                visited[y][x] = True
                queue.append((x, y))
    for y in range(h):
        for x in (0, w - 1):
            if not visited[y][x] and is_bg_white(*px[x, y]):
                visited[y][x] = True
                queue.append((x, y))

    bg = [[False] * w for _ in range(h)]
    while queue:
        cx, cy = queue.popleft()
        bg[cy][cx] = True
        for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
            if 0 <= nx < w and 0 <= ny < h and not visited[ny][nx]:
                if is_bg_white(*px[nx, ny]):
                    visited[ny][nx] = True
                    queue.append((nx, ny))

    # Optional removal of large enclosed pure-white cavities (e.g. wind ring center, spring coils).
    if remove_cavities:
        cav_seen = [[False] * w for _ in range(h)]
        for y in range(h):
            for x in range(w):
                if bg[y][x] or cav_seen[y][x]:
                    continue
                if is_bg_white(*px[x, y], tol=244, sat=10):
                    comp: list[tuple[int, int]] = []
                    q: deque[tuple[int, int]] = deque([(x, y)])
                    cav_seen[y][x] = True
                    while q:
                        cx, cy = q.popleft()
                        comp.append((cx, cy))
                        for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
                            if 0 <= nx < w and 0 <= ny < h and not bg[ny][nx] and not cav_seen[ny][nx]:
                                if is_bg_white(*px[nx, ny], tol=242, sat=12):
                                    cav_seen[ny][nx] = True
                                    q.append((nx, ny))
                    if len(comp) >= cavity_min_pixels:
                        for cx, cy in comp:
                            bg[cy][cx] = True

    # Strip 1px JPEG pale-gray halo immediately touching transparent background.
    halo: list[tuple[int, int]] = []
    for y in range(h):
        for x in range(w):
            if bg[y][x]:
                continue
            r, g, b, a = px[x, y]
            if r >= 220 and g >= 220 and b >= 220 and (max(r, g, b) - min(r, g, b)) <= 22:
                for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                    if 0 <= nx < w and 0 <= ny < h and bg[ny][nx]:
                        halo.append((x, y))
                        break
    for x, y in halo:
        bg[y][x] = True

    for y in range(h):
        for x in range(w):
            if bg[y][x]:
                px[x, y] = (0, 0, 0, 0)
    return rgba


def cut_sprite(sheet: Image.Image, box: tuple[int, int, int, int], height: int) -> Image.Image:
    cell = sheet.crop(box)
    cell.putalpha(cell.getchannel("A").point(lambda alpha: 255 if alpha >= 222 else 0))
    visible = cell.getbbox()
    if visible is None:
        raise ValueError(f"Empty sprite at {box}")
    sprite = cell.crop(visible)
    width = max(1, round(sprite.width * height / sprite.height))
    return sprite.resize((min(width, 32), height), NEAREST)


def anchored_atlas(source: str, target: str, cell_size: tuple[int, int], columns: int,
                   frames: list[tuple[tuple[int, int, int, int], tuple[int, int]]],
                   scale: float, anchor: tuple[int, int]) -> None:
    sheet = Image.open(ORIGINALS / source).convert("RGBA")
    width, height = cell_size
    atlas = Image.new("RGBA", (width * columns, height * ((len(frames) + columns - 1) // columns)))
    for index, (box, source_anchor) in enumerate(frames):
        cell = sheet.crop(box)
        cell.putalpha(cell.getchannel("A").point(lambda alpha: alpha if alpha >= 150 else 0))
        bounds = cell.getbbox()
        if bounds is None:
            raise ValueError(f"Empty frame {index} in {source}")
        sprite = cell.crop(bounds)
        sprite = sprite.resize((max(1, round(sprite.width * scale)),
                                max(1, round(sprite.height * scale))), NEAREST)
        frame = Image.new("RGBA", cell_size)
        frame.paste(sprite, (anchor[0] + round((box[0] + bounds[0] - source_anchor[0]) * scale),
                             anchor[1] + round((box[1] + bounds[1] - source_anchor[1]) * scale)))
        atlas.paste(frame, (index % columns * width, index // columns * height))
    atlas.save(ASSETS / target)


def fit_cell(cell: Image.Image, target_size: tuple[int, int], align: str = "center",
             scale_override: float | None = None, pad: int = 1) -> Image.Image:
    """Resize cleaned cell sprite into target_size preserving aspect ratio and alignment."""
    bbox = cell.getbbox()
    if bbox is None:
        return Image.new("RGBA", target_size)
    sprite = cell.crop(bbox)
    tw, th = target_size
    if scale_override is not None:
        nw = max(1, round(sprite.width * scale_override))
        nh = max(1, round(sprite.height * scale_override))
    else:
        avail_w = max(1, tw - pad * 2)
        avail_h = max(1, th - pad * 2)
        ratio = min(avail_w / sprite.width, avail_h / sprite.height)
        nw = max(1, round(sprite.width * ratio))
        nh = max(1, round(sprite.height * ratio))
    resized = sprite.resize((nw, nh), NEAREST)
    canvas = Image.new("RGBA", target_size)
    if align == "bottom":
        px = (tw - nw) // 2
        py = th - nh
    elif align == "bottom-left-pole":
        px = 6
        py = th - nh
    else:
        px = (tw - nw) // 2
        py = (th - nh) // 2
    canvas.paste(resized, (px, py), resized)
    return canvas


def make_animation_atlases() -> None:
    anchored_atlas("puff-plant.png", "puff-frames.png", (48, 72), 4, [
        ((0, 0, 285, 627), (151, 576)),
        ((286, 0, 605, 627), (465, 576)),
        ((606, 0, 941, 627), (777, 576)),
        ((942, 0, 1254, 627), (1090, 576)),
        ((0, 627, 275, 1254), (146, 1202)),
        ((276, 627, 613, 1254), (463, 1202)),
        ((614, 627, 937, 1254), (775, 1202)),
        ((938, 627, 1254, 1254), (1090, 1202)),
    ], 0.134, (26, 71))
    anchored_atlas("stomp-impact.png", "stomp-frames.png", (96, 64), 2, [
        ((0, 0, 627, 627), (306, 421)),
        ((627, 0, 1254, 627), (939, 429)),
        ((0, 627, 627, 1254), (309, 1040)),
        ((627, 627, 1254, 1254), (936, 1040)),
    ], 0.147, (48, 49))


def make_motion_vfx_atlases() -> None:
    path = ORIGINALS / "motion-vfx.png"
    if not path.exists():
        return
    sheet = Image.open(path).convert("RGBA")
    cw, ch = sheet.width // 4, sheet.height // 4

    specs = [
        (0, "vfx-jump.png", (44, 28), "bottom", True),
        (1, "vfx-land.png", (56, 26), "bottom", True),
        (2, "vfx-airjump.png", (52, 28), "center", True),
        (3, "vfx-sparkle.png", (36, 36), "center", False),
    ]
    for row, filename, cell_size, align, cavities in specs:
        cells = [
            remove_white_bg(sheet.crop((col * cw, row * ch, (col + 1) * cw, (row + 1) * ch)),
                            remove_cavities=cavities, cavity_min_pixels=24)
            for col in range(4)
        ]
        # Use uniform scale per row based on the widest/tallest frame so puff growth reads naturally.
        bboxes = [c.getbbox() for c in cells]
        max_w = max((b[2] - b[0]) for b in bboxes if b)
        max_h = max((b[3] - b[1]) for b in bboxes if b)
        tw, th = cell_size
        scale = min((tw - 2) / max_w, (th - 2) / max_h)
        atlas = Image.new("RGBA", (tw * 4, th))
        for col, cell in enumerate(cells):
            frame = fit_cell(cell, cell_size, align=align, scale_override=scale)
            atlas.paste(frame, (col * tw, 0), frame)
        atlas.save(ASSETS / filename)


def make_world_anim_atlases() -> None:
    path = ORIGINALS / "world-anims.png"
    if not path.exists():
        return
    sheet = Image.open(path).convert("RGBA")
    cw, ch = sheet.width // 4, sheet.height // 4

    # Row 0: SpringPad 4 frames (bottom-aligned, uniform scale so base width stays constant).
    spring_cells = [
        remove_white_bg(sheet.crop((col * cw, 0, (col + 1) * cw, ch)), remove_cavities=True, cavity_min_pixels=14)
        for col in range(4)
    ]
    max_h = max((c.getbbox()[3] - c.getbbox()[1]) for c in spring_cells if c.getbbox())
    max_w = max((c.getbbox()[2] - c.getbbox()[0]) for c in spring_cells if c.getbbox())
    spring_scale = min(34 / max_w, 30 / max_h)
    spring_atlas = Image.new("RGBA", (36 * 4, 32))
    for col, cell in enumerate(spring_cells):
        frame = fit_cell(cell, (36, 32), align="bottom", scale_override=spring_scale)
        spring_atlas.paste(frame, (col * 36, 0), frame)
    spring_atlas.save(ASSETS / "spring-frames.png")

    # Row 1: Power Core 4-frame spin (uniform scale, centered).
    core_cells = [
        remove_white_bg(sheet.crop((col * cw, ch, (col + 1) * cw, 2 * ch)), remove_cavities=True, cavity_min_pixels=14)
        for col in range(4)
    ]
    c_max_w = max((c.getbbox()[2] - c.getbbox()[0]) for c in core_cells if c.getbbox())
    c_max_h = max((c.getbbox()[3] - c.getbbox()[1]) for c in core_cells if c.getbbox())
    core_scale = min(30 / c_max_w, 34 / c_max_h)
    core_atlas = Image.new("RGBA", (32 * 4, 36))
    for col, cell in enumerate(core_cells):
        frame = fit_cell(cell, (32, 36), align="center", scale_override=core_scale)
        core_atlas.paste(frame, (col * 32, 0), frame)
    core_atlas.save(ASSETS / "core-frames.png")

    # Row 2: Checkpoint Flags (dormant + 3 waving frames, aligned at bottom-left pole base).
    flag_cells = [
        remove_white_bg(sheet.crop((col * cw, 2 * ch, (col + 1) * cw, 3 * ch)), remove_cavities=True, cavity_min_pixels=24)
        for col in range(4)
    ]
    f_max_h = max((c.getbbox()[3] - c.getbbox()[1]) for c in flag_cells if c.getbbox())
    flag_scale = 60 / f_max_h
    flag_atlas = Image.new("RGBA", (48 * 4, 64))
    for col, cell in enumerate(flag_cells):
        bbox = cell.getbbox()
        sprite = cell.crop(bbox)
        nw = max(1, round(sprite.width * flag_scale))
        nh = max(1, round(sprite.height * flag_scale))
        resized = sprite.resize((nw, nh), NEAREST)
        # Find bottom-most pole center X so all 4 flagstaffs align on the exact same pixel column.
        px = resized.load()
        foot_xs = [x for x in range(nw) if any(px[x, y][3] > 0 for y in range(max(0, nh - 4), nh))]
        pole_cx = (min(foot_xs) + max(foot_xs)) // 2 if foot_xs else 8
        frame = Image.new("RGBA", (48, 64))
        paste_x = max(0, min(48 - nw, 10 - pole_cx))
        frame.paste(resized, (paste_x, 64 - nh), resized)
        flag_atlas.paste(frame, (col * 48, 0), frame)
    flag_atlas.save(ASSETS / "flag-frames.png")

    # Row 3: Spores & Gravity Switches.
    row3 = [
        ("spore-green.png", (16, 16), False),
        ("spore-violet.png", (16, 16), False),
        ("switch-off.png", (22, 30), True),
        ("switch-on.png", (22, 30), True),
    ]
    for col, (name, size, cavities) in enumerate(row3):
        cell = remove_white_bg(sheet.crop((col * cw, 3 * ch, (col + 1) * cw, 4 * ch)),
                               remove_cavities=cavities, cavity_min_pixels=20)
        out = fit_cell(cell, size, align="center", pad=0)
        out.save(ASSETS / name)


def make_hazards_and_gui() -> None:
    hazards_path = ORIGINALS / "hazards-tiles.png"
    if hazards_path.exists():
        sheet = Image.open(hazards_path).convert("RGBA")
        qw, qh = sheet.width // 2, sheet.height // 2

        # Top-Left: Thorn bramble strip -> 32x18 crisp tileable strip aligned to bottom.
        thorns = remove_white_bg(sheet.crop((0, 0, qw, qh)), remove_cavities=True, cavity_min_pixels=14)
        tb = thorns.getbbox()
        if tb:
            thorns.crop(tb).resize((32, 16), NEAREST).save(ASSETS / "thorns.png")

        # Top-Right: Intact Crumble Bridge tile -> full 32x32 edge-to-edge block.
        intact = remove_white_bg(sheet.crop((qw, 0, 2 * qw, qh)), remove_cavities=False)
        ib = intact.getbbox()
        if ib:
            intact.crop(ib).resize((32, 32), NEAREST).save(ASSETS / "bridge-intact.png")

        # Bottom-Left: Cracking Crumble Bridge tile -> full 32x32 block (crop to inner square masonry).
        crack = remove_white_bg(sheet.crop((0, qh, qw, 2 * qh)), remove_cavities=False)
        cb = crack.getbbox()
        if cb:
            # Slightly inset bounding box so floating outer dust chips don't shrink the 32x32 block.
            cw_box = cb[2] - cb[0]
            ch_box = cb[3] - cb[1]
            inset_x = round(cw_box * 0.06)
            inset_y = round(ch_box * 0.06)
            crack.crop((cb[0] + inset_x, cb[1] + inset_y, cb[2] - inset_x, cb[3] - inset_y)) \
                 .resize((32, 32), NEAREST).save(ASSETS / "bridge-crack.png")

        # Bottom-Right: Collapse debris fragments -> 36x36 centered.
        debris = remove_white_bg(sheet.crop((qw, qh, 2 * qw, 2 * qh)), remove_cavities=True, cavity_min_pixels=20)
        fit_cell(debris, (36, 36), align="center", pad=1).save(ASSETS / "bridge-debris.png")

    gui_path = ORIGINALS / "gui-elements.png"
    if gui_path.exists():
        sheet = Image.open(gui_path).convert("RGBA")
        qw, qh = sheet.width // 2, sheet.height // 2
        items = [
            (0, 0, "heart-full.png"),
            (1, 0, "heart-empty.png"),
            (0, 1, "core-icon-full.png"),
            (1, 1, "core-icon-empty.png"),
        ]
        for col, row, name in items:
            cell = remove_white_bg(sheet.crop((col * qw, row * qh, (col + 1) * qw, (row + 1) * qh)),
                                   remove_cavities=False)
            fit_cell(cell, (22, 22), align="center", pad=1).save(ASSETS / name)


def main() -> None:
    ASSETS.mkdir(parents=True, exist_ok=True)
    characters = Image.open(ORIGINALS / "characters.png").convert("RGBA")
    atlas = Image.new("RGBA", (128, 128))
    sprite_heights = [32, 32, 32, 32, 32, 32, 30, 31, 32, 22, 22, 23, 23]
    for index, height in enumerate(sprite_heights):
        column, row = index % 4, index // 4
        x0, y0 = column * characters.width // 4, row * characters.height // 4
        x1, y1 = (column + 1) * characters.width // 4, (row + 1) * characters.height // 4
        sprite = cut_sprite(characters, (x0, y0, x1, y1), height)
        atlas.paste(sprite, (column * 32 + (32 - sprite.width) // 2, row * 32 + 32 - height))
    atlas.save(ASSETS / "sprites.png")

    tiles = Image.open(ORIGINALS / "tiles.png").convert("RGBA")
    tiles.crop((109, 102, 519, 493)).resize((32, 32), NEAREST).save(ASSETS / "grass.png")
    tiles.crop((730, 114, 1147, 491)).resize((32, 32), NEAREST).save(ASSETS / "soil.png")
    portal = tiles.crop((60, 580, 575, 1220))
    portal = portal.crop(portal.getchannel("A").point(lambda alpha: alpha if alpha >= 100 else 0).getbbox())
    portal.resize((60, 75), NEAREST).save(ASSETS / "portal.png")

    sky = Image.open(ORIGINALS / "environment.png").convert("RGB")
    sky.crop((0, 180, 1536, 898)).resize((924, 432), Image.Resampling.LANCZOS).save(ASSETS / "sky.png")
    title_art = Image.open(ORIGINALS / "title-key-art.png").convert("RGB")
    ImageOps.fit(title_art, (1280, 720), Image.Resampling.LANCZOS).save(ASSETS / "title.png", optimize=True)

    items = Image.open(ORIGINALS / "items.png").convert("RGBA")
    for index, name in enumerate(("seed", "feather", "shield", "spring")):
        column, row = index % 2, index // 2
        cell = items.crop((column * items.width // 2, row * items.height // 2,
                           (column + 1) * items.width // 2, (row + 1) * items.height // 2))
        cell = cell.crop(cell.getchannel("A").point(lambda alpha: alpha if alpha >= 128 else 0).getbbox())
        if name == "spring":
            output = cell.resize((30, 14), NEAREST)
        else:
            cell.thumbnail((22, 22), NEAREST)
            output = Image.new("RGBA", (24, 24))
            output.paste(cell, ((24 - cell.width) // 2, (24 - cell.height) // 2))
        output.save(ASSETS / f"{name}.png")

    make_animation_atlases()
    make_motion_vfx_atlases()
    make_world_anim_atlases()
    make_hazards_and_gui()
    make_fierce_beasts_atlases()


def make_fierce_beasts_atlases() -> None:
    path = ORIGINALS / "fierce-beasts.png"
    if not path.exists():
        return
    sheet = Image.open(path).convert("RGBA")
    cw, ch = sheet.width // 4, sheet.height // 4

    def slice_row(row: int, cols: int, cell_size: tuple[int, int], align: str,
                  cavities: bool, target: str) -> None:
        cells = [
            remove_white_bg(sheet.crop((col * cw, row * ch, (col + 1) * cw, (row + 1) * ch)),
                            remove_cavities=cavities, cavity_min_pixels=18)
            for col in range(cols)
        ]
        bboxes = [c.getbbox() for c in cells]
        max_w = max((b[2] - b[0]) for b in bboxes if b)
        max_h = max((b[3] - b[1]) for b in bboxes if b)
        tw, th = cell_size
        scale = min((tw - 2) / max_w, (th - 2) / max_h)
        atlas = Image.new("RGBA", (tw * cols, th))
        for col, cell in enumerate(cells):
            frame = fit_cell(cell, cell_size, align=align, scale_override=scale)
            atlas.paste(frame, (col * tw, 0), frame)
        atlas.save(ASSETS / target)

    slice_row(0, 4, (40, 32), "bottom", True, "beetle-frames.png")
    slice_row(1, 4, (38, 34), "bottom", True, "chomper-frames.png")
    slice_row(2, 4, (44, 38), "center", True, "hawk-frames.png")

    # Sentinel: keep Col 2 plasma core glowing, clear enclosed white ring cavity on Col 3.
    sent_cells = [
        remove_white_bg(sheet.crop((col * cw, 3 * ch, (col + 1) * cw, 4 * ch)),
                        remove_cavities=(col == 2), cavity_min_pixels=20)
        for col in range(3)
    ]
    s_boxes = [c.getbbox() for c in sent_cells]
    s_scale = min(36 / max(b[2] - b[0] for b in s_boxes if b),
                  36 / max(b[3] - b[1] for b in s_boxes if b))
    sent_atlas = Image.new("RGBA", (38 * 3, 38))
    for col, cell in enumerate(sent_cells):
        frame = fit_cell(cell, (38, 38), align="center", scale_override=s_scale)
        sent_atlas.paste(frame, (col * 38, 0), frame)
    sent_atlas.save(ASSETS / "sentinel-frames.png")

    bolt = remove_white_bg(sheet.crop((3 * cw, 3 * ch, 4 * cw, 4 * ch)),
                           remove_cavities=False)
    fit_cell(bolt, (32, 14), align="center", pad=0).save(ASSETS / "energy-bolt.png")


if __name__ == "__main__":
    main()
