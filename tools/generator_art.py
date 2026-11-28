import json
import random
from pathlib import Path

from PIL import Image

OUT = Path(".")

M = [(0x0F, 0x11, 0x11), (0x14, 0x16, 0x17), (0x1B, 0x1D, 0x1E), (0x1E, 0x21, 0x22), (0x22, 0x25, 0x26), (0x25, 0x29, 0x2A), (0x27, 0x2B, 0x2C), (0x2C, 0x2F, 0x32), (0x31, 0x34, 0x37), (0x36, 0x3A, 0x3D), (0x3E, 0x43, 0x46), (0x4A, 0x50, 0x54)]


def new(h=16):
    return Image.new("RGBA", (16, h), (0, 0, 0, 255))


def put(im, x, y, c, oy=0):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y + oy), tuple(c) + (255,) if len(c) == 3 else tuple(c))


def metal(im, rng, lo=3, hi=6, oy=0):
    for y in range(16):
        for x in range(16):
            put(im, x, y, M[rng.randint(lo, hi)], oy)


def rect(im, x1, y1, x2, y2, c, oy=0):
    for y in range(y1, y2 + 1):
        for x in range(x1, x2 + 1):
            put(im, x, y, c, oy)


def bevel(im, x1, y1, x2, y2, light, dark, oy=0):
    for x in range(x1, x2 + 1):
        put(im, x, y1, light, oy)
        put(im, x, y2, dark, oy)
    for y in range(y1, y2 + 1):
        put(im, x1, y, light, oy)
        put(im, x2, y, dark, oy)


def rivet(im, x, y, oy=0):
    put(im, x, y, M[10], oy)
    put(im, x + 1, y + 1, M[1], oy)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def save(im, name, frametime=None, interpolate=True):
    im.save(OUT / f"{name}.png")
    meta = OUT / f"{name}.png.mcmeta"
    if frametime:
        meta.write_text(json.dumps({"animation": {"interpolate": interpolate, "frametime": frametime}}, indent=2))
    elif meta.exists():
        meta.unlink()


G = [(0x0A, 0x1A, 0x0C), (0x12, 0x33, 0x14), (0x1C, 0x55, 0x1C), (0x2A, 0x7A, 0x22), (0x3E, 0xA0, 0x2C), (0x6A, 0xC8, 0x3A), (0xA8, 0xEE, 0x6A)]
B = [(0x06, 0x10, 0x1C), (0x0B, 0x1E, 0x36), (0x12, 0x30, 0x58), (0x1A, 0x48, 0x80), (0x28, 0x66, 0xA8), (0x4A, 0x8E, 0xC8), (0x8C, 0xC4, 0xE8)]


def bio_casing():
    rng = random.Random(11)
    im = new()
    metal(im, rng, 3, 6)
    bevel(im, 0, 0, 15, 15, M[8], M[1])
    bevel(im, 1, 4, 14, 13, M[2], M[8])
    for y in (6, 8, 10):
        rect(im, 4, y, 11, y, M[0])
        put(im, 3, y, M[1])
        put(im, 12, y, M[1])
        rect(im, 4, y + 1, 11, y + 1, M[8])
    for x, y in ((2, 5), (12, 5), (2, 11), (12, 11)):
        rivet(im, x, y)
    save(im, "bio_gen_casing")


def bio_front():
    rng = random.Random(12)
    im = new()
    metal(im, rng, 4, 7)
    rect(im, 0, 14, 15, 15, M[2])
    rect(im, 0, 12, 15, 13, M[4])
    rect(im, 3, 6, 12, 12, M[1])
    bevel(im, 3, 6, 12, 12, M[1], M[9])
    rect(im, 3, 4, 12, 5, M[2])
    bevel(im, 3, 4, 12, 5, M[1], M[8])
    rect(im, 0, 4, 1, 15, M[3])
    rect(im, 14, 4, 15, 15, M[3])
    bevel(im, 0, 0, 15, 15, M[9], M[1])
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        rivet(im, x, y)
    save(im, "bio_gen_front")


def bio_chamber():
    rng = random.Random(15)
    im = new()
    metal(im, rng, 3, 5)
    rect(im, 4, 7, 11, 12, M[1])
    bevel(im, 3, 6, 12, 13, M[0], M[9])
    for y in (8, 10, 12):
        rect(im, 4, y, 11, y, M[3])
    save(im, "bio_gen_chamber")


