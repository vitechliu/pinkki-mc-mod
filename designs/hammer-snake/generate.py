"""Build the Hammer Snake, its skin sprite and the offline model review."""
import json
import math
from pathlib import Path
import runpy

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
exporter = runpy.run_path(str(HERE.parent / "niumo/generate.py"))
cube = exporter["cube"]
NAME = "hammer_snake"
REST_YAW = (5, 15, 25, 27, 24, 23, 20, 14)
CREAM, ROSE, STRIPE, FLANK, DARK, GLINT, BLUSH, MOUTH = range(8)


def atlas():
    image = Image.new("RGBA", (128, 128))
    colors = ["#fff0e1", "#e8a4a9", "#e3a0ac", "#eab2b2",
              "#332938", "#fff9f2", "#dc909b", "#995a71"]
    for index, color in enumerate(colors):
        tile = Image.new("RGB", (16, 16), color)
        draw = ImageDraw.Draw(tile)
        if index == STRIPE:
            draw.polygon([(0,3),(4,4),(7,6),(12,6),(15,4),(15,7),
                          (12,9),(8,9),(5,8),(2,6),(0,6)], fill="#b57d97")
            draw.line([(7,7),(11,7),(13,6)], fill="#ae7894")
            draw.line([(1,11),(4,12),(5,12)], fill="#f0b9b8")
        if index == FLANK:
            draw.polygon([(5,0),(11,0),(10,3),(8,5),(7,4)], fill="#c68ba0")
            draw.rectangle((0,12,15,15), fill="#f5c9c0")
            draw.line([(4,11),(6,10),(7,10)], fill="#f5c9c0")
        if index == CREAM:
            draw.rectangle((0,12,15,15), fill="#f4dfd2")
        x,y,*_ = exporter["tile"](index)
        image.paste(tile.resize((32,32), Image.Resampling.NEAREST), (x,y))
    return image


def model_parts():
    parts = [("root", None, [0,0,0], []),
             ("neck", "root", [0,3,-2], [
                 cube("neck scales", [-2.65,1.55,-7], [5.3,3.9,5.6], FLANK, up=ROSE),
                 cube("throat", [-2.4,.8,-7], [4.8,1.4,5.6], CREAM)]),
             ("head", "neck", [0,4,-6.2], [
                 cube("crown", [-3.25,4.1,-11.7], [6.5,3.25,5.9], ROSE),
                 cube("forehead", [-2.75,6.95,-11.4], [5.5,.85,5.4], ROSE),
                 cube("snout", [-2.8,4.25,-12.65], [5.6,2.35,2.8], ROSE),
                 cube("lip", [-2.5,4.13,-12.35], [5,.45,3.4], MOUTH)]),
             ("jaw", "head", [0,4.7,-6.8], [
                 cube("cheeks", [-3.05,2.75,-11.6], [6.1,1.8,5.9], CREAM),
                 cube("chin", [-2.55,2.95,-12.5], [5.1,1.45,2.15], CREAM)])]
    head = parts[2][3]
    for side in (-1, 1):
        # Small stepped eye silhouettes wrap the front corners of the face.
        eye_x = 2.3 if side == 1 else -3.38
        head.extend([
            cube(f"eye {side}", [eye_x,5.85,-11.85], [1.08,1.32,1.05], DARK),
            cube(f"eye edge {side}", [eye_x+.10,7.12,-11.72], [.88,.16,.82], DARK),
            cube(f"eye light {side}", [eye_x+.32,6.65,-11.88], [.39,.40,.1], GLINT),
            cube(f"side glint {side}", [3.36 if side==1 else -3.40,6.65,-11.62], [.04,.35,.31], GLINT),
            cube(f"cheek spot {side}", [3.20 if side==1 else -3.32,4.82,-10.75], [.12,.33,1.02], BLUSH),
            cube(f"nostril {side}", [side*1.6-.22,5.65,-12.69], [.44,.3,.11], MOUTH)])
    # Overlap adjacent rings so the joint stays closed when the spine bends.
    segments = [(0,-2.8,0,6.8,5.6),(.45,.7,0,7.5,5.8),
                (.95,4.2,.05,7.15,5.4),(1.15,7.7,.15,6.25,4.8),
                (.55,11.2,.35,4.95,3.95),(-.25,14.7,.75,3.45,2.95),
                (-.85,18.0,1.55,2.1,1.9),(-1.1,20.7,2.6,1.2,1.3)]
    parent = "root"
    for i,(x,z,y,width,height) in enumerate(segments):
        name = f"spine_{i+1}"
        depth = 4.6 if i < 6 else 3.65-i%2*.95
        pieces = [cube("belly", [x-width*.44,y,z], [width*.88,height*.31,depth], CREAM),
                  cube("flanks", [x-width*.5,y+height*.23,z], [width,height*.55,depth], FLANK),
                  cube("back", [x-width*.43,y+height*.72,z+.05], [width*.86,height*.28,depth-.12],
                       ROSE, up=STRIPE if i < 6 else ROSE)]
        parts.append((name, parent, [x,y+height*.5,z+.5], pieces))
        parent = name
    return parts


