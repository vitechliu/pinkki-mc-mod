"""Build the two GeckoLib models, Blockbench projects, review and item sprites."""
import base64
import io
import json
import math
from pathlib import Path
import uuid

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
ART = ROOT / "versions/1.20.1/src/main/resources/assets/pinkkicore"
WIKI = ROOT / "wiki/public/images"
FACES = ("north", "east", "south", "west", "up", "down")


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")) + "\n")


def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, "pinkkicore/white-saint/" + name))


def rounded(values):
    return [round(v, 3) for v in values]


def box(origin, size, shade=0, **extra):
    return dict(origin=rounded(origin), size=rounded(size), uv={
        side: dict(uv=[shade * 4, 0], uv_size=[4, 4]) for side in FACES}, **extra)


def humanoid():
    bones = [dict(name="root", pivot=[0, 0, 0])]
    for name, origin, size in [
        ("head", [-4, 23, -4], [8, 8, 8]), ("body", [-4, 11, -2], [8, 12, 4]),
        ("left_arm", [4, 11, -2], [3, 12, 4]), ("right_arm", [-7, 11, -2], [3, 12, 4]),
        ("left_leg", [0, 0, -2], [4, 11, 4]), ("right_leg", [-4, 0, -2], [4, 11, 4]),
    ]:
        bones.append(dict(name=name, parent="root", pivot=[0, origin[1] + size[1], 0], cubes=[box(origin, size)]))
    return bones, {}


def knot():
    bones = [dict(name="root", pivot=[0, 24, 0])]
    animations = {name: dict(loop=True, animation_length=length, bones={})
                  for name, length in (("twist", 3.2), ("thrash", 0.8))}
    for i in range(8):
        name = f"strand_{i + 1}"
        azimuth = i * math.pi / 8
        tilt = 0.37 + (i % 4) * 0.31
        knots = []
        for j in range(19):
            t = j * math.tau / 18
            radial = 16.5 + 4 * math.sin(3 * t + i) + 1.5 * math.cos(5 * t - i)
            x, y = radial * math.cos(t), radial * math.sin(t)
            z = 3 * math.sin(2 * t + i)
            h = y * math.sin(tilt) + z * math.cos(tilt)
            knots.append((x * math.cos(azimuth) - h * math.sin(azimuth),
                          24 + y * math.cos(tilt) - z * math.sin(tilt),
                          x * math.sin(azimuth) + h * math.cos(azimuth)))
        cubes = []
        for a, b in zip(knots, knots[1:]):
            dx, dy, dz = (v - u for u, v in zip(a, b))
            length = math.dist(a, b)
            width = 0.7 + 0.4 * (i % 3)
            # GeckoLib mirrors the geometry X axis and negates the X/Y Euler angles.
            rotation = [-math.degrees(math.asin(dz / length)), 0, math.degrees(math.atan2(dx, dy))]
            cubes.append(box([a[0]-width/2, a[1]-0.22, a[2]-width/2], [width, length+0.44, width],
                             i % 4, pivot=rounded(a), rotation=rounded(rotation)))
        bones.append(dict(name=name, parent="root", pivot=[0, 24, 0], cubes=cubes))
        for motion, animation in animations.items():
            amplitude = 12 if motion == "twist" else 32
            frames = {}
            for step in range(9):
                t = step * math.tau / 8
                frames[str(round(step * animation["animation_length"] / 8, 3))] = rounded([
                    amplitude * math.sin(t + i), amplitude * math.cos(t - i), amplitude * 0.55 * math.sin(2*t+i)])
            animation["bones"][name] = dict(rotation=frames)
    return bones, animations


