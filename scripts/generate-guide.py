#!/usr/bin/env python3
"""Compile the supported player-Wiki Markdown subset into bundled offline guide resources."""
import argparse
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parent.parent
LEGACY_PAGES = ('handbook', 'items', 'guaba-workbench', 'guaba-potions', 'recipes', 'compatibility', 'bosses')
ITEM_DETAIL_PAGES = ('tools', 'equipment', 'work-blocks')
ITEM_IMAGES = {'/images/guaba_charging_station.png': 'pinkkicore:guaba_charging_station', '/images/charged_creeper_spawn_egg.png': 'pinkkicore:charged_creeper_spawn_egg', '/images/thunder_guaba.png': 'pinkkicore:thunder_guaba', '/images/guaba_bow.png': 'pinkkicore:guaba_bow', '/images/guaba_sword.png': 'pinkkicore:guaba_sword', '/images/guaba.png': 'pinkkicore:guaba',
               '/images/guaba_workbench.svg': 'pinkkicore:guaba_workbench'}
ITEM_IMAGES.update({f'/images/{name}.png': f'pinkkicore:{name}' for name in
                    ('guaba_hood', 'pink_blessing', 'wu_statue', 'ring_of_five_curses', 'pink_ore', 'deepslate_pink_ore', 'raw_pink', 'pink_ingot', 'pink_nugget', 'pink_block', 'raw_pink_block')})


ITEM_IMAGES.update({
    f'/images/{name}.png': f'pinkkicore:{name}'
    for name in ('guaba_lucky_block', 'guaba_bed', 'cloud_dream', 'guaba_cloud_dream', 'nether_dream', 'guaba_nether_dream', 'zhang_fav', 'sorrow_tear', 'guaba_soul', 'chuan_zi', 'silence_core', 'glass_shards', 'rainwater', 'chicken_claw', 'snake_skin', 'new_egg', 'maliss_tb_11', 'shattered_rain', 'bingwa_orange', 'za_fish', 'galgame_arcade', 'pinkki_nm', 'niumo_fan_catalyst', 'niumo_table', 'sunavalon_soul', 'galgame_soul', 'demon_soul', 'zone_soul', 'forgotten_fragment', 'annual_svip7', 'admin_badge', 'owner_badge')
})
ITEM_IMAGES.update({
    f'/images/{prefix}guaba_dragon_egg.png': f'pinkkicore:{prefix}guaba_dragon_egg'
    for prefix in ('', 'pink_', 'thunder_', 'cloud_', 'nether_', 'silence_')
})