def bio_tube():
    im = new()
    shade = [M[3], M[5], M[7], M[9], M[10], M[8], M[6], M[4]]
    for y in range(16):
        for x in range(16):
            put(im, x, y, shade[x % 8] if x < 8 else shade[(x - 8) % 8])
    for y in (0, 15):
        rect(im, 0, y, 15, y, M[2])
    save(im, "bio_gen_tube")


def bio_top():
    rng = random.Random(13)
    im = new()
    metal(im, rng, 3, 6)
    bevel(im, 0, 0, 15, 15, M[8], M[1])
    bevel(im, 1, 1, 14, 14, M[7], M[2])
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
        rivet(im, x, y)
    save(im, "bio_gen_top")


def bio_fill():
    rng = random.Random(14)
    im = new()
    soil = [(0x2A, 0x20, 0x12), (0x36, 0x2A, 0x16), (0x22, 0x1A, 0x0E)]
    for y in range(16):
        for x in range(16):
            put(im, x, y, soil[rng.randint(0, 2)])
    for _ in range(26):
        x, y = rng.randint(0, 15), rng.randint(0, 15)
        c = G[rng.randint(1, 4)]
        put(im, x, y, c)
        if rng.random() < 0.6:
            put(im, x + 1, y, G[rng.randint(1, 3)])
    for _ in range(6):
        x, y = rng.randint(0, 14), rng.randint(0, 15)
        put(im, x, y, (0x9C, 0x86, 0x3A))
        put(im, x + 1, y, (0x7A, 0x66, 0x28))
    save(im, "bio_gen_fill")


def hydro_casing():
    rng = random.Random(21)
    im = new()
    metal(im, rng, 3, 6)
    bevel(im, 0, 0, 15, 15, M[8], M[1])
    rect(im, 1, 7, 14, 11, M[2])
    bevel(im, 1, 7, 14, 11, M[1], M[8])
    for x in (2, 13):
        for y in (8, 10):
            rivet(im, x, y)
    for y in range(8, 11):
        put(im, 1, y, B[1])
        put(im, 14, y, B[1])
    save(im, "hydro_gen_casing")


def hydro_base():
    rng = random.Random(22)
    im = new()
    metal(im, rng, 2, 5)
    bevel(im, 0, 0, 15, 15, M[7], M[0])
    rect(im, 0, 13, 15, 15, M[1])
    for x in range(1, 15, 3):
        rect(im, x, 14, x + 1, 14, M[4])
    save(im, "hydro_gen_base")


def hydro_top():
    rng = random.Random(23)
    im = new()
    metal(im, rng, 3, 6)
    bevel(im, 0, 0, 15, 15, M[8], M[1])
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
        rivet(im, x, y)
    save(im, "hydro_gen_top")


def hydro_wheel():
    import math
    frames = 8
    blades = 6
    im = new(16 * frames)
    for f in range(frames):
        oy = 16 * f
        rot = f * (360 / blades) / frames
        for y in range(16):
            for x in range(16):
                acc = {}
                for sy in range(4):
                    for sx in range(4):
                        px, py = x + (sx + 0.5) / 4 - 8, y + (sy + 0.5) / 4 - 8
                        rr = math.hypot(px, py)
                        ang = (math.degrees(math.atan2(py, px)) - rot) % (360 / blades)
                        if rr > 7.6:
                            k = "out"
                        elif rr > 6.4:
                            k = "rim"
                        elif rr < 1.6:
                            k = "hub"
                        elif ang < 26:
                            k = "blade"
                        elif ang < 32:
                            k = "edge"
                        else:
                            k = "water"
                        acc[k] = acc.get(k, 0) + 1
                k = max(acc, key=acc.get)
                rr = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
                if k == "out":
                    c = M[1]
                elif k == "rim":
                    c = M[9] if y < 8 else M[6]
                elif k == "hub":
                    c = M[11] if (x, y) == (7, 7) else M[8]
                elif k == "blade":
                    c = M[9] if rr > 5 else (M[7] if rr > 3 else M[6])
                elif k == "edge":
                    c = M[3]
                else:
                    c = B[3] if rr > 4.5 else B[2]
                    if y < 6 and rr > 4.5:
                        c = B[4]
                put(im, x, y, c, oy)
    save(im, "hydro_gen_wheel", 2, False)


