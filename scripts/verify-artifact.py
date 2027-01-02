#!/usr/bin/env python3
"""Validate the distributable, including metadata and shared/loader classes. Python 3.11+."""
import hashlib
import json
from pathlib import Path
import re
import shutil
import struct
import sys
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parent.parent
TARGETS = {"1.20.1": ("forge", 61), "1.19.1": ("forge", 61), "1.21.1": ("neoforge", 65)}


def read_properties(path):
    return dict(
        line.split("=", 1)
        for line in path.read_text().splitlines()
        if "=" in line and not line.startswith("#")
    )


def verify_legacy(archive, deps):
    """Check the complete 1.19.1 resource port, including explicit legacy exceptions."""
    target = ROOT / 'versions/1.19.1'
    properties = read_properties(target / 'gradle.properties')
    assert deps['geckolib3']['mandatory'] is True
    assert deps['geckolib3']['versionRange'] == properties['geckolib_version_range']
    assert 'geckolib' not in deps
    assert deps['forge']['versionRange'] == '[42.0.9,43)'
    assert deps['curios']['mandatory'] is False and deps['curios']['versionRange'] == properties['curios_version_range']
    assert deps['jei']['mandatory'] is False and deps['jei']['versionRange'] == properties['jei_version_range']
    assert json.loads(archive.read('pack.mcmeta'))['pack']['pack_format'] == 9
    assert not any(name.startswith(('software/bernie/', 'top/theillusivec4/', 'se/mickelus/', 'mezz/jei/',
                                    'com/eliotlash/', 'pinkkicore/test/', 'META-INF/jarjar/')) for name in archive.namelist())
    for path in (target / 'src/main/resources').rglob('*'):
        if path.is_file():
            relative = path.relative_to(target / 'src/main/resources').as_posix()
            assert archive.read(relative) == path.read_bytes(), f'Resource mismatch: {relative}'
    # Registration coverage must follow the current main target, rather than an old ID list.
    main = ROOT / 'versions/1.20.1/src/main/java'
    for path in main.rglob('*.java'):
        relative = path.relative_to(main).with_suffix('.class').as_posix()
        assert relative in archive.namelist(), f'Missing ported class: {relative}'
    import runpy
    generator = runpy.run_path(str(ROOT / 'scripts/generate-guide.py'))
    assert json.loads(archive.read('assets/pinkkicore/guide/zh_cn.json')) == generator['compile_book'](minecraft_version='1.19.1')
    runpy.run_path(str(ROOT / 'scripts/check-pink-ore-data.py'))['verify'](archive, detailed_guide=True)
    for path in archive.namelist():
        if path.endswith('.class'):
            assert struct.unpack('>H', archive.read(path)[6:8])[0] <= 61, f'Java >17: {path}'
    print('OK 1.19.1 full resource/class coverage, legacy dependency IDs, Java 17, guide and ore data')


def verify_neoforge(archive, deps):
    """Check native 1.21.1 schemas, complete gameplay coverage and optional boundaries."""
    target = ROOT / 'versions/1.21.1'
    names = archive.namelist()
    properties = read_properties(target / 'gradle.properties')
    assert deps['neoforge']['versionRange'] == f"[{properties['neo_min_version']},21.2)"
    assert deps['geckolib']['type'] == 'required' and deps['geckolib']['versionRange'] == properties['geckolib_version_range']
    assert deps['curios']['type'] == 'optional' and deps['curios']['versionRange'] == properties['curios_version_range']
    assert deps['jei']['type'] == 'optional' and deps['jei']['side'] == 'CLIENT'
    assert deps['jei']['versionRange'] == properties['jei_version_range']
    assert not {'silentgear', 'irons_spellbooks', 'tconstruct', 'tetra', 'patchouli', 'guideme', 'mantle'} & set(deps)
    assert json.loads(archive.read('pack.mcmeta'))['pack']['pack_format'] == 34
    assert not any(n.startswith(('software/bernie/', 'top/theillusivec4/', 'mezz/jei/', 'net/silentchaos512/',
                                 'pinkkicore/test/', 'META-INF/jarjar/')) for n in names)
    for path in (target / 'src/main/resources').rglob('*'):
        if path.is_file():
            relative = path.relative_to(target / 'src/main/resources').as_posix()
            assert archive.read(relative) == path.read_bytes(), f'Resource mismatch: {relative}'
    main = ROOT / 'versions/1.20.1/src/main/java'
    for path in main.rglob('*.java'):
        relative = path.relative_to(main).with_suffix('.class').as_posix().replace('/forge/', '/neoforge/')
        # The 1.21.1 integration matrix has no Tetra or Tinkers' Construct host.
        if relative in {f'io/github/vitech/pinkkicore/neoforge/compat/galgame/{host}Galgame.class'
                        for host in ('Tetra', 'Tinkers')}:
            assert relative not in names
            continue
        assert relative in names, f'Missing ported class: {relative}'
    for name in names:
        if name.endswith('.class'):
            raw = archive.read(name)
            assert struct.unpack('>H', raw[6:8])[0] <= 65, f'Java >21: {name}'
            assert b'net/minecraftforge/' not in raw, f'Forge API leaked: {name}'
            assert b'slimeknights/' not in raw and b'se/mickelus/' not in raw, name
            if '/client/' not in name:
                assert b'net/minecraft/client/' not in raw, f'Client API leaked: {name}'
    assert not any(len(n.split('/')) > 2 and n.split('/')[2] in ('recipes', 'loot_tables', 'advancements') for n in names if n.startswith('data/'))
    assert not any(n.startswith(('data/forge/', 'data/tetra/', 'data/pinkkicore/tinkering/')) for n in names)
    for name in names:
        if name.startswith('data/') and name.endswith('.json'):
            value = json.loads(archive.read(name))
            assert '"forge:' not in json.dumps(value) and '#forge:' not in json.dumps(value), f'Legacy namespace: {name}'
            if name.startswith('data/pinkkicore/recipe/'):
                assert 'id' in value['result'] and 'item' not in value['result'], f'Legacy result: {name}'
    for source in (main.parent / 'resources/assets/pinkkicore').rglob('*'):
        if source.is_file() and (source.suffix == '.png' or source.parent.name in ('geo', 'animations')):
            name = source.relative_to(main.parent / 'resources').as_posix()
            assert archive.read(name) == source.read_bytes(), f'Artwork drift: {name}'
    for resource in ('data/pinkkicore/neoforge/biome_modifier/add_pink_ore.json',
                     'data/pinkkicore/neoforge/biome_modifier/add_wildlife.json'):
        assert json.loads(archive.read(resource))['type'].startswith('neoforge:')
    for name in ('glass_bottle_to_lightning_bottle', 'blank_rune_to_lightning_rune'):
        recipe = json.loads(archive.read(f'data/pinkkicore/recipe/guaba_charging/compat/irons_spellbooks/{name}.json'))
        assert recipe['neoforge:conditions'] == [{'type': 'neoforge:mod_loaded', 'modid': 'irons_spellbooks'}]
    for item in ('guaba', 'thunder_guaba'):
        material = json.loads(archive.read(f'data/pinkkicore/silentgear_materials/{item}.json'))
        assert material['type'] == 'silentgear:simple' and 'silentgear:main' in material['properties'] and 'silentgear:rod' in material['properties']
    import runpy
    generator = runpy.run_path(str(ROOT / 'scripts/generate-guide.py'))
    assert json.loads(archive.read('assets/pinkkicore/guide/zh_cn.json')) == generator['compile_book'](minecraft_version='1.21.1')
    print('OK 1.21.1 complete classes/resources, native recipe/loot/tag/condition schemas, Java 21, external dependencies and offline guide')