def read_pages(root, minecraft_version, primary):
    root = root.resolve()
    pages = {}
    sources = (*LEGACY_PAGES, *ITEM_DETAIL_PAGES)
    if primary:
        sources += ('guide', 'galgame', 'niumo', 'sunseed', 'jiaochou-cat', 'silence', 'yue-tian-han', 'white-saint', 'structures', 'zone', 'garrison-terminal')
    for page in sources:
        source = (root / 'wiki' / f'{page}.md').read_text()
        # Unlike shared guide-version sections, these mechanics belong to just one target.
        source = re.sub(r'<!-- guide-target: ([\d.]+) -->\n(.*?)<!-- /guide-target -->\n?',
                        lambda match: match[2] if minecraft_version == match[1] else '', source, flags=re.S)
        source = re.sub(r'<!-- guide-version: ([\d.]+) -->\n(.*?)<!-- /guide-version -->\n?',
                        lambda match: match[2] if minecraft_version == match[1] or (primary and match[1] == "1.20.1") else '', source, flags=re.S)
        source = re.sub(r'<!-- wiki-only -->\n.*?<!-- /wiki-only -->\n?', '', source, flags=re.S)
        if minecraft_version != '1.20.1':
            source = re.sub(r'<!-- guide-mod: (?:create|create_connected) -->\n.*?<!-- /guide-mod -->\n?', '', source, flags=re.S)
            source = re.sub(r'<!-- guide-mod: !create -->\n(.*?)<!-- /guide-mod -->\n?', r'\1', source, flags=re.S)
        imports = dict(re.findall(r"import (\w+) from '([^']+\.json)'", source))
        source = re.sub(r'<script setup>.*?</script>', '', source, flags=re.S)
        title = re.search(r'^# (.+)$', source, re.M).group(1)
        blocks = []
        required_mods = []
        for line in source.splitlines():
            if line.startswith('<!-- guide-mod: ') and line.endswith(' -->'):
                if required_mods:
                    raise ValueError(f'{page}: nested guide-mod')
                required_mods = line.removeprefix('<!-- guide-mod: ').removesuffix(' -->').split(',')
                continue
            if line == '<!-- /guide-mod -->':
                if not required_mods:
                    raise ValueError(f'{page}: unexpected end of guide-mod')
                required_mods = []
                continue
            if line.startswith('# '):
                continue
            start = len(blocks)
            heading = re.match(r'^(#{2,3}) (.+?)(?: \{#([^}]+)\})?$', line)
            if heading:
                label = heading[2]
                anchor = heading[3] or re.sub(r'[^\w\u4e00-\u9fff -]', '', label).strip().replace(' ', '-').lower()
                blocks.append(dict(type='heading', text=label, anchor=anchor, level=len(heading[1])))
            elif line.startswith('<table'):
                effect = 'thunder_guaba' if 'data-effect="thunder_guaba"' in line else 'guaba'
                blocks.append(dict(type='potion_stats', id=effect))
            elif line.startswith(('<thead', '<tbody', '</table')):
                continue
            elif any(f'<{component} ' in line for component in ('CraftingRecipe', 'CreateProcessing', 'SunavalonRecipe', 'GuabaConversion', 'GuabaCharging', 'SmeltingRecipe')):
                variable = re.search(r':recipe="(\w+)"', line).group(1)
                path = (root / 'wiki' / imports[variable]).resolve()
                relative = path.relative_to(root / 'versions/1.20.1/src/main/resources/data')
                namespace, _, *parts = relative.parts
                blocks.append(dict(type='recipe', id=namespace + ':' + '/'.join(parts).removesuffix('.json')))
            elif line.strip() in ('<GuabaBrewing />', '<GuabaBrewing thunder />'):
                effect = 'thunder_guaba' if ' thunder ' in line else 'guaba'
                blocks.append(dict(type='brewing', id=effect))
            elif line.startswith('<!-- guide-summary: ') and line.endswith(' -->'):
                if primary:
                    blocks.append(dict(type='text', text=line.removeprefix('<!-- guide-summary: ').removesuffix(' -->')))
            elif re.match(r'!\[.*\]\((.*)\)', line):
                path = re.match(r'!\[.*\]\((.*)\)', line)[1]
                if path == '/images/guaba_ink_juicing.png':
                    blocks.extend([dict(type='item', id='pinkkicore:guaba'),
                                   dict(type='item', id='pinkkicore:guaba_ink_juicer'),
                                   dict(type='item', id='minecraft:ink_sac')])
                    continue
                if path == '/images/thunder_guaba_conversion.svg':
                    blocks.extend([dict(type='item', id='pinkkicore:guaba'),
                                   dict(type='text', text='掉在地上的瓜巴遭受雷击 → 等量雷霆瓜巴'),
                                   dict(type='item', id='pinkkicore:thunder_guaba')])
                    continue
                if path not in ITEM_IMAGES:
                    raise ValueError(f'{page}: add a native item/image mapping for {path}')
                item = ITEM_IMAGES[path]
                if item == 'pinkkicore:ring_of_five_curses' and minecraft_version == '1.20.1':
                    item = 'pinkkicore:wu_ring'
                blocks.append(dict(type='item', id=item))
            elif line.startswith('```') or re.match(r'^\|[\s:|-]+\|$', line):
                continue
            elif line.startswith('|'):
                blocks.append(dict(type='text', text=' · '.join(c.strip() for c in line.strip('|').split('|'))))
            elif line.strip():
                if '<' in line:
                    raise ValueError(f'{page}: unsupported guide markup: {line}')
                blocks.append(dict(type='text', text=line.lstrip('> ')))
            if primary and required_mods:
                for index in range(start, len(blocks)):
                    blocks[index]['requiredMods'] = required_mods
        if required_mods:
            raise ValueError(f'{page}: unclosed guide-mod')
        pages[page] = dict(id=page, title=title, blocks=blocks)
    if not primary:
        # Older readers keep the original seven entries and resolve item links inside one chapter.
        items = pages['items']
        items['title'] = '道具与方块'
        for detail in ITEM_DETAIL_PAGES:
            items['blocks'].extend(pages.pop(detail)['blocks'])
        for entry in pages.values():
            for block in entry['blocks']:
                if 'text' in block:
                    for detail in ITEM_DETAIL_PAGES:
                        block['text'] = block['text'].replace(f'./{detail}.md#', './items.md#')
    return pages


