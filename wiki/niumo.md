<script setup>
import CreateProcessing from './.vitepress/theme/components/CreateProcessing.vue'
import line_copy_template from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/copy_template.json'
import line_deepslate_pink_ore from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/deepslate_pink_ore.json'
import line_guaba from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/guaba.json'
import line_niumato from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumato.json'
import line_niumo_alloy from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_alloy.json'
import line_niumo_alloy_blade from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_alloy_blade.json'
import line_niumo_component from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_component.json'
import line_niumo_ingot from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_ingot.json'
import line_niumo_mechanism from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_mechanism.json'
import line_niumo_nugget from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_nugget.json'
import line_niumo_rod from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_rod.json'
import line_niumo_sheet from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_sheet.json'
import line_niumo_upgrade_template from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_upgrade_template.json'
import line_niumo_upgrade_template_mechanical from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/niumo_upgrade_template_mechanical.json'
import line_pack_nuggets from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/pack_nuggets.json'
import line_pink_ore from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/pink_ore.json'
import line_pink_sheet from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/pink_sheet.json'
import line_raw_pink from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/raw_pink.json'
import line_smelt_pink from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/smelt_pink.json'
import line_wash_pink from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/create/wash_pink.json'
import blade from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumato.json'
import table from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table.json'
import helmet from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_helmet.json'
import whiskers from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_whiskers.json'
import splash from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/splash_potion.json'
import niumo from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/niumo.json'
import beef from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/raw_beef.json'
import steak from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/steak.json'
import apple from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/enchanted_apple.json'
import soul from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/niumo_table/demon_soul.json'

const vanilla = {
  melon_slice: '西瓜片', gunpowder: '火药', netherite_scrap: '下界合金碎片', iron_ingot: '铁锭', redstone: '红石', stick: '木棍',
  cobblestone: '圆石', cobbled_deepslate: '深板岩圆石',
  netherite_ingot: '下界合金锭', enchanting_table: '附魔台', iron_helmet: '铁头盔', string: '线',
  potion_water: '水瓶', splash_potion_niumo: '喷溅型牛魔药水',
  beef: '生牛肉', cooked_beef: '牛排', golden_apple: '金苹果', enchanted_golden_apple: '附魔金苹果'
}
const mod = {
  pink_ore: '粉红矿石',
  deepslate_pink_ore: '深层粉红矿石',
  raw_pink: '粗粉红锭',
  pink_nugget: '粉红粒',
  crushed_raw_pink: '粉碎粉红矿',
  pink_sheet: '粉红板',
  niumo_ingot: '牛魔锭',
  niumo_sheet: '牛魔板',
  niumo_nugget: '牛魔粒',
  niumo_alloy: '牛魔合金',
  niumo_component: '牛魔元件',
  niumo_mechanism: '牛魔构件',
  niumo_rod: '牛魔棒',
  niumo_upgrade_template: '牛魔锻造模板',
  niumo_alloy_blade: '牛魔合金刀',

  niumato: '牛魔刀', pink_ingot: '粉红锭', guaba: '瓜巴', pinkki_nm: '牛魔', niumo_table: '牛魔台', galgame_soul: '旮旯之魂',
  demon_soul: '魔人之魂', niumo_helmet: '牛魔头盔', niumo_whiskers: '牛魔绸鬓'
}
const items = {
  'minecraft:mud': {name: '泥巴', image: '/images/minecraft/mud.svg'},
  'create:cogwheel': {name: '小齿轮', image: '/images/cogwheel.png'},
  'create:experience_nugget': {name: '经验颗粒', image: '/images/experience_nugget.png'},
  ...Object.fromEntries(Object.entries(vanilla).map(([id, name]) => ['minecraft:' + id, {name, image: '/images/minecraft/' + id + '.png'}])),
  ...Object.fromEntries(Object.entries(mod).map(([id, name]) => ['pinkkicore:' + id, {name, image: '/images/' + id + '.png'}])),
  'minecraft:potion': {name: '水瓶', image: '/images/minecraft/potion_water.png'},
  'minecraft:splash_potion': {name: '喷溅型牛魔药水', image: '/images/minecraft/splash_potion_niumo.png'},
  '#pinkkicore:raw_meats': {name: '生肉', image: '/images/minecraft/porkchop.png'},
  '#pinkkicore:cooked_meats': {name: '熟肉', image: '/images/minecraft/cooked_porkchop.png'}
}
</script>

# 牛魔

适用于 Minecraft 1.20.1 / Forge。

## 牛魔材料 {#pinkki-nm}

![牛魔](/images/pinkki_nm.png)

