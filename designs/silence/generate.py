"""Build the Slim NPC project and the two 16×16 item sprites from their source pixels."""
import base64
import json
from pathlib import Path
from shutil import copyfile

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
TEXTURES = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore/textures'
WIKI = ROOT / 'wiki/public/images'


def sprite(name, rows):
    colors = {'#': '#100f15', 'd': '#201f26', 'm': '#32313b', 'l': '#4d4b58', 'h': '#74727d'}
    image = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        assert len(row) <= 16
        for x, pixel in enumerate(row):
            if pixel != '.':
                image.putpixel((x, y), (*bytes.fromhex(colors[pixel][1:]), 255))
    path = TEXTURES / 'item' / (name + '.png')
    image.save(path)
    copyfile(path, WIKI / path.name)


sprite('silence_core', [
    '', '', '......####', '....##mllm##', '...#mlllmmd#', '..#mllmmddd##',
    '..#mllmmdmdd#', '..#mmmmddddd##', '..#mmdddmdddd#', '..##mddddddd##',
    '...#ddddddd##', '...##ddddd##', '.....##dd##', '.......###',
])
sprite('silent_blade', [
    '', '..............h', '.............lh', '............mhl', '...........mlld',
    '..........mdlm', '.........mdlm', '........mdlm', '.....m..dlm', '.....lmmdm',
    '......mll', '.....md#mm', '....mdd#.m', '...mdd#', '..#ll#', '...##',
])

# Use the actual six base cuboids and Slim UV layout already used by the NPC renderer.
project = json.loads((HERE.parent / 'guaba_yingrong/guaba_yingrong-review.bbmodel').read_text())
project['name'] = project['model_identifier'] = 'silence_mo_gan'
project['elements'] = [cube for cube in project['elements'] if 'Layer' not in cube['name']]
ids = {cube['uuid'] for cube in project['elements']}


def trim_children(group):
    group['children'] = [child for child in group['children'] if isinstance(child, dict) or child in ids]
    for child in group['children']:
        if isinstance(child, dict):
            trim_children(child)


for group in project['outliner']:
    trim_children(group)
for group in project['groups']:
    group['rotation'] = [0, 0, 0]

skin = Image.new('RGBA', (64, 64))
draw = ImageDraw.Draw(skin)
for cube in project['elements']:
    for face in cube['faces'].values():
        x0, y0, x1, y1 = face['uv']
        draw.rectangle((min(x0, x1), min(y0, y1), max(x0, x1)-1, max(y0, y1)-1), fill=(10, 10, 10, 255))
path = TEXTURES / 'entity/silence_mo_gan.png'
skin.save(path)
uri = 'data:image/png;base64,' + base64.b64encode(path.read_bytes()).decode()
project['textures'][0].update(name=path.name, source=uri)
(HERE / 'silence_mo_gan.bbmodel').write_text(json.dumps(project, indent=2, ensure_ascii=False) + '\n')
payload = json.dumps({'elements': project['elements'], 'texture': uri}, separators=(',', ':'))
(HERE / 'review.html').write_text((HERE / 'review-template.html').read_text().replace('/*ASSET*/null', payload))

for kind, name in [('entity', 'silence_guaba_dragon'), ('item', 'silence_guaba_dragon_egg')]:
    png = HERE.parent / 'guaba-dragon/textures' / (name + '.png')
    copyfile(png, TEXTURES / kind / png.name)
    if kind == 'item':
        copyfile(png, WIKI / png.name)