def hydro_water():
    frames = 8
    im = new(16 * frames)
    for f in range(frames):
        oy = 16 * f
        for y in range(16):
            for x in range(16):
                v = (x * 2 + y + f * 2) % 8
                c = B[3] if v < 3 else (B[2] if v < 6 else B[4])
                put(im, x, y, c, oy)
        for k in range(6):
            x = (k * 5 + f * 2) % 16
            y = (k * 7 + f) % 16
            put(im, x, y, B[5], oy)
            put(im, (x + 1) % 16, y, B[6] if k % 2 == 0 else B[5], oy)
    save(im, "hydro_gen_water", 4)


def hydro_dome():
    im = new()
    for y in range(16):
        for x in range(16):
            put(im, x, y, mix(B[2], B[1], y / 15))
    for y in range(3, 16):
        put(im, 1, y, mix(B[4], B[2], (y - 3) / 13))
    for x in range(16):
        put(im, x, 0, B[4])
    for x, y in ((9, 9), (12, 7), (5, 11), (13, 13)):
        put(im, x, y, B[3])
    save(im, "hydro_gen_dome")


def hydro_hub():
    rng = random.Random(25)
    im = new()
    metal(im, rng, 6, 9)
    bevel(im, 0, 0, 15, 15, M[11], M[2])
    rect(im, 6, 6, 9, 9, M[2])
    bevel(im, 6, 6, 9, 9, M[1], M[10])
    save(im, "hydro_gen_hub")

MODELS = Path(".")

ALL = ["north", "south", "east", "west", "up", "down"]


def auto_uv(f, t, face):
    return {
        "north": [16 - t[0], 16 - t[1], 16 - f[0], 16 - f[1]],
        "south": [f[0], 16 - t[1], t[0], 16 - f[1]],
        "east": [16 - t[2], 16 - t[1], 16 - f[2], 16 - f[1]],
        "west": [f[2], 16 - t[1], t[2], 16 - f[1]],
        "up": [f[0], f[2], t[0], t[2]],
        "down": [f[0], 16 - t[2], t[0], 16 - f[2]],
    }[face]


def r(v):
    v = round(v, 3)
    return int(v) if v == int(v) else v


def el(f, t, tex, skip=(), uv=None):
    faces = {}
    for face in ALL:
        if face in skip:
            continue
        tx = tex.get(face, tex.get("*")) if isinstance(tex, dict) else tex
        if tx is None:
            continue
        u = (uv or {}).get(face) or (uv or {}).get("*") or auto_uv(f, t, face)
        spec = {"uv": [r(x) for x in u], "texture": tx}
        cull = {"north": f[2] == 0, "south": t[2] == 16, "west": f[0] == 0, "east": t[0] == 16, "down": f[1] == 0, "up": t[1] == 16}[face]
        if cull:
            spec["cullface"] = face
        faces[face] = spec
    return {"from": [r(x) for x in f], "to": [r(x) for x in t], "faces": faces}


def write(name, textures, elements, tiers=True):
    m = {"parent": "block/block", "textures": textures, "elements": elements}
    (MODELS / f"{name}.json").write_text(json.dumps(m, indent=2) + "\n")


