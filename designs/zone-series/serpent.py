"""Ivory Ouroboros rig. Model coordinates are in pixels, with the eye facing -Z."""
import math
from PIL import Image, ImageDraw

TAU = math.tau
COUNT = 28
TILE = 32
# Opaque tiles in the first row, matching triangular masks below.
IVORY, PEARL, SHADE, JADE, GOLD, DARK, IRIS, EYE = range(8)
COLORS = ('#f4f2de', '#fffbed', '#cddcd0', '#249e92', '#edc452', '#264345', '#80568d', '#fed85d')


def texture():
    sheet = Image.new('RGBA', (8*TILE, 2*TILE))
    for index, color in enumerate(COLORS):
        tile = Image.new('RGBA', (TILE, TILE), color)
        pen = ImageDraw.Draw(tile)
        if index in (IVORY, PEARL, SHADE):
            # Two broken inlay lines climb the edge of each porcelain facet.
            pen.line([(3,31),(7,23),(10,23),(13,16)], fill='#6caea1', width=2)
            pen.line([(7,31),(11,24),(14,24),(16,19)], fill='#e2b653', width=2)
            pen.line([(21,16),(25,22),(28,22)], fill='#cad7c8')
        elif index in (GOLD, JADE):
            pen.line([(6,31),(13,20),(13,12),(16,3)],fill='#faf2bb',width=2)
        elif index == EYE:
            pen.rectangle((0,0,31,31),fill=(0,0,0,0))
            pen.ellipse((0,1,31,30), fill='#244841')
            for inset,c in [(2,'#dab44e'),(4,'#e6fbce'),(6,'#54bdaa'),(9,'#674d82')]:
                pen.ellipse((inset,inset-1,31-inset,32-inset),fill=c)
            pen.polygon([(17,4),(20,15),(16,28),(13,17)],fill='#162c39')
            pen.rectangle((10,8,12,10),fill='#fffbe3')
        sheet.paste(tile,(index*TILE,0))
        mask=Image.new('L',(TILE,TILE))
        ImageDraw.Draw(mask).polygon([(15,0),(16,0),(31,31),(0,31)],fill=255)
        tile.putalpha(mask)
        sheet.paste(tile,(index*TILE,TILE))
    return sheet


def plus(a,b): return tuple(x+y for x,y in zip(a,b))
def diff(a,b): return tuple(x-y for x,y in zip(a,b))
def times(a,k): return tuple(x*k for x in a)
def dot(a,b): return sum(x*y for x,y in zip(a,b))
def cross(a,b): return (a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0])
def unit(a): return times(a,1/math.sqrt(dot(a,a)))
def clean(a): return [round(x,4) for x in a]


def rotation(x,y,z):
    """XYZ basis columns to Bedrock's Z-Y-X cube rotation, including its mirrored X."""
    yaw=math.asin(max(-1,min(1,-x[2])))
    if abs(math.cos(yaw))>1e-7:
        pitch,roll=math.atan2(y[2],z[2]),math.atan2(x[1],x[0])
    else:
        pitch,roll=math.atan2(-z[1],y[1]),0
    return clean(map(math.degrees,(-pitch,yaw,-roll)))


def uv(tile,triangular=False):
    return dict(uv=[tile*TILE, TILE if triangular else 0], uv_size=[TILE,TILE])


def facet(left,right,tip,color,face):
    # A symmetric cutout on a rotated planar cube gives a real triangular facet in GeckoLib 4.
    base=times(plus(left,right),.5)
    edge=diff(right,left)
    rise=diff(tip,base)
    x,y=unit(edge),unit(rise)
    width,height=math.dist(left,right),math.dist(tip,base)
    return dict(origin=clean(plus(base,(-width/2,0,0))), size=clean((width,height,0)),
                pivot=clean(base), rotation=rotation(x,y,cross(x,y)),
                uv={face:uv(color,True)})


def crystal(center, axis, side, width, thickness, forward, back, colors):
    """Eight closed facets. Opposed tips can have very different lengths."""
    axis=unit(axis)
    side=unit(diff(side,times(axis,dot(side,axis))))
    normal=unit(cross(axis,side))
    a,b=times(side,width/2),times(normal,thickness/2)
    corners=[plus(center,plus(times(a,i),times(b,j))) for i,j in [(-1,-1),(1,-1),(1,1),(-1,1)]]
    faces=[]
    for sign,length in ((1,forward),(-1,back)):
        tip=plus(center,times(axis,sign*length))
        for n,left in enumerate(corners):
            faces.append(facet(left,corners[(n+1)%4],tip,colors[n], 'south' if sign==1 else 'north'))
    return faces


