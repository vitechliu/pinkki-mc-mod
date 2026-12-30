"""Original pixel patterns for the Create route, authored on the item grid."""
from generate import ASSETS, WIKI, write
from PIL import Image, ImageDraw

brown = '201921 38232a 593631 875344 b77a57 f5c896'
pink = '66193d a52c64 dd4684 f677a1 ffb9d2 fff1ed'
dark = '160f1c 281929 39202a 573037 8d4442 d8835c'
accent = dict(zip('rRWhHpc', 'b11326 ff3825 ffc679 986979 ffc0cf f777a3 fff3ec'.split()))


def sprite(rows, tones=brown, size=16):
    colors = {**dict(zip('012345', tones.split())), **accent}
    image = Image.new('RGBA', (size, size))
    for y, row in enumerate(rows.strip().splitlines()):
        assert len(row) <= size, row
        for x, char in enumerate(row):
            if char != '.':
                image.putpixel((x, y), (*bytes.fromhex(colors[char]), 255))
    return image


def publish(name, image):
    image.save(ASSETS/f'textures/item/{name}.png')
    image.save(WIKI/f'{name}.png')
    parent = 'handheld' if name in ('niumo_alloy_blade', 'niumo_rod') else 'generated'
    write(ASSETS/f'models/item/{name}.json', {'parent': 'minecraft:item/'+parent,
          'textures': {'layer0': 'pinkkicore:item/'+name}})


def main():
    plate = """
..............
.........00
.......004500
.....0045544300
...0045544333320
.004554433223320
045544332233220
054433223322110
.0332233221100
..0233221100
...0221100
....0100
.....0"""
    publish('pink_sheet', sprite(plate, pink))
    publish('niumo_sheet', sprite(plate))
    publish('crushed_raw_pink', sprite("""
................
.........000
..00....04530
.0530..045320
.0310..033210
..00.00.0110.00
....0540.00.0430
...054330...0210
..0453320.00.00
.055442210540
.03432210543200
..02211003320530
.0.0000..0110210
030.0520.000.00
.0..010...020
.....0.....0""", pink))
    publish('niumo_nugget', sprite("""
................
................
................
................
.......000
.....004540
....0455430
....05443320
...044333220
...03222210
....021110
.....0000"""))
    publish('niumo_ingot', sprite("""
................
................
.0...........0
.050....000.050
.04500045550040
..034554443430
..044433333320
.05433222112220
.04321Rr11rR120
023222114431210
032112240041100
.012221333100
...01211100
.....0100
......0"""))
    publish('niumo_alloy', sprite("""
................
................
................
........000
......0054400
....0045443340
..004544333320
.044433332222r0
.04332222111rR0
0432221111rRr00
03221111rRr00
.01221rRr00
...01rr00
.....00""", dark))
    head = """
.0............0
.05...0000...50
.04500444400540
..034433334430
...0322222230
...02Rr11rR20
....01344310
....04033040
.....033330
......0000"""
    publish('niumo_component', sprite(head+"""
....0cHpppH0
....0Hpppph0
...0cHHHppph0
....0hhhhhh0
.....05..05
.....00..00"""))
    emblem = sprite(head)
    effect = Image.new('RGBA',(18,18))
    effect.paste(emblem,(1,4))
    effect.save(ASSETS/'textures/mob_effect/lingering_niumo.png')
    rod = Image.new('RGBA',(32,32))
    pen = ImageDraw.Draw(rod)
    for dx, color in enumerate(['211822','422b27','b17244','e9a46a','73422d','211822']):
        pen.line((1+dx,29,23+dx,7), '#'+color)
    for i in range(3):
        pen.line((4+i,29-i,6+i,31-i),'#412429')
    rod.paste(emblem,(16,1),emblem)
    publish('niumo_rod', rod)
    mechanism = """
................
..00000....000
.05444300004430
.04322344433220
.03220000002210
..030001100030
..030012210030
..030123321030
..030123321030
..030012210030
..030001100030
.04320000002220
.03224444432210
.02111000011110
..0000....0000"""
    publish('incomplete_niumo_mechanism', sprite(mechanism))
    gear = sprite(mechanism)
    teeth = sprite("""
...RR
.R.Rr.R
.rRRRRr
RRR..rRR
Rrr..rrr
.rRrrRr
.R.rr.r
...rr""",size=8)
    gear.paste(teeth, (4,4), teeth)
    publish('niumo_mechanism', gear)
    publish('niumo_upgrade_template',sprite("""
................
....00000000
...0544444430
..054333333320
..04322WW22220
..0432WRRR2220
..042WRRRRr220
..032R1RR1r210
..03221RR12210
..03221RR12210
..03221rr12210
..022211112110
..021111111110
...0112222110
....00000000"""))
    sword = Image.new('RGBA',(32,32))
    draw = ImageDraw.Draw(sword)
    for points, color in [
        ([(1,28),(10,19),(7,16),(7,13),(12,16),(24,6),(30,0),(30,6),(27,12),(16,21),(19,25),(17,25),(13,23),(5,31),(2,31)], '130e1b'),
        ([(12,17),(25,6),(29,2),(26,10),(15,21)],'643337'),
        ([(13,18),(23,10),(28,5),(25,11),(15,20)],'321825'),
        ([(15,20),(25,11),(29,4),(28,9),(26,12),(16,20)],'bc5d4c'),
        ([(15,21),(25,13),(28,9),(26,12),(17,20)],'ffab6f'),
        ([(2,28),(10,20),(12,22),(4,30)],'794539'),
        ([(8,15),(15,18),(18,24),(12,22)],'9e192c'),
        ([(8,15),(12,17),(15,21),(18,24),(13,21)],'fc3424'),
        ([(11,20),(13,18),(15,20),(13,22)],'2a1120')]:
        draw.polygon(points, '#'+color)
    draw.line((13,16,26,5),'#ae614f')
    for i in range(4):
        draw.line((3+i*2,27-i*2,5+i*2,29-i*2),'#351f28')
    draw.line((12,20,14,19),'#ff2c21')
    draw.point([(13,19),(13,20),(8,15),(17,23),(4,29)],'#ffce87')
    publish('niumo_alloy_blade', sword)


if __name__ == '__main__':
    main()
