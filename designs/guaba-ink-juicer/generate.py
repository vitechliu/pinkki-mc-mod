"""Build the ink juicer's Java model, Blockbench project, preview and Wiki icon."""
import base64
import json
import random
import sys
import uuid
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
ASSETS = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore'
NAME = 'guaba_ink_juicer'
sys.path.insert(0, str(HERE.parent))
from render_block_icon import render_icon

# Each 16-pixel tile is a separate material. Keep the ink cavity visibly darker than its lip.
palette = ['#604066', '#875779', '#b483a0', '#342b44', '#201a32', '#f6d395', '#ffeec7', '#d5a4aa']
rng = random.Random(1718)
atlas = Image.new('RGBA', (64, 64), palette[0])
draw = ImageDraw.Draw(atlas)
for index, color in enumerate(palette):
    x0, y0 = (index % 4) * 16, (index // 4) * 16
    rgb = bytes.fromhex(color[1:])
    for y in range(16):
        for x in range(16):
            noise = rng.choice([-4, -2, 0, 0, 2, 4])
            if index in (0, 1, 2) and (x - y // 3) % 13 == 0 and 2 <= y % 8 <= 4:
                noise += 12
            draw.point((x0+x, y0+y), fill=tuple(c+noise for c in rgb))

elements = []
def cube(name, start, end, tile):
    u, v = tile % 4 * 4, tile // 4 * 4
    faces = {side: {'uv': [u, v, u+4, v+4], 'texture': '#skin'}
             for side in ('north', 'south', 'west', 'east', 'up', 'down')}
    elements.append({'name': name, 'from': start, 'to': end, 'faces': faces})

cube('Mantle', [1, 3, 2], [15, 13, 15], 0)
cube('Crown', [2, 13, 3], [14, 15, 14], 1)
cube('Crown ridge', [4, 15, 5], [12, 16, 12], 2)
# Eight short arms splay out from under the mantle, leaving the spout clear.
for n, (x, z, width, depth) in enumerate([(0,2,3,4),(0,8,3,4),(1,13,4,3),(6,13,4,3),
                                        (11,13,4,3),(13,8,3,4),(13,2,3,4),(6,1,4,4)]):
    cube(f'Arm {n+1}', [x,0,z], [x+width,3,z+depth], 1)
    cube(f'Sucker {n+1}', [x+1,0.6,z-0.1], [x+2,1.6,z+0.1], 7)
# Raised lips surround a recessed black opening on the north face.
cube('Mouth shadow', [4,4,1.6], [12,9,2], 4)
cube('Upper lip', [3,9,0], [13,10.5,2], 2)
cube('Lower lip', [3,2.5,0], [13,4,2], 1)
cube('Left lip', [2,4,0], [4,9,2], 1)
cube('Right lip', [12,4,0], [14,9,2], 1)
for x in (2, 11):
    cube(f'Eye {x}', [x,10.6,1.55], [x+3,12.7,2], 5)
    cube(f'Pupil {x}', [x+1,10.8,1.3], [x+2,12.5,1.55], 3)
    cube(f'Glint {x}', [x+1,12,1.2], [x+1.5,12.5,1.3], 6)

model = {'parent':'minecraft:block/block', 'textures':{'skin':'pinkkicore:block/'+NAME, 'particle':'#skin'},
         'elements':elements, 'display':{'gui':{'rotation':[30,225,0], 'scale':[0.625]*3}}}
def write_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n')

texture = ASSETS / f'textures/block/{NAME}.png'
atlas.save(texture)
uri = 'data:image/png;base64,' + base64.b64encode(texture.read_bytes()).decode()
write_json(ASSETS / f'models/block/{NAME}.json', model)
def uid(key):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, NAME+'/'+key))

parts = []
for e in elements:
    parts.append({**e, 'uuid':uid(e['name']), 'type':'cube', 'origin':[8,0,8], 'box_uv':False, 'autouv':0,
                  'faces':{f:{'uv':[v*4 for v in face['uv']], 'texture':0} for f,face in e['faces'].items()}})
write_json(HERE / f'{NAME}.bbmodel', {
    'meta':{'format_version':'4.10', 'model_format':'java_block', 'box_uv':False},
    'name':'瓜巴墨囊榨汁机', 'model_identifier':NAME, 'resolution':{'width':64,'height':64},
    'elements':parts, 'outliner':[p['uuid'] for p in parts], 'display':model['display'],
    'textures':[{'name':NAME+'.png','id':'0','uuid':uid('texture'),'source':uri,'mode':'bitmap',
                 'width':64,'height':64,'uv_width':64,'uv_height':64}]})
template = (HERE.parent/'guaba-charging-station/review-template.html').read_text()
template = template.replace('瓜巴充电桩', '瓜巴墨囊榨汁机').replace('附魔台座 · 三向铜针 · 4/5 格高','北面出墨口 · 章鱼头与八条短腕')
payload = json.dumps({'model':model, 'texture':uri}, ensure_ascii=False, separators=(',',':'))
(HERE/'review.html').write_text('<!doctype html><meta charset="utf-8"><title>瓜巴墨囊榨汁机</title>\n'
    + template.replace('/*ASSET*/null',payload))
render_icon(model, lambda _: atlas).save(ROOT / f'wiki/public/images/{NAME}.png')