[牛人](#bullman)和[又菜又爱玩](#lao-cai)各掉落 1 个牛魔。用[牛魔台](#niumo-table)也可把瓜巴加工为牛魔。

## 牛魔效果 {#niumo}

立即清除生物的所有正面状态效果。原版普通牛受到牛魔效果时会变成牛人，幼牛也会变身。喷溅型牛魔药水可影响落点附近的生物。有音效素材时，掷出瞬间会播放一条随机牛魔音效。

## 牛魔台 {#niumo-table}

![牛魔台](/images/niumo_table.png)

<CraftingRecipe :recipe="table" :items="items" />

安装 JEI 后，点击牛魔台两槽之间的箭头可浏览当前世界的全部加工配方。在产物上按 **R** 查配方，在原料上按 **U** 查用途。

左侧放原料，点击牛头后从右侧取产物。每次点击加工一份，成功后会从已提供的牛魔音效中随机播放一条。侧栏可设置六面进出料，默认底面出料、其余面进料。

<GuabaCharging :recipe="splash" :items="items" />

<GuabaCharging :recipe="niumo" :items="items" />

<GuabaCharging :recipe="beef" :items="items" />

<GuabaCharging :recipe="steak" :items="items" />

<GuabaCharging :recipe="apple" :items="items" />

<GuabaCharging :recipe="soul" :items="items" />

生肉和熟肉可用鸡肉、兔肉、羊肉、猪肉、牛肉，以及整合包中加入相应标签的肉类。

<!-- guide-mod: create -->
## 牛魔加工线 {#niumo-line}

安装机械动力后，可以在常温工作盆里搅拌瓜巴。整合包如有调整，以游戏内配方为准。

把[牛魔台](#niumo-table)放在鼓风机的气流中，气流穿过台子后会静音加工下游的物品。台子不会消耗，也不需要装创意传动。加工沿用牛魔台配方，一整组瓜巴能换出等量牛魔。放入 10 个金苹果时，会得到 1 个附魔金苹果，剩下 2 个金苹果。

<CreateProcessing :recipe="line_guaba" :items="items" />
<!-- /guide-mod -->

<!-- guide-mod: create_connected -->
装有创意传动时，也可以手持牛魔台右键空鼓风机触媒，做成内置微型牛魔台的专用触媒。把它放在气流中，效果与直接放牛魔台相同。

![牛魔鼓风机触媒](/images/niumo_fan_catalyst.png)
<!-- /guide-mod -->

<!-- guide-mod: create -->
### 粉碎与洗涤

粉碎粉红矿后，可以熔炼成锭，也可以洗涤成粒。洗涤有机会额外得到牛魔粒。

<CreateProcessing :recipe="line_pink_ore" :items="items" />

<CreateProcessing :recipe="line_deepslate_pink_ore" :items="items" />

<CreateProcessing :recipe="line_raw_pink" :items="items" />

<SmeltingRecipe :recipe="line_smelt_pink" :items="items" />

<CreateProcessing :recipe="line_wash_pink" :items="items" />

### 牛魔锭与板材

搅拌牛魔锭无需加热。锭和粒可在工作台上互相转换。

<CreateProcessing :recipe="line_niumo_ingot" :items="items" />

<CraftingRecipe :recipe="line_pack_nuggets" :items="items" />

<CraftingRecipe :recipe="line_niumo_nugget" :items="items" />

<CreateProcessing :recipe="line_niumo_sheet" :items="items" />

<CreateProcessing :recipe="line_pink_sheet" :items="items" />

### 牛魔元件与牛魔构件

<CraftingRecipe :recipe="line_niumo_component" :items="items" />

以粉红板为底，按顺序用机械手安装各部件，最后冲压。把半成品送回第一台机械手再走一轮，必定得到牛魔构件。

<CreateProcessing :recipe="line_niumo_mechanism" :items="items" />
<!-- /guide-mod -->

## 牛魔刀 {#niumato}

<!-- guide-mod: !create -->
未安装机械动力时，牛魔刀可以在工作台合成，也有机会从探索奖励中获得。按住右键 5 秒发动牛魔斩。

<CraftingRecipe :recipe="blade" :items="items" />
<!-- /guide-mod -->

<!-- guide-mod: create -->
安装机械动力后，改用动力合成器制作牛魔刀，结构箱、原版箱子的追加奖励与瓜巴幸运方块都不再掉落牛魔刀。按住右键 4 秒发动牛魔斩。普攻和牛魔斩均附带 3 秒持续牛魔，命中时立即清除正面效果，随后每秒再清除一次。

<CraftingRecipe :recipe="line_niumato" :items="items" />

查看[牛魔构件的装配顺序](#niumo-line)和[合金刀升级方法](#alloy-blade)。
<!-- /guide-mod -->

牛魔刀耐久为 1000，普通攻击伤害为 16 点，攻击速度为 1.6。

牛魔斩命中视线前方 8 格内的第一个生物，造成其最大生命值 50% 的伤害，并施加[牛魔效果](#niumo)。斩击可被方块和盾牌挡住，无视护甲、保护附魔和抗性提升。

实际扣除的生命值和伤害吸收合计为耐久消耗，向上取整。提前松开、挥空或被盾牌完全挡住时，斩击不消耗耐久。

<!-- guide-mod: create -->
## 牛魔棒 {#niumo-rod}

用[牛魔元件](#niumo-line)制作。伤害与攻速和木棍一样，击退 X，命中时发出牛魔声。它不属于武器，不消耗耐久，也不能堆叠。

<CraftingRecipe :recipe="line_niumo_rod" :items="items" />

## 牛魔合金刀 {#alloy-blade}

普通攻击伤害 24，攻击速度 1.6，耐久 1500。按住右键蓄力 2.2 秒，前方 8 格、120° 扇形内的目标会受到相当于缓慢 IV 的减速。提前松开会解除减速，取消连斩。

蓄力完成时锁定扇形的位置和朝向，解除减速。接下来 2 秒内每 0.1 秒斩击一次，每次造成目标最大生命值 3% 的伤害，全部 20 次命中共计 60%。目标可以走出范围躲避。释放后可以移动、普攻或换武器，连斩结束后没有额外冷却。

墙壁会挡住减速和连斩。盾牌可以挡住斩击，护甲、保护附魔和抗性提升无法减免斩击伤害。小心误伤允许攻击的队友、宠物和其他生物。所有目标实际损失的生命值和吸收量合计向上取整，从发动连斩的刀扣除耐久。

普攻与每轮连斩对各目标的首次命中会施加 3 秒持续牛魔。后续斩击不刷新时间。[牛魔头盔](#niumo-helmet)可以免疫牛魔效果。

### 合金与升级

超级加热搅拌制成牛魔合金。牛魔锻造模板可用工作台或动力合成器制作。升级会消耗模板，可以先复制一份。

<CreateProcessing :recipe="line_niumo_alloy" :items="items" />

<CraftingRecipe :recipe="line_niumo_upgrade_template" :items="items" />

<CraftingRecipe :recipe="line_niumo_upgrade_template_mechanical" :items="items" />

<CraftingRecipe :recipe="line_copy_template" :items="items" />

<CreateProcessing :recipe="line_niumo_alloy_blade" :items="items" />
<!-- /guide-mod -->

## 牛魔头盔 {#niumo-helmet}

<CraftingRecipe :recipe="helmet" :items="items" />

安装 Curios 后，在头饰或粉饰槽佩戴可免疫[牛魔效果](#niumo)。

## 牛魔绸鬓 {#niumo-whiskers}

<CraftingRecipe :recipe="whiskers" :items="items" />

安装 Curios 后，在项链槽佩戴。近战命中或佩戴时发射的投射物命中后附带[牛魔效果](#niumo)。

## 魔人之魂 {#demon-soul}

![魔人之魂](/images/demon_soul.png)

用[牛魔台](#niumo-table)把旮旯之魂加工成魔人之魂。三级装备材料，基础属性与旮旯之魂一致。

<!-- guide-mod: tetra -->
Tetra 可用于制作支持该材料的金属剑刃和弓身。
<!-- /guide-mod -->

<!-- guide-mod: tconstruct -->
匠魂可在部件制造台制作武器部件与护甲板。
<!-- /guide-mod -->

<!-- guide-mod: silentgear -->
寂静装备可用蓝图制作武器和护甲主部件。
<!-- /guide-mod -->

用魔人之魂武器实际命中会施加[牛魔效果](#niumo)。穿戴含该材料的防具遭到攻击时，对攻击者施加同样的效果，远程攻击会反制发射者。

## 牛人 {#bullman}

夜晚可在主世界露天暗处遇见牛人，[忘我界](./zone.md#travel)的常昼平原也会生成牛人。向普通牛投掷[喷溅型牛魔药水](#niumo-table)，让它受到[牛魔效果](#niumo)即可转化为牛人。也可用[牛人刷怪蛋](./tools.md#mob-spawn-eggs)召唤。

牛人不会被阳光灼伤，近战命中附带牛魔。死亡掉落 1 个牛魔，另有 50% 概率掉落 1 个皮革。

## 又菜又爱玩 {#lao-cai}

在主世界村庄的露天地面低概率出现，也可用[又菜又爱玩刷怪蛋](./tools.md#mob-spawn-eggs)召唤。遭到攻击后会反击，近战命中附带牛魔。与村民和铁傀儡保持中立。死亡掉落 1 个牛魔，另有 50% 概率掉落 1 朵虞美人、20% 概率掉落 1 瓶喷溅型牛魔药水。
