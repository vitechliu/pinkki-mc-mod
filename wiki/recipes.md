<script setup>
import luckyBlock from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_lucky_block.json'
import compressor from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_neutron_compressor.json'
import compressSoul from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_compression/guaba_soul.json'
import compressPink from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_compression/pink_singularity.json'
import workbenchRecipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_workbench.json'
import guabaHood from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_hood.json'
import pinkBlessing from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_blessing.json'
import pinkBlockFromIngots from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_block_from_pink_ingot.json'
import blastDeepslatePinkOre from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_blasting_deepslate_pink_ore.json'
import blastPinkOre from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_blasting_pink_ore.json'
import blastRawPink from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_blasting_raw_pink.json'
import pinkIngotsFromBlock from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_pink_block.json'
import pinkIngotFromNuggets from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_pink_nugget.json'
import smeltDeepslatePinkOre from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_smelting_deepslate_pink_ore.json'
import smeltPinkOre from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_smelting_pink_ore.json'
import smeltRawPink from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_ingot_from_smelting_raw_pink.json'
import pinkNuggetsFromIngot from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_nugget_from_pink_ingot.json'
import rawPinkBlockFromRaw from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/raw_pink_block_from_raw_pink.json'
import rawPinkFromBlock from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/raw_pink_from_raw_pink_block.json'
import chargeLightningBottle from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_charging/compat/irons_spellbooks/glass_bottle_to_lightning_bottle.json'
import chargeLightningRune from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_charging/compat/irons_spellbooks/blank_rune_to_lightning_rune.json'
import inkJuicer from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_ink_juicer.json'
import chargingStation from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_charging_station.json'
import chargeGuaba from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_charging/guaba_to_thunder_guaba.json'
import chargeCreeper from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_charging/creeper_to_charged_creeper.json'
import bowConversion from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_conversion/bow_to_guaba_bow.json'
import swordConversion from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_conversion/diamond_sword_to_guaba_sword.json'
import guideRecipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guide_book.json'
import guabaRecipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba.json'
import dirtToMud from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_conversion/dirt_to_mud.json'

import guabaBed from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_bed.json'
import bedConversion from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_conversion/bed_to_guaba_bed.json'
import guabaCloudDream from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_cloud_dream.json'
import guabaNetherDream from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_nether_dream.json'

import dragonEgg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_dragon_egg.json'
import convertDragonEgg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_conversion/egg_to_guaba_dragon_egg.json'
import pinkDragonEgg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/pink_guaba_dragon_egg.json'
import chargeDragonEgg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_charging/guaba_dragon_egg_to_thunder.json'
import cloudDragonEgg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/cloud_guaba_dragon_egg.json'
import cloudDragonEggGuaba from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/cloud_guaba_dragon_egg_from_guaba_cloud_dream.json'
import netherDragonEgg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/nether_guaba_dragon_egg.json'
import netherDragonEggGuaba from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/nether_guaba_dragon_egg_from_guaba_nether_dream.json'

