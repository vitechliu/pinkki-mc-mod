import importlib.util
import json
from pathlib import Path
import re
import shutil
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
spec = importlib.util.spec_from_file_location('guide_generator', ROOT / 'scripts/generate-guide.py')
guide = importlib.util.module_from_spec(spec)
spec.loader.exec_module(guide)


class GuideContentTest(unittest.TestCase):
    def test_current_player_pages_compile_with_native_recipe_blocks(self):
        book = guide.compile_book()
        entries = {entry['id']: entry for entry in book['entries']}
        self.assertEqual([entry['title'] for entry in entries.values()], ['序章', '基础材料', '道具', '工作方块', '武器与饰品', '药水效果', '生物', '世界结构'])
        self.assertIn('pinkkicore:guide_book', recipe_ids(entries['handbook']))
        self.assertIn('pinkkicore:guaba_conversion/dirt_to_mud', recipe_ids(entries['work-blocks']))
        self.assertIn('pinkkicore:counter_bracelet', recipe_ids(entries['weapons']))
        self.assertIn('pinkkicore:shattered_rain', recipe_ids(entries['weapons']))
        self.assertEqual({s for s in recipe_ids(entries['weapons']) if 'rikka' in s},
                         {'pinkkicore:rikka_parasol' + suffix for suffix in ('', '_2', '_3')})
        self.assertNotIn('！？花花花花花花？！', str(entries))
        self.assertTrue(any(b.get('id') == 'pinkkicore:wu_ring' for b in entries['weapons']['blocks']))
        self.assertNotIn('呜呜呜', str(entries['weapons']))
        self.assertNotIn('自动戴', str(entries['weapons']))
        self.assertIn('pinkkicore:zhaoba', recipe_ids(entries['tools']))
        work_blocks = entries['work-blocks']['blocks']
        self.assertEqual([b['toc'] for b in work_blocks if 'toc' in b], ['瓜巴工作台', '瓜巴充电桩', '瓜巴中子态素压缩机', '瓜巴墨囊榨汁机', '石中剑', '旮旯游戏机', '牛魔台', '牛魔加工线', '圣天树仪式', '伍神像'])
        for name in ('guaba_charging_station', 'guaba_ink_juicer', 'galgame_arcade', 'niumo_table', 'wu_statue'):
            self.assertEqual([b['type'] for b in work_blocks if b.get('id') == f'pinkkicore:{name}'],
                             ['item', 'recipe'])
        self.assertEqual([b['toc'] for b in entries['creatures']['blocks'] if 'toc' in b][:6], ['墨汁噫麵', '张小弟与张哥', '牛人', '又菜又爱玩', '瓜巴龙与变种', '粉红妹'])
        self.assertEqual([b['toc'] for b in entries['weapons']['blocks'] if 'toc' in b], ['瓜巴剑', '瓜巴弓', '无声之刃', '牛魔刀', '牛魔棒', '牛魔合金刀', '粉饰', '瓜巴头套', '粉红之祝', '六花的花伞', '碎雨相', '伍咒之戒', '最爱之人', '旮旯之心', '牛魔头盔', '牛魔绸鬓', '爱猫之人', '忘我系列粉饰', '卫戍终端与盟约', '反串手镯', '圣天之胫'])
        self.assertEqual(
            {id for id in recipe_ids(entries['work-blocks']) if id.startswith('pinkkicore:niumo_table/')},
            {f'pinkkicore:niumo_table/{name}' for name in ('splash_potion', 'niumo', 'raw_beef', 'steak', 'enchanted_apple', 'demon_soul')})
        self.assertTrue(any(b['type'] == 'brewing' for b in entries['guaba-potions']['blocks']))
        self.assertTrue(any(b['type'] == 'potion_stats' for b in entries['guaba-potions']['blocks']))
        for block_type in ('brewing', 'potion_stats'):
            self.assertEqual({b['id'] for b in entries['guaba-potions']['blocks'] if b['type'] == block_type}, {'guaba', 'thunder_guaba'})
        self.assertIn('雷击强度和间隔不随等级变化', str(entries['guaba-potions']))

    def test_niumo_recipe_visibility_tracks_create(self):
        blocks = [b for e in guide.compile_book()['entries'] for b in e['blocks']]
        recipes = {b['id']: b.get('requiredMods') for b in blocks if b['type'] == 'recipe'}
        self.assertEqual(recipes['pinkkicore:niumato'], ['!create'])
        folder = ROOT / 'versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create'
        self.assertEqual({key: mods for key, mods in recipes.items() if key.startswith('pinkkicore:create/')},
                         {f'pinkkicore:create/{path.stem}': ['create'] for path in folder.glob('*.json')})
        self.assertEqual([b.get('requiredMods') for b in blocks if b.get('id') == 'pinkkicore:niumo_fan_catalyst'],
                         [['create_connected']])

    def test_sidebar_entries_match_guide_and_wiki_headings(self):
        wiki = ROOT / 'wiki'
        config = (wiki / '.vitepress/config.mts').read_text()
        for chapter in guide.compile_book()['entries']:
            if chapter['id'] not in ('weapons', 'creatures', 'work-blocks', 'guaba-potions'):
                continue
            title = chapter['title']
            group = re.search(r"\{ text: '" + title + r"', [^\n]*items: \[(.*?)\] \}", config, re.S)
            self.assertIsNotNone(group, title)
            links = re.findall(r"text: '([^']+)', link: '/([\w-]+)(?:#([\w-]+))?'", group[1])
            self.assertEqual([label for label, _, _ in links],
                             [b['toc'] for b in chapter['blocks'] if 'toc' in b], title)
            for label, page, anchor in links:
                source = (wiki / f'{page}.md').read_text()
                heading = r'^#{2,3} (.+?) \{#' + anchor + r'\}$' if anchor else r'^# (.+)$'
                target = re.search(heading, source, re.M)
                self.assertIsNotNone(target, f'{page}#{anchor}')
                self.assertEqual(label, target[1], f'{page}#{anchor}')

    def test_pink_accessory_index_links_every_item_in_the_slot_tag(self):
        resources = ROOT / 'versions/1.20.1/src/main/resources'
        tag = json.loads((resources / 'data/curios/tags/items/pinkki.json').read_text())
        names = json.loads((resources / 'assets/pinkkicore/lang/zh_cn.json').read_text())
        weapons = next(e for e in guide.compile_book()['entries'] if e['id'] == 'weapons')
        labels = []
        in_index = False
        for block in weapons['blocks']:
            if 'anchor' in block:
                in_index = block['anchor'] == 'accessories'
            elif in_index:
                labels.extend(re.findall(r'\[([^]]+)\]\(\./weapons\.md#[^)]+\)', block.get('text', '')))
        linked = ''.join(labels).replace(' ', '')
        for item in tag['values']:
            self.assertIn(names['item.' + item.replace(':', '.')].replace(' ', ''), linked, item)

    def test_dragon_family_keeps_variants_and_recipe_under_one_entry(self):
        creatures = next(e for e in guide.compile_book()['entries'] if e['id'] == 'creatures')
        blocks = creatures['blocks']
        start = next(i for i, b in enumerate(blocks) if b.get('toc') == '瓜巴龙与变种')
        end = next(i for i in range(start + 1, len(blocks)) if 'toc' in blocks[i])
        self.assertEqual([b['anchor'] for b in blocks[start + 1:end] if 'anchor' in b],
                         ['guaba-dragon', 'pet-guaba-dragons', 'silence-dragon'])
        self.assertIn('pinkkicore:silence_guaba_dragon_egg', [b.get('id') for b in blocks[start:end]])
        self.assertIn('](./creatures.md#silence-dragon)', str(blocks[start:end]))

    def test_creature_sections_link_to_summoning_items(self):
        creatures = next(e for e in guide.compile_book()['entries'] if e['id'] == 'creatures')
        sections = {}
        section = []
        for block in creatures['blocks']:
            if 'anchor' in block:
                section = sections[block['anchor']] = []
            elif block['type'] == 'text':
                section.append(block['text'])
        for anchor, terms in {
            'little-white-rat': ('./tools.md#guaba-source', '右键', '顶面'),
            'white-saint-emperor': ('./creatures.md#little-white-rat', '锁血'),
            'zhang': ('./work-blocks.md#sword-in-stone', '主手', '右键', '5%', './tools.md#mob-spawn-eggs'),
            'hammer-snake': ('./tools.md#zone-travel', './tools.md#mob-spawn-eggs'),
        }.items():
            for term in terms:
                self.assertIn(term, ' '.join(sections[anchor]), anchor)

    def test_basic_material_chapter_matches_all_three_equipment_hosts(self):
        data = ROOT / 'versions/1.20.1/src/main/resources/data'
        materials = next(entry for entry in guide.compile_book()['entries'] if entry['id'] == 'materials')
        icons = {b['id'].removeprefix('pinkkicore:') for b in materials['blocks'] if b['type'] == 'item'}
        for pattern in ('pinkkicore/silentgear_materials/*.json',
                        'pinkkicore/tinkering/materials/definition/*.json', 'tetra/materials/*/pinkkicore_*.json'):
            with self.subTest(pattern=pattern):
                self.assertEqual(icons, {p.stem.removeprefix('pinkkicore_') for p in data.glob(pattern)})

    def test_versions_and_pink_derivative_recipes_stay_on_wiki(self):
        book = guide.compile_book()
        content = str(book)
        self.assertNotIn('GeckoLib', content)
        self.assertNotIn('15.2.0.27', content)
        self.assertIn('粉红粒和储存块可与锭或粗锭互相拆合', content)
        for item in ('pink_ore', 'pink_nugget', 'pink_block', 'raw_pink', 'deepslate_pink_ore'):
            self.assertNotIn(f"'id': 'pinkkicore:{item}'", content)
        materials = next(entry for entry in book['entries'] if entry['id'] == 'materials')
        self.assertFalse(any('pink' in recipe.partition(':')[2] for recipe in recipe_ids(materials)))
        self.assertIn('粉红材料压缩与拆分', (ROOT / 'wiki/recipes.md').read_text())

    def test_installed_mods_keep_their_own_material_text_and_visible_links(self):
        cases = [(), ('silentgear',), ('tconstruct',), ('tetra',), ('irons_spellbooks',),
                 ('silentgear', 'tconstruct', 'tetra', 'irons_spellbooks')]
        hosts = {'silentgear': '寂静装备', 'tconstruct': '匠魂', 'tetra': 'Tetra'}
        for installed in cases:
            with self.subTest(installed=installed):
                entries = {entry['id']: [b for b in entry['blocks'] if not b.get('requiredMods')
                           or set(b['requiredMods']).intersection(installed)] for entry in guide.compile_book()['entries']}
                for mod, text in hosts.items():
                    self.assertEqual(text in str(entries['materials']), mod in installed)
                self.assertEqual(any(b.get('anchor') == 'dream-materials' for b in entries['materials']),
                                 bool(set(hosts).intersection(installed)))
                self.assertEqual('lightning_bottle' in str(entries['work-blocks']), 'irons_spellbooks' in installed)
                for blocks in entries.values():
                    for block in blocks:
                        for page, anchor in re.findall(r'\(\./([\w-]+)\.md(?:#([^)]*))?\)', block.get('text', '')):
                            self.assertIn(page, entries)
                            if anchor:
                                self.assertTrue(any(b.get('anchor') == anchor for b in entries[page]), f'{page}#{anchor}')

    def test_dragon_recipes_and_variant_icons_ship_in_updated_guides(self):
        for minecraft in ('1.20.1', '1.19.1', '1.21.1'):
            with self.subTest(minecraft=minecraft):
                book = guide.compile_book(minecraft_version=minecraft)
                blocks = [block for entry in book['entries'] for block in entry['blocks']]
                species = [block for block in blocks if block.get('anchor') == 'pet-guaba-dragons']
                icons = [block for block in blocks if block['type'] == 'item' and block['id'].endswith('guaba_dragon_egg')]
                recipes = [block for block in blocks if block['type'] == 'recipe' and 'guaba_dragon_egg' in block['id']]
                self.assertEqual((len(species), len(icons), len(recipes)), (1, 6, 9) if minecraft in ('1.20.1', '1.21.1') else (0, 0, 0))

    def test_galgame_recipes_ship_in_updated_guides(self):
        expected = {f'pinkkicore:{name}' for name in
                    ('sword_in_stone', 'galgame_arcade', 'galgame_soul', 'favorite_person', 'galgame_heart')}
        for target in ('1.20.1', '1.19.1', '1.21.1'):
            book = guide.compile_book(minecraft_version=target)
            recipes = {recipe for entry in book['entries'] for recipe in recipe_ids(entry)}
            self.assertEqual(recipes & expected, expected if target in ('1.20.1', '1.21.1') else set())

    def temporary_wiki(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        root = Path(temporary.name)
        shutil.copytree(ROOT / 'wiki', root / 'wiki', ignore=shutil.ignore_patterns('.vitepress', 'public'))
        # Recipe imports are references only; no Minecraft runtime is needed by this compiler.
        return root

    def test_wiki_edit_updates_bundled_prose(self):
        root = self.temporary_wiki()
        page = root / 'wiki/bosses.md'
        page.write_text(page.read_text() + '\n中文同步检查：新操作说明。\n')
        book = guide.compile_book(root)
        self.assertIn('新操作说明', str(book))

    def test_broken_links_fail_the_build(self):
        root = self.temporary_wiki()
        page = root / 'wiki/handbook.md'
        page.write_text(page.read_text() + '\n[坏链接](./recipes.md#missing-anchor)\n')
        with self.assertRaisesRegex(ValueError, 'Unresolved guide link'):
            guide.compile_book(root)

    def test_unsupported_widgets_fail_instead_of_silently_losing_content(self):
        root = self.temporary_wiki()
        page = root / 'wiki/items.md'
        page.write_text(page.read_text() + '\n<UnknownWidget />\n')
        with self.assertRaisesRegex(ValueError, 'unsupported guide markup'):
            guide.compile_book(root)


def recipe_ids(entry):
    return [block['id'] for block in entry['blocks'] if block['type'] == 'recipe']
