<script setup>
import wuStatue from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/wu_statue.json'
const statueItems = {
  'pinkkicore:pink_block': {name: '粉红块', image: '/images/pink_block.png'},
  'minecraft:emerald_block': {name: '绿宝石块', image: '/images/minecraft/emerald_block.svg'},
  'pinkkicore:wu_statue': {name: '伍神像', image: '/images/wu_statue.png'},
}
</script>

# 工作方块

## 瓜巴工作台 {#guaba-workbench}

![瓜巴工作台](/images/guaba_workbench.svg)

消耗瓜巴转换原料的工作方块，支持红石与六面输入输出控制。用 [8 个瓜巴围绕 1 个工作台合成](./recipes.md#guaba-workbench)，也可从创造模式“功能方块”获取。

查看[操作与自动化说明](./guaba-workbench.md)和[加工配方](./recipes.md#guaba-conversion)。

## 瓜巴充电桩 {#guaba-charging-station}

![瓜巴充电桩](/images/guaba_charging_station.png)

用[避雷针、附魔台与雷霆瓜巴有序合成](./recipes.md#guaba-charging-station)。右键打开，左侧放原料、右侧取产物；每次消耗 1 个原料，约 1 秒完成，不需要额外瓜巴、燃料或能量。

可把瓜巴转成雷霆瓜巴、苦力怕刷怪蛋转成闪电苦力怕刷怪蛋，见[充能配方](./recipes.md#guaba-charging)。右上角提供与瓜巴工作台相同的四态红石控制；六面可设为输入、输出、双向或禁用，默认底面输出、其余面输入。输出满、产物不兼容或红石暂停时会等待，不吞材料。可用漏斗或物品管道自动化，并在 JEI 查询加工来源。

<!-- guide-mod: irons_spellbooks -->
安装铁魔法后还可加工[雷电瓶和雷霆符文](./recipes.md#irons-charging)。
<!-- /guide-mod -->

<!-- guide-version: 1.20.1 -->
## 瓜巴墨囊榨汁机 {#guaba-ink-juicer}

在工作台[合成榨汁机](./recipes.md#guaba-ink-juicer)，放下时章鱼嘴朝向你。手持瓜巴右键，每次放入一个，最多存 64 个。每 3 秒，嘴里会伴着墨粒和轻响吐出一个可拾取的墨囊。拆掉机器可以取回剩下的瓜巴。

![瓜巴经榨汁机加工成墨囊](/images/guaba_ink_juicing.png)

在 JEI 中对瓜巴按 **U** 查用途，或对墨囊按 **R** 查来源，都能找到榨汁机。
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 瓜巴中子态素压缩机 {#guaba-neutron-compressor}

用黑曜石、红石粉和瓜巴在工作台[合成压缩机](./recipes.md#guaba-neutron-compressor)。右键打开，从左槽分批放入同种原料。每凑齐 1000 个瓜巴产出 1 个瓜巴之魂，每凑齐 1000 个粉红锭产出 1 个粉红奇点。1000 个忘我锭可压成 1 个忘我之魂。压缩无需燃料，从右槽取走成品。

中途换料可按「退料」取回已投入的材料。成品槽放不下时会保留整批，取走成品后继续。漏斗可从顶部投料、底部取成品。拆掉机器会掉出其中的材料和成品。
<!-- /guide-version -->

<!-- guide-target: 1.20.1 -->
## 伍神像 {#wu-statue}

![伍神像](/images/wu_statue.png)

**1.20.1** 右键神像查看[伍咒之戒](./equipment.md#ring-of-five-curses)的个人进度。戴好新版戒指，选中一项诅咒，核对材料和持有量，点击“提交材料并解咒”。神像从你的背包和快捷栏一次取走所需材料。多人可共用一尊神像。

解除恐怖后，点击左下角的夜视按钮切换夜视。用镐挖下神像可以搬走，解咒进度随玩家保留。

<CraftingRecipe :recipe="wuStatue" :items="statueItems" />
<!-- /guide-target -->
