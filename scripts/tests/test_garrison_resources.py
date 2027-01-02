"""Keep both terminal locales and the item art in sync with the 1.20.1 registry."""
import json
from pathlib import Path
import re
import unittest

MAIN = Path(__file__).resolve().parents[2] / 'versions/1.20.1/src/main'
ASSETS = MAIN / 'resources/assets/pinkkicore'


class GarrisonResourcesTest(unittest.TestCase):
    def test_terminal_items(self):
        source = (MAIN / 'java/io/github/vitech/pinkkicore/forge/garrison/Covenant.java').read_text()
        constants = source.split('public enum Covenant {', 1)[1].split(';', 1)[0]
        names = re.findall(r'\b[A-Z][A-Z_]+\b', constants)
        self.assertEqual(len(names), 15)
        labels = [json.loads((ASSETS / f'lang/{lang}.json').read_text()) for lang in ('zh_cn', 'en_us')]
        for name in names:
            with self.subTest(name=name):
                key = name.lower()
                item = key + '_covenant'
                for lang in labels:
                    self.assertTrue(lang['item.pinkkicore.' + item])
                    self.assertTrue(lang['gui.pinkkicore.terminal.' + key])
                model = json.loads((ASSETS / f'models/item/{item}.json').read_text())
                self.assertEqual(model['textures']['layer0'], 'pinkkicore:item/' + item)
                png = (ASSETS / f'textures/item/{item}.png').read_bytes()
                self.assertTrue(png.startswith(b'\x89PNG\r\n\x1a\n'))