def export(name, bones, animations):
    image = Image.new("RGB", (16, 4), "white")
    if name == "white_saint_emperor":
        for x in range(16):
            for y in range(4):
                value = 252 - 8 * (x // 4) - (4 if y == 3 else 0)
                image.putpixel((x, y), (value-2, value, min(255, value+3)))
    image.save(ART / f"textures/entity/{name}.png")
    stream = io.BytesIO()
    image.save(stream, "PNG")
    source = "data:image/png;base64," + base64.b64encode(stream.getvalue()).decode()
    geometry = dict(description=dict(identifier="geometry."+name, texture_width=16, texture_height=4,
                                     visible_bounds_width=4, visible_bounds_height=4, visible_bounds_offset=[0, 1.5, 0]), bones=bones)
    write(ART / f"geo/entity/{name}.geo.json", {"format_version":"1.12.0","minecraft:geometry":[geometry]})
    write(ART / f"animations/entity/{name}.animation.json", dict(format_version="1.8.0", animations=animations))
    elements, groups = [], {}
    for bone in bones:
        pivot = bone["pivot"]
        group = dict(name=bone["name"], uuid=uid(name+bone["name"]), origin=[-pivot[0], *pivot[1:]], children=[])
        groups[bone["name"]] = group
        if parent := bone.get("parent"):
            groups[parent]["children"].append(group)
        for index, cube in enumerate(bone.get("cubes", [])):
            x, y, z = cube["origin"]
            w, h, d = cube["size"]
            px, py, pz = cube.get("pivot", pivot)
            rx, ry, rz = cube.get("rotation", (0, 0, 0))
            key = f"{bone['name']}_{index}"
            faces = {}
            for side, uv in cube["uv"].items():
                u, v = uv["uv"]
                faces[side] = dict(texture=0, uv=[u+4, v+4, u, v] if side in ("up","down") else [u,v,u+4,v+4])
            elements.append(dict(type="cube", name=key, uuid=uid(name+key), origin=[-px,py,pz],
                                 **{"from":rounded([-x-w,y,z]),"to":rounded([-x,y+h,z+d])},
                                 rotation=[-rx,-ry,rz], box_uv=False, faces=faces))
            group["children"].append(uid(name+key))
    clips = []
    for motion, data in animations.items():
        animators = {}
        for strand, channels in data["bones"].items():
            frames = [dict(channel="rotation",time=float(t),uuid=uid(motion+strand+t),interpolation="linear",
                           data_points=[dict(zip("xyz",map(str,v)))]) for t,v in channels["rotation"].items()]
            animators[uid(name+strand)] = dict(type="bone",name=strand,keyframes=frames)
        clips.append(dict(name=motion, uuid=uid(motion), loop="loop", length=data["animation_length"], animators=animators))
    write(HERE / (name+".bbmodel"), dict(meta=dict(format_version="4.10",model_format="geckolib_model",box_uv=False),
          name=name, model_identifier=name, geckolib_model_type="Entity", geckolib_modid="pinkkicore",
          resolution=dict(width=16,height=4), elements=elements,outliner=[groups["root"]], animations=clips,
          textures=[dict(name=name+".png",id="0",uuid=uid(name+"texture"),source=source,width=16,height=4)]))
    return dict(geometry=geometry, animations=animations, texture=source)


def icons():
    base = Image.open(ART / "textures/item/guaba.png").convert("RGBA")
    source = Image.new("RGBA", (16, 16))
    draw = ImageDraw.Draw(source)
    for bounds, color in [((0,0,15,15),"#2e1c0f"),((1,1,14,14),"#925e36"),
                          ((2,2,13,13),"#d6b69b"),((3,3,12,12),"#bf3123")]:
        draw.ellipse(bounds, fill=color)
    for x,y in [(5,5),(9,4),(7,8),(10,9),(5,10)]:
        draw.point((x,y), fill="#59180f")
        draw.point((x+1,y-1), fill="#ca715d")
    soul = base.copy()
    draw = ImageDraw.Draw(soul)
    for x,y in [(3,3),(5,6),(6,9)]:
        draw.line([(x-2,y+4),(x-2,y+2),(x,y),(x+4,y-1),(x+7,y),(x+7,y+2),(x+5,y+3)],
                  fill="#c6c7d3")
        draw.line([(x-1,y+3),(x+1,y+2),(x+4,y+1),(x+6,y-1)], fill="#fffefc")
    for name, image in (("guaba_soul",soul),("guaba_source",source)):
        image.save(ART / f"textures/item/{name}.png")
        image.save(WIKI / (name+".png"))


if __name__ == "__main__":
    icons()
    models = {"little_white_rat": export("little_white_rat", *humanoid()),
              "white_saint_emperor": export("white_saint_emperor", *knot())}
    template = (HERE / "review-template.html").read_text()
    (HERE / "review.html").write_text(template.replace("__MODELS__", json.dumps(models,separators=(",",":"))))
