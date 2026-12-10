"""Draw the original sprites and apply the vanilla baby zombie proportions to the review rig."""
import base64
import json
from pathlib import Path
from random import Random
from shutil import copyfile

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
TEX = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore/textures'
WIKI = ROOT / 'wiki/public/images'
skin = Image.new('RGBA', (64, 64))
draw = ImageDraw.Draw(skin)
red = ['#ab293b', '#bd3540', '#b12a3d', '#bb313d', '#9e253c']
rng = Random(25)
for x, y, width, height in [(0, 0, 32, 16), (16, 16, 24, 16), (40, 16, 16, 16), (0, 16, 16, 16)]:
    for yy in range(y, y + height):
        for xx in range(x, x + width):
            draw.point((xx, yy), fill=rng.choice(red))

# Obsidian mantle, brass clasp and cuffs, cloven boots.
draw.rectangle((16, 16, 39, 22), fill='#422438')
draw.polygon([(20, 22), (27, 22), (24, 26)], fill='#56283d')
draw.line((17, 28, 39, 28), fill='#3c2334', width=2)
draw.rectangle((23, 28, 24, 29), fill='#dfa05b')
draw.rectangle((40, 16, 55, 21), fill='#54283a')
draw.line((40, 28, 55, 28), fill='#f6a75f')
draw.rectangle((0, 16, 15, 24), fill='#4a2737')
draw.rectangle((0, 28, 15, 31), fill='#382334')
draw.line((4, 29, 6, 31), fill='#714052')

# Ochre horn markings, molten eyes and small ivory fangs, on the actual head UV.
face = ['hrrddrrh', 'rhrddrhr', 'drrhhrrd', 'xddrrddx',
        'xyyrryyx', 'rrrddrrr', 'rdwwwwdr', 'rrfrrfrr']
palette = dict(h='#ffad6b', r='#bb3441', d='#8c2337', x='#371e30',
               y='#ffe697', w='#542035', f='#ffcf9b')
for y, row in enumerate(face):
    assert len(row) == 8
    for x, pixel in enumerate(row):
        draw.point((8+x, 8+y), fill=palette[pixel])
for x in [1, 17, 25]:
    draw.line((x, 9, x+3, 12), fill='#78273d')
skin.save(TEX / 'entity/yue_tian_han.png')
icon = Image.new('RGBA', (16, 16))
icon.paste(skin.crop((8, 8, 16, 16)).resize((14, 14), Image.Resampling.NEAREST), (1, 1))
icon.save(TEX / 'item/advancement/yue_tian_han.png')

def save_item(name, image):
    path = TEX / 'item' / (name + '.png')
    image.save(path)
    copyfile(path, WIKI / path.name)

skewer = Image.new('RGBA', (16, 16))
pen = ImageDraw.Draw(skewer)
pen.line((1, 15, 15, 1), fill='#733e29', width=2)
pen.line((1, 14, 14, 1), fill='#efb75f')
for x, y, edge, base, glint in [(5, 10, '#783449', '#de525b', '#ffab79'),
                                 (8, 7, '#386347', '#76a442', '#cbe574'),
                                 (11, 4, '#a05b33', '#ec9f39', '#ffe289')]:
    pen.polygon([(x-2,y-1),(x-1,y-3),(x+2,y-1),(x+3,y+1),(x+1,y+3),(x-2,y+1)], fill=edge)
    pen.polygon([(x-1,y-2),(x+1,y-1),(x+2,y+1),(x+1,y+2),(x-1,y)], fill=base)
    pen.line((x-1,y-2,x+1,y-1), fill=glint)
save_item('chuan_zi', skewer)
bracelet = Image.new('RGBA', (16, 16))
pen = ImageDraw.Draw(bracelet)
pen.ellipse((1, 3, 14, 13), fill='#803453')
pen.ellipse((2, 3, 13, 11), fill='#ee83a5')
pen.ellipse((4, 5, 11, 9), fill='#b24e77')
pen.ellipse((4, 6, 11, 9), fill=(0, 0, 0, 0))
pen.line((4, 4, 7, 4), fill='#ffcfda')
pen.polygon([(11,8),(14,9),(13,12),(11,13),(9,11)], fill='#be5573')
pen.polygon([(11,8),(13,9),(12,11),(10,11),(10,9)], fill='#ffd4c3')
pen.point((11,9),fill='#fff3d5')
save_item('counter_bracelet', bracelet)

project = json.loads((HERE.parent/'silence/silence_mo_gan.bbmodel').read_text())
project['name'] = project['model_identifier'] = 'yue_tian_han'
project['meta']['box_uv'] = False
elements = project['elements']
for e in elements:
    name = e['name']
    e['box_uv'] = False
    if 'Arm' in name:
        if name.startswith('Right'):
            e['to'][0] = 8
        else:
            e['from'][0] = -8
    if 'Arm' in name or 'Leg' in name:
        # Vanilla HumanoidModel mirrors the right-limb UVs for the left limbs.
        u = 40 if 'Arm' in name else 0
        for side, delta in [('east',0),('north',4),('west',8),('south',12)]:
            e['faces'][side]['uv'] = [u+delta,20,u+delta+4,32]
        e['faces']['up']['uv'] = [u+8,20,u+4,16]
        e['faces']['down']['uv'] = [u+12,16,u+8,20]
        if name.startswith('Left'):
            faces = e['faces']
            faces['east'], faces['west'] = faces['west'], faces['east']
            for f in faces.values():
                uv = f['uv']
                uv[0], uv[2] = uv[2], uv[0]
    for key in ['from','to']:
        x,y,z = e[key]
        e[key] = [x*.75,(y-24)*.75+12,z*.75] if name=='Head' else [x*.5,y*.5,z*.5]
for group in project['groups']:
    group['origin'] = [v*.5 for v in group['origin']]
uri = 'data:image/png;base64,' + base64.b64encode((TEX/'entity/yue_tian_han.png').read_bytes()).decode()
project['textures'][0].update(name='yue_tian_han.png', source=uri)
(HERE/'yue_tian_han.bbmodel').write_text(json.dumps(project, indent=2, ensure_ascii=False)+'\n')
template = (HERE.parent/'silence/review-template.html').read_text()
template = template.replace('默感', '牢寒').replace('纯黑人形 · Slim', '红色恶魔涂装 · 小僵尸').replace('mo-gan-review','yue-tian-han-review')
template = template.replace('y=p[1]-16','y=p[1]-9').replace('w/46,h/40','w/28,h/24')
payload = json.dumps(dict(elements=elements, texture=uri), separators=(',', ':'))
(HERE/'review.html').write_text(template.replace('/*ASSET*/null', payload))
