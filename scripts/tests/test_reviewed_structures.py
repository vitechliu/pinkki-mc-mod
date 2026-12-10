"""Check the reviewed 1.20.1 templates and their world-generation contracts."""
import gzip
import json
from pathlib import Path
import runpy
import unittest

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / 'versions/1.20.1/src/main/resources/data/pinkki_core'
Reader = runpy.run_path(str(ROOT / 'tools/structure-preview/structure.py'))['Reader']


def read_template(number):
    reader = Reader(gzip.decompress((DATA / f'structures/p{number}.nbt').read_bytes()))
    if reader.number('>B') != 10:
        raise ValueError('Expected a compound root')
    reader.string()
    return reader.tag(10)


class ReviewedStructuresTest(unittest.TestCase):
    def test_worldgen_sets(self):
        surface = json.loads((DATA / 'worldgen/structure_set/surface.json').read_text())
        cave = json.loads((DATA / 'worldgen/structure_set/deep_cave.json').read_text())
        ordinary = {f'pinkki_core:p{i}': 1 for i in range(1, 14) if i != 6}
        self.assertEqual({row['structure']: row['weight'] for row in surface['structures']}, ordinary)
        self.assertEqual(cave['structures'], [dict(structure='pinkki_core:p6', weight=1)])
        self.assertLess(cave['placement']['frequency'] / cave['placement']['spacing']**2,
                        1 / (len(ordinary) * surface['placement']['spacing']**2))
        for n in range(1, 14):
            config = json.loads((DATA / f'worldgen/structure/p{n}.json').read_text())
            self.assertEqual(config['template'], f'pinkki_core:p{n}')
            if n in (7, 9, 12):
                self.assertEqual(config['biomes'], '#forge:is_plains')
            if n == 6:
                self.assertEqual(config['site'], 'cave')
            if n == 5:
                self.assertEqual(config['ground_layer'], 5)

    def test_reviewed_air_and_chest_inventories(self):
        bound = {1: 2, 2: 5, 3: 2, 5: 2, 11: 3, 13: 4}
        indoor = outdoor = preserved = 0
        for n in range(1, 14):
            template = read_template(n)
            palette = [state['Name'] for state in template['palette']]
            self.assertNotIn('minecraft:structure_void', palette)
            sx, sy, sz = template['size']
            blocks = template['blocks']
            outdoor += sx * sy * sz - len(blocks)
            indoor += sum(palette[b['state']] == 'minecraft:air' for b in blocks)
            chests = [b['nbt'] for b in blocks if palette[b['state']] in ('minecraft:chest', 'minecraft:trapped_chest')]
            if n in bound:
                self.assertEqual(len(chests), bound[n])
                for chest in chests:
                    self.assertEqual(chest['LootTable'], 'pinkki_core:chests/pinkki_loot_1')
                    self.assertFalse({'Items', 'LootTableSeed'} & chest.keys())
            else:
                preserved += len(chests)
                self.assertTrue(all(c.get('LootTable') != 'pinkki_core:chests/pinkki_loot_1' for c in chests))
            if n == 6:
                self.assertEqual(len(chests), 130)
                self.assertEqual(sum(len(c.get('Items', [])) for c in chests), 301)
        self.assertEqual((indoor, outdoor, preserved), (12216, 688976, 143))