def verify_parasols(archive, resources):
    mixin = 'pinkkicore.parasol.mixins.json'
    assert mixin in archive.read('META-INF/MANIFEST.MF').decode().replace('\r\n ', '')
    items = ['rikka_parasol', 'rikka_parasol_2', 'rikka_parasol_3']
    assets = 'assets/pinkkicore'
    data = 'data/pinkkicore'
    tag = 'data/curios/tags/items/rikka_parasol.json'
    slot = f'{data}/curios/slots/rikka_parasol.json'
    player = f'{data}/curios/entities/player.json'
    paths = [mixin, tag, slot, player, f'{assets}/textures/slot/rikka_parasol.png',
             f'{data}/advancements/special/rikka_parasol.json']
    assert json.loads(archive.read(tag))['values'] == ['pinkkicore:' + item for item in items]
    assert json.loads(archive.read(slot))['size'] == 1
    assert items[0] in json.loads(archive.read(player))['slots']
    for i, item in enumerate(items, 1):
        paths.extend([f'{data}/recipes/{item}.json', f'{data}/advancements/recipes/misc/{item}.json',
                      f'{assets}/models/item/{item}.json', f'{assets}/textures/item/{item}.png',
                      f'{assets}/textures/item/{item}_silk.png'])
        assert archive.read(f'{assets}/textures/item/{item}.png') == (ROOT / f'wiki/public/images/{item}.png').read_bytes()
        texture = f'pinkkicore:item/{item}_silk'
        material = f'{assets}/models/parasol/{item}.mtl'
        assert f'map_Kd {texture}' in archive.read(material).decode().splitlines()
        paths.append(material)
        for part in ('stem', 'petal'):
            path = f'models/parasol/{part}_{i}'
            model = json.loads(archive.read(f'{assets}/{path}.json'))
            assert model['loader'] == 'forge:obj' and model['model'] == f'pinkkicore:{path}.obj'
            assert model['textures']['silk'] == texture
            obj = archive.read(f'{assets}/{path}.obj').decode().splitlines()
            assert f'mtllib {item}.mtl' in obj and 'usemtl ice' in obj and any(s.startswith('f ') for s in obj)
            paths.extend([f'{assets}/{path}.json', f'{assets}/{path}.obj'])
    for path in paths:
        assert archive.read(path) == (resources / path).read_bytes(), path
    for locale in ('zh_cn', 'en_us'):
        lang = json.loads(archive.read(f'{assets}/lang/{locale}.json'))
        assert all(lang[f'{kind}.pinkkicore.{item}'] for kind in ('item', 'tooltip') for item in items)
        assert lang['curios.identifier.rikka_parasol']
        assert all(lang['advancements.pinkkicore.rikka_parasol.' + field] for field in ('title', 'description'))
        if locale == 'zh_cn':
            assert lang['curios.identifier.rikka_parasol'] == '花' * 6
            assert lang['advancements.pinkkicore.rikka_parasol.title'] == '！？' + '花' * 6 + '？！'
    prefix = 'io/github/vitech/pinkkicore/forge/'
    assert prefix + 'parasol/mixin/client/LocalFlightMixin.class' in archive.namelist()
    for name in archive.namelist():
        if name.startswith(prefix + 'parasol/') and name.endswith('.class') and '/client/' not in name:
            assert b'net/minecraft/client/' not in archive.read(name), name


def verify_wu_ring(archive, resources):
    mixin = 'pinkkicore.curses.mixins.json'
    assert mixin in archive.read('META-INF/MANIFEST.MF').decode().replace('\r\n ', '')
    files = (mixin, 'data/curios/tags/items/pinkki.json', 'data/pinkkicore/recipes/wu_statue.json',
             'data/pinkkicore/loot_tables/blocks/wu_statue.json', 'data/pinkkicore/tags/damage_type/percentage_health.json',
             'assets/pinkkicore/blockstates/wu_statue.json', 'assets/pinkkicore/models/block/wu_statue.json',
             'assets/pinkkicore/models/item/wu_statue.json', 'assets/pinkkicore/textures/block/wu_statue.png',
             'assets/pinkkicore/models/item/wu_ring.json', 'assets/pinkkicore/models/item/ring_of_five_curses.json',
             'assets/pinkkicore/textures/item/ring_of_five_curses.png')
    for path in files:
        assert archive.read(path) == (resources / path).read_bytes(), path
    slots = json.loads(archive.read('data/curios/tags/items/pinkki.json'))['values']
    assert {'pinkkicore:wu_ring', 'pinkkicore:ring_of_five_curses'} <= set(slots)
    for locale in ('zh_cn', 'en_us'):
        lang = json.loads(archive.read(f'assets/pinkkicore/lang/{locale}.json'))
        assert lang['item.pinkkicore.wu_ring'] != lang['item.pinkkicore.ring_of_five_curses']
        assert lang['block.pinkkicore.wu_statue']
        for curse in ('malice', 'terror', 'anger', 'hatred', 'despair'):
            for suffix in ('', '.penalty', '.reward'):
                assert lang[f'curse.pinkkicore.{curse}{suffix}']
    assert not any(path.startswith('pinkkicore/test/') for path in archive.namelist())


