"""Bake Java 1.20.1 blockstate and model JSON into textured, block-local quads."""

from functools import lru_cache
import json
import math
from pathlib import Path
import re
import struct
import zipfile
import zlib


ROOT = Path(__file__).resolve().parents[2]
DIRECTIONS = {
    "down": (0, -1, 0), "up": (0, 1, 0), "north": (0, 0, -1),
    "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0),
}
BY_NORMAL = {v: k for k, v in DIRECTIONS.items()}
# Vanilla FaceInfo order (top-left, bottom-left, bottom-right, top-right in UV space).
CORNERS = {
    "down": ((0, 0, 1), (0, 0, 0), (1, 0, 0), (1, 0, 1)),
    "up": ((0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)),
    "north": ((1, 1, 0), (1, 0, 0), (0, 0, 0), (0, 1, 0)),
    "south": ((0, 1, 1), (0, 0, 1), (1, 0, 1), (1, 1, 1)),
    "west": ((0, 1, 0), (0, 0, 0), (0, 0, 1), (0, 1, 1)),
    "east": ((1, 1, 1), (1, 0, 1), (1, 0, 0), (1, 1, 0)),
}
EMPTY = {"faces": [], "solid": False, "fallback": False}
MISSING = "block/magenta_concrete"
BLOCK_ID = re.compile(r"[a-z0-9_/.-]+")


def locate_client():
    gradle = ROOT / ".local/gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1"
    libraries = ROOT / ".local/hmcl/.minecraft/libraries/net/minecraft/client"
    for path in (gradle / "client-extra.jar", gradle / "client.jar",
                 *sorted(libraries.glob("1.20.1-*/client-1.20.1-*-extra.jar"))):
        if path.is_file():
            return path
    raise FileNotFoundError("未找到 Minecraft Java 1.20.1 的客户端资源 JAR。")


def key(path):
    # Model and texture references in vanilla JSON default to the minecraft namespace.
    return path.removeprefix("minecraft:")


def selection(condition, props):
    if "OR" in condition:
        return any(selection(branch, props) for branch in condition["OR"])
    if "AND" in condition:
        return all(selection(branch, props) for branch in condition["AND"])
    return all(props.get(k) in value.split("|") for k, value in condition.items())


def applications(state, props):
    for part in state.get("multipart", []):
        if selection(part.get("when", {}), props):
            yield part["apply"]
    for predicate, model in state.get("variants", {}).items():
        terms = dict(term.split("=", 1) for term in predicate.split(",") if term)
        if selection(terms, props):
            yield model
            break


def rotate(point, axis, angle, origin, rescale=False):
    if not angle:
        return point
    # Use a right-handed co-ordinate system. Minecraft blockstate X/Y rotations
    # are clockwise, whereas the element's own angle is counterclockwise.
    order = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}
    a, b = order[axis]
    c, s = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    dx, dy = point[a] - origin[a], point[b] - origin[b]
    factor = 1 / c if rescale else 1
    result = list(point)
    result[a] = origin[a] + (dx * c - dy * s) * factor
    result[b] = origin[b] + (dx * s + dy * c) * factor
    return result


def state_rotate(point, app, center):
    point = rotate(point, "x", -app.get("x", 0), center)
    return rotate(point, "y", -app.get("y", 0), center)


def oriented(direction, app):
    return BY_NORMAL[tuple(round(v) for v in state_rotate(DIRECTIONS[direction], app, (0, 0, 0)))]


def default_uv(direction, low, high):
    x, y, z = low
    X, Y, Z = high
    return {
        "down": (x, 16-Z, X, 16-z), "up": (x, z, X, Z),
        "north": (16-X, 16-Y, 16-x, 16-y), "south": (x, 16-Y, X, 16-y),
        "west": (z, 16-Y, Z, 16-y), "east": (16-Z, 16-Y, 16-z, 16-y),
    }[direction]


def tint(name, props):
    if name == "water":
        return "#3f76e4"
    if name == "redstone_wire":
        power = int(props.get("power", "0"))
        return "#%02x0000" % (75 + min(15, max(0, power)) * 12)
    if name == "spruce_leaves":
        return "#619961"
    if name == "birch_leaves":
        return "#80a755"
    return "#77ab59" if name.endswith("leaves") else "#91bd59"


