"""Apply the supplied skin to the project's 12-part slim player review rig."""
import base64
import json
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
skin = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore/textures/entity/ink_pasta.png'
project = json.loads((HERE.parent/'guaba_yingrong/guaba_yingrong-review.bbmodel').read_text())
project['name'] = project['model_identifier'] = 'ink_pasta'
for group in project['groups']:
    group['rotation'] = [0, 0, 0]
texture = 'data:image/png;base64,' + base64.b64encode(skin.read_bytes()).decode()
project['textures'][0].update(name=skin.name, source=texture)
(HERE/'ink_pasta.bbmodel').write_text(json.dumps(project, ensure_ascii=False, indent=2)+'\n')

# The game and Blockbench expand the jacket, sleeves and hat by their inflate values.
elements = []
for part in project['elements']:
    inflate = part.get('inflate', 0)
    elements.append({'from':[v-inflate for v in part['from']], 'to':[v+inflate for v in part['to']],
                     'faces':part['faces']})
template = (HERE.parent/'silence/review-template.html').read_text()
template = template.replace('默感', '墨汁噫麵').replace('纯黑人形 · Slim', '细臂皮肤 · 含外层').replace('mo-gan-review', 'ink-pasta-review')
# Shade the drawn pixels only, preserving the transparent areas of the overlay.
template = template.replace('ctx.drawImage(img,', 'ctx.filter=name==="up"?"none":name==="north"||name==="south"?"brightness(92%)":"brightness(80%)";ctx.drawImage(img,')
start = template.index('  ctx.fillStyle=name')
template = template[:start] + template[template.index('ctx.restore();', start):]
payload = json.dumps({'elements':elements, 'texture':texture}, separators=(',', ':'))
(HERE/'review.html').write_text(template.replace('/*ASSET*/null', payload))
