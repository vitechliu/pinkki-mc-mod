"""Check the 1.20.1 shared reward pool against the designer's item counts and weights."""
import json
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / 'versions/1.20.1/src/main/resources'


class SharedRewardsTest(unittest.TestCase):
    def test_reward_ranges_and_weights_match_design(self):
        spec = (ROOT / 'docs/design/战利品表.md').read_text()
        rows = re.findall(r'(\S+)\s+数量[：:]?(\d+)(?:-(\d+))?\s+权重：(\d+)', spec)
        expected = {name: (int(low), int(high or low), int(weight)) for name, low, high, weight in rows}
        table = json.loads((RES / 'data/pinkki_core/loot_tables/rewards/pinkki_loot_1.json').read_text())
        lang = json.loads((RES / 'assets/pinkkicore/lang/zh_cn.json').read_text())
        pool, = table['pools']
        self.assertEqual(pool['rolls'], 1)
        self.assertEqual(len(pool['entries']), len(rows))
        actual = {}
        for entry in pool['entries']:
            self.assertEqual(entry['type'], 'minecraft:item')
            namespace, path = entry['name'].split(':')
            low = high = 1
            name = lang.get(f'item.{namespace}.{path}', lang.get(f'block.{namespace}.{path}'))
            for function in entry.get('functions', []):
                if function['function'] == 'minecraft:set_count':
                    self.assertEqual(function['count']['type'], 'minecraft:uniform')
                    low, high = function['count']['min'], function['count']['max']
                else:
                    self.assertEqual(function['function'], 'minecraft:set_potion')
                    self.assertEqual(entry['name'], 'minecraft:potion')
                    potion = function['id']
                    self.assertIn(potion, ('pinkkicore:guaba', 'pinkkicore:thunder_guaba'))
                    name = lang['item.minecraft.potion.effect.' + potion.split(':')[1]]
            self.assertNotIn(name, actual)
            actual[name] = (low, high, entry['weight'])
        self.assertEqual(actual, expected)