def block(center,size,colors):
    return dict(origin=clean(diff(center,times(size,.5))),size=list(size),
                uv={face:uv(colors.get(face,colors['all'])) for face in ('north','south','east','west','up','down')})


def group(name,center,cubes=(),parent='root'):
    return dict(name=name,parent=parent,pivot=clean(center),cubes=list(cubes))


def rest(i):
    f=i/(COUNT-1)
    angle=-math.pi/2+f*(TAU-.40)
    return (36*math.cos(angle),8+40*math.exp(-(f/.19)**2)+22*max(0,(f-.72)/.28)**1.45,
            29*math.sin(angle))


def link_angles(vector):
    x,y,z=unit(vector)
    return (math.degrees(math.asin(y)),math.degrees(math.atan2(x,z)),0)


def build():
    bones=[dict(name='root',pivot=[0,8,0])]
    for i in range(COUNT):
        p=rest(i)
        tangent=unit(diff(rest(min(COUNT-1,i+1)),rest(max(0,i-1))))
        outward=unit(cross((0,1,0),tangent))
        u=i/(COUNT-1)
        width=(14.5-7.8*u)*(1+.12*math.sin(i*1.73))
        shell=crystal(p,tangent,outward,width,width*.84,8.3-2*u,7.8,
                      [IVORY,PEARL,SHADE,IVORY])
        # Wide neck shields, swept single flanks in the belly, paired barbs along the tail.
        signs=((-1,1) if i<6 or i>21 else ((-1,) if i%3==0 else (1,)))
        for sign in signs:
            height=(13-5*u)*(1+.32*math.sin(i*2.2+sign))
            stem=plus(p,plus(times(outward,sign*width*.34),(0,width*.18,0)))
            blade=plus(times(outward,sign*(.62 if i<6 else .95)),plus((0,.78,0),times(tangent,.90)))
            shell+=crystal(stem,blade,tangent,6.8-2.6*u,3.8-1.8*u,height,2.8,
                           [PEARL,IVORY,GOLD if i%4==0 else SHADE,JADE])
        if i+1<COUNT:
            # The narrow interlocking spine stretches between joints on the lunge.
            # Outer plates remain rigid, so their tips keep a crisp outline.
            span=diff(rest(i+1),p)
            length=math.dist(p,rest(i+1))
            core=block(plus(p,(0,0,length/2)),(width*.50,width*.51,length+1.4),
                       {'all':SHADE,'up':IVORY,'down':JADE})
            link=group(f'joint_{i:02}',p,[core])
            link['rotation']=clean(link_angles(span))
            bones.append(link)
        bones.append(group(f'scale_{i:02}',p,shell))
    head=rest(0)
    def at(x,y,z): return plus(head,(x,y,z))
    skull=crystal(at(0,0,-2),(0,0,-1),(1,0,0),21,14,12,9,[IVORY,SHADE,PEARL,IVORY])
    # Splayed cheek shields and swept-back paired horns enclose a single forward-facing iris.
    for s in (-1,1):
        skull+=crystal(at(s*8,2,-5),(s*.83,.60,.47),(0,0,1),8,5,16,4,[IVORY,JADE,PEARL,IVORY])
        skull+=crystal(at(s*7,7,-3),(s*.32,.92,.36),(1,0,0),4.8,4,15,3,[GOLD,IVORY,PEARL,IVORY])
        skull+=crystal(at(s*8,-4,-8),(-s*.13,-1,-.30),(1,0,0),3.4,3,8,1,[PEARL,IVORY,GOLD,IVORY])
    skull+=crystal(at(0,-3,-10),(0,-.08,-1),(1,0,0),13,6,10,4,[PEARL,IVORY,JADE,IVORY])
    iris=block(at(0,2,-12),(15,11.5,0),{'all':EYE})
    iris['uv']={'north':uv(EYE)}
    skull.append(iris)
    bones.append(group('skull',head,skull,'scale_00'))
    hinge=at(0,-5,-3)
    jaw=crystal(at(0,-6,-7),(0,0,-1),(1,0,0),13,4,10,4,[IVORY,JADE,PEARL,SHADE])
    bones.append(group('jaw',hinge,jaw,'skull'))
    bones.append(group('orbit',(0,25,0)))
    for i in range(6):
        angle=i*TAU/6
        radial=(math.cos(angle),0,math.sin(angle))
        tangent=(-radial[2],0,radial[0])
        p=plus(times(radial,31),(0,25,0))
        # Each glyph is a hooked ivory lance with a separate, backward-facing teal barb.
        axis=plus(tangent,(0,.45*(-1)**i,0))
        lance=crystal(p,axis,radial,6,3.5,13.5,4,[PEARL,JADE,IVORY,GOLD])
        lance+=crystal(plus(p,times(radial,2)),plus(times(tangent,-1),times(radial,.65)),
                       (0,1,0),3.5,3,8,1,[GOLD,JADE,JADE,PEARL])
        bones.append(group(f'blade_{i}',p,lance,'orbit'))
    actions={name:animate(name,duration) for name,duration in (
        ('idle',3.2),('coil',1.25),('lunge',.75),('crawl',2.0),('cast',20),('mend',2),
        ('myth',4),('howl',3),('shift',3))}
    # Split the same timeline on the server's summon beat. A client joining mid-charge
    # still receives the release pose when the dragons appear.
    full=actions['cast']
    for name,start,end in [('cast',0,10),('release',10,20)]:
        tracks={}
        for bone,channels in full['bones'].items():
            tracks[bone]={}
            for channel,frames in channels.items():
                if len(frames)==1:
                    track={'0':next(iter(frames.values()))}
                else:
                    track={str(round(float(k)-start,4)):v for k,v in frames.items() if start<=float(k)<=end}
                tracks[bone][channel]=track
        actions[name]=dict(loop=True,animation_length=end-start,bones=tracks)
    return bones,actions