const items = {
  'minecraft:diamond': { name: '钻石', image: '/images/minecraft/diamond.png' },
  'pinkkicore:guaba_lucky_block': { name: '瓜巴幸运方块', image: '/images/guaba_lucky_block.png' },
  'minecraft:obsidian': { name: '黑曜石', image: '/images/minecraft/obsidian.png' },
  'minecraft:redstone': { name: '红石粉', image: '/images/minecraft/redstone.png' },
  'pinkkicore:guaba_neutron_compressor': { name: '瓜巴中子态素压缩机', image: '/images/guaba_neutron_compressor.png' },
  'pinkkicore:guaba_soul': { name: '瓜巴之魂', image: '/images/guaba_soul.png' },
  'pinkkicore:pink_singularity': { name: '粉红奇点', image: '/images/pink_singularity.png' },
  'minecraft:egg': { name: '鸡蛋', image: '/images/minecraft/egg.png' },
  'pinkkicore:guaba_dragon_egg': { name: '瓜巴龙蛋', image: '/images/guaba_dragon_egg.png', link: '/tools#guaba-dragon-eggs' },
  'pinkkicore:pink_guaba_dragon_egg': { name: '粉红瓜巴龙蛋', image: '/images/pink_guaba_dragon_egg.png', link: '/tools#guaba-dragon-eggs' },
  'pinkkicore:thunder_guaba_dragon_egg': { name: '雷霆瓜巴龙蛋', image: '/images/thunder_guaba_dragon_egg.png', link: '/tools#guaba-dragon-eggs' },
  'pinkkicore:cloud_guaba_dragon_egg': { name: '云梦瓜巴龙蛋', image: '/images/cloud_guaba_dragon_egg.png', link: '/tools#guaba-dragon-eggs' },
  'pinkkicore:nether_guaba_dragon_egg': { name: '冥梦瓜巴龙蛋', image: '/images/nether_guaba_dragon_egg.png', link: '/tools#guaba-dragon-eggs' },
  '#minecraft:beds': { name: '任意颜色的床', image: '/images/minecraft/white_bed.png' },
  'pinkkicore:guaba_bed': { name: '瓜巴床', image: '/images/guaba_bed.png', link: '/tools#guaba-bed' },
  'pinkkicore:cloud_dream': { name: '云梦', image: '/images/cloud_dream.png', link: '/items#cloud-dream' },
  'pinkkicore:guaba_cloud_dream': { name: '瓜巴云梦', image: '/images/guaba_cloud_dream.png', link: '/items#cloud-dream' },
  'pinkkicore:nether_dream': { name: '冥梦', image: '/images/nether_dream.png', link: '/items#nether-dream' },
  'pinkkicore:guaba_nether_dream': { name: '瓜巴冥梦', image: '/images/guaba_nether_dream.png', link: '/items#nether-dream' },
  'minecraft:crafting_table': { name: '工作台', image: '/images/minecraft/crafting_table.svg' },
  'pinkkicore:guaba_workbench': { name: '瓜巴工作台', image: '/images/guaba_workbench.svg', link: '/guaba-workbench' },
  'pinkkicore:guaba_hood': { name: '瓜巴头套', image: '/images/guaba_hood.png', link: '/equipment#guaba-hood' },
  'pinkkicore:pink_blessing': { name: '粉红之祝', image: '/images/pink_blessing.png', link: '/equipment#pink-blessing' },
  'pinkkicore:pink_ore': { name: '粉红矿石', image: '/images/pink_ore.png' },
  'pinkkicore:deepslate_pink_ore': { name: '深层粉红矿石', image: '/images/deepslate_pink_ore.png' },
  'pinkkicore:raw_pink': { name: '粗粉红锭', image: '/images/raw_pink.png' },
  'pinkkicore:pink_ingot': { name: '粉红锭', image: '/images/pink_ingot.png' },
  'pinkkicore:pink_nugget': { name: '粉红粒', image: '/images/pink_nugget.png' },
  'pinkkicore:pink_block': { name: '粉红块', image: '/images/pink_block.png' },
  'pinkkicore:raw_pink_block': { name: '粗粉红块', image: '/images/raw_pink_block.png' },
  'minecraft:glass_bottle': { name: '玻璃瓶', image: '/images/minecraft/glass_bottle.png' },
  'irons_spellbooks:blank_rune': { name: '空白符文', image: 'https://raw.githubusercontent.com/iron431/irons-spells-n-spellbooks/b928995887aa362467fa999a9c9fb86419f00f2d/src/main/resources/assets/irons_spellbooks/textures/item/blank_rune.png' },
  'irons_spellbooks:lightning_rune': { name: '雷霆符文', image: 'https://raw.githubusercontent.com/iron431/irons-spells-n-spellbooks/b928995887aa362467fa999a9c9fb86419f00f2d/src/main/resources/assets/irons_spellbooks/textures/item/lightning_rune.png' },
  'irons_spellbooks:lightning_bottle': { name: '雷电瓶', image: 'https://raw.githubusercontent.com/iron431/irons-spells-n-spellbooks/b928995887aa362467fa999a9c9fb86419f00f2d/src/main/resources/assets/irons_spellbooks/textures/item/lightning_bottle.png', sprite: true },

  'minecraft:lightning_rod': { name: '避雷针', image: '/images/minecraft/lightning_rod.png' },
  'minecraft:enchanting_table': { name: '附魔台', image: '/images/minecraft/enchanting_table.png' },
  'minecraft:creeper_spawn_egg': { name: '苦力怕刷怪蛋', image: '/images/minecraft/creeper_spawn_egg.png' },
  'pinkkicore:charged_creeper_spawn_egg': { name: '闪电苦力怕刷怪蛋', image: '/images/charged_creeper_spawn_egg.png' },
  'pinkkicore:thunder_guaba': { name: '雷霆瓜巴', image: '/images/thunder_guaba.png' },
  'pinkkicore:guaba_charging_station': { name: '瓜巴充电桩', image: '/images/guaba_charging_station.png' },
  'minecraft:ink_sac': { name: '墨囊', image: '/images/minecraft/ink_sac.png' },
  'minecraft:dropper': { name: '投掷器', image: '/images/minecraft/dropper.png' },
  'pinkkicore:guaba_ink_juicer': { name: '瓜巴墨囊榨汁机', image: '/images/guaba_ink_juicer.png' },
  'minecraft:bow': { name: '弓', image: '/images/minecraft/bow.png' },
  'pinkkicore:guaba_bow': { name: '瓜巴弓', image: '/images/guaba_bow.png', link: '/equipment#guaba-bow' },
  'minecraft:diamond_sword': { name: '钻石剑', image: '/images/minecraft/diamond_sword.png' },
  'pinkkicore:guaba_sword': { name: '瓜巴剑', image: '/images/guaba_sword.png', link: '/equipment#guaba-sword' },
  'minecraft:book': { name: '书', image: '/images/minecraft/book.png' },
  'pinkkicore:guide_book': { name: '瓜巴手册', image: '/images/guide_book.png', link: '/handbook' },
  'minecraft:melon_slice': { name: '西瓜片', image: '/images/minecraft/melon_slice.png' },
  'minecraft:mud': { name: '泥巴', image: '/images/minecraft/mud.svg' },
  'minecraft:dirt': { name: '泥土', image: '/images/minecraft/dirt.svg' },
  'pinkkicore:guaba': { name: '瓜巴', image: '/images/guaba.png', link: '/items#guaba' }
}
</script>