def rotations(pairs):
    return {"rotation": {str(t): xyz for t,xyz in pairs}}


def motions():
    motions = {}
    for name, period, amplitude in [("idle",2.4,2.5),("slither",.6,16)]:
        bones = {}
        for i in range(8):
            frames = []
            for step in range(9):
                phase = math.tau*step/8 - i*1.02
                uncoil = REST_YAW[i]*.85 if name == "slither" else 0
                yaw = round(amplitude*math.sin(phase) - uncoil, 3)
                frames.append((round(period*step/8,3), [0,yaw,0]))
            bones[f"spine_{i+1}"] = rotations(frames)
        bones["neck"] = rotations([(0,[-2,-4,0]),(period/2,[-5,4,0]),(period,[-2,-4,0])])
        motions[name] = dict(loop=True,animation_length=period,bones=bones)
    # Draw back, open the jaw, then snap shut at tick five.
    bones = {"neck": rotations([(0,[0,0,0]),(.15,[-24,16,0]),(.25,[0,-3,0]),(.45,[0,0,0])]),
             "head": rotations([(0,[0,0,0]),(.15,[8,-12,0]),(.25,[5,2,0]),(.45,[0,0,0])]),
             "jaw": rotations([(0,[0,0,0]),(.15,[28,0,0]),(.20,[24,0,0]),(.25,[0,0,0])])}
    bones["neck"]["position"] = {"0":[0,0,0],"0.15":[0,.3,1],"0.25":[0,0,-1.4],"0.45":[0,0,0]}
    motions["bite"] = dict(loop=False,animation_length=.45,bones=bones)
    return {f"animation.{NAME}.{key}": value for key,value in motions.items()}


def skin_icon():
    image = Image.new("RGBA",(16,16))
    draw = ImageDraw.Draw(image)
    draw.polygon([(1,11),(3,6),(5,5),(6,2),(10,1),(14,3),(14,7),
                  (12,9),(11,12),(7,14),(3,14),(1,13)],fill="#805469")
    draw.polygon([(2,11),(4,7),(6,6),(7,3),(10,2),(13,3),(13,7),
                  (11,9),(10,11),(6,13),(3,13)],fill="#e5a0aa")
    draw.line([(4,8),(6,9),(8,9),(11,7)],fill="#b47a94",width=2)
    draw.line([(6,5),(8,6),(11,5),(12,4)],fill="#bb8198")
    draw.polygon([(2,11),(5,11),(7,12),(9,11),(7,13),(4,14),(2,13)],fill="#ffe6d5")
    draw.line([(2,11),(5,11),(6,12)],fill="#fff6e7")
    for path in (exporter["ASSETS"]/"textures/item", exporter["WIKI"]):
        image.save(path/"snake_skin.png")


if __name__ == "__main__":
    data = exporter["mob"](NAME, atlas(), model_parts(), 8, animations=motions(),
                           project_dir=HERE, asset_folder="entity",
                           rest_rotations={f"spine_{i+1}": [0,yaw,0] for i,yaw in enumerate(REST_YAW)})
    template = (HERE/"review-template.html").read_text()
    (HERE/"review.html").write_text(template.replace("__SNAKE_ASSET__",json.dumps(data,separators=(",",":"))))
    skin_icon()
