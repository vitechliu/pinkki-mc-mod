"""Sixfold crystal parasols. Rebuild Forge OBJ, Blockbench, WebGL and inventory assets together."""
import base64
from collections import defaultdict
from io import BytesIO
import json
from math import cos, sin, radians, sqrt
from pathlib import Path
import re
import sys
import uuid

from PIL import Image, ImageColor, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
ASSETS = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore'
MODELS = ASSETS / 'models/parasol'
WIKI = ROOT / 'wiki/public/images'
SOURCE = ROOT / 'versions/1.20.1/src/main/java/io/github/vitech/pinkkicore/forge/client/ParasolRenderer.java'
IDS = ['rikka_parasol', 'rikka_parasol_2', 'rikka_parasol_3']
OUTPUT = {}
# Each row in the atlas has four 32 px tiles. Rows 0/1 are solid metal and frost,
# row 2 is transparent ice, row 3 treats the crystal edges as polished bevels.
PALETTES = [
    '426582 6094b2 98d7e6 c7f7ff 88adcb d2e8f9 e6ffff ffffff 6db2d5 8cdee9 b6ecff e5fcff 549ccc 83d8f7 bcfbff fbffff',
    '141542 283477 46599e 7b95d4 5576b0 97b7eb e2f5ff ffffff 3d6aba 70b5e9 96e6fa d8f6ff 2543af 1b9cdb 46f3ff e1ffff',
    '191c41 393667 5c5889 999ac6 717cae afc4e3 e7f5ff ffffff 5561ad 849ada a6d6eb e2fcff 414880 7a8dd0 a5e9fa f5ffff',
]
ALPHA = [255,255,250,248,255,255,255,255, 162,125,99,132, 224,200,191,215]


def png(im):
    data = BytesIO()
    im.save(data, format='PNG')
    return data.getvalue()


def uri(im):
    return 'data:image/png;base64,' + base64.b64encode(png(im)).decode()


def save(path, value):
    if isinstance(value, Image.Image):
        value = png(value)
    if isinstance(value, dict):
        value = json.dumps(value, ensure_ascii=False, separators=(',', ':'), allow_nan=False) + '\n'
    OUTPUT[path] = value.encode() if isinstance(value, str) else value


def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL, 'pinkkicore/rikka/' + name))


def atlas(palette):
    im = Image.new('RGBA', (128,128))
    for tile, color in enumerate(palette.split()):
        rgb = ImageColor.getrgb('#'+color)
        for y in range(32):
            for x in range(32):
                # Pixel-stepped, diagonal reflections leave clear areas between bevel and spine.
                u, v = x//2, y//2
                shine = (u+v*2) % 21
                tone = (u-8)//3*3 + (7-v)//3*3
                if tile >= 8:
                    tone += 29 if shine == 8 else 11 if shine in (7, 9, 14) else 0
                a = ALPHA[tile]
                if tile >= 8 and y >= 29:
                    tone, a = (66 if y == 29 else -35), 240
                if tile >= 12 and (u,v) in ((7,7),(7,8),(6,8),(8,8),(7,9)):
                    tone, a = 75, 250
                im.putpixel((tile%4*32+x,tile//4*32+y),
                            tuple(max(0,min(255,k+tone)) for k in rgb)+(a,))
    return im


def add(a,b): return tuple(x+y for x,y in zip(a,b))
def sub(a,b): return tuple(x-y for x,y in zip(a,b))
def mul(a,k): return tuple(x*k for x in a)
def dot(a,b): return sum(x*y for x,y in zip(a,b))
def cross(a,b): return (a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0])
def unit(a): return mul(a,1/sqrt(dot(a,a)))
def center(points): return tuple(sum(x)/len(points) for x in zip(*points))


def uv(tile, n):
    assert 0 <= tile < 16 and n in (3,4)
    x,y = tile%4*32, tile//4*32
    corners = [(2,30),(30,30),(16,2)] if n==3 else [(2,30),(30,30),(30,2),(2,2)]
    return [(x+a,y+b) for a,b in corners]


