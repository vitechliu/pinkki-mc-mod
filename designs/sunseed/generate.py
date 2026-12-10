"""Build the Sunseed pixel art, editable models and self-contained 3D review."""
from pathlib import Path
import importlib.util
import json
import math
import random
import re
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
ASSETS = ROOT / 'versions/1.20.1/src/main/resources/assets/pinkkicore'
WIKI = ROOT / 'wiki/public/images'
SHARED = HERE.parent / 'zhang-galgame'
spec = importlib.util.spec_from_file_location('model_tools', SHARED / 'generate.py')
tools = importlib.util.module_from_spec(spec)
spec.loader.exec_module(tools)
tools.HERE = HERE
rng = random.Random(9417)


def save(image, path, icon=False):
    image.save(ASSETS / ('textures/' + path + '.png'))
    if icon:
        image.save(WIKI / (path.split('/')[-1] + '.png'))


def plant(draw, x, y, height, fruit=False, purple=False):
    dark, mid, light = ('#533852', '#a6689a', '#e79bc6') if purple else ('#374f35', '#659544', '#bbcd66')
    draw.line((x, y, x, y-height), fill=dark, width=2)
    for side, offset in [(-1, 2), (1, 4), (-1, 6), (1, 8)]:
        if height < offset: continue
        stem_y = y-offset+1
        tip = x+side*min(5, 2+offset//2)
        draw.polygon([(x, stem_y), (tip, stem_y-2), (tip, stem_y-4), (x+side, stem_y-2)], fill=mid)
        draw.line([(x+side, stem_y-1), (tip, stem_y-3)], fill=light)
    if fruit:
        draw.ellipse((x-3, y-height-1, x+2, y-height+4), fill='#71502c', outline='#49382a')
        draw.line((x-2, y-height+1, x, y-height), fill='#ffc46a')


def plants():
    for i in range(8):
        image = Image.new('RGBA', (16,16)); draw = ImageDraw.Draw(image)
        for x, delta in [(4,-2), (12,-1), (8,1)]:
            plant(draw, x, 15, max(2, 2+i+delta), fruit=i>=6 and x==8)
        save(image, f'block/guaba_crop_{i}')
    for tree,purple in [('guaba_sunavalon',False), ('sunavalon_mother',True)]:
        bark = ['#503d42','#79565d','#9c717c','#b48c91'] if purple else ['#443731','#695141','#896e50','#ad9061']
        foliage = ['#562e58','#884979','#b570a4','#d699be'] if purple else ['#314f3d','#4e7349','#78a45b','#adc877']
        image = Image.new('RGBA',(16,16)); draw=ImageDraw.Draw(image)
        plant(draw, 8, 15, 11, purple=purple)
        draw.line([(8,15),(8,11),(6,9)],fill=bark[1],width=2)
        save(image,'block/'+tree+'_sapling',True)
        image=Image.new('RGBA',(16,16),foliage[0]);draw=ImageDraw.Draw(image)
        for _ in range(64):
            x,y=rng.randrange(16),rng.randrange(16)
            draw.line((x,y,x+2,y-1),fill=rng.choice(foliage[1:]),width=2)
        for _ in range(15):draw.point((rng.randrange(16),rng.randrange(16)),fill=(0,0,0,0))
        save(image,'block/'+tree+'_leaves')
        for stripped in (False,True):
            name=('stripped_' if stripped else '')+tree+'_log'
            image=Image.new('RGBA',(16,16),bark[2 if stripped else 1]);draw=ImageDraw.Draw(image)
            for x in range(0,16,2):
                y=rng.randrange(8);shade=rng.choice(bark[1:] if stripped else bark)
                draw.line([(x,0),(x,y),(x+1,y+2),(x+1,15)],fill=shade)
            save(image,'block/'+name)
            end=Image.new('RGBA',(16,16),bark[0]); draw=ImageDraw.Draw(end)
            for inset in range(1,8):draw.rectangle((inset,inset,15-inset,15-inset),outline=bark[[2,3,2,1][inset%4]])
            save(end,'block/'+name+'_top')
            if not stripped:
                cube={'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'top' if f in ('up','down') else 'side','uv':[0,0,16,16]} for f in tools.FACES}}]}
                tools.render_icon(cube,lambda key:end if key=='top' else image,yaw=42,pitch=26).save(WIKI/(name+'.png'))


def items():
    for name in ('guaba_seeds','sunseed_loci','sunseed_twin','sunavalon_soul','sunavalon_greaves'):
        image=Image.new('RGBA',(16,16));d=ImageDraw.Draw(image)
        if name=='guaba_seeds':
            for x,y in [(2,10),(7,6),(9,12),(12,5)]:
                d.polygon([(x-1,y+1),(x,y-2),(x+2,y-3),(x+2,y),(x,y+2)],fill='#bb742c')
                d.point((x+1,y-1),fill='#ffcf76')
        elif name=='sunavalon_soul':
            d.polygon([(3,11),(4,7),(8,3),(9,0),(11,3),(10,7),(14,5),(13,10),(9,14),(5,15)],fill='#698443')
            d.polygon([(5,12),(7,8),(10,5),(9,10),(12,8),(9,13),(6,14)],fill='#e1bd54')
            d.line([(6,12),(7,10),(8,9)],fill='#fff4a6')
        elif name=='sunavalon_greaves':
            for x,y in [(2,0),(8,2)]:
                d.polygon([(x,y+1),(x+5,y+1),(x+4,y+8),(x+2,y+10),(x+2,y+12),(x-2,y+12),(x-2,y+9),(x,y+8)],fill='#485b3e')
                d.line([(x+1,y+2),(x+4,y+2),(x+2,y+6),(x+1,y+7)],fill='#d9b34d',width=2)
                d.line([(x,y+9),(x-1,y+11),(x+1,y+11)],fill='#aad17a')
        else:
            plant(d,8,14,9,fruit=name=='sunseed_loci')
            if name=='sunseed_twin':
                for x,y in [(5,3),(11,5)]:
                    d.ellipse((x-2,y-2,x+2,y+3),fill='#ae719b',outline='#654663')
                    d.point((x-1,y),fill='#ffd9ee')
            else:
                d.ellipse((5,4,11,10),fill='#a67d4a',outline='#63523a')
                d.point((7,7),fill='#fff9b2');d.point((10,7),fill='#fff9b2')
        save(image,'item/'+name,True)
        if name=='sunavalon_soul':save(image.resize((18,18),Image.Resampling.NEAREST),'mob_effect/sunavalon_blessing')


def stands():
    payload={}
    for shrine in (False,True):
        name='sunvine_shrine' if shrine else 'sunavalon_post'
        atlas=Image.new('RGBA',(128,128))
        palettes=[('#756184','#bba6ce','#5d4a76'),('#8f66a8','#e3beeb','#634479'),
                  ('#456848','#93b66a','#2e503f'),('#a88b50','#ebcb87','#795b43')] if shrine else [
                  ('#725940','#a68b5f','#473b34'),('#b18c60','#d4af78','#876439'),
                  ('#426a41','#94b165','#2b4937'),('#928056','#c7b578','#65583f')]
        for i,palette in enumerate(palettes):tools.swatch(atlas,i,*palette,mottled=True)
        d=ImageDraw.Draw(atlas)
        if shrine:
            for y in range(32):
                for x in range(32):
                    if 1<x<30 and 1<y<30:
                        c=atlas.getpixel((x,y));atlas.putpixel((x,y),(*c[:3],110))
            d.line([(3,20),(10,13),(14,15),(24,4)],fill='#e6c3ee',width=2)
        else:
            for x in (3,9,18,24):d.line([(x,0),(x,12),(x+2,16),(x+2,31)],fill='#514232',width=2)
            for i in range(2,15,3):d.rectangle((32+i,i,63-i,31-i),outline='#88683e')
        a,b=(0,16) if shrine else (4,12)
        pieces=[('core',[a,0,a],[b,16,b],dict(all=0,up=1,down=1))]
        for i,(lo,hi) in enumerate([([a-.2,1,a-.2],[b+.2,2.4,b+.2]),([a-.1,3,a+.5],[a+1,5,b]),([a+.3,4,b-1],[a+4,6,b+.1])]):
            pieces.append((f'vine_{i}',lo,hi,dict(all=2)))
        if shrine:pieces.append(('root',[2,0,2],[14,2,14],dict(all=3)))
        payload[name]=tools.block(name,pieces,atlas)
        if shrine:
            model=payload[name]['model'];model['render_type']='minecraft:translucent'
            tools.write(ASSETS/'models/block/sunvine_shrine.json',model)
    return payload


def specter():
    # Slim player geometry is shared with the runtime HumanoidNpcRenderer.
    project=json.loads((HERE.parent/'guaba_yingrong/guaba_yingrong-review.bbmodel').read_text())
    skin=Image.new('RGBA',(64,64)); d=ImageDraw.Draw(skin)
    for e in project['elements']:
        if e.get('inflate'):continue
        head=e['name'].lower()=='head'
        for face,uv in e['faces'].items():
            x,y,X,Y=map(int,uv['uv']);left,right=sorted((x,X));top,bottom=sorted((y,Y))
            color=('#c1c1d1' if head else '#eeeef2') if face in ('north','up') else ('#9c9cab' if head else '#d0d2df')
            d.rectangle((left,top,right-1,bottom-1),fill=color)
    d.rectangle((8,10,15,15),fill='#efd2bf')
    d.polygon([(8,8),(15,8),(15,10),(13,12),(13,10),(11,11),(11,10),(8,11)],fill='#b7b8c9')
    d.line([(9,9),(12,8),(14,8)],fill='#e8e5e9')
    for x in (9,13):
        d.line((x,12,x+1,12),fill='#638c89');d.point((x,11),fill='#79747c')
    d.point((12,14),fill='#b19086')
    for y in (21,22):d.line((20,y,27,y),fill='#303246')
    d.line((23,21,23,28),fill='#303246',width=2)
    d.line([(20,20),(23,23),(27,20)],fill='#d4b15d')
    for x,y in ((44,20),(36,52)):
        d.rectangle((x,y+8,x+2,y+9),fill='#d4b15d');d.rectangle((x,y+10,x+2,y+11),fill='#ebcaba')
    for x,y in ((4,20),(20,52)):d.rectangle((x,y+9,x+3,y+10),fill='#c1bdca')
    save(skin,'entity/specter')
    project['name']='specter'
    project['textures']=[tools.texture_entry('specter',skin)]
    tools.write(HERE/'specter.bbmodel',project)
    bones=[]
    for e in project['elements']:
        if e.get('inflate'):continue
        uv={face:{'uv':f['uv'][:2],'uv_size':[f['uv'][i+2]-f['uv'][i] for i in (0,1)]} for face,f in e['faces'].items()}
        cube=dict(origin=e['from'],size=[b-a for a,b in zip(e['from'],e['to'])],uv=uv)
        bones.append(dict(name=e['name'],pivot=e['origin'],cubes=[cube]))
    return dict(geometry=dict(bones=bones),texture=tools.uri(skin),height=32)


def main():
    plants()
    items()
    payload=stands()
    payload['specter']=specter()
    template=(SHARED/'review-template.html').read_text().replace('张家与旮旯','圣种系列')
    options='<option value="specter">Specter</option><option value="sunavalon_post">圣天之桩</option><option value="sunvine_shrine">圣蔓之社</option>'
    template=re.sub(r'(<select id="galgame-model">).*?(</select>)',r'\g<1>'+options+r'\2',template)
    template=template.replace("model('zhang')","model('specter')").replace('tw = th = 128;', "tw = th = name === 'specter' ? 64 : 128;")
    (HERE/'review.html').write_text(template.replace('__GALGAME_ASSETS__',json.dumps(payload,separators=(',',':'))))


if __name__=='__main__':main()