def curve(t,keys):
    for (a,x),(b,y) in zip(keys,keys[1:]):
        if t<=b:
            k=max(0,(t-a)/(b-a))
            return x+(y-x)*k
    return keys[-1][1]


def motion(name,t,i):
    f=i/(COUNT-1); x,y,z=rest(i)
    front=math.exp(-(f/.21)**2)
    angle=-math.pi/2+f*(TAU-.40)
    wave=math.sin(TAU*t-TAU*f)
    sway=math.sin(TAU*t)
    radius,lift,thrust,side,bank=0,0,0,0,0
    if name=='idle':
        radius=2.4*wave; lift=(1.8+2.4*front)*wave; side=4*sway*front; bank=5*wave
    elif name=='coil':
        k=curve(t,[(0,0),(.60,.80),(.84,1),(1,.98)])
        radius=-9*k; lift=-16*k*front; thrust=17*k*front; side=-9*k*front; bank=-18*k*front
    elif name=='lunge':
        k=curve(t,[(0,0),(.18,1),(.45,.94),(.76,.32),(1,0)])
        recoil=1-min(1,t*6)
        radius=-9*recoil+3*k*wave; lift=(-16*recoil-13*k)*front
        thrust=(17*recoil-41*k)*front; side=(-9*recoil+9*k)*front; bank=19*k*front
    elif name=='crawl':
        radius=6*math.sin(TAU*(t-1.4*f)); lift=(9-y)*.91+2.6*wave
        side=8*sway*front; thrust=-7*front; bank=15*wave
    elif name=='cast' or name=='mend':
        turns=5 if name=='cast' else 1
        wave=math.sin(TAU*turns*t-TAU*f)
        if name=='cast':
            charge=curve(t,[(0,0),(.13,.62),(.46,1),(.49,1),(.51,-.85),(.61,0),(1,0)])
        else: charge=math.sin(math.pi*t)**2
        radius=-6*charge+2*wave; lift=12*charge*(.3+front)+2.8*wave
        side=9*front*charge; bank=12*wave
    elif name=='myth':
        # A rolling vertical wave travels around the coil. The head recoils on each bolt.
        beat=max(0,1-min(abs(4*t-b) for b in (1,2.1,3.2))/.25)
        radius=7*wave; lift=8+11*wave+front*5*beat; side=10*front*sway
        thrust=-14*front*beat; bank=24*wave
    elif name=='howl':
        k=curve(t,[(0,0),(.22,.35),(1/3,1),(.49,.97),(.72,.62),(1,0)])
        radius=-6*k; lift=21*k*front+3*k; thrust=8*k*front; bank=-16*k*front
    else:
        k=math.sin(math.pi*t)**2
        radius=-8*k+6*k*wave; lift=k*(13+10*wave); side=10*k*wave; bank=38*k*wave
    return (radius*math.cos(angle)+side, lift, radius*math.sin(angle)+thrust),bank


