"""Rebuild the Zone's pixel assets, editable rigs and offline animated review."""
import serpent
from pathlib import Path
import base64
import io
import json
import math
import re
import uuid
import random
from PIL import Image, ImageDraw, ImageOps

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
ART = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore'
REF = ROOT / 'docs/design/忘我资源'
WIKI = ROOT / 'wiki/public/images'
FACES = ('north', 'east', 'south', 'west', 'up', 'down')
PALETTE = ['#222c3d','#335764','#477f84','#89aa89','#ccb979','#cc74ca','#5d388c','#ffdd86',
           '#4a4155','#fff0c9','#b4e0ed','#d74848','#fff7da','#ecef8a','#393544','#252140']

def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, separators=(',', ':')) + '\n')

def rounded(values):
    return [round(v,3) for v in values]

def uid(name):
    return str(uuid.uuid5(uuid.NAMESPACE_URL,'pinkkicore/zone/'+name))

def box(origin,size,tile,pivot=None,rotation=None):
    obj=dict(origin=rounded(origin),size=rounded(size),uv={f:dict(uv=[(tile%8)*8,(tile//8)*8],uv_size=[8,8]) for f in FACES})
    if pivot is not None:
        obj.update(pivot=rounded(pivot),rotation=rounded(rotation))
    return obj

def bone(name,pivot,cubes=(),parent='root'):
    return dict(name=name,pivot=rounded(pivot),cubes=list(cubes),parent=parent)

def atlas():
    image=Image.new('RGB',(64,16))
    draw=ImageDraw.Draw(image)
    for i,col in enumerate(PALETTE):
        x=i%8*8;y=i//8*8
        rgb=tuple(bytes.fromhex(col[1:]))
        draw.rectangle((x,y,x+7,y+7),fill=rgb)
        dark=tuple(int(c*.78) for c in rgb)
        light=tuple(min(255,int(c*1.13)) for c in rgb)
        for v in (0,4):
            for u in (1,5):
                draw.line([(x+u-1,y+v+1),(x+u,y+v+2),(x+u+2,y+v+1)], fill=dark)
                draw.point((x+u,y+v),fill=light)
    return image

def chan():
    bones=[dict(name='root',pivot=[0,0,0])]
    bones.append(bone('head',[0,21,0],[box([-4.5,21,-4],[9,8,8],9),box([-5,27,-4.5],[10,3,9],8),
      box([-5,22,2],[10,7,3],8),box([-5,22,-3],[2,6,6],8),box([3,21,-3],[2,7,6],8),
      box([-3.9,26,-4.3],[3,2.6,1],8),box([0,25,-4.4],[3,3,1],8),box([-3,24,-4.4],[2,.55,.5],15),
      box([1,24,-4.4],[2,.55,.5],15),box([-.8,22.8,-4.35],[1.6,.45,.5],8),
      box([-5,29,-4.6],[10,3.2,9],12),box([-5.2,29,-4.9],[3,3.1,9.4],11),
      box([-8,28.5,-5],[6,1,9],10),box([-.5,32,-.8],[1.5,1,1.5],11)]))
    bones.append(bone('body',[0,20,0],[box([-4,10,-2.7],[8,11,5.4],13),box([-3.8,19,-2.9],[7.6,1.2,5.8],11),
      box([-1.4,14,-3.3],[2.8,2.8,.8],10),box([-.8,14.5,-3.7],[1.6,1.7,.6],7)]))
    for sign in [-1,1]:
        side='left' if sign==1 else 'right'
        x=4 if sign==1 else -7
        bones.append(bone(side+'_arm',[sign*4,19,0],[box([x,11,-1.5],[3,8,3],9),box([x-.2,16,-1.7],[3.4,4,3.4],13),box([x-.25,16,-1.75],[3.5,1,3.5],10)]))
        x=0.2 if sign==1 else -3.6
        bones.append(bone(side+'_leg',[sign*2,11,0],[box([x,2,-1.7],[3.4,9,3.4],9),box([x,8,-2],[3.6,4,4],8),box([x-.2,0,-2.7],[3.7,3,4.7],10)]))
    anim={}
    for name,l in [('idle',2),('run',.48),('shift',1.5)]:
        parts={}
        for i,limb in enumerate(['left_arm','right_arm','right_leg','left_leg','head','body']):
            amp=(37 if name=='run' else 4) if i<4 else 3
            parts[limb]=dict(rotation={str(round(k*l/8,3)):rounded([amp*math.sin(k*math.tau/8+i%2*math.pi),0,0]) for k in range(9)})
        anim[name]=dict(loop=True,animation_length=l,bones=parts)
    return bones,anim

def export(name, bones, animations):
    image = serpent.texture() if name == "zone_ouroboros" else atlas()
    image.save(ART / f"textures/entity/{name}.png")
    stream = io.BytesIO()
    image.save(stream, "PNG")
    source = "data:image/png;base64," + base64.b64encode(stream.getvalue()).decode()
    geometry = dict(description=dict(identifier="geometry."+name, texture_width=image.width, texture_height=image.height,
                                     visible_bounds_width=19 if name == "zone_ouroboros" else 12, visible_bounds_height=8, visible_bounds_offset=[0, 1.5, 0]), bones=bones)
    write(ART / f"geo/entity/{name}.geo.json", {"format_version":"1.12.0","minecraft:geometry":[geometry]})
    write(ART / f"animations/entity/{name}.animation.json", dict(format_version="1.8.0", animations=animations))
    elements, groups = [], {}
    for bone in bones:
        pivot = bone["pivot"]
        group = dict(name=bone["name"], uuid=uid(name+bone["name"]), origin=[-pivot[0], *pivot[1:]], children=[])
        if "rotation" in bone:
            rx,ry,rz = bone["rotation"]
            group["rotation"] = [-rx,-ry,rz]
        groups[bone["name"]] = group
        if parent := bone.get("parent"):
            groups[parent]["children"].append(group)
        for index, cube in enumerate(bone.get("cubes", [])):
            x, y, z = cube["origin"]
            w, h, d = cube["size"]
            px, py, pz = cube.get("pivot", pivot)
            rx, ry, rz = cube.get("rotation", (0, 0, 0))
            key = f"{bone['name']}_{index}"
            faces = {side: dict(texture=None, uv=[0,0,0,0]) for side in FACES if side not in cube["uv"]}
            for side, uv in cube["uv"].items():
                u, v = uv["uv"]
                w_uv,h_uv = uv["uv_size"]
                faces[side] = dict(texture=0, uv=[u+w_uv, v+h_uv, u, v] if side in ("up","down") else [u,v,u+w_uv,v+h_uv])
            elements.append(dict(type="cube", name=key, uuid=uid(name+key), origin=[-px,py,pz],
                                 **{"from":rounded([-x-w,y,z]),"to":rounded([-x,y+h,z+d])},
                                 rotation=[-rx,-ry,rz], box_uv=False, faces=faces))
            group["children"].append(uid(name+key))
    clips = []
    for motion, data in animations.items():
        animators = {}
        for strand, channels in data["bones"].items():
            frames = [dict(channel=channel,time=float(t),uuid=uid(motion+strand+channel+t),interpolation="linear",
                           data_points=[dict(zip("xyz",map(str,v)))]) for channel,keys in channels.items() for t,v in keys.items()]
            animators[uid(name+strand)] = dict(type="bone",name=strand,keyframes=frames)
        clip = dict(name=motion, uuid=uid(motion), loop="loop", length=data["animation_length"], animators=animators)
        if name == "zone_ouroboros":
            clip["snapping"] = 100  # Keep the authored 10 ms keys on the editor timeline.
        clips.append(clip)
    write(HERE / (name+".bbmodel"), dict(meta=dict(format_version="4.10",model_format="geckolib_model",box_uv=False),
          name=name, model_identifier=name, geckolib_model_type="Entity", geckolib_modid="pinkkicore",
          resolution=dict(width=image.width,height=image.height), elements=elements,outliner=[groups["root"]], animations=clips,
          textures=[dict(name=name+".png",id="0",uuid=uid(name+"texture"),source=source,width=image.width,height=image.height)]))
    return dict(geometry=geometry, animations=animations, texture=source)


def forgotten_fragment():
    # A periodic mineral grain lets adjacent faces meet without a dark tile border.
    grain = random.Random(859)
    tile = Image.new('RGB', (16, 16))
    palette = ['#d8e7e0', '#e2eee4', '#eaf1e5', '#f3f4e8', '#faf7e9']
    for y in range(16):
        for x in range(16):
            band = math.sin(math.tau * (x + 2*y) / 16 + 1.1 * math.sin(math.tau * y / 16))
            index = round(2 + 1.35 * band + grain.uniform(-0.65, 0.65))
            tile.putpixel((x, y), tuple(bytes.fromhex(palette[index][1:])))
    draw = ImageDraw.Draw(tile)
    draw.line([(2, 11), (4, 10), (5, 10), (7, 8)], fill='#cbddd2')
    draw.line([(3, 11), (5, 11), (7, 9)], fill='#fdfbeb')
    return tile


def icons():
    target=ART/'textures'
    tile=Image.new('RGBA',(16,16))
    d=ImageDraw.Draw(tile)
    d.polygon([(1,9),(8,4),(13,4),(15,7),(15,10),(8,14),(2,12)],fill='#55596b')
    d.polygon([(2,9),(8,5),(13,5),(14,7),(8,11)],fill='#f7f9fc')
    d.polygon([(2,10),(8,12),(14,8),(14,10),(8,13),(2,11)],fill='#babccc')
    nug=Image.new('RGBA',(16,16));n=ImageDraw.Draw(nug)
    n.polygon([(5,7),(9,5),(12,7),(11,10),(7,12),(4,10)],fill='#a9abc1')
    n.polygon([(5,7),(9,6),(11,7),(7,10),(5,9)],fill='#f9fcff')
    metal=Image.new('RGBA',(16,16),'#bcbec8');m=ImageDraw.Draw(metal)
    for i,c in enumerate(['#626777','#f5f8ff','#d3d4dd','#edeef4']):m.rectangle((i,i,15-i,15-i),outline=c)
    rng=random.Random(493)
    for i in range(30):
        x=rng.randrange(4,12);y=rng.randrange(4,12);m.point((x,y),fill=rng.choice(['#dfe0ea','#d8dbe4']))
    for path,base in [('item/zone_ingot',tile),('item/zone_nugget',nug),('block/zone_block',metal)]:
        sheet=Image.new('RGBA',(16,48));sheet.paste(base,(0,0))
        for k in (1,2):
            frame=base.copy();draw=ImageDraw.Draw(frame)
            draw.polygon([(5,8),(8,6),(11,8),(8,10)],fill='#709bf0' if k==1 else '#1633fa')
            draw.line((8,7,8,9),fill='#f9e6ff' if k==1 else '#df69ff')
            sheet.paste(frame,(0,16*k))
        sheet.save(target/(path+'.png'));write(target/(path+'.png.mcmeta'),{'animation':{'frames':[{'index':0,'time':86},1,2,1,0,2],'frametime':2}})
        base.save(WIKI/(path.split('/')[-1]+'.png'))
    fragment = forgotten_fragment()
    fragment.save(target/'block/forgotten_fragment.png');fragment.save(WIKI/'forgotten_fragment.png')
    picture_source = REF / '忘我画派卡图.png'
    if not picture_source.is_file():
        picture_source = target / 'painting/ecole_de_zone.png'
    picture=Image.open(picture_source).convert('RGB').resize((64,64),Image.Resampling.LANCZOS)
    (target/'painting').mkdir(exist_ok=True);picture.save(target/'painting/ecole_de_zone.png')
    for name in ('ecole_de_zone','exit_picture'):
        img=Image.new('RGBA',(16,16));draw=ImageDraw.Draw(img);draw.rectangle((1,2,14,13),fill='#795142' if name=='ecole_de_zone' else '#e4d4c1')
        img.paste(picture.resize((12,9)),(2,3))
        if name=='exit_picture':draw.polygon([(8,7),(11,7),(11,5),(15,9),(11,13),(11,11),(8,11)],fill='#f5faf7')
        img.save(target/f'item/{name}.png');img.save(WIKI/f'{name}.png')
    for name,file in [('admin_badge','管理员之证.png'),('owner_badge','群主之证.png'),('annual_svip7','年SVIP7.png')]:
        source = REF / file
        if not source.is_file():
            source = target / f'item/{name}.png'
        img=Image.open(source).convert('RGBA');img.thumbnail((32,32),Image.Resampling.LANCZOS)
        square=Image.new('RGBA',(32,32));square.alpha_composite(img,((32-img.width)//2,(32-img.height)//2));square.save(target/f'item/{name}.png');square.save(WIKI/f'{name}.png')
    for name in ['mysterious_call','zone_soul','zone_trance']:
        img=Image.new('RGBA',(32,32));draw=ImageDraw.Draw(img)
        if name=='mysterious_call':
            pts=[]
            for i in range(90):
                a=i*.105;r=1+i*.145;pts.append((16+r*math.cos(a),15+r*math.sin(a)))
            draw.line(pts,fill='#483161',width=5);draw.line(pts,fill='#b4aadf',width=2)
        else:
            draw.polygon([(3,23),(9,17),(9,10),(13,12),(19,1),(18,11),(25,6),(23,17),(28,14),(26,24),(19,30),(8,29)],fill='#534c9d')
            draw.ellipse((8,15,23,24),fill='#d1cdf0');draw.ellipse((12,14,20,25),fill='#b06abf');draw.ellipse((15,17,18,22),fill='#f7d69a')
        place='mob_effect' if name=='zone_trance' else 'item'
        img.save(target/f'{place}/{name}.png');img.save(WIKI/f'{name}.png')

def review(models):
    # Reuse the project's offline WebGL renderer; select the actual clips in each model.
    s=(HERE.parent/'white-saint/review-template.html').read_text().replace('小白与白圣帝君','衔尾蛇与太空酱').replace('white_saint_emperor','zone_ouroboros').replace('little_white_rat','space_chan').replace('白圣帝君','衔尾蛇').replace('小白','太空酱')
    s=s.replace("const tint = data === models.space_chan ? Number($('health').value) / 100 : 1;","const tint = 1;")
    s=s.replace("$('tint').hidden=data!==models.space_chan;","$('tint').hidden=true;")
    s=s.replace("state.motion='twist'","state.motion='idle'").replace('distance:82','distance:170').replace('state.distance=82','state.distance=data===models.space_chan?72:170').replace('far=200','far=450').replace('Math.min(180','Math.min(300')
    s=s.replace("let bones=data.geometry.bones;const tw=data.geometry.description.texture_width,th=data.geometry.description.texture_height;", "let bones=data.geometry.bones;")
    s=s.replace("for(const bone of bones){if(!visible", "const {texture_width:tw,texture_height:th}=data.geometry.description;for(const bone of bones){if(!visible")
    s=s.replace("const world=points.map", "if(!cube.uv[face])continue;const world=points.map")
    s=s.replace("let playing=false,last=0", "state.motion='cast';state.time=8;let playing=true,last=0")
    s=s.replace("distance:170","distance:205")
    s=s.replace("if(a.loop)state.time%=a.animation_length;", "if(state.motion==='cast'||state.motion==='release'){state.time-=a.animation_length;state.motion=state.motion==='cast'?'release':'cast';}else if(a.loop)state.time%=a.animation_length;")
    controls="""const labels={idle:'待机',coil:'蓄势',lunge:'冲刺',crawl:'匍匐',cast:'召唤 · 旋刃蓄势',release:'召唤 · 六刃齐发',mend:'回收 · 治愈',myth:'神话',howl:'长啸',shift:'转阶段',run:'逃跑'};
    function clips(){const menu=$('motion');menu.replaceChildren(new Option('静态','static'),...Object.keys(data.animations).map(k=>new Option(labels[k],k)));}
    clips();"""
    s=s.replace("  $('variant').addEventListener",controls+"\n  $('variant').addEventListener").replace("bones=data.geometry.bones;state.motion","bones=data.geometry.bones;clips();state.distance=data===models.space_chan?72:170;state.motion")
    (HERE/'review.html').write_text(s.replace('__MODELS__',json.dumps(models,separators=(',',':'))))

if __name__=='__main__':
    icons()
    review({name:export(name,*build()) for name,build in [('zone_ouroboros',serpent.build),('space_chan',chan)]})
