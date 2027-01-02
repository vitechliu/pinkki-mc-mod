"""Check the 1.20.1 shared reward pool against the designer's item counts and weights."""
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / 'versions/1.20.1/src/main/resources'


class SharedRewardsTest(unittest.TestCase):
    def test_reward_ranges_and_weights_match_design(self):
        # Approved reward ranges and weights (minimum, maximum, weight).
        expected = {
            '瓜巴': (5, 64, 100),
            '雷霆瓜巴': (2, 5, 30),
            '牛魔': (2, 5, 20),
            '精准盟约': (1, 5, 10),
            '迅捷盟约': (1, 5, 10),
            '灵巧盟约': (1, 5, 5),
            '奥术盟约': (1, 5, 5),
            '坚守盟约': (1, 5, 10),
            '聚合盟约': (1, 5, 10),
            '远见盟约': (1, 5, 10),
            '奇迹盟约': (1, 5, 10),
            '突袭盟约': (1, 5, 10),
            '助力盟约': (1, 5, 10),
            '不屈盟约': (1, 5, 5),
            '投资人盟约': (1, 5, 5),
            '云梦': (2, 5, 10),
            '冥梦': (2, 5, 10),
            '蛇蛇皮': (1, 1, 1),
            '新蛋': (1, 1, 15),
            '星可酱': (1, 1, 5),
            '碎雨相': (1, 1, 5),
            '码丽丝<代码>TB-11': (1, 1, 15),
            '牛魔刀': (1, 1, 5),
            '瓜巴药水': (1, 1, 20),
            '雷霆瓜巴药水': (1, 1, 15),
            '旮旯游戏机': (1, 1, 5),
            '粉红之祝': (1, 1, 15),
            '圣种之地灵': (1, 1, 10),
            '雷霆瓜巴龙蛋': (1, 1, 10),
            '瓜巴龙蛋': (1, 1, 40),
            '爪巴': (1, 1, 15),
        }
        table = json.loads((RES / 'data/pinkki_core/loot_tables/rewards/pinkki_loot_1.json').read_text())
        lang = json.loads((RES / 'assets/pinkkicore/lang/zh_cn.json').read_text())
        pool, = table['pools']
        self.assertEqual(pool['rolls'], 1)
        self.assertEqual(len(pool['entries']), len(expected))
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
