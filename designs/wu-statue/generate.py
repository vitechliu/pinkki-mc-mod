"""Build the single-block Statue of Wu and its local, offline preview."""
import base64
import json
from pathlib import Path
import re
import runpy
import uuid

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
tools = runpy.run_path(str(HERE.parent / 'zhang-galgame/generate.py'))
export = tools['block']
export.__globals__.update(HERE=HERE, uid=lambda name: str(uuid.uuid5(uuid.NAMESPACE_URL, 'pinkkicore/wu/' + name)))
assets = tools['ASSETS']
name = 'wu_statue'


def atlas():
    # Polished rose metal, oxidized recesses and jade cabochons. 32 px per UV tile.
    tex = Image.new('RGBA', (128, 128))
    colors = [
        ('#452739', '#825069', '#271b2b'), ('#824559', '#be7282', '#502d44'),
        ('#bc6672', '#e69a91', '#854156'), ('#da8c82', '#ffc3a6', '#a85462'),
        ('#fac78b', '#ffefd0', '#ad6757'), ('#2ece99', '#b1ffe1', '#118071'),
        ('#69384a', '#92526a', '#44263d'), ('#d88980', '#ffb29c', '#ab5d66'),
    ]
    for i, color in enumerate(colors):
        tools['swatch'](tex, i, *color, mottled=i in (0, 1, 2, 3, 6))
    # Low brows, closed eyes and a small inset gem. All drawn in the north-facing tile.
    def panel(index, rect, color):
        x, y, _, _ = tools['tile'](index)
        x0, y0, x1, y1 = rect
        ImageDraw.Draw(tex).rectangle((x+x0, y+y0, x+x1, y+y1), fill=color)
    panel(7, (0, 0, 31, 5), '#a65362')
    panel(7, (0, 5, 3, 19), '#ad5966')
    panel(7, (28, 5, 31, 19), '#ad5966')
    for x in [5, 19]:
        panel(7, (x, 14, x+7, 16), '#923f55')
        panel(7, (x, 18, x+7, 19), '#522b42')
        panel(7, (x, 20, x+7, 20), '#f6b299')
    for i, color in enumerate(['#773d4c', '#ffd395', '#2ba688', '#95ffd2']):
        panel(7, (12+i, 3+i, 19-i, 10-i), color)
    panel(7, (13, 24, 18, 25), '#924455')
    panel(7, (10, 29, 21, 31), '#ae5863')
    return tex