class Mesh:
    def __init__(self):
        self.parts = defaultdict(list)

    def face(self, label, vertices, tile, inside):
        a,b,c = vertices[:3]
        normal = cross(sub(b,a),sub(c,a))
        assert dot(normal,normal)>1e-10, (label, vertices)
        if dot(normal,sub(a,inside))<0:
            vertices = [b,a,c] if len(vertices)==3 else vertices[::-1]
        self.parts[label].append((vertices,tile))

    def crystal(self, label, points, axis, depth, colors=(9,11,10,8)):
        # Two real pyramids sharing a girdle, so the reverse is also faceted and lit.
        mid = center(points)
        for side in [1,-1]:
            peak = add(mid,mul(unit(axis),side*depth))
            for i,a in enumerate(points):
                b = points[(i+1)%len(points)]
                self.face(label,[a,b,peak],colors[(i if side==1 else -1-i)%len(colors)],mid)

    def rod(self, label, path, widths, colors=(1,3,6,2), ref=(0,0,1)):
        # Four-sided rail with mitred corners and variable cross section.
        rings = []
        for i,p in enumerate(path):
            tangent = unit(sub(path[min(i+1,len(path)-1)],path[max(i-1,0)]))
            r = widths[i] if isinstance(widths,list) else widths
            x = unit(cross(tangent,ref))
            z = cross(tangent,x)
            rings.append([add(p,mul(add(mul(x,a),mul(z,b)),r/2)) for a,b in [(1,1),(-1,1),(-1,-1),(1,-1)]])
        for i,(a,b) in enumerate(zip(rings,rings[1:])):
            mid = center([path[i],path[i+1]])
            for j in range(4):
                self.face(label,[a[j-1],a[j],b[j],b[j-1]],colors[j],mid)
        for ring,segment in [(rings[0],path[:2]),(rings[-1],path[-2:])]:
            self.face(label,ring,colors[2],center(segment))

    def drop(self, label, x,y,z,w,h, colors=(13,15,14,12)):
        self.crystal(label,[(x,y+h,z),(x+w,y,z),(x,y-h,z),(x-w,y,z)],(0,0,1),w*.66,colors)

    def plate(self, label, outline, height, slope, depth, colors=(9,11,10,8)):
        self.crystal(label,[(x,height-z*slope,z) for x,z in outline],(0,1,slope),depth,colors)

    def rail(self, label, line, height, slope, width, colors):
        self.rod(label,[(x,height-z*slope,z) for x,z in line],width,colors,(0,1,0))


SILVER = (4,6,7,5)
FROST = (2,3,7,6)
INDIGO = (0,1,5,2)
BLUE = (0,2,6,4)
CLEAR = (10,11,9,10)
GEM = (12,14,15,13)


def petal_parasol(stem,p):
    # Slender shaft with two collars and a freely hanging lozenge. No crook.
    stem.rod('reed',[(0,-9.3,0),(0,12.4,0)],.46,(0,2,6,1))
    stem.rod('ferrule',[(0,-9.55,0),(0,-9.2,0),(0,-8.85,0)],[.44,.94,.5],FROST)
    stem.drop('pendant',0,-10.78,0,1.01,1.38)
    stem.drop('socket',0,11.86,0,1.44,1.1)
    stem.rod('needle',[(0,11.9,0),(0,12.8,0),(0,16.6,0)],[.92,1.27,.06],(1,2,7,3))
    # Six snowflake arms. The forks taper into distinct outer leaves.
    p.plate('petal',[(0,.5),(1.65,3.35),(1.34,6.1),(0,8.4),(-1.34,6.1),(-1.65,3.35)],
            12,.135,.54,(9,11,10,8,9,11))
    p.rail('vein',[(0,.3),(0,6),(0,12.3)],12,.15,[.66,.48,.2],FROST)
    p.plate('lance',[(0,6.85),(1.76,9.83),(0,14.5),(-1.76,9.83)],12,.15,.57,(8,11,10,9))
    for s in [-1,1]:
        p.rail('fork',[(0,4.5),(s*2.45,7.1),(s*3.7,8.05)],12,.15,[.56,.42,.2],FROST)
        p.plate('branch',[(s*1.43,5.95),(s*3.85,6.38),(s*5.72,10.52),(s*2.68,9.08)],
                12,.15,.44,(9,10,11,8))
        p.plate('heart',[(s*.35,1.4),(s*1.7,2.2),(s*2.46,4.64),(s*.89,3.65)],
                12.18,.115,.44,(13,15,14,9))
        p.rail('silver_tip',[(s*1.72,9.82),(0,14.5)],12,.15,[.25,.08],SILVER)
    p.plate('dew',[(0,5),(.67,5.94),(0,7.36),(-.67,5.94)],12.52,.14,.27,GEM)