def verify_niumo_create(archive, deps, resources):
    for mod in ('create', 'create_connected'):
        assert not deps.get(mod, {}).get('mandatory'), f'{mod} must be optional'
    assert not any(name.startswith(('com/simibubi/create/', 'com/hlysine/create_connected/'))
                   for name in archive.namelist()), 'Create and Connected must remain external'
    manifest = archive.read('META-INF/MANIFEST.MF').decode().replace('\r\n ', '')
    mixin = 'pinkkicore.create.mixins.json'
    assert mixin in manifest and archive.read(mixin) == (resources / mixin).read_bytes()
    loaded = {'type': 'forge:mod_loaded', 'modid': 'create'}
    for path in ('recipes/niumato.json', 'advancements/recipes/combat/niumato.json'):
        assert json.loads(archive.read('data/pinkkicore/' + path))['conditions'] == [{'type': 'forge:not', 'value': loaded}]
    for recipe in (resources / 'data/pinkkicore/recipes/create').glob('*.json'):
        data = archive.read(recipe.relative_to(resources).as_posix())
        assert data == recipe.read_bytes() and json.loads(data)['conditions'] == [loaded], recipe
    loot = json.loads(archive.read('data/pinkki_core/loot_tables/rewards/pinkki_loot_1.json'))
    assert [e.get('conditions') for pool in loot['pools'] for e in pool['entries']
            if e.get('name') == 'pinkkicore:niumato'] == [[{'condition': 'pinkkicore:without_create'}]]
    assets = 'assets/pinkkicore'
    for item in ('crushed_raw_pink', 'pink_sheet', 'niumo_ingot', 'niumo_nugget', 'niumo_sheet',
                 'niumo_component', 'incomplete_niumo_mechanism', 'niumo_mechanism', 'niumo_rod',
                 'niumo_alloy', 'niumo_upgrade_template', 'niumo_alloy_blade', 'niumo_fan_catalyst'):
        model = f'{assets}/models/item/{item}.json'
        assert archive.read(model) == (resources / model).read_bytes()
        if item != 'niumo_fan_catalyst':
            assert archive.read(f'{assets}/textures/item/{item}.png') == (ROOT / f'wiki/public/images/{item}.png').read_bytes()
    for path in ('textures/block/niumo_fan_catalyst.png', 'models/block/niumo_fan_catalyst.json',
                 'blockstates/niumo_fan_catalyst.json', 'textures/mob_effect/lingering_niumo.png'):
        assert archive.read(f'{assets}/{path}') == (resources / assets / path).read_bytes()