def generate():
    parts = []
    def box(label, start, end, color, **faces):
        parts.append((label, start, end, {'all': color, **faces}))

    box('plinth', [1,0,1], [15,1,15], 0)
    box('gilded seam', [1.4,1,1.4], [14.6,1.25,14.6], 4)
    box('upper step', [1.75,1.25,1.75], [14.25,2,14.25], 1)
    for i in range(5):
        x = 3.55 + i * 2
        box('seal '+str(i+1), [x,.35,.88], [x+.9,1.24,1.05], 5)
    box('seat', [4,2,8], [12,5.5,13.4], 0, up=1)
    box('seat cap', [3.65,5.5,7.6], [12.35,6.2,13.7], 6)
    box('folded robe', [5,6.2,8.4], [11,7.7,12.6], 1)
    box('right thigh', [8.2,6,4.3], [11,7.9,10.1], 2, up=3)
    box('left thigh', [4.75,5.65,5.5], [7.6,7.55,9.9], 2, up=3)
    box('right shin', [8.6,3.1,4.7], [10.9,6,6.9], 2)
    box('left shin', [4.8,3.1,6], [7.1,5.65,8], 2)
    box('right foot', [8.45,2,3.15], [11.15,3.1,7], 3)
    box('left foot', [4.55,2,4.55], [7.3,3.1,8.15], 3)
    # The back slopes forwards in steps. The right elbow rests on the raised knee.
    box('waist', [5.4,7.7,8], [10.6,9,12.1], 1)
    box('belt', [5.25,8,7.9], [10.75,8.4,12.2], 4)
    box('chest', [5.2,9,7], [10.8,10.75,11.65], 2)
    box('shoulders', [4.35,10.1,6.25], [11.65,11.6,10.9], 2, up=3)
    box('neck', [6.5,11.6,6.5], [9.5,12.35,9.6], 1)
    box('head', [5.65,11.65,3.9], [10.35,15.65,8.85], 3, north=7)
    box('hair', [5.45,15.3,3.7], [10.55,16,9.1], 1, up=2)
    box('nape', [5.55,12.75,8.85], [10.45,15.3,9.05], 1)
    box('left upper arm', [3.45,8.3,6.7], [5.2,11.1,9.65], 2)
    box('left elbow', [3.55,7.55,5.1], [5.45,9.1,7.5], 2)
    box('resting hand', [4.25,7.6,4.4], [7.4,8.65,6.15], 3)
    box('right upper arm', [10.5,8.9,5.7], [12.45,11.4,8.6], 2, up=3)
    box('right elbow', [9.8,7.9,4.65], [12.15,9.55,6.65], 2)
    box('raised forearm', [9.15,8.45,3.7], [10.95,10.65,5.45], 3)
    box('bracelet', [9,10.25,3.55], [11.05,10.7,5.6], 4)
    box('thumb', [8.3,10.7,3.8], [10.25,11.65,5.55], 2)
    box('chin on knuckles', [7.2,10.85,2.95], [9.8,12.05,4.3], 3)
    box('ring', [8,10.78,2.84], [8.55,12.12,3.6], 5)
    payload = export(name, parts, atlas(), gui_rotation=(22, 210, 0))
    template = (HERE.parent/'zhang-galgame/review-template.html').read_text()
    template = template.replace('张家与旮旯', '伍神像 · 沉思').replace("model('zhang')", "model('wu_statue')")
    template = re.sub(r'<label>模型 .*?</label>', '<select id="galgame-model" hidden><option value="wu_statue">伍神像</option></select><p>拖动旋转 · 滚轮缩放</p>', template)
    template = template.replace('Math.max(29,data.height*modelScale*1.68)', 'data.height*2.25')
    template = template.replace('__GALGAME_ASSETS__', json.dumps({name: payload}, separators=(',', ':')))
    (HERE/'review.html').write_text(template)


def validate():
    model = json.loads((assets/'models/block/wu_statue.json').read_text())
    project = json.loads((HERE/'wu_statue.bbmodel').read_text())
    preview = json.loads(re.search(r'id="galgame-payload" type="application/json">(.*?)</script>',
                                    (HERE/'review.html').read_text())[1])[name]
    image = assets/'textures/block/wu_statue.png'
    assert Image.open(image).size == (128, 128)
    for data in (project['textures'][0]['source'], preview['texture']):
        assert base64.b64decode(data.split(',')[1]) == image.read_bytes()
    assert preview['model'] == model and model['display'] == project['display']
    assert len(set(project['outliner'])) == len(model['elements']) == len(project['elements'])
    for cube, bb in zip(model['elements'], project['elements']):
        assert bb['uuid'] in project['outliner']
        assert all(cube[k] == bb[k] for k in ('from', 'to', 'name'))
        assert all(0 <= a < b <= 16 for a,b in zip(cube['from'], cube['to']))
        for side in tools['FACES']:
            face = cube['faces'][side]
            assert face['texture'] == '#atlas' and all(0 <= uv <= 16 for uv in face['uv'])
            assert bb['faces'][side]['uv'] == [v*8 for v in face['uv']]
    print('PASS Wu statue', len(project['elements']), 'cubes, geometry, UV, atlas, display and preview')


if __name__ == '__main__':
    import sys
    if '--check' not in sys.argv:
        generate()
    validate()