def ice_orb(stem):
    # Alternating facets on three latitude rings catch light from above and below.
    rings = []
    for y,r,offset in [(8.2,2.95,0),(10.86,4.07,15),(13.78,3.42,0)]:
        rings.append([(r*sin(radians(a+offset)),y,r*cos(radians(a+offset))) for a in range(0,360,30)])
    low,mid,high = rings
    origin = (0,10.86,0)
    for i in range(12):
        j = (i+1)%12
        for triangle,colors in [
            ([(0,6.74,0),low[i],low[j]],(13,12)),
            ([low[i],low[j],mid[i]],(13,14)),
            ([mid[i],mid[j],low[j]],(14,15)),
            ([mid[i],mid[j],high[j]],(13,14)),
            ([high[i],high[j],mid[i]],(14,13)),
            ([(0,16.52,0),high[i],high[j]],(15,14))
        ]:
            stem.face('heart',triangle,colors[i%2],origin)


def princess_parasol(stem,p):
    # Long silver-blue J with a recurved lip and a small cascade of grip collars.
    stem.rod('crook',[(0,10.4,0),(0,-8.4,0),(-.35,-9.95,0),(-1.45,-10.93,0),
                      (-3.03,-10.94,0),(-4.18,-10.25,0),(-4.74,-8.98,0),(-4.58,-8.05,0)],
             [.58,.65,.7,.74,.74,.64,.45,.07],BLUE)
    stem.rod('grip',[(0,-8.95,0),(0,-8.4,0),(0,-7.82,0),(0,-5.8,0),(0,-5.55,0)],
             [.65,1.04,.61,.66,1.04],SILVER)
    stem.rod('chalice',[(0,4.9,0),(0,6.4,0),(0,7.34,0)],[.48,1.48,2.65],INDIGO)
    # A cut blue orb rests inside a double, six-pointed silver and indigo star.
    ice_orb(stem)
    p.drop('glint',0,9.93,3.81,.32,1.52,(14,7,15,7))
    p.drop('glint',0,9.93,3.87,1.02,.23,(7,15,7,14))
    for s in [-1,1]:
        p.plate('sail',[(0,3.2),(s*3.72,6.46),(s*6.72,11.64),(s*4.7,13.65),(0,15.44)],
                13,.252,.33,(9,11,10,9,8))
        p.plate('swallowtail',[(s*.28,9.65),(s*4.6,13.18),(s*5.32,16.55),(s*1.44,14.8)],
                13.05,.252,.31,(10,9,11,8))
        p.rail('hem',[(s*6.68,11.6),(s*4.75,13.62),(0,15.47)],13,.252,[.18,.41,.18],SILVER)
        p.rail('tracery',[(s*2.13,6.42),(s*2.99,8.38),(s*2.16,10.72)],
               13.43,.252,[.08,.34,.11],SILVER)
        p.plate('inlay',[(s*2.15,10.6),(s*3.45,11.56),(s*3.84,13.4),(s*2.5,12.57)],
                13.45,.252,.18,(12,15,13,9))
        p.rod('claw',[(0,5.5,0),(s*1.32,6.65,2.31),(s*1.96,8.75,4.1),(s*1.34,8.1,4.89),
                      (0,11.39,6.44)],[.46,.72,.52,.47,.12],BLUE,(0,1,0))
        p.rail('crest',[(s*.35,2.86),(s*2.65,5.24),(s*1.17,4.95),(0,8.22)],
               14.87,.286,[.58,.71,.42,.11],INDIGO)
    p.rail('spoke',[(0,3.15),(0,10.8),(0,15.3)],12.74,.252,[.71,.46,.18],BLUE)
    p.plate('star',[(0,2.3),(1.87,4.36),(0,7.88),(-1.87,4.36)],14.45,.271,.64,(2,6,3,1))
    p.plate('star_gem',[(0,2.84),(.86,4.46),(0,6.64),(-.86,4.46)],15.05,.266,.47,GEM)
    p.plate('blade',[(0,11.45),(1.31,13.56),(0,17.82),(-1.31,13.56)],13.65,.274,.27,(5,10,6,9))
    p.drop('miniature',0,8.57,15.45,.46,.92,(12,6,3,1))