def player_chapters(pages, minecraft_version):
    entries = []
    routes = {'guide': 'handbook', 'handbook': 'handbook#reading', 'recipes#guide-book': 'handbook#guide-book'}

    def part(page, anchor='', *, children=True, heading=False, types=None):
        blocks = pages[page]['blocks']
        if anchor:
            start = next((i for i, block in enumerate(blocks) if block.get('anchor') == anchor), None)
            if start is None:
                raise ValueError(f'Missing guide source section: {page}#{anchor}')
            level = blocks[start]['level'] if children else 3
            end = next((i for i in range(start + 1, len(blocks)) if blocks[i].get('level', 4) <= level), len(blocks))
            selected = blocks[start if heading else start + 1:end]
        else:
            end = len(blocks) if children else next((i for i, block in enumerate(blocks) if 'anchor' in block), len(blocks))
            selected = blocks[:end]
        return page, anchor, [block.copy() for block in selected if types is None or block['type'] in types]

    def recipe(page_anchor):
        return part('recipes', page_anchor, types={'recipe'})

    def chapter(page_id, title):
        entries.append(dict(id=page_id, title=title, blocks=[]))

    def add(anchor, title, *parts, toc=None, required_mods=()):
        entry = entries[-1]
        destination = entry['id'] + ('#' + anchor if anchor else '')
        blocks = entry['blocks']
        if anchor:
            header = dict(type='heading', anchor=anchor, text=title)
            if toc is not False:
                header['toc'] = toc or title
            if required_mods:
                header['requiredMods'] = list(required_mods)
            blocks.append(header)
        for page, source, selected in parts:
            if page and (source or page not in routes):
                routes[page + ('#' + source if source else '')] = destination
            for block in selected:
                block['sourcePage'] = page
                block['section'] = destination
                if child_anchor := block.get('anchor'):
                    routes[f'{page}#{child_anchor}'] = f'{entry["id"]}#{child_anchor}'
                blocks.append(block)

    equipment_mods = ('silentgear', 'tconstruct', 'tetra')
    chapter('handbook', '序章')
    add('', '', part('guide', children=False))
    add('guide-book', '瓜巴手册', part('guide', 'guide-book'))
    add('reading', '阅读', part('handbook', 'reading'), part('handbook', '内容'))

    chapter('materials', '基础材料')
    add('', '', part('items', children=False))
    add('guaba', '瓜巴', part('items', 'guaba'), recipe('guaba'), part('compatibility', 'guaba'))
    add('thunder-guaba', '雷霆瓜巴', part('items', 'thunder-guaba'), part('compatibility', 'thunder-guaba'))
    add('cloud-dream', '云梦与瓜巴云梦', part('items', 'cloud-dream'), recipe('guaba-cloud-dream'))
    add('nether-dream', '冥梦与瓜巴冥梦', part('items', 'nether-dream'), recipe('guaba-nether-dream'))
    add('dream-materials', '梦系材料联动', part('compatibility', 'dream-materials'), required_mods=equipment_mods)
    add('galgame-soul', '旮旯之魂', part('galgame', 'galgame-soul'))
    add('demon-soul', '魔人之魂', part('niumo', 'demon-soul'))
    add('zone-materials', '忘我锭与忘我之魂', part('zone', 'materials'))
    add('sunavalon-soul', '圣天之魂', part('sunseed', 'sunavalon-soul'))

    chapter('tools', '道具')
    add('pink-ore', '粉红矿', part('tools', 'pink-ore', children=False))
    add('rain-materials', '碎玻璃与雨水', part('tools', 'rain-materials'))
    add('zhaoba', '爪子与爪巴', part('tools', 'zhaoba'))
    if minecraft_version == '1.20.1':
        add('bingwa-orange', '饼蛙的橘子', part('tools', 'bingwa-orange'))
    add('za-fish', '杂鱼与熟杂鱼', part('tools', 'za-fish'))
    add('new-egg', '新蛋', part('tools', 'new-egg'))
    add('xingke-sauce-bread', '星可酱与星可酱面包', part('tools', 'xingke-sauce-bread'))
    add('maliss-tb-11', '码丽丝<代码>TB-11', part('tools', 'maliss-tb-11'))
    add('guaba-za-fish', '瓜巴杂鱼', part('tools', 'guaba-za-fish'))
    add('guaba-lucky-block', '瓜巴幸运方块', part('tools', 'guaba-lucky-block'), recipe('guaba-lucky-block'))
    add('guaba-bed', '瓜巴床', part('tools', 'guaba-bed'), recipe('guaba-bed'))
    add('zhang-fav', '张哥之爱', part('galgame', 'zhang-fav'))
    add('pinkki-nm', '牛魔材料', part('niumo', 'pinkki-nm'))
    add('silence-core', '沉默之核', part('silence', 'silence-core'))
    add('sorrow-tear', '愁神之泪', part('jiaochou-cat', 'sorrow-tear'))
    add('guaba-source', '瓜巴之源', part('white-saint', 'guaba-source'))
    add('guaba-soul', '瓜巴之魂', part('white-saint', 'guaba-soul'))
    add('zone-travel', '进画与回程', part('zone', 'travel'))
    add('snake-skin', '蛇蛇皮', part('tools', 'snake-skin'))
    add('chuan-zi', '串子', part('yue-tian-han', 'chuan-zi'))

    add('guaba-dragon-eggs', '瓜巴龙蛋', part('tools', 'guaba-dragon-eggs'), part('recipes', 'guaba-dragon-eggs'))
    add('planting', '瓜巴种植与树木', part('sunseed', 'planting'), part('sunseed', 'mother', heading=True))
    add('spawn-eggs', '刷怪蛋', part('tools', 'spawn-eggs'))
    for anchor, title in (('charged-creeper-spawn-egg', '闪电苦力怕刷怪蛋'), ('guaba-dragon-spawn-egg', '朱罗纪瓜巴龙刷怪蛋'),
                          ('pinkki-spawn-egg', '粉红妹刷怪蛋'), ('guaba-yingrong-spawn-egg', '瓜巴影融刷怪蛋'),
                          ('bingwa-spawn-egg', '饼蛙刷怪蛋'), ('mob-spawn-eggs', '其他生物刷怪蛋')):
        add(anchor, title, part('tools', anchor), toc=False)

    chapter('work-blocks', '工作方块')
    add('guaba-workbench', '瓜巴工作台', part('guaba-workbench', children=False),
        recipe('guaba-workbench'), recipe('guaba-conversion'), part('guaba-workbench', '游戏内配方预览', heading=True),
        part('guaba-workbench', '获取与放置', heading=True), part('guaba-workbench', '红石控制', heading=True),
        part('guaba-workbench', '六面输入输出', heading=True))
    add('guaba-charging-station', '瓜巴充电桩', part('work-blocks', 'guaba-charging-station'),
        recipe('guaba-charging-station'), recipe('guaba-charging'))
    add('guaba-neutron-compressor', '瓜巴中子态素压缩机', part('work-blocks', 'guaba-neutron-compressor'),
        recipe('guaba-neutron-compressor'))
    add('guaba-ink-juicer', '瓜巴墨囊榨汁机', part('work-blocks', 'guaba-ink-juicer'), recipe('guaba-ink-juicer'))
    add('sword-in-stone', '石中剑', part('galgame', 'sword-in-stone'))
    add('galgame-arcade', '旮旯游戏机', part('galgame', 'galgame-arcade'))
    add('niumo-table', '牛魔台', part('niumo', 'niumo-table'))
    if minecraft_version == '1.20.1':
        add('niumo-line', '牛魔加工线', part('niumo', 'niumo-line'), required_mods=('create',))
    add('irons-charging', '铁魔法充能', part('recipes', 'irons-charging'), toc=False, required_mods=('irons_spellbooks',))
    add('ritual', '圣天树仪式', part('sunseed', 'ritual'))

    if minecraft_version == '1.20.1':
        add('wu-statue', '伍神像', part('work-blocks', 'wu-statue'))

    chapter('weapons', '武器与饰品')
    add('guaba-sword', '瓜巴剑', part('equipment', 'guaba-sword'), recipe('guaba-sword'))
    add('guaba-bow', '瓜巴弓', part('equipment', 'guaba-bow'), recipe('guaba-bow'))
    add('silent-blade', '无声之刃', part('silence', 'silent-blade'))
    add('niumato', '牛魔刀', part('niumo', 'niumato'))
    if minecraft_version == '1.20.1':
        add('niumo-rod', '牛魔棒', part('niumo', 'niumo-rod'), required_mods=('create',))
        add('alloy-blade', '牛魔合金刀', part('niumo', 'alloy-blade'), required_mods=('create',))
    add('accessories', '粉饰', part('equipment', 'accessories'))
    add('guaba-hood', '瓜巴头套', part('equipment', 'guaba-hood'), recipe('guaba-hood'))
    add('pink-blessing', '粉红之祝', part('equipment', 'pink-blessing'), recipe('pink-blessing'))

    if minecraft_version == '1.20.1':
        add('rikka-parasol', '六花的花伞', part('equipment', 'rikka-parasol'))
    add('shattered-rain', '碎雨相', part('equipment', 'shattered-rain'))
    add('ring-of-five-curses', '伍咒之戒', part('equipment', 'ring-of-five-curses'))
    add('favorite-person', '最爱之人', part('galgame', 'favorite-person'))
    add('galgame-heart', '旮旯之心', part('galgame', 'galgame-heart'))
    add('niumo-helmet', '牛魔头盔', part('niumo', 'niumo-helmet'))
    add('niumo-whiskers', '牛魔绸鬓', part('niumo', 'niumo-whiskers'))

    add('cat-lover', '爱猫之人', part('jiaochou-cat', 'cat-lover'))
    add('zone-accessories', '忘我系列粉饰', part('zone', 'accessories'))
    add('garrison-terminal', '卫戍终端与盟约', part('garrison-terminal', 'garrison-terminal'))
    add('counter-bracelet', '反串手镯', part('yue-tian-han', 'counter-bracelet'))
    add('greaves', '圣天之胫', part('sunseed', 'greaves'))

    chapter('guaba-potions', '药水效果')
    add('guaba', '瓜巴药水', part('guaba-potions', children=False), part('guaba-potions', '酿造', heading=True),
        part('guaba-potions', '喷溅与滞留', heading=True))
    add('thunder-guaba', '雷霆瓜巴药水', part('guaba-potions', 'thunder-guaba'))

    add('galgame', '旮旯', part('galgame', 'galgame'))
    add('niumo', '牛魔效果', part('niumo', 'niumo'))

    chapter('creatures', '生物')
    add('ink-pasta', '墨汁噫麵', part('bosses', 'ink-pasta'))
    add('zhang', '张小弟与张哥', part('galgame', 'zhang'))
    add('bullman', '牛人', part('niumo', 'bullman'))
    add('lao-cai', '又菜又爱玩', part('niumo', 'lao-cai'))
    add('guaba-dragons', '瓜巴龙与变种', part('bosses', 'guaba-dragons'),
        part('silence', 'silence-dragon', heading=True))
    for anchor, title in (('pinkki', '粉红妹'), ('guaba-yingrong', '瓜巴影融'), ('bingwa', '饼蛙')):
        add(anchor, title, part('bosses', anchor))
    add('factions', '阵营与特殊敌对', part('bosses', 'factions'))
    add('jiaochou-cat', '浇愁猫', part('bosses', 'jiaochou-cat'))
    add('yue-tian-han', '牢寒', part('yue-tian-han', 'yue-tian-han'))
    add('little-white-rat', '小白', part('white-saint', 'little-white-rat'))
    add('white-saint-emperor', '白圣帝君', part('white-saint', 'white-saint-emperor'))
    add('mo-gan', '默感', part('silence', 'mo-gan'))
    add('zone-boss', '衔尾蛇与太空酱', part('zone', 'boss'))
    add('hammer-snake', '槌子蛇', part('bosses', 'hammer-snake'))
    add('wildlife', '野外遇见与掉落', part('bosses', 'wildlife'))
    add('specter', 'Specter 交易', part('sunseed', 'specter'))

    chapter('structures', '世界结构')
    add('', '', part('structures', children=False))
    add('plains', '平原与草甸', part('structures', 'plains'))
    add('shore', '山林与水岸', part('structures', 'shore'))
    add('cave', '地下洞穴', part('structures', 'cave'))
    add('rewards', '探索奖励', part('structures', 'rewards'))

    for entry in entries:
        for block in entry['blocks']:
            source = block.pop('sourcePage', '')
            section = block.pop('section', '')
            if 'text' not in block:
                continue

            def move_link(match):
                label, target = match.groups()
                page, sep, anchor = target.partition('#')
                key = (page.removeprefix('./').removesuffix('.md') or source) + sep + anchor
                if key not in routes:
                    raise ValueError(f'Unresolved guide link: {source} -> {target}')
                if routes[key] == section:
                    return label
                target_page, sep, target_anchor = routes[key].partition('#')
                return f'[{label}](./{target_page}.md{sep}{target_anchor})'

            block['text'] = re.sub(r'\[([^]]+)\]\(([^)]+)\)', move_link, block['text'])
    return entries