def baked_face(direction, face, element, app, textures, color):
    low, high = element["from"], element["to"]
    parts = (low, high)
    verts = []
    for corner in CORNERS[direction]:
        point = [parts[bit][i] for i, bit in enumerate(corner)]
        rot = element.get("rotation")
        if rot:
            point = rotate(point, rot["axis"], rot["angle"], rot["origin"], rot.get("rescale", False))
        point = state_rotate(point, app, (8, 8, 8))
        verts.extend(round(v / 16, 6) for v in point)
    u, v, U, V = face.get("uv", default_uv(direction, low, high))
    coords = [(u, v), (u, V), (U, V), (U, v)]
    shift = face.get("rotation", 0) // 90
    if app.get("uvlock"):
        # Express the rotated first corner in the destination face's basis.
        first = state_rotate(CORNERS[direction][0], app, (.5, .5, .5))
        shift += CORNERS[oriented(direction, app)].index(tuple(round(i) for i in first))
    uv = [value / 16 for i in range(4) for value in coords[(i + shift) % 4]]
    texture = face["texture"]
    seen = set()
    while texture.startswith("#") and texture not in seen:
        seen.add(texture)
        texture = textures.get(texture[1:], MISSING)
    return {"xyz": verts, "uv": uv, "texture": key(texture),
            "cull": oriented(face["cullface"], app) if face.get("cullface") in DIRECTIONS else None,
            "tint": color if "tintindex" in face else None}


def box(low, high, texture):
    return {"from": low, "to": high,
            "faces": {d: {"texture": texture} for d in DIRECTIONS}}


def skinned_box(low, high, texture, uv):
    # These 64-pixel entity skins use the unfolded cuboid layout.
    element = box(low, high, texture)
    x, y = uv
    w, h, d = (b - a for a, b in zip(low, high))
    regions = {
        "up": (x+d, y, x+d+w, y+d), "down": (x+d+w, y, x+d+w+w, y+d),
        "west": (x, y+d, x+d, y+d+h), "east": (x+d+w, y+d, x+2*d+w, y+d+h),
        "south": (x+d, y+d, x+d+w, y+d+h), "north": (x+2*d+w, y+d, x+2*d+2*w, y+d+h),
    }
    for side, coords in regions.items():
        element["faces"][side]["uv"] = [v / 4 for v in coords]
    return element


def chest_model(name, props):
    kind = {"chest": "normal", "trapped_chest": "trapped", "ender_chest": "ender"}[name]
    half = props.get("type", "single") if name != "ender_chest" else "single"
    if half not in ("left", "right"):
        half = "single"
    texture = "entity/chest/" + kind + ("_" + half if half != "single" else "")
    # Looking north from the chest, a left chest connects to its east.
    left, right = (1, 16) if half == "left" else (0, 15) if half == "right" else (1, 15)
    lock_l, lock_r = (15, 16) if half == "left" else (0, 1) if half == "right" else (7, 9)
    rotation = {"north": 0, "east": 90, "south": 180, "west": 270}.get(props.get("facing"), 0)
    elements = [skinned_box((left, 0, 1), (right, 10, 15), texture, (0, 19)),
                skinned_box((left, 9, 1), (right, 14, 15), texture, (0, 0)),
                skinned_box((lock_l, 7, 0), (lock_r, 11, 1), texture, (0, 0))]
    return [baked_face(d, f, el, {"y": rotation}, {}, None)
            for el in elements for d, f in el["faces"].items()]


def bed_model(texture, props):
    head = props.get("part") == "head"
    v = 0 if head else 22
    mattress = box((0, 3, 0), (16, 9, 16), texture)
    regions = {
        "up": (6, v+6, 22, v+22), "down": (28, v+6, 44, v+22),
        "north": (6, v, 22, v+6), "south": (22, v, 38, v+6),
        "west": (0, v+6, 6, v+22), "east": (22, v+6, 28, v+22),
    }
    for side, coords in regions.items():
        face = mattress["faces"][side]
        face["uv"] = [val / 4 for val in coords]
        if side in ("west", "east"):
            face["rotation"] = 90 if side == "west" else 270
    legs_z = 0 if head else 13
    elements = [mattress]
    for x, v_offset in [(0, 0), (13, 12)]:
        leg_uv = (50, v_offset + (6 if head else 0))
        elements.append(skinned_box((x, 0, legs_z), (x+3, 3, legs_z+3), texture, leg_uv))
    rotation = {"north": 0, "east": 90, "south": 180, "west": 270}.get(props.get("facing"), 0)
    return [baked_face(d, f, el, {"y": rotation}, {}, None)
            for el in elements for d, f in el["faces"].items()]