def queen_parasol(stem,p):
    stem.rod('platinum',[(0,-11.67,0),(0,12,0)],.48,SILVER)
    stem.rod('grip',[(0,-11.98,0),(0,-11.42,0),(0,-7.58,0),(0,-7.21,0)],
             [.48,.79,.62,.87],(1,5,7,4))
    stem.drop('throat',0,10.4,0,1.64,2.43)
    stem.rod('spire',[(0,11,0),(0,12.55,0),(0,17.32,0)],[.83,1.33,.055],INDIGO)
    for s in [-1,1]:
        p.plate('mantle',[(0,.62),(s*3.78,6.54),(s*4.75,8.55),(s*2.63,11.4),(0,12.33)],
                12.6,.369,.68,(9,8,10,11,9))
        p.rail('arch',[(s*.32,1.45),(s*3.98,6.9),(s*5.52,9.59),(s*4.13,13.21),(0,15.47)],
               12.72,.412,[.45,.82,.55,.74,.29],INDIGO)
        p.plate('kite',[(s*3.43,7.3),(s*7.35,12.8),(s*4.92,16.12),(s*2.78,11.91)],
                14.85,.622,.67,(8,10,11,9))
        p.plate('lapis',[(s*3.34,8.59),(s*5.41,11.43),(s*4.82,14.22),(s*3.35,11.13)],
                15.49,.62,.23,(2,5,6,12))
        # A broken zigzag silhouette around an open, suspended rhombus.
        p.rod('chevron',[(0,10.78,5.6),(s*2.72,8.75,10.64),(s*1.32,8.18,10.8),
                         (s*2.86,5.15,14.35),(0,3.23,16.55)],
              [.42,.89,.48,.76,.37],INDIGO,(0,1,0))
        p.rod('pendulum',[(s*4.94,4.9,16.05),(s*5.01,3.58,16.21),(s*5.17,2.86,16.43)],
              [.33,.21,.2],SILVER)
        p.drop('short_drop',s*5.17,.98,16.45,1.41,2.1,(4,11,6,9))
    p.plate('crown',[(0,.25),(1.96,4.49),(0,9.12),(-1.96,4.49)],13.5,.38,.78,(1,5,6,2))
    p.plate('crown_ice',[(0,1.21),(.89,4.65),(0,7.7),(-.89,4.65)],14.21,.38,.52,(12,11,14,9))
    p.plate('breast',[(0,6.63),(1.9,10.51),(0,13.31),(-1.9,10.51)],15.94,.664,.52,(8,11,10,13))
    p.plate('arrow',[(0,10.83),(1.46,13.42),(0,15.9),(-1.46,13.42)],21.36,1.11,.53,(5,11,14,8))
    p.rod('chain',[(0,3.29,16.55),(0,1.71,16.84)],.24,INDIGO)
    p.drop('link',0,2.04,16.79,.51,.67,(2,6,5,0))
    p.drop('long_drop',0,-.95,16.96,1.87,2.72,(12,11,9,5))
    p.drop('prism',0,-.89,17.96,.56,1.54,(5,6,14,8))
    for s in (-1,1):
        p.rod('framing',[(0,1.78,16.96),(s*1.87,-.95,16.96),(0,-3.67,16.96)],[.2,.31,.13],BLUE)


def mesh_data(mesh):
    # Per-part vertex keys keep the pieces independently editable in Blockbench.
    result = []
    for label, faces in mesh.parts.items():
        points = {}
        polygons = []
        for vertices,tile in faces:
            keys = []
            for vertex in vertices:
                xyz = tuple(round(k,5) for k in vertex)
                assert all(-24 <= k <= 24 for k in xyz)
                keys.append(points.setdefault(xyz,len(points)))
            assert len(keys) == len(set(keys))
            polygons.append([keys,tile])
        result.append(dict(name=label,vertices=list(points),faces=polygons))
    return result


