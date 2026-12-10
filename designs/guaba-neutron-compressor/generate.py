"""Generate the editable compressor, original textures and standalone design review."""
import base64
import json
import math
import random
import sys
import uuid
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
from render_block_icon import render_icon

NAME = "guaba_neutron_compressor"
SIDES = ("north", "south", "east", "west", "up", "down")
ITEMS = HERE.parents[1] / "versions/1.20.1/src/main/resources/assets/pinkkicore/textures/item"


def skin():
    colors = ["#493328", "#b2794c", "#685347", "#d6b69b",
              "#925e36", "#bf3123", "#352726", "#845a43",
              "#b2794c", "#b2794c", "#b2794c", "#8a6046"]
    atlas = Image.new("RGBA", (64, 64), colors[0])
    rng = random.Random(1000)
    for i, color in enumerate(colors):
        tile = Image.new("RGB", (16, 16), color)
        d = ImageDraw.Draw(tile)
        for y in range(16):
            for x in range(16):
                delta = rng.choice((-3, 0, 0, 0, 3))
                if i in (1, 4) and (x + y // 6) % 7 in (0, 1):
                    delta -= 14
                rgb = bytes.fromhex(color[1:])
                d.point((x, y), tuple(v + delta for v in rgb))
        if i in (8, 9, 10, 11):
            d.rectangle((0, 0, 15, 15), outline="#69452f")
            d.line((1, 1, 14, 1), fill="#e4ab79")
            for x in (2, 13):
                for y in (2, 13):
                    d.point((x, y), fill="#f1c8a2")
        if i == 8:  # Forward pressure dial, with a red needle and three graduations.
            d.polygon([(4,4),(11,4),(13,6),(13,11),(2,11),(2,6)],fill="#4e372c")
            d.rectangle((4, 6, 11, 9), fill="#e1c19d")
            for x in (5, 8, 10):
                d.point((x, 6), fill="#8c6958")
            d.line((7, 9, 10, 6), fill="#af160b", width=1)
        if i == 9:  # Side covers have recessed cooling louvers.
            for y in (5, 8, 11):
                d.line((4, y, 11, y), fill="#50382d")
                d.line((4, y+1, 11, y+1), fill="#d99866")
        if i == 10:  # Single red melon slice stamped on the top feed collar.
            d.polygon([(3,4),(12,4),(12,7),(10,10),(6,10),(3,7)],fill="#50321b")
            d.polygon([(4,4),(11,4),(11,7),(9,9),(6,9),(4,7)],fill="#d6b69b")
            d.polygon([(4,4),(11,4),(10,7),(8,8),(6,7)],fill="#bf3123")
            d.point((6,5),fill="#38251c")
            d.point((9,6),fill="#38251c")
        if i == 11:
            for y in (5, 10):
                d.rectangle((3, y, 12, y+1), fill="#493328")
        atlas.paste(tile, ((i % 4)*16, (i // 4)*16))
    return atlas


def singularity():
    image = Image.new("RGBA", (32, 32))
    draw = ImageDraw.Draw(image)
    angle = math.radians(-23)
    def orbit(start, stop, radius, height, color, width):
        points = []
        for step in range(start, stop + 1, 2):
            t = math.radians(step)
            x, y = radius * math.cos(t), height * math.sin(t)
            points.append((round(15.5+x*math.cos(angle)-y*math.sin(angle)),
                           round(15.5+x*math.sin(angle)+y*math.cos(angle))))
        draw.line(points, fill=color, width=width)
    orbit(0, 360, 15, 4, "#922a50", 3)
    orbit(180, 360, 15, 4, "#f3a8c4", 1)
    draw.ellipse((7, 6, 24, 24), fill="#52182d")
    draw.ellipse((8, 7, 23, 23), fill="#d8789b")
    draw.ellipse((10, 9, 22, 22), fill="#b13360")
    draw.ellipse((11, 10, 21, 20), fill="#35182c")
    draw.arc((8, 7, 23, 23), 183, 274, fill="#ffe5ed", width=2)
    orbit(0, 180, 15, 4, "#d85c91", 3)
    orbit(12, 164, 15, 4, "#ffcce0", 1)
    draw.line((25, 3, 25, 7), fill="#f2aec8")
    draw.line((23, 5, 27, 5), fill="#f2aec8")
    draw.point((25, 5), fill="white")
    draw.point((5, 26), fill="#d8789b")
    return image


def compressor():
    elements = []
    def part(name, start, end, material, **panels):
        dx, dy, dz = [b-a for a,b in zip(start,end)]
        faces = {}
        for side in SIDES:
            tile = panels.get(side, material)
            u, v = (tile % 4)*4, (tile // 4)*4
            w, h = ((dx, dz) if side in ("up", "down") else
                    (dz, dy) if side in ("east", "west") else (dx, dy))
            if side in panels:
                w = h = 16
            faces[side] = {"uv":[u,v,u+w/4,v+h/4], "texture":"#skin"}
        elements.append({"name":name, "from":start, "to":end, "faces":faces})

    part("底座", [0,0,0], [16,2,16], 0)
    part("下机壳", [.5,2,.5], [15.5,4,15.5], 1)
    part("承压台座", [4,4,4], [12,4.75,12], 2)
    part("下压模", [4.5,4.75,4.5], [11.5,5.5,11.5], 3)
    for x in (1, 12):
        for z in (1, 12):
            key = f"{x}-{z}"
            part("柱脚 "+key, [x,4,z], [x+3,5.75,z+3], 4)
            part("浅皮导柱 "+key, [x+.625,5.75,z+.625], [x+2.375,10.5,z+2.375], 3)
            part("柱套 "+key, [x+.25,10.5,z+.25], [x+2.75,11.5,z+2.75], 4)
    part("后机壁", [4,4,13.5], [12,11.5,15.25], 2, south=11)
    for x in (.75, 13.75):
        part(f"侧护板 {x}", [x,5.75,6], [x+1.5,11.5,12], 4, east=9, west=9)
    part("上梁", [0,11.5,.5], [16,14.5,16], 1)
    for x in (1, 11.25):
        part(f"瓜瓤红嵌条 {x}", [x,12.5,.25], [x+3.75,13.5,.5], 5)
        part(f"浅皮镶边 {x}", [x,12.125,.25], [x+3.75,12.5,.5], 3)
    part("成品抽屉", [4,2.125,.25], [12,3.75,.5], 4)
    part("抽屉拉手", [6,2.75,0], [10,3.25,.25], 2)
    part("压力表", [5.5,11.75,0], [10.5,14.375,.5], 4, north=8)
    part("液压缸", [5.25,10.25,5.25], [10.75,11.5,10.75], 2)
    part("瓜瓤红活塞", [6,8.75,6], [10,10.25,10], 5)
    part("上压模", [4,7.75,4], [12,8.75,12], 0)
    part("压模亮边", [4.5,7.25,4.5], [11.5,7.75,11.5], 3)
    part("顶盖", [.75,14.5,1], [15.25,15.25,15], 4)
    part("进料暗槽", [5,15.25,5], [11,15.375,11], 6)
    for z in (4, 11):
        part(f"料斗横沿 {z}", [4,15.25,z], [12,16,z+1], 3)
    for x in (4, 11):
        part(f"料斗侧沿 {x}", [x,15.25,5], [x+1,16,11], 3)
    part("瓜巴铭牌", [6,15.25,1.25], [10,15.5,4], 1, up=10)
    return {"parent":"minecraft:block/block", "textures":{"skin":"pinkkicore:block/"+NAME,"particle":"#skin"},
            "elements":elements, "display":{"gui":{"rotation":[30,225,0],"scale":[.625]*3}}}


def write_json(filename, data):
    (HERE/filename).write_text(json.dumps(data, ensure_ascii=False, indent=2)+"\n")


def uri(path):
    return "data:image/png;base64," + base64.b64encode(path.read_bytes()).decode()


def project(model, texture):
    def identifier(name):
        return str(uuid.uuid5(uuid.NAMESPACE_URL, NAME+"/"+name))
    parts = []
    for e in model["elements"]:
        faces = {key:{"uv":[n*4 for n in face["uv"]], "texture":0} for key,face in e["faces"].items()}
        parts.append({**e, "type":"cube", "uuid":identifier(e["name"]), "origin":[8,0,8],
                      "autouv":0, "box_uv":False, "faces":faces})
    return {"meta":{"format_version":"4.10","model_format":"java_block","box_uv":False},
            "name":"瓜巴中子态素压缩机", "model_identifier":NAME, "resolution":{"width":64,"height":64},
            "elements":parts,"outliner":[e["uuid"] for e in parts],"display":model["display"],
            "textures":[{"name":NAME+".png","id":"0","uuid":identifier("atlas"),"source":texture,
                         "mode":"bitmap","width":64,"height":64,"uv_width":64,"uv_height":64}]}


if __name__ == "__main__":
    model = compressor()
    atlas = skin()
    atlas.save(HERE/(NAME+".png"))
    singularity().save(HERE/"pink_singularity.png")
    write_json("pink_singularity.json", {"parent":"minecraft:item/generated",
                                         "textures":{"layer0":"pinkkicore:item/pink_singularity"}})
    texture = uri(HERE/(NAME+".png"))
    write_json(NAME+".json", model)
    write_json(NAME+".bbmodel", project(model, texture))
    render_icon(model, lambda _:atlas, yaw=28, pitch=16).save(HERE/"preview.png")
    template = (HERE/"review-template.html").read_text()
    for item in ("guaba","guaba_soul","pink_ingot"):
        template = template.replace("{{"+item+"}}", uri(ITEMS/(item+".png")))
    template = template.replace("{{pink_singularity}}", uri(HERE/"pink_singularity.png"))
    template = template.replace("{{model}}", json.dumps(model, ensure_ascii=False, separators=(",",":")))
    (HERE/"review.html").write_text(template.replace("{{texture}}",texture))