def compile_book(root=ROOT, minecraft_version='1.20.1'):
    primary = minecraft_version in ('1.20.1', '1.21.1')
    pages = read_pages(root, minecraft_version, primary)
    entries = player_chapters(pages, minecraft_version) if primary else list(pages.values())
    ids = {e['id'] for e in entries}
    anchors = set()
    for entry in entries:
        for block in entry['blocks']:
            block.pop('level', None)
            if anchor := block.get('anchor'):
                key = (entry['id'], anchor)
                if key in anchors:
                    raise ValueError(f'Duplicate guide anchor: {entry["id"]}#{anchor}')
                anchors.add(key)
    for entry in entries:
        for block in entry['blocks']:
            for target in re.findall(r'\[[^]]+\]\(([^)]+)\)', block.get('text', '')):
                page, _, anchor = target.partition('#')
                page = page.removeprefix('./').removesuffix('.md') or entry['id']
                if page not in ids or anchor and (page, anchor) not in anchors:
                    raise ValueError(f'Unresolved guide link: {entry["id"]} -> {target}')
    return dict(version=1, entries=entries)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--minecraft-version', default='1.20.1')
    args = parser.parse_args()
    book = compile_book(minecraft_version=args.minecraft_version)
    destination = args.output / 'assets/pinkkicore/guide/zh_cn.json'
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(json.dumps(book, ensure_ascii=False, indent=2) + '\n')
    print(f'Guide compiled: {len(book["entries"])} chapters -> {destination}')


if __name__ == '__main__':
    main()