def bio():
    tx = {
        "particle": "advancedpowah:block/bio_gen_top",
        "casing": "advancedpowah:block/bio_gen_casing",
        "front": "advancedpowah:block/bio_gen_front",
        "top": "advancedpowah:block/bio_gen_top",
        "chamber": "advancedpowah:block/bio_gen_chamber",
        "tube": "advancedpowah:block/bio_gen_tube",
        "fill": "advancedpowah:block/bio_gen_fill",
        "ov": "powah:block/starter_ov",
    }
    E = []
    E.append(el([0, 0, 0], [16, 2, 16], {"*": "#front", "up": "#top", "down": "#top"}, uv={"north": [0, 14, 16, 16], "south": [0, 14, 16, 16], "east": [0, 14, 16, 16], "west": [0, 14, 16, 16]}))
    E.append(el([1, 2, 2], [15, 12, 15], {"north": "#chamber", "*": "#casing"}, skip=("up", "down")))
    E.append(el([1, 2, 1], [15, 4, 2], "#front", skip=("down", "south")))
    E.append(el([1, 9, 1], [8, 12, 2], "#front", skip=("up", "south", "east")))
    E.append(el([8, 9, 1], [15, 12, 2], "#front", skip=("up", "south", "west")))
    E.append(el([1, 4, 1], [4, 9, 2], "#front", skip=("up", "down", "south")))
    E.append(el([12, 4, 1], [15, 9, 2], "#front", skip=("up", "down", "south")))
    E.append(el([4, 6, 1.25], [12, 7, 1.75], "#front", skip=("south",), uv={"*": [3, 4, 11, 5]}))
    SL = {"*": "#front", "up": "#top", "down": "#front"}
    SU = {"*": [0, 0, 16, 1]}
    E.append(el([0, 12, 0], [16, 13, 3], SL, skip=("south",), uv=SU))
    E.append(el([0, 12, 13], [16, 13, 16], SL, skip=("north",), uv=SU))
    E.append(el([0, 12, 3], [3, 13, 13], SL, skip=("north", "south", "east"), uv=SU))
    E.append(el([13, 12, 3], [16, 13, 13], SL, skip=("north", "south", "west"), uv=SU))
    E.append(el([3, 13, 3], [13, 14, 13], "#front", skip=("up", "down"), uv={"*": [3, 2, 13, 3]}))
    PW = {"*": [3, 2, 13, 13]}
    E.append(el([2, 3, 3], [3, 14, 13], "#top", skip=("up", "down", "north", "south", "west"), uv=PW))
    E.append(el([13, 3, 3], [14, 14, 13], "#top", skip=("up", "down", "north", "south", "east"), uv=PW))
    E.append(el([3, 3, 2], [13, 14, 3], "#top", skip=("up", "down", "north", "east", "west"), uv=PW))
    E.append(el([3, 3, 13], [13, 14, 14], "#top", skip=("up", "down", "south", "east", "west"), uv=PW))
    E.append(el([3, 2, 3], [13, 3, 13], "#top", skip=("down", "north", "south", "east", "west"), uv={"*": [3, 3, 13, 13]}))
    T = "#top"
    E.append(el([2, 14, 2], [14, 16, 3], "#front", skip=("down",), uv={"*": [2, 0, 14, 2], "up": [2, 0, 14, 1], "east": [0, 0, 1, 2], "west": [0, 0, 1, 2]}))
    E.append(el([2, 14, 13], [14, 16, 14], "#front", skip=("down",), uv={"*": [2, 0, 14, 2], "up": [2, 0, 14, 1], "east": [0, 0, 1, 2], "west": [0, 0, 1, 2]}))
    E.append(el([2, 14, 3], [3, 16, 13], "#front", skip=("down", "north", "south"), uv={"*": [3, 0, 13, 2], "up": [0, 3, 1, 13]}))
    E.append(el([13, 14, 3], [14, 16, 13], "#front", skip=("down", "north", "south"), uv={"*": [3, 0, 13, 2], "up": [0, 3, 1, 13]}))
    for x in (0.5, 13.5):
        E.append(el([x, 3, 0.5], [x + 2, 11, 2.5], "#tube", skip=("up", "down"), uv={"*": [0, 4, 2, 12]}))
        E.append(el([x - 0.5, 2, 0], [x + 2.5, 3, 3], "#front", skip=(), uv={"*": [0, 0, 3, 1], "up": [0, 0, 3, 3], "down": [0, 0, 3, 3]}))
        E.append(el([x - 0.5, 11, 0], [x + 2.5, 12, 3], "#front", skip=("up",), uv={"*": [0, 0, 3, 1], "down": [0, 0, 3, 3]}))
    S = [0, 0, 9, 1]
    strips = [
        ([4, 7, 1.9], [12, 8, 1.9], "north"),
        ([15.1, 7, 4.5], [15.1, 8, 11.5], "east"),
        ([0.9, 7, 4.5], [0.9, 8, 11.5], "west"),
        ([4.5, 7, 15.1], [11.5, 8, 15.1], "south"),
    ]
    G = [{"from": f, "to": t, "faces": {face: {"uv": S, "texture": "#ov"}}} for f, t, face in strips]
    write("bio_generator", tx, E + G)
    write("bio_generator_lit", tx, E + [dict(g, light_emission=15) for g in G])