# 合成与加工

## 瓜巴 {#guaba}

<CraftingRecipe :recipe="guabaRecipe" :items="items" />

查看[瓜巴的用途](./items.md#guaba)。

## 瓜巴工作台 {#guaba-workbench}

<CraftingRecipe :recipe="workbenchRecipe" :items="items" />

在工作台的九宫格中，中央放工作台，周围八格各放 1 个瓜巴，得到 1 个瓜巴工作台。查看[使用方法](./guaba-workbench.md)。

## 瓜巴工作台加工 {#guaba-conversion}

<GuabaConversion :recipe="dirtToMud" :items="items" />

左上角放瓜巴，左侧放原料，右侧取产物。操作与自动化见[瓜巴工作台](./guaba-workbench.md)。

## 瓜巴药水酿造 {#guaba-brewing}

<GuabaBrewing />

酿造台需要烈焰粉供能，底部可同时放入三瓶相同药水。持续时间、等级及喷溅/滞留见[瓜巴药水](./guaba-potions.md)。

## 瓜巴手册 {#guide-book}

<CraftingRecipe :recipe="guideRecipe" :items="items" />

右键阅读[瓜巴手册](./handbook.md)。

## 瓜巴剑 {#guaba-sword}

<GuabaConversion :recipe="swordConversion" :items="items" />

保留输入钻石剑的附魔、名称和已消耗耐久。查看[瓜巴剑](./equipment.md#guaba-sword)。

## 瓜巴弓 {#guaba-bow}

<GuabaConversion :recipe="bowConversion" :items="items" />

保留输入弓的附魔、名称和已消耗耐久。查看[瓜巴弓](./equipment.md#guaba-bow)。

## 瓜巴充电桩 {#guaba-charging-station}

<CraftingRecipe :recipe="chargingStation" :items="items" />

## 充电桩加工 {#guaba-charging}

<GuabaCharging :recipe="chargeGuaba" :items="items" />

<GuabaCharging :recipe="chargeCreeper" :items="items" />

查看[充电桩操作与自动化](./work-blocks.md#guaba-charging-station)。

<!-- guide-mod: irons_spellbooks -->
## 铁魔法充能联动 {#irons-charging}

安装 Iron’s Spells ’n Spellbooks 后，每次可将 1 个原料转换为 1 个产物，耗时约 1 秒。

<GuabaCharging :recipe="chargeLightningBottle" :items="items" />

<GuabaCharging :recipe="chargeLightningRune" :items="items" />

不需要额外瓜巴或能量，也不改变铁魔法原有获取途径；支持漏斗、物品管道和 JEI 配方查询。
<!-- /guide-mod -->

## 粉红矿熔炼 {#pink-smelting}

粗粉红锭、粉红矿石和深层粉红矿石均可炼成粉红锭；熔炉耗时 10 秒，高炉耗时 5 秒，每份产出 1 锭、1 点经验，需要燃料。

<SmeltingRecipe :recipe="blastDeepslatePinkOre" :items="items" />

<SmeltingRecipe :recipe="blastPinkOre" :items="items" />

<SmeltingRecipe :recipe="blastRawPink" :items="items" />

<SmeltingRecipe :recipe="smeltDeepslatePinkOre" :items="items" />

<SmeltingRecipe :recipe="smeltPinkOre" :items="items" />

<SmeltingRecipe :recipe="smeltRawPink" :items="items" />

## 粉红材料压缩与拆分 {#pink-storage}

<CraftingRecipe :recipe="pinkIngotFromNuggets" :items="items" />

<CraftingRecipe :recipe="pinkNuggetsFromIngot" :items="items" />

<CraftingRecipe :recipe="pinkBlockFromIngots" :items="items" />

<CraftingRecipe :recipe="pinkIngotsFromBlock" :items="items" />

<CraftingRecipe :recipe="rawPinkBlockFromRaw" :items="items" />

<CraftingRecipe :recipe="rawPinkFromBlock" :items="items" />

## 瓜巴头套 {#guaba-hood}

<CraftingRecipe :recipe="guabaHood" :items="items" />

## 粉红之祝 {#pink-blessing}

<CraftingRecipe :recipe="pinkBlessing" :items="items" />

<!-- guide-version: 1.20.1 -->
## 瓜巴床 {#guaba-bed}

<CraftingRecipe :recipe="guabaBed" :items="items" />

<GuabaConversion :recipe="bedConversion" :items="items" />

图中以白床为例，原版所有颜色的床都可用。查看[瓜巴床的用法](./tools.md#guaba-bed)。

## 瓜巴云梦 {#guaba-cloud-dream}

<CraftingRecipe :recipe="guabaCloudDream" :items="items" />

## 瓜巴冥梦 {#guaba-nether-dream}

<CraftingRecipe :recipe="guabaNetherDream" :items="items" />
<!-- /guide-version -->


<!-- guide-version: 1.20.1 -->
## 瓜巴龙蛋 {#guaba-dragon-eggs}

[默感瓜巴龙蛋的合成图](./silence.md#silence-dragon)。

### 普通瓜巴龙蛋

<CraftingRecipe :recipe="dragonEgg" :items="items" />

<GuabaConversion :recipe="convertDragonEgg" :items="items" />

### 粉红瓜巴龙蛋

<CraftingRecipe :recipe="pinkDragonEgg" :items="items" />

### 雷霆瓜巴龙蛋

<GuabaCharging :recipe="chargeDragonEgg" :items="items" />

### 云梦瓜巴龙蛋

<CraftingRecipe :recipe="cloudDragonEgg" :items="items" />

<CraftingRecipe :recipe="cloudDragonEggGuaba" :items="items" />

### 冥梦瓜巴龙蛋

<CraftingRecipe :recipe="netherDragonEgg" :items="items" />

<CraftingRecipe :recipe="netherDragonEggGuaba" :items="items" />

查看[各变体的战斗能力](./bosses.md#pet-guaba-dragons)。
<!-- /guide-version -->

<!-- wiki-only -->
## 张家与旮旯

[石中剑、旮旯游戏机、旮旯之魂和粉饰配方](./galgame.md)
<!-- /wiki-only -->

<!-- guide-version: 1.20.1 -->
## 瓜巴墨囊榨汁机 {#guaba-ink-juicer}

<CraftingRecipe :recipe="inkJuicer" :items="items" />

查看[投料方法与出料方向](./work-blocks.md#guaba-ink-juicer)。
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 瓜巴中子态素压缩机 {#guaba-neutron-compressor}

<CraftingRecipe :recipe="compressor" :items="items" />

<GuabaCharging :recipe="compressSoul" :items="items" />

<GuabaCharging :recipe="compressPink" :items="items" />
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 瓜巴幸运方块 {#guaba-lucky-block}

<CraftingRecipe :recipe="luckyBlock" :items="items" />

<!-- /guide-version -->