def main():
    mc = sys.argv[1]
    loader, major = TARGETS[mc]
    props = read_properties(ROOT / "mod.properties")
    name = f"{props['mod_id']}-{loader}-{mc}-{props['mod_version']}.jar"
    jar = ROOT / "versions" / mc / "build/libs" / name
    with zipfile.ZipFile(jar) as archive:
        assert archive.testzip() is None, "Corrupt archive"
        metadata_path = "META-INF/neoforge.mods.toml" if loader == "neoforge" else "META-INF/mods.toml"
        metadata_text = archive.read(metadata_path).decode()
        assert "${" not in metadata_text, "Unexpanded metadata"
        metadata = tomllib.loads(metadata_text)
        assert metadata["mods"][0]["modId"] == props["mod_id"]
        assert metadata["mods"][0]["version"] == props["mod_version"]
        assert metadata["license"] == "MIT"
        deps = {item["modId"]: item for item in metadata["dependencies"][props["mod_id"]]}
        assert deps["minecraft"]["versionRange"] == f"[{mc}]"
        assert loader in deps
        if mc == "1.21.1":
            verify_neoforge(archive, deps)
        if mc == "1.19.1":
            verify_legacy(archive, deps)
        if mc == "1.20.1":
            assert deps['curios']['mandatory'] is False and deps['curios']['side'] == 'BOTH'
            assert deps['curios']['versionRange'] == read_properties(ROOT / 'versions/1.20.1/gradle.properties')['curios_version_range']
            assert not any(path.startswith('top/theillusivec4/curios/') for path in archive.namelist()), 'Curios must remain external'
            for slot, item in [('head', 'guaba_hood'), ('charm', 'pink_blessing')]:
                assert json.loads(archive.read(f'data/pinkkicore/curios/slots/{slot}.json')) == {'size': 1, 'operation': 'SET'}
                slot_items = ['pinkkicore:' + item]
                if slot == 'head':
                    slot_items.append('pinkkicore:niumo_helmet')
                assert json.loads(archive.read(f'data/curios/tags/items/{slot}.json')) == {'replace': False, 'values': slot_items}
                assert archive.read(f'assets/pinkkicore/textures/item/{item}.png').startswith(b'\x89PNG')
                assert json.loads(archive.read(f'assets/pinkkicore/models/item/{item}.json'))['textures']['layer0'] == 'pinkkicore:item/' + item
            resources = ROOT / 'versions/1.20.1/src/main/resources'
            verify_niumo_create(archive, deps, resources)
            verify_wu_ring(archive, resources)
            verify_parasols(archive, resources)
            for entity_id in ('bullman', 'lao_cai'):
                for path in (f'geo/{entity_id}.geo.json', f'animations/{entity_id}.animation.json', f'textures/entity/{entity_id}.png'):
                    resource = 'assets/pinkkicore/' + path
                    assert archive.read(resource) == (resources / resource).read_bytes()
                loot = json.loads(archive.read(f'data/pinkkicore/loot_tables/entities/{entity_id}.json'))
                assert loot['pools'][0]['entries'][0]['name'] == 'pinkkicore:pinkki_nm'
            for recipe_id in ('splash_potion', 'niumo', 'raw_beef', 'steak', 'enchanted_apple', 'demon_soul'):
                path = f'data/pinkkicore/recipes/niumo_table/{recipe_id}.json'
                assert archive.read(path) == (resources / path).read_bytes()
            for path in (
                'assets/pinkkicore/models/item/niumato.json',
                'data/pinkkicore/recipes/niumato.json',
                'data/pinkkicore/damage_type/niumato_slash.json',
            ):
                assert archive.read(path) == (resources / path).read_bytes()
            assert archive.read('assets/pinkkicore/textures/item/niumato.png') == (ROOT / 'wiki/public/images/niumato.png').read_bytes()
            sound_manifest = 'assets/pinkkicore/sounds.json'
            assert archive.read(sound_manifest) == (resources / sound_manifest).read_bytes()
            song = archive.read('assets/pinkkicore/sounds/zone/huapai.ogg')
            assert len(song) <= 3_000_000 and song.startswith(b'OggS') and b'\x01vorbis' in song[:64]
            lyrics = json.loads(archive.read('assets/pinkkicore/karaoke/huapai.json'))
            assert len(lyrics['lines']) == 15 and sum(len(line['units']) for line in lyrics['lines']) == 168
            last = 0
            for line in lyrics['lines']:
                assert last <= line['start_ms'] < line['end_ms'] <= lyrics['duration_ms']
                end = line['start_ms']
                for unit in line['units']:
                    assert line['text'][unit['char_index']] == unit['text']
                    assert end <= unit['start_ms'] < unit['end_ms'] <= line['end_ms']
                    end = unit['end_ms']
                last = line['end_ms']
            sound_names = json.loads(archive.read(sound_manifest))['niumo_random']['sounds']
            source_names = sorted(path.stem for path in (ROOT / 'designs/niumo/sounds').glob('*.wav'))
            assert sound_names == [f'pinkkicore:niumo/{stem}' for stem in source_names], 'Generate the sound bank before building'
            for sound_name in sound_names:
                assert re.fullmatch(r'pinkkicore:niumo/niumo_[0-9]{3,}', sound_name)
                ogg_path = 'assets/pinkkicore/sounds/' + sound_name.split(':', 1)[1] + '.ogg'
                clip = archive.read(ogg_path)
                assert clip.startswith(b'OggS') and b'\x01vorbis' in clip[:64] and clip == (resources / ogg_path).read_bytes()
            assert not any(entry.endswith('.wav') for entry in archive.namelist()), 'WAV sources do not ship'
            assert json.loads(archive.read('data/curios/tags/items/necklace.json'))['values'] == ['pinkkicore:niumo_whiskers']
            assert 'pinkkicore:niumo_helmet' in json.loads(archive.read('data/curios/tags/items/pinkki.json'))['values']
            target_props = read_properties(ROOT / "versions" / mc / "gradle.properties")
            assert deps["geckolib"]["mandatory"] is True
            assert deps["geckolib"]["side"] == "BOTH"
            assert deps["geckolib"]["versionRange"] == target_props["geckolib_version_range"]
            assert deps["forge"]["versionRange"] == f"[{target_props['forge_min_version']},48)"
            assert deps['jei']['mandatory'] is False and deps['jei']['side'] == 'CLIENT'
            assert deps['jei']['versionRange'] == target_props['jei_version_range']
            assert not any(path.startswith('mezz/jei/') for path in archive.namelist()), 'JEI must remain external'
            for plugin_class in ('GuabaJeiPlugin', 'GuabaConversionCategory', 'GuabaLightningCategory', 'GuabaLightningCategory$Conversion'):
                assert f'io/github/vitech/pinkkicore/forge/client/jei/{plugin_class}.class' in archive.namelist()
            assert not any(
                path.startswith(("software/bernie/", "com/eliotlash/", "META-INF/jarjar/"))
                for path in archive.namelist()
            ), "Animation dependencies must remain external"
            import runpy
            runpy.run_path(str(ROOT / 'scripts/check-pink-ore-data.py'))['verify'](archive)
            structure_root = ROOT / 'versions/1.20.1/src/main/resources/data/pinkki_core'
            for number in range(1, 14):
                for relative in (f'structures/p{number}.nbt', f'worldgen/structure/p{number}.json'):
                    assert archive.read(f'data/pinkki_core/{relative}') == (structure_root / relative).read_bytes(), relative
            for relative in ('worldgen/structure_set/surface.json', 'worldgen/structure_set/deep_cave.json',
                             'tags/worldgen/biome/has_dock.json', 'loot_tables/chests/pinkki_loot_1.json'):
                assert archive.read(f'data/pinkki_core/{relative}') == (structure_root / relative).read_bytes(), relative
            guide_generator = runpy.run_path(str(ROOT / 'scripts/generate-guide.py'))
            assert json.loads(archive.read('assets/pinkkicore/guide/zh_cn.json')) == guide_generator['compile_book'](), 'Guide prose differs from Wiki'
            for guide_class in ('guide/GuideBook', 'guide/GuideItem', 'client/guide/GuideScreen', 'client/guide/GuideClientEvents'):
                assert f'io/github/vitech/pinkkicore/forge/{guide_class}.class' in archive.namelist()
            assert not {'patchouli', 'guideme', 'mantle'} & set(deps), 'Guide must not require a framework'
            assert not any(path.startswith(('vazkii/patchouli/', 'guideme/', 'slimeknights/mantle/')) for path in archive.namelist())
            manual_icon = archive.read('assets/pinkkicore/textures/item/guide_book.png')
            assert manual_icon == (ROOT / 'wiki/public/images/guide_book.png').read_bytes()
            assert struct.unpack('>II', manual_icon[16:24]) == (32, 32)
            assert json.loads(archive.read('assets/pinkkicore/models/item/guide_book.json'))['textures']['layer0'] == 'pinkkicore:item/guide_book'
            for lang, expected in [('zh_cn', '瓜巴手册'), ('en_us', 'Guaba Handbook')]:
                assert json.loads(archive.read(f'assets/pinkkicore/lang/{lang}.json'))['item.pinkkicore.guide_book'] == expected
            guide_recipe = json.loads(archive.read('data/pinkkicore/recipes/guide_book.json'))
            assert guide_recipe['result']['item'] == 'pinkkicore:guide_book'
            assert guide_recipe['ingredients'] == [{'item': 'minecraft:book'}, {'item': 'pinkkicore:guaba'}]
            recipe = json.loads(archive.read("data/pinkkicore/recipes/guaba.json"))
            assert recipe["type"] == "minecraft:crafting_shapeless"
            assert sorted(recipe["ingredients"], key=lambda item: item["item"]) == [
                {"item": "minecraft:melon_slice"}, {"item": "minecraft:mud"}
            ]
            assert recipe["result"] == {"item": "pinkkicore:guaba", "count": 1}
            unlock = json.loads(archive.read("data/pinkkicore/advancements/recipes/misc/guaba.json"))
            assert unlock["rewards"]["recipes"] == ["pinkkicore:guaba"]
            assert unlock["requirements"] == [["has_melon_slice", "has_mud", "has_the_recipe"]]
            for language, item_name, tooltip in [
                ("zh_cn", "瓜巴", "一切瓜巴的起源"),
                ("en_us", "Guaba", "The origin of all Guaba"),
            ]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                assert strings["item.pinkkicore.guaba"] == item_name
                assert strings["tooltip.pinkkicore.guaba"] == tooltip
            model = json.loads(archive.read("assets/pinkkicore/models/item/guaba.json"))
            assert model == {"parent": "minecraft:item/generated", "textures": {"layer0": "pinkkicore:item/guaba"}}
            texture = archive.read("assets/pinkkicore/textures/item/guaba.png")
            assert texture[:8] == b"\x89PNG\r\n\x1a\n"
            assert struct.unpack(">II", texture[16:24]) == (16, 16)
            assert texture == (ROOT / "wiki/public/images/guaba.png").read_bytes(), "Wiki icon differs from mod"
            thunder_texture = archive.read("assets/pinkkicore/textures/item/thunder_guaba.png")
            assert thunder_texture[:8] == b"\x89PNG\r\n\x1a\n"
            assert struct.unpack(">II", thunder_texture[16:24]) == (16, 16)
            assert thunder_texture == (ROOT / "designs/thunder-guaba/thunder_guaba.png").read_bytes()
            assert thunder_texture == (ROOT / "wiki/public/images/thunder_guaba.png").read_bytes()
            thunder_model = json.loads(archive.read("assets/pinkkicore/models/item/thunder_guaba.json"))
            assert thunder_model == {"parent": "minecraft:item/generated", "textures": {"layer0": "pinkkicore:item/thunder_guaba"}}
            for language, item_name in [("zh_cn", "雷霆瓜巴"), ("en_us", "Thunder Guaba")]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                assert strings["item.pinkkicore.thunder_guaba"] == item_name
            assert "io/github/vitech/pinkkicore/forge/item/GuabaLightningConversion.class" in archive.namelist()
            for item_class in ("GuabaItem", "ModItems"):
                assert f"io/github/vitech/pinkkicore/forge/item/{item_class}.class" in archive.namelist()
            for source, resource in [
                ("bingwa.geo.json", "geo/bingwa.geo.json"),
                ("bingwa.animation.json", "animations/bingwa.animation.json"),
                ("textures/bingwa.png", "textures/entity/bingwa.png"),
            ]:
                assert archive.read(f"assets/pinkkicore/{resource}") == (ROOT / "designs/bingwa" / source).read_bytes(), "Bingwa source/export mismatch"
            assert "io/github/vitech/pinkkicore/core/MobFaction.class" in archive.namelist()
            assert "io/github/vitech/pinkkicore/forge/entity/MobFactions.class" in archive.namelist()
            for language, labels in [("zh_cn", ("敌对", "中立", "特殊")), ("en_us", ("Hostile", "Neutral", "Special"))]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                for faction_id, faction_label in zip(("hostile", "neutral", "special"), labels):
                    assert strings[f"faction.pinkkicore.{faction_id}"] == faction_label
            # Jurassic Guaba Dragon is currently a 1.20.1-only addition.
            for source, resource in [
                ("guaba_dragon.geo.json", "geo/guaba_dragon.geo.json"),
                ("guaba_dragon.animation.json", "animations/guaba_dragon.animation.json"),
                ("textures/guaba_dragon.png", "textures/entity/guaba_dragon.png"),
            ]:
                assert archive.read(f"assets/pinkkicore/{resource}") == (ROOT / "designs/guaba-dragon" / source).read_bytes(), "Guaba dragon source/export mismatch"
            dragon_animations = json.loads(archive.read("assets/pinkkicore/animations/guaba_dragon.animation.json"))["animations"]
            assert set(dragon_animations) == {f"animation.guaba_dragon.{name}" for name in ("idle", "walk", "melee", "breath_pose", "flight")}
            assert dragon_animations["animation.guaba_dragon.breath_pose"]["animation_length"] == 4.8
            assert json.loads(archive.read("assets/pinkkicore/models/item/guaba_dragon_spawn_egg.json")) == {"parent": "minecraft:item/template_spawn_egg"}
            dragon_loot = json.loads(archive.read("data/pinkkicore/loot_tables/entities/guaba_dragon.json"))
            assert dragon_loot == {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [
                {"type": "minecraft:item", "name": "pinkkicore:guaba_dragon_egg", "functions": [
                    {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]}]}]}
            dragon_variants = ("", "pink_", "thunder_", "cloud_", "nether_", "silence_")
            for prefix in dragon_variants:
                egg_id = f"{prefix}guaba_dragon_egg"
                assert json.loads(archive.read(f"assets/pinkkicore/models/item/{egg_id}.json")) == {
                    "parent": "minecraft:item/generated", "textures": {"layer0": f"pinkkicore:item/{egg_id}"}}
                icon = archive.read(f"assets/pinkkicore/textures/item/{egg_id}.png")
                assert icon == (ROOT / "designs/guaba-dragon/textures" / f"{egg_id}.png").read_bytes()
                assert icon == (ROOT / "wiki/public/images" / f"{egg_id}.png").read_bytes()
            for variant in ("pink", "cloud", "nether", "silence"):
                texture_name = f"{variant}_guaba_dragon.png"
                assert archive.read(f"assets/pinkkicore/textures/entity/{texture_name}") == (ROOT / "designs/guaba-dragon/textures" / texture_name).read_bytes()
            assert json.loads(archive.read("data/pinkkicore/tags/worldgen/biome/guaba_dragon_spawns.json"))["values"] == ["#minecraft:is_nether", "#minecraft:is_badlands"]
            dragon_spawn = json.loads(archive.read("data/pinkkicore/forge/biome_modifier/add_guaba_dragon.json"))
            assert dragon_spawn == {"type": "forge:add_spawns", "biomes": "#pinkkicore:guaba_dragon_spawns", "spawners": [{"type": "pinkkicore:guaba_dragon", "weight": 6, "minCount": 1, "maxCount": 1}]}
            for language, dragon_name in [("zh_cn", "朱罗纪瓜巴龙"), ("en_us", "Jurassic Guaba Dragon")]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                assert strings["entity.pinkkicore.guaba_dragon"] == dragon_name
                for prefix in dragon_variants:
                    assert strings[f"entity.pinkkicore.pet_{prefix}guaba_dragon"]
                    assert strings[f"item.pinkkicore.{prefix}guaba_dragon_egg"]
            for path in ("entity/GuabaDragonEntity", "entity/PetGuabaDragonEntity", "entity/GuabaDragonBreath",
                         "item/GuabaDragonEggItem", "client/GuabaDragonModel", "client/GuabaDragonRenderer"):
                assert f"io/github/vitech/pinkkicore/forge/{path}.class" in archive.namelist()
            animations = json.loads(archive.read("assets/pinkkicore/animations/bingwa.animation.json"))["animations"]
            assert set(animations) == {f"animation.bingwa.{name}" for name in ("idle", "walk", "jump", "swim", "float", "croak", "tongue")}
            egg = json.loads(archive.read("assets/pinkkicore/models/item/bingwa_spawn_egg.json"))
            assert egg == {"parent": "minecraft:item/template_spawn_egg"}
            wildlife_loot = {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [
                {"type": "minecraft:item", "name": "pinkkicore:" + item, "weight": weight,
                 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": maximum}}]}
                for item, weight, maximum in [("guaba", 7, 3), ("thunder_guaba", 2, 2), ("pink_ingot", 1, 2)]]}]}
            wildlife_spawns = json.loads(archive.read("data/pinkkicore/forge/biome_modifier/add_wildlife.json"))
            assert wildlife_spawns == {"type": "forge:add_spawns", "biomes": "#minecraft:is_overworld", "spawners": [
                {"type": "pinkkicore:" + entity, "weight": 1, "minCount": 1, "maxCount": 1}
                for entity in ["pinkki", "guaba_yingrong", "bingwa"]]}
            assert "io/github/vitech/pinkkicore/forge/entity/WildlifeSpawns.class" in archive.namelist()
            loot = json.loads(archive.read("data/pinkkicore/loot_tables/entities/bingwa.json"))
            orange_pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "pinkkicore:bingwa_orange"}]}
            assert loot == {**wildlife_loot, "pools": [*wildlife_loot["pools"], orange_pool]}
            for language, entity_name, egg_name in [("zh_cn", "饼蛙", "饼蛙刷怪蛋"), ("en_us", "Bingwa", "Bingwa Spawn Egg")]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                assert strings["entity.pinkkicore.bingwa"] == entity_name
                assert strings["item.pinkkicore.bingwa_spawn_egg"] == egg_name
            for path in ("entity/BingwaEntity", "entity/ModEntities", "client/BingwaModel", "client/BingwaRenderer", "client/ClientEvents"):
                assert f"io/github/vitech/pinkkicore/forge/{path}.class" in archive.namelist()
            assert archive.read("assets/pinkkicore/textures/entity/pinkki.png") == (ROOT / "designs/pinkki-skin/pinkki-alex.png").read_bytes(), "Pinkki skin/source mismatch"
            assert json.loads(archive.read("assets/pinkkicore/models/item/pinkki_spawn_egg.json")) == {"parent": "minecraft:item/template_spawn_egg"}
            assert json.loads(archive.read("data/pinkkicore/loot_tables/entities/pinkki.json")) == wildlife_loot
            for language, entity_name, egg_name in [("zh_cn", "粉红妹", "粉红妹刷怪蛋"), ("en_us", "Pinkki", "Pinkki Spawn Egg")]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                assert strings["entity.pinkkicore.pinkki"] == entity_name
                assert strings["item.pinkkicore.pinkki_spawn_egg"] == egg_name
            for path in ("entity/PinkkiEntity", "client/PinkkiRenderer"):
                assert f"io/github/vitech/pinkkicore/forge/{path}.class" in archive.namelist()
            assert archive.read("assets/pinkkicore/textures/entity/guaba_yingrong.png") == (ROOT / "designs/guaba_yingrong/guaba_yingrong.png").read_bytes()
            assert json.loads(archive.read("assets/pinkkicore/models/item/guaba_yingrong_spawn_egg.json")) == {"parent": "minecraft:item/template_spawn_egg"}
            assert json.loads(archive.read("data/pinkkicore/loot_tables/entities/guaba_yingrong.json")) == wildlife_loot
            for lang, entity_name, egg_name in [("zh_cn", "瓜巴影融", "瓜巴影融刷怪蛋"), ("en_us", "Guaba Yingrong", "Guaba Yingrong Spawn Egg")]:
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{lang}.json"))
                assert strings["entity.pinkkicore.guaba_yingrong"] == entity_name
                assert strings["item.pinkkicore.guaba_yingrong_spawn_egg"] == egg_name
            for path in ("entity/HumanoidNpcEntity", "entity/GuabaYingrongEntity", "client/HumanoidNpcRenderer", "client/GuabaYingrongRenderer"):
                assert f"io/github/vitech/pinkkicore/forge/{path}.class" in archive.namelist()
            assert not any("pinkkicore/test/" in name for name in archive.namelist()), "Test probe leaked into release JAR"
            silent = json.loads(archive.read("data/pinkkicore/silentgear_materials/guaba.json"))
            assert silent["crafting_items"]["main"] == {"item": "pinkkicore:guaba"}
            trait_entry = {"name": "pinkkicore:guaba_touch", "level": 1}
            assert silent["traits"] == {"main": [trait_entry], "rod": [trait_entry]}
            trait = json.loads(archive.read("data/pinkkicore/silentgear_traits/guaba_touch.json"))
            assert trait["type"] == "silentgear:target_effect" and trait["max_level"] == 1
            assert trait["effects"]["tool"]["1"] == [{"effect": "pinkkicore:guaba", "amplifier": 0, "duration": 10.0}]
            modifier = json.loads(archive.read("data/pinkkicore/tinkering/modifiers/guaba_touch.json"))
            module = modifier["modules"][0]
            assert module["type"] == "tconstruct:mob_effect" and module["hooks"] == ["tconstruct:melee_hit"]
            assert module["effect"] == "pinkkicore:guaba" and module["level"] == {"flat": 1.0}
            assert module["time"] == {"flat": 200.0} and module["chance"] == {"flat": 1.0}
            traits = json.loads(archive.read("data/pinkkicore/tinkering/materials/traits/guaba.json"))
            assert traits["default"] == [trait_entry]
            definition = json.loads(archive.read("data/pinkkicore/tinkering/materials/definition/guaba.json"))
            optional_condition = {"type": "forge:mod_loaded", "modid": "tconstruct"}
            assert definition["condition"] == optional_condition
            mapping = json.loads(archive.read("data/pinkkicore/recipes/compat/tconstruct/guaba_material.json"))
            assert mapping["conditions"] == [optional_condition], "Missing-mod recipe must be skipped"
            assert mapping["ingredient"] == {"item": "pinkkicore:guaba"}
            assert mapping["material"] == "pinkkicore:guaba" and mapping["needed"] == mapping["value"] == 1
            for section in ("stats", "traits"):
                json.loads(archive.read(f"data/pinkkicore/tinkering/materials/{section}/guaba.json"))
            json.loads(archive.read("assets/pinkkicore/tinkering/materials/guaba.json"))
            tetra = json.loads(archive.read("data/tetra/materials/wood/pinkkicore_guaba.json"))
            assert tetra["key"] == "pinkkicore_guaba" and tetra["effects"] == {"pinkkicore_guaba_touch": 1}
            assert tetra["material"] == {"items": ["pinkkicore:guaba"], "count": 1}
            hit = json.loads(archive.read("data/tetra/item_effects/pinkkicore_guaba_touch.json"))
            assert hit["trigger"] == "tetra:apply_hit_effects" and hit["effect"] == "pinkkicore_guaba_touch"
            assert hit["outcome"] == {"type": "tetra:apply_effect", "effect": "pinkkicore:guaba", "entity": "target",
                                      "source": "attacker", "duration": 200, "amplifier": 0}
            # Thunder material must stay optional and use the existing Thunder Guaba effect.
            thunder = json.loads(archive.read("data/pinkkicore/silentgear_materials/thunder_guaba.json"))
            assert thunder["crafting_items"]["main"] == {"item": "pinkkicore:thunder_guaba"}
            assert thunder["harvest_tier"] == "minecraft:netherite"
            assert thunder["stats"]["main"]["durability"] == 1200 and thunder["stats"]["main"]["harvest_speed"] == 10
            thunder_trait = json.loads(archive.read("data/pinkkicore/silentgear_traits/thunder_guaba_touch.json"))
            assert thunder_trait["max_level"] == 1
            assert thunder_trait["effects"]["tool"]["1"] == [{"effect": "pinkkicore:thunder_guaba", "amplifier": 0, "duration": 10.0}]
            thunder_definition = json.loads(archive.read("data/pinkkicore/tinkering/materials/definition/thunder_guaba.json"))
            assert thunder_definition["condition"] == optional_condition and thunder_definition["tier"] == 4
            thunder_mapping = json.loads(archive.read("data/pinkkicore/recipes/compat/tconstruct/thunder_guaba_material.json"))
            assert thunder_mapping["conditions"] == [optional_condition]
            assert thunder_mapping["ingredient"] == {"item": "pinkkicore:thunder_guaba"}
            assert thunder_mapping["material"] == "pinkkicore:thunder_guaba" and thunder_mapping["needed"] == thunder_mapping["value"] == 1
            thunder_module = json.loads(archive.read("data/pinkkicore/tinkering/modifiers/thunder_guaba_touch.json"))["modules"][0]
            assert thunder_module == {**module, "effect": "pinkkicore:thunder_guaba"}
            thunder_tetra = json.loads(archive.read("data/tetra/materials/wood/pinkkicore_thunder_guaba.json"))
            assert thunder_tetra["material"] == {"items": ["pinkkicore:thunder_guaba"], "count": 1}
            assert thunder_tetra["durability"] == 1200 and thunder_tetra["toolLevel"] == "minecraft:netherite"
            thunder_hit = json.loads(archive.read("data/tetra/item_effects/pinkkicore_thunder_guaba_touch.json"))
            assert thunder_hit["trigger"] == "tetra:apply_hit_effects"
            assert thunder_hit["effect"] == "pinkkicore_thunder_guaba_touch"
            assert thunder_hit["outcome"] == {**hit["outcome"], "effect": "pinkkicore:thunder_guaba"}
            assert not any(path.startswith(("pinkkicore/test/", "net/silentchaos512/", "slimeknights/", "se/mickelus/"))
                           for path in archive.namelist()), "Test probe or optional mod code leaked into release"
            for source, resource in [
                ("guaba_workbench.json", "models/block/guaba_workbench.json"),
                ("textures/guaba_workbench.png", "textures/block/guaba_workbench.png"),
            ]:
                expected = (ROOT / "designs/guaba-workbench" / source).read_bytes()
                actual = archive.read(f"assets/pinkkicore/{resource}")
                assert actual == expected, "Workbench source/export mismatch"
            state = json.loads(archive.read("assets/pinkkicore/blockstates/guaba_workbench.json"))
            assert set(state["variants"]) == {"facing="+side for side in ("north", "east", "south", "west")}
            conversion = json.loads(archive.read("data/pinkkicore/recipes/guaba_conversion/dirt_to_mud.json"))
            assert conversion == {"type": "pinkkicore:guaba_conversion", "ingredient": {"item": "minecraft:dirt"},
                                  "input_count": 1, "guaba_cost": 1, "result": {"item": "minecraft:mud", "count": 1}}
            sword_recipe = json.loads(archive.read('data/pinkkicore/recipes/guaba_conversion/diamond_sword_to_guaba_sword.json'))
            assert sword_recipe == {'type': 'pinkkicore:guaba_conversion', 'ingredient': {'item': 'minecraft:diamond_sword'},
                                    'input_count': 1, 'guaba_cost': 1, 'copy_input_tag': True,
                                    'result': {'item': 'pinkkicore:guaba_sword', 'count': 1}}
            assert json.loads(archive.read('assets/pinkkicore/models/item/guaba_sword.json')) == {
                'parent': 'minecraft:item/handheld', 'textures': {'layer0': 'pinkkicore:item/guaba_sword'}}
            sword_icon = archive.read('assets/pinkkicore/textures/item/guaba_sword.png')
            assert struct.unpack('>II', sword_icon[16:24]) == (16, 16)
            assert sword_icon == (ROOT / 'wiki/public/images/guaba_sword.png').read_bytes()
            assert sword_icon == (ROOT / 'designs/guaba-sword/guaba_sword.png').read_bytes()
            assert 'io/github/vitech/pinkkicore/forge/item/GuabaSwordItem.class' in archive.namelist()
            bow_recipe = json.loads(archive.read('data/pinkkicore/recipes/guaba_conversion/bow_to_guaba_bow.json'))
            assert bow_recipe == {'type': 'pinkkicore:guaba_conversion', 'ingredient': {'item': 'minecraft:bow'},
                                  'input_count': 1, 'guaba_cost': 1, 'copy_input_tag': True,
                                  'result': {'item': 'pinkkicore:guaba_bow', 'count': 1}}
            bow_model = json.loads(archive.read('assets/pinkkicore/models/item/guaba_bow.json'))
            assert bow_model['parent'] == 'minecraft:item/bow'
            assert len(bow_model['overrides']) == 3
            for index, predicate in enumerate(({'pulling': 1}, {'pulling': 1, 'pull': .65}, {'pulling': 1, 'pull': .9})):
                assert bow_model['overrides'][index] == {'predicate': predicate, 'model': f'pinkkicore:item/guaba_bow_pulling_{index}'}
                assert json.loads(archive.read(f'assets/pinkkicore/models/item/guaba_bow_pulling_{index}.json')) == {
                    'parent': 'pinkkicore:item/guaba_bow', 'textures': {'layer0': f'pinkkicore:item/guaba_bow_pulling_{index}'}}
            for suffix in ('', '_pulling_0', '_pulling_1', '_pulling_2'):
                icon = archive.read(f'assets/pinkkicore/textures/item/guaba_bow{suffix}.png')
                assert struct.unpack('>II', icon[16:24]) == (16, 16)
                assert icon == (ROOT / f'designs/guaba-bow/guaba_bow{suffix}.png').read_bytes()
                if not suffix: assert icon == (ROOT / 'wiki/public/images/guaba_bow.png').read_bytes()
            assert 'io/github/vitech/pinkkicore/forge/item/GuabaBowItem.class' in archive.namelist()
            workbench_craft = json.loads(archive.read('data/pinkkicore/recipes/guaba_workbench.json'))
            assert workbench_craft == {'type': 'minecraft:crafting_shaped', 'category': 'misc',
                'pattern': ['GGG', 'GWG', 'GGG'],
                'key': {'G': {'item': 'pinkkicore:guaba'}, 'W': {'item': 'minecraft:crafting_table'}},
                'result': {'item': 'pinkkicore:guaba_workbench', 'count': 1}}
            workbench_unlock = json.loads(archive.read('data/pinkkicore/advancements/recipes/misc/guaba_workbench.json'))
            assert workbench_unlock['rewards']['recipes'] == ['pinkkicore:guaba_workbench']
            assert workbench_unlock['criteria']['has_guaba']['conditions']['items'] == [{'items': ['pinkkicore:guaba']}]
            assert workbench_unlock['requirements'] == [['has_guaba', 'has_crafting_table', 'has_the_recipe']]
            workbench_item = json.loads(archive.read("assets/pinkkicore/models/item/guaba_workbench.json"))
            assert workbench_item == {"parent": "pinkkicore:block/guaba_workbench"}
            workbench_loot = json.loads(archive.read("data/pinkkicore/loot_tables/blocks/guaba_workbench.json"))
            assert workbench_loot["pools"][0]["entries"][0]["name"] == "pinkkicore:guaba_workbench"
            for path in ("workbench/WorkbenchContent", "workbench/GuabaWorkbenchBlock", "workbench/GuabaWorkbenchEntity",
                         "workbench/GuabaWorkbenchMenu", "workbench/GuabaConversionRecipe", "workbench/RedstoneMode",
                         "workbench/SideMode", "client/GuabaWorkbenchScreen"):
                assert f"io/github/vitech/pinkkicore/forge/{path}.class" in archive.namelist()
            for language in ("zh_cn", "en_us"):
                strings = json.loads(archive.read(f"assets/pinkkicore/lang/{language}.json"))
                assert "block.pinkkicore.guaba_workbench" in strings
                for mode in range(4):
                    assert f"gui.pinkkicore.redstone.{mode}" in strings
                for side in ("down", "up", "north", "south", "west", "east"):
                    assert f"gui.pinkkicore.direction.{side}" in strings
            for path in ('effect/GuabaEffect', 'effect/GuabaPotions'):
                assert f'io/github/vitech/pinkkicore/forge/{path}.class' in archive.namelist()
            charging_craft = json.loads(archive.read('data/pinkkicore/recipes/guaba_charging_station.json'))
            assert charging_craft['pattern'] == [' L ', 'LEL', 'TTT']
            assert charging_craft['key'] == {'L': {'item': 'minecraft:lightning_rod'}, 'E': {'item': 'minecraft:enchanting_table'}, 'T': {'item': 'pinkkicore:thunder_guaba'}}
            assert charging_craft['result'] == {'item': 'pinkkicore:guaba_charging_station', 'count': 1}
            for charging_recipe_name, source, result in [('guaba_to_thunder_guaba', 'pinkkicore:guaba', 'pinkkicore:thunder_guaba'),
                                         ('creeper_to_charged_creeper', 'minecraft:creeper_spawn_egg', 'pinkkicore:charged_creeper_spawn_egg'),
                                         ('guaba_dragon_egg_to_thunder', 'pinkkicore:guaba_dragon_egg', 'pinkkicore:thunder_guaba_dragon_egg')]:
                assert json.loads(archive.read(f'data/pinkkicore/recipes/guaba_charging/{charging_recipe_name}.json')) == {
                    'type': 'pinkkicore:guaba_charging', 'ingredient': {'item': source}, 'input_count': 1, 'result': {'item': result, 'count': 1}}
            for path in ('ChargingContent', 'GuabaChargingBlock', 'GuabaChargingEntity', 'GuabaChargingMenu', 'GuabaChargingRecipe'):
                assert f'io/github/vitech/pinkkicore/forge/charging/{path}.class' in archive.namelist()
            assert 'io/github/vitech/pinkkicore/forge/item/ChargedCreeperEggItem.class' in archive.namelist()
            for source, target in [('guaba_charging_station.json', 'models/block/guaba_charging_station.json'),
                                   ('guaba_charging_station.png', 'textures/block/guaba_charging_station.png'),
                                   ('charged_creeper_spawn_egg.png', 'textures/item/charged_creeper_spawn_egg.png')]:
                assert archive.read('assets/pinkkicore/'+target) == (ROOT / 'designs/guaba-charging-station' / source).read_bytes()
            assert archive.read('assets/pinkkicore/textures/item/charged_creeper_spawn_egg.png') == (ROOT / 'wiki/public/images/charged_creeper_spawn_egg.png').read_bytes()
            for charging_id, charging_input, charging_output in [
                ('glass_bottle_to_lightning_bottle', 'minecraft:glass_bottle', 'irons_spellbooks:lightning_bottle'),
                ('blank_rune_to_lightning_rune', 'irons_spellbooks:blank_rune', 'irons_spellbooks:lightning_rune')]:
                optional_charging = json.loads(archive.read(f'data/pinkkicore/recipes/guaba_charging/compat/irons_spellbooks/{charging_id}.json'))
                assert optional_charging == {'conditions': [{'type': 'forge:mod_loaded', 'modid': 'irons_spellbooks'}],
                    'type': 'pinkkicore:guaba_charging', 'ingredient': {'item': charging_input}, 'input_count': 1,
                    'result': {'item': charging_output, 'count': 1}}
            assert 'irons_spellbooks' not in deps, 'Optional Iron spellbooks integrations must not add a mandatory dependency'
            assert not any(p.startswith('io/redspace/ironsspellbooks/') or p.startswith('assets/irons_spellbooks/') for p in archive.namelist()), 'Do not bundle third-party code or artwork'
            definition_path = 'data/pinkkicore/guaba_potions.json'
            assert archive.read(definition_path) == (ROOT / 'versions/1.20.1/src/main/resources' / definition_path).read_bytes()
            definition = json.loads(archive.read(definition_path))
            assert len(definition['levels']) == 4
            for level in definition['levels']:
                assert abs(level['speed_min'] + level['speed_max'] - 2) < 1e-9, 'Guaba speed must be symmetric around 100%'
                assert level['armor_min'] == -level['armor_max'], 'Guaba armor must be symmetric around zero'
                assert 0 < level['speed_min'] < 1 < level['speed_max']
            for lower, higher in zip(definition['levels'], definition['levels'][1:]):
                assert higher['speed_min'] < lower['speed_min'] and higher['speed_max'] > lower['speed_max']
                assert higher['armor_max'] > lower['armor_max'] > 0

            assert [(p['amplifier'], p['duration']) for p in definition['potions']] == [(0, 3600), (0, 9600), (1, 1800)]
            assert archive.read('assets/pinkkicore/textures/mob_effect/guaba.png') == texture
            thunder = definition['thunder']
            assert thunder['amplitude_multiplier'] == 1.5
            assert (thunder['lightning_min_ticks'], thunder['lightning_max_ticks']) == (100, 200)
            assert [(p['amplifier'], p['duration']) for p in thunder['potions']] == [(0, 3600), (0, 9600), (1, 1800)]
            assert thunder['brewing'][0] == {'input': 'minecraft:awkward', 'ingredient': 'pinkkicore:thunder_guaba', 'output': 'pinkkicore:thunder_guaba'}
            assert 'io/github/vitech/pinkkicore/forge/effect/ThunderGuabaEffect.class' in archive.namelist()
            assert archive.read('assets/pinkkicore/textures/mob_effect/thunder_guaba.png') == archive.read('assets/pinkkicore/textures/item/thunder_guaba.png')

            for language in ('zh_cn', 'en_us'):
                strings = json.loads(archive.read(f'assets/pinkkicore/lang/{language}.json'))
                assert 'effect.pinkkicore.guaba' in strings
                assert 'effect.pinkkicore.thunder_guaba' in strings
                for container in ('potion', 'splash_potion', 'lingering_potion', 'tipped_arrow'):
                    for variant in ('guaba', 'long_guaba', 'strong_guaba', 'thunder_guaba', 'long_thunder_guaba', 'strong_thunder_guaba'):
                        assert f'item.minecraft.{container}.effect.{variant}' in strings
        assert "LICENSE" in archive.namelist()
        if loader == "neoforge":
            assert "META-INF/mods.toml" not in archive.namelist(), "Forge metadata leaked into NeoForge JAR"
        prefix = "io/github/vitech/pinkkicore"
        for path in [f"{prefix}/core/ModInfo.class", f"{prefix}/{loader}/PinkkiCore.class"]:
            assert struct.unpack(">H", archive.read(path)[6:8])[0] <= major, "Wrong Java target"
        json.loads(archive.read("pack.mcmeta"))
    digest = hashlib.sha256(jar.read_bytes()).hexdigest()
    if len(sys.argv) > 2:
        output = Path(sys.argv[2])
        output.mkdir(parents=True, exist_ok=True)
        shutil.copy2(jar, output / name)
        (output / f"{name}.sha256").write_text(f"{digest}  {name}\n")
    print(f"OK {name} SHA256={digest}")


if __name__ == "__main__":
    main()