def hydro():
    tx = {
        "particle": "advancedpowah:block/hydro_gen_top",
        "casing": "advancedpowah:block/hydro_gen_casing",
        "base": "advancedpowah:block/hydro_gen_base",
        "top": "advancedpowah:block/hydro_gen_top",
        "wheel": "advancedpowah:block/hydro_gen_wheel",
        "water": "advancedpowah:block/hydro_gen_water",
        "dome": "advancedpowah:block/hydro_gen_dome",
        "hub": "advancedpowah:block/hydro_gen_hub",
        "ov": "powah:block/starter_ov",
    }
    E = []
    E.append(el([0, 0, 0], [16, 3, 16], {"*": "#base", "up": "#top", "down": "#top"}, uv={"north": [0, 13, 16, 16], "south": [0, 13, 16, 16], "east": [0, 13, 16, 16], "west": [0, 13, 16, 16]}))
    E.append(el([0.5, 3, 0.5], [15.5, 4, 15.5], "#ov", skip=("down",), uv={"*": [0, 7, 14, 8]}))
    E.append(el([1.5, 4, 1.5], [14.5, 10, 14.5], "#casing", skip=("up", "down")))
    WF = {"north": [0, 0, 16, 16], "south": [0, 0, 16, 16], "east": [0, 0, 16, 16], "west": [0, 0, 16, 16]}
    for f, t, face in (([4.5, 4, 0], [11.5, 11, 1], "north"), ([4.5, 4, 15], [11.5, 11, 16], "south"), ([0, 4, 4.5], [1, 11, 11.5], "west"), ([15, 4, 4.5], [16, 11, 11.5], "east")):
        opp = {"north": "south", "south": "north", "east": "west", "west": "east"}[face]
        sides = {k: "#hub" for k in ("north", "south", "east", "west", "up", "down") if k not in (face, opp)}
        sides[face] = "#wheel"
        E.append(el(f, t, sides, skip=(opp,), uv={face: WF[face], "*": [2, 3, 9, 4]}))
    for f, t in (([7, 6.5, 1], [9, 8.5, 1.5]), ([7, 6.5, 14.5], [9, 8.5, 15]), ([1, 6.5, 7], [1.5, 8.5, 9]), ([14.5, 6.5, 7], [15, 8.5, 9])):
        E.append(el(f, t, "#hub", uv={"*": [6, 6, 8, 8]}))
    E.append(el([1, 10, 1], [15, 12, 2], {"*": "#base", "up": "#top"}, skip=("down",), uv={"*": [1, 0, 15, 2], "east": [0, 0, 1, 2], "west": [0, 0, 1, 2]}))
    E.append(el([1, 10, 14], [15, 12, 15], {"*": "#base", "up": "#top"}, skip=("down",), uv={"*": [1, 0, 15, 2], "east": [0, 0, 1, 2], "west": [0, 0, 1, 2]}))
    E.append(el([1, 10, 2], [2, 12, 14], {"*": "#base", "up": "#top"}, skip=("down", "north", "south"), uv={"*": [2, 0, 14, 2]}))
    E.append(el([14, 10, 2], [15, 12, 14], {"*": "#base", "up": "#top"}, skip=("down", "north", "south"), uv={"*": [2, 0, 14, 2]}))
    E.append(el([2, 10, 2], [14, 11.5, 14], "#water", skip=("down", "north", "south", "east", "west")))
    E.append(el([3.5, 11.5, 3.5], [12.5, 13.5, 12.5], "#dome", skip=("down",), uv={"*": [0, 0, 9, 2], "up": [3, 3, 12, 12]}))
    E.append(el([5, 13.5, 5], [11, 14.5, 11], "#dome", skip=("down",), uv={"*": [0, 0, 6, 1], "up": [4, 4, 10, 10]}))
    E.append(el([6.5, 14.5, 6.5], [9.5, 15.5, 9.5], "#hub", skip=("down",), uv={"*": [5, 5, 11, 7], "up": [5, 5, 11, 11]}))
    write("hydro_generator", tx, E)


def build(textures_dir, models_dir):
    global OUT, MODELS
    OUT = Path(textures_dir)
    MODELS = Path(models_dir)
    OUT.mkdir(parents=True, exist_ok=True)
    MODELS.mkdir(parents=True, exist_ok=True)
    for fn in (bio_casing, bio_front, bio_chamber, bio_tube, bio_top, bio_fill, hydro_casing, hydro_base, hydro_top, hydro_wheel, hydro_water, hydro_dome, hydro_hub):
        fn()
    bio()
    hydro()
