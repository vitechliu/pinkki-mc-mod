"""Check the Java assets, editable project, and embedded review against each other."""
import base64
import json
import re
from itertools import combinations
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
NAME = "guaba_neutron_compressor"
model = json.loads((HERE/f"{NAME}.json").read_text())
bb = json.loads((HERE/f"{NAME}.bbmodel").read_text())
html = (HERE/"review.html").read_text()
texture = (HERE/f"{NAME}.png").read_bytes()


def embedded(uri):
    return base64.b64decode(uri.removeprefix("data:image/png;base64,"), validate=True)


assert json.loads(re.search(r"const model=(.+);", html)[1]) == model
assert embedded(re.search(r"const textureURI='(.+)';", html)[1]) == texture
assert embedded(bb["textures"][0]["source"]) == texture
assert bb["resolution"] == {"width":64, "height":64}
assert bb["display"] == model["display"]
assert bb["meta"]["model_format"] == "java_block"
assert model["textures"]["skin"] == "pinkkicore:block/"+NAME
assert model["textures"]["particle"] == "#skin"
assert Image.open(HERE/f"{NAME}.png").size == (64, 64)
assert len(set(bb["outliner"])) == len(model["elements"])
assert bb["outliner"] == [p["uuid"] for p in bb["elements"]]
for e, p in zip(model["elements"], bb["elements"], strict=True):
    for key in ("name","from","to"):
        assert e[key] == p[key]
    assert all(0 <= a < b <= 16 for a,b in zip(e["from"],e["to"]))
    assert set(e["faces"]) == {"up","down","north","south","east","west"}
    for side,face in e["faces"].items():
        u,v,U,V = face["uv"]
        assert 0 <= u < U <= 16 and 0 <= v < V <= 16
        assert face["texture"] == "#skin" and p["faces"][side] == {"texture":0, "uv":[4*n for n in face["uv"]]}
for a,b in combinations(model["elements"], 2):
    for axis in range(3):
        for end in ("from", "to"):
            if a[end][axis] == b[end][axis]:
                overlap = all(max(a["from"][i], b["from"][i]) < min(a["to"][i], b["to"][i])
                              for i in range(3) if i != axis)
                assert not overlap, (a["name"],b["name"],axis,end)
assert json.loads((HERE/"pink_singularity.json").read_text())["textures"]["layer0"] == "pinkkicore:item/pink_singularity"
item = Image.open(HERE/"pink_singularity.png")
assert item.size == (32,32) and item.getchannel("A").getextrema() == (0,255)
images = re.findall(r'<img alt="" src="([^"]+)">',html)
items = HERE.parents[1]/"versions/1.20.1/src/main/resources/assets/pinkkicore/textures/item"
assert [embedded(src) for src in images] == [p.read_bytes() for p in (
    items/"guaba.png", items/"guaba_soul.png", items/"pink_ingot.png", HERE/"pink_singularity.png")]
print(f"PASS {len(bb['elements'])} parts, bounds, all UVs, coplanar faces, embedded assets and item model")