def opaque_png(png):
    """Check texture alpha (including rotated stairs' opaque neighbours) without Pillow."""
    width, height, depth, mode, _, _, interlace = struct.unpack(">IIBBBBB", png[16:29])
    packed = bytearray()
    pos = 8
    while pos + 12 <= len(png):
        length = int.from_bytes(png[pos:pos + 4], "big")
        tag = png[pos + 4:pos + 8]
        chunk = png[pos + 8:pos + 8 + length]
        if tag == b"tRNS":
            return False
        if tag == b"IDAT":
            packed.extend(chunk)
        pos += 12 + length
    if mode in (0, 2, 3):
        return True
    if depth != 8 or interlace or mode not in (4, 6):
        return False
    channels = 2 if mode == 4 else 4
    stride = width * channels + 1
    raw = zlib.decompress(packed)
    prev = bytearray(width)
    for row in range(height):
        start = row * stride
        prediction = raw[start]
        left = upper_left = 0
        for x in range(width):
            upper = prev[x]
            if prediction == 4:
                target = left + upper - upper_left
                neighbors = [left, upper, upper_left]
                p = min(neighbors, key=lambda n: abs(target - n))
            else:
                p = (0, left, upper, (left + upper) // 2)[prediction]
            alpha = (raw[start + (x+1) * channels] + p) % 256
            if alpha != 255:
                return False
            prev[x] = left = alpha
            upper_left = upper
    return True


class VanillaAssets:
    def __init__(self, jar_path=None):
        self.jar_path = Path(jar_path) if jar_path else locate_client()
        self.jar = zipfile.ZipFile(self.jar_path)
        if "assets/minecraft/blockstates/stone.json" not in self.jar.NameToInfo:
            self.jar.close()
            raise ValueError("指定 JAR 缺少 Minecraft 客户端方块资源。")

    @lru_cache(maxsize=512)
    def texture(self, name):
        if not BLOCK_ID.fullmatch(name) or ".." in name.split("/"):
            raise KeyError(name)
        return self.jar.read(f"assets/minecraft/textures/{name}.png")

    @lru_cache(maxsize=512)
    def opaque(self, texture):
        return opaque_png(self.texture(texture))

    @lru_cache(maxsize=1024)
    def _json(self, group, name):
        return json.loads(self.jar.read(f"assets/minecraft/{group}/{key(name)}.json"))

    @lru_cache(maxsize=1024)
    def _model(self, name):
        model = self._json("models", name)
        parent = model.get("parent")
        textures, elements = ({}, []) if not parent or key(parent).startswith("builtin/") else self._model(parent)
        return textures | model.get("textures", {}), model.get("elements", elements)

    def model(self, name, properties=None):
        return self._bake(key(name), tuple(sorted((properties or {}).items())))

    @lru_cache(maxsize=2048)
    def _bake(self, name, props_key):
        props = dict(props_key)
        if name in ("air", "cave_air", "void_air", "structure_void", "light", "barrier"):
            return EMPTY
        if name in ("chest", "trapped_chest", "ender_chest"):
            return {"faces": chest_model(name, props), "solid": False, "fallback": False}

        if name.endswith("_bed"):
            skin = "entity/bed/" + name.removesuffix("_bed")
            if f"assets/minecraft/textures/{skin}.png" in self.jar.NameToInfo:
                return {"faces": bed_model(skin, props), "solid": False, "fallback": False}

        faces = []
        solid = False
        particle = MISSING
        try:
            state = self._json("blockstates", name)
        except KeyError:
            state = {}
        for app in applications(state, props):
            if isinstance(app, list):
                app = app[0]  # Fixed variant makes repeat visits comparable.
            textures, elements = self._model(app["model"])
            particle = textures.get("particle", particle)
            for el in elements:
                segment = [baked_face(d, f, el, app, textures, tint(name, props))
                           for d, f in el["faces"].items()]
                faces.extend(segment)
                if (el["from"] == [0, 0, 0] and el["to"] == [16, 16, 16]
                        and not el.get("rotation") and len(segment) == 6):
                    solid |= all(self.opaque(face["texture"]) for face in segment)

        fallback = not faces
        if fallback:
            if name in ("water", "lava"):
                particle = "block/" + name + "_still"
            texture = key(particle)
            if f"assets/minecraft/textures/{texture}.png" not in self.jar.NameToInfo:
                texture = MISSING
            element = box((0, 0, 0), (16, 16, 16), texture)
            for direction, face in element["faces"].items():
                face["cullface"] = direction
                if name == "water":
                    face["tintindex"] = 0
                faces.append(baked_face(direction, face, element, {}, {}, tint(name, props)))
        return {"faces": faces, "solid": solid, "fallback": fallback}