def forge_model(name, key, parts):
    # Forge accepts triangles and quads. Store OBJ positions in blocks, and V from the top.
    texture = 'pinkkicore:item/'+name+'_silk'
    lines = ['mtllib '+name+'.mtl','usemtl ice']
    uvs = {}
    index = 1
    for part in parts:
        lines.append('# ' + part['name'])
        for v in part['vertices']:
            lines.append('v ' + ' '.join(f'{x/16:.8f}' for x in v))
        for indices,tile in part['faces']:
            face = []
            for i,(u,v) in zip(indices,uv(tile,len(indices))):
                if (u,v) not in uvs:
                    uvs[u,v]=len(uvs)+1
                    lines.append(f'vt {u/128} {v/128}')
                face.append(f'{index+i}/{uvs[u,v]}')
            lines.append('f '+' '.join(face))
        index += len(part['vertices'])
    save(MODELS/(key+'.obj'),'\n'.join(lines)+'\n')
    save(MODELS/(name+'.mtl'),f'newmtl ice\nKd 1 1 1\nforge_TintIndex -1\nmap_Kd {texture}\n')
    save(MODELS/(key+'.json'),dict(loader='forge:obj',model='pinkkicore:models/parasol/'+key+'.obj',
         automatic_culling=False,flip_v=False,emissive_ambient=False,
         textures=dict(silk=texture,particle=texture)))


def animation():
    raw = SOURCE.read_text().split('[][] BLOOM = {',1)[1].split('};',1)[0]
    frames = [list(map(float,row.replace('f','').split(','))) for row in re.findall(r'\{([^{}]+)\}',raw)]
    assert frames[0][0]==0 and frames[-1][0]==30 and all(a[0]<b[0] for a,b in zip(frames,frames[1:]))
    return frames