def orbit(name,t):
    """Yaw, radial displacement, rise and scale of the blade ring."""
    if name=='cast':
        # 200 ticks of charge. At the summon beat the blades clear the outside of the coil.
        yaw=curve(t,[(0,0),(.12,45),(.32,370),(.46,1040),(.50,1440),(.54,1510),(.65,1680),(1,1800)])
        radius=curve(t,[(0,-12),(.14,5),(.35,10),(.46,9),(.49,-15),(.505,46),(.56,37),(.70,1),(1,-12)])
        up=curve(t,[(0,-6),(.23,11),(.45,17),(.49,10),(.505,18),(.64,4),(1,-6)])
        scale=curve(t,[(0,.12),(.10,1),(.47,1),(.505,1.62),(.59,.90),(.77,.20),(1,.12)])
        return yaw,radius,up,scale
    k=math.sin(math.pi*t)**2
    if name=='shift': return 720*t, -12+32*k, 26*k, .12+1.23*k
    if name=='myth': return 720*t, 8+5*math.sin(TAU*t), 6*math.sin(TAU*t), .85
    if name=='howl': return 360*t, -9+43*curve(t,[(0,0),(.30,.2),(1/3,1),(.62,.65),(1,0)]), 12*k, .15+1.05*k
    if name=='mend': return -360*t, 21-44*t, 10-13*t, 1.15*(1-t)+.08
    return 0,-12,-6,.001


def animate(name,duration):
    # Include exact combat beats as well as regular samples of the travelling waves.
    divisions=50 if name=='cast' else 20
    times=sorted(set([round(n/divisions,5) for n in range(divisions+1)]+{
        'cast':[.12,.14,.23,.32,.35,.45,.46,.47,.49,.5,.505,.54,.56,.59,.61,.64,.65,.70,.77],
        'howl':[1/3,.22,.49,.72], 'lunge':[.18,.45,.76], 'coil':[.84], 'myth':[.25,.525,.8]
    }.get(name,[])))
    parts={}
    def put(bone,channel,key,vector):
        parts.setdefault(bone,{}).setdefault(channel,{})[key]=clean(vector)
    for t in times:
        key=str(round(t*duration,2))
        for i in range(COUNT):
            offset,bank=motion(name,t,i)
            if i+1<COUNT:
                span=diff(rest(i+1),rest(i))
                next_offset,_=motion(name,t,i+1)
                moved=plus(span,diff(next_offset,offset))
                angles=diff(link_angles(moved),link_angles(span))
                put(f'joint_{i:02}','position',key,offset)
                put(f'joint_{i:02}','rotation',key,[((a+180)%360)-180 for a in angles])
                put(f'joint_{i:02}','scale',key,(1,1,math.sqrt(dot(moved,moved)/dot(span,span))))
            put(f'scale_{i:02}','position',key,offset)
            put(f'scale_{i:02}','rotation',key,(bank*.38,bank*.45,bank*.8))
        yaw,radial,rise,scale=orbit(name,t)
        put('orbit','rotation',key,(4*math.sin(TAU*t) if scale>.5 else 0,yaw,0))
        for i in range(6):
            a=TAU*i/6
            dy=3.4*math.sin(TAU*t+a)*min(1,scale)
            if name=='cast':
                fan=curve(t,[(0,0),(.46,0),(.49,82),(.505,94),(.58,85),(.67,0),(1,0)])
                put(f'blade_{i}','rotation',key,(0,fan,0))
            put(f'blade_{i}','position',key,(radial*math.cos(a),rise+dy,radial*math.sin(a)))
            put(f'blade_{i}','scale',key,(scale,scale,scale))
        tip= -curve(t,[(0,0),(.22,10),(1/3,52),(.6,43),(1,0)]) if name=='howl' else 0
        put('skull','rotation',key,(tip,10*math.sin(TAU*t),0))
        gape=curve(t,[(0,6),(.15,32),(.45,42),(1,4)]) if name=='lunge' else 44*math.sin(math.pi*t)**2 if name=='howl' else 4+3*math.sin(TAU*t)
        put('jaw','rotation',key,(gape,0,0))
    # Constant channels need one key, not a dense sequence of identical samples.
    for channels in parts.values():
        for name_,frames in list(channels.items()):
            if len(set(map(tuple,frames.values())))==1: channels[name_]={next(iter(frames)):next(iter(frames.values()))}
    return dict(loop=True,animation_length=duration,bones=parts)