def validate(models, silk, tier):
    # Check the actual UV tiles used by the exported panels, including the translucent row.
    tiles = {tile for part in models[1] for _,tile in part['faces']}
    alpha = {silk.getpixel((tile%4*32+16,tile//4*32+16))[3] for tile in tiles}
    assert min(alpha) < 128 and max(alpha) == 255
    if tier != 3:
        return
    # Pendants must stay on the outside of the shaft, even in the closed bud.
    fold = radians(max(key[3] for key in animation()))
    for part in models[1]:
        if part['name'] in ('long_drop','short_drop','framing','prism'):
            for x,y,z in part['vertices']:
                assert z*cos(fold)+(y-12)*sin(fold) > .6, (part['name'],x,y,z)


def project(name, texture, models):
    elements, groups, animators = [], [], {}
    for n in range(7):
        angle = (n-1)*60 if n else 0
        label = f'petal_{n}' if n else 'hub'
        group = dict(name=label,origin=[0,12,0],rotation=[0,angle,0],uuid=uid(name+label),
                     children=[],isOpen=False,export=True)
        for part in models[int(n!=0)]:
            key = uid(name+label+part['name'])
            points = {f'v{i}':[x,y+(.04 if n and n%2==0 else 0),z] for i,(x,y,z) in enumerate(part['vertices'])}
            faces = {}
            for j,(indices,tile) in enumerate(part['faces']):
                verts = [f'v{i}' for i in indices]
                faces[f'f{j}']=dict(vertices=verts,uv=dict(zip(verts,uv(tile,len(indices)))),texture=0)
            elements.append(dict(name=part['name'],type='mesh',uuid=key,origin=[0,0,0],
                                 rotation=[0,0,0],vertices=points,faces=faces))
            group['children'].append(key)
        if n:
            groups[0]['children'].append(group)
        groups.append(group)
        if name==IDS[2]:
            keys = []
            for tick,scale,yaw,fold,width in animation():
                pair = ([width,1,1],[fold,0,0]) if n else ([scale]*3,[0,yaw,0])
                for channel,vector in zip(('scale','rotation'),pair):
                    keys.append(dict(channel=channel,time=tick/20,interpolation='linear',
                                     uuid=uid(f'{label}/{tick}/{channel}'),color=-1,
                                     data_points=[dict(zip('xyz',map(str,vector)))]))
            animators[group['uuid']]=dict(name=label,type='bone',keyframes=keys)
    assert len(elements)==len(set(e['uuid'] for e in elements))
    actions = [dict(name='bloom',uuid=uid('bloom'),loop='once',snapping=20,length=1.5,
                    animators=animators)] if animators else []
    save(HERE/(name+'.bbmodel'),dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),
         name=name,model_identifier=name,resolution=dict(width=128,height=128),elements=elements,
         outliner=groups[:1],animations=actions,textures=[dict(name=name+'_silk.png',id='0',uuid=uid(name),
         source=uri(texture),mode='bitmap',saved=False,width=128,height=128,uv_width=128,uv_height=128)]))
    print(name,len(elements),'meshes',sum(len(e['faces']) for e in elements),'faces')


def icon(tier, models, texture):
    # Orthographic, pixel-snapped projection of the actual crystals. A dark outer
    # keyline and stronger opacity keep the grip readable at inventory scale.
    size = 64
    roll = radians([16,19,23][tier-1])
    pitch = radians([24,-16,16][tier-1])
    def project_point(v,angle):
        x,y,z = v
        u,w = x*cos(angle)+z*sin(angle), z*cos(angle)-x*sin(angle)
        h = y*cos(pitch)-w*sin(pitch)
        return (u*cos(roll)+h*sin(roll),u*sin(roll)-h*cos(roll),w*cos(pitch)+y*sin(pitch))
    faces = []
    for n in range(7):
        angle = radians(17+(n-1)*60) if n else 0
        for part in models[int(n!=0)]:
            pts = [project_point(v,angle) for v in part['vertices']]
            for indices,tile in part['faces']:
                points = [pts[i] for i in indices]
                faces.append((points,tile))
    xyz = [v for points,t in faces for v in points]
    lo = list(map(min,zip(*xyz)))
    hi = list(map(max,zip(*xyz)))
    zoom = (size-5)/max(hi[0]-lo[0],hi[1]-lo[1])
    def screen(v):
        return tuple(round((v[i]-(lo[i]+hi[i])*.5)*zoom+(size-1)/2) for i in (0,1))
    im = Image.new('RGBA',(size,size))
    draw = ImageDraw.Draw(im)
    for points,tile in sorted(faces,key=lambda pair:center(pair[0])[2]):
        color = texture.getpixel((tile%4*32+14,tile//4*32+13))
        draw.polygon([screen(p) for p in points],fill=(*color[:3],max(192,color[3])))
    border = ['#3f7095','#1f2956','#272447'][tier-1]
    edge = Image.new('RGBA',im.size)
    for x in range(1,size-1):
        for y in range(1,size-1):
            if im.getpixel((x,y))[3]:
                for dx,dy in ((1,0),(-1,0),(0,-1),(0,1)):
                    if not im.getpixel((x+dx,y+dy))[3]:
                        edge.putpixel((x+dx,y+dy),ImageColor.getrgb(border)+(255,))
    return Image.alpha_composite(edge,im)


def generate():
    payload = []
    for tier, (name,palette,design) in enumerate(zip(IDS,PALETTES,[petal_parasol,princess_parasol,queen_parasol]),1):
        stem,petal = Mesh(),Mesh()
        design(stem,petal)
        models = [mesh_data(stem),mesh_data(petal)]
        silk = atlas(palette)
        validate(models,silk,tier)
        image = icon(tier,models,silk)
        save(ASSETS/f'textures/item/{name}.png',image)
        save(WIKI/f'{name}.png',image)
        save(ASSETS/f'textures/item/{name}_silk.png',silk)
        for part,model in zip(('stem','petal'),models):
            forge_model(name,f'{part}_{tier}',model)
        project(name,silk,models)
        payload.append(dict(id=name,models=models,texture=uri(silk),icon=uri(image)))
    slot = Image.new('RGBA',(16,16))
    pen = ImageDraw.Draw(slot)
    pen.line([(1,7),(4,5),(7,4),(8,1),(9,4),(12,5),(15,7)],'#383838',2)
    pen.line([(1,7),(4,8),(8,6),(12,8),(15,7)],'#565656')
    pen.line([(8,5),(8,13),(6,14),(4,13),(4,12)],'#383838',2)
    save(ASSETS/'textures/slot/rikka_parasol.png',slot)
    data = dict(models=payload,frames=animation(),uv={n:[uv(tile,n) for tile in range(16)] for n in (3,4)})
    save(HERE/'review.html',(HERE/'review-template.html').read_text().replace('___ASSETS___',json.dumps(data,
         ensure_ascii=False,separators=(',',':'),allow_nan=False)))


if __name__ == '__main__':
    generate()
    for path, data in OUTPUT.items():
        if '--check' in sys.argv:
            assert path.read_bytes()==data,path
        else:
            path.parent.mkdir(parents=True,exist_ok=True)
            path.write_bytes(data)
    print('PASS',len(OUTPUT),'assets, mesh faces, animation keys, editor and viewer')
