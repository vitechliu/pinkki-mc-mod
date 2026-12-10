<script setup>
import { onMounted } from 'vue'
import { withBase } from 'vitepress'

// 旧版 /items 把道具、装备和工作方块放在同一页。
const previousAnchors = {
  tools: [
    'pink-ore', 'pink-ore-mining', 'pink-ingot', 'pink-storage', 'guaba-bed', 'guide-book',
    'guaba-dragon-eggs', 'charged-creeper-spawn-egg', 'guaba-dragon-spawn-egg',
    'pinkki-spawn-egg', 'guaba-yingrong-spawn-egg', 'bingwa-spawn-egg'
  ],
  equipment: ['guaba-sword', 'guaba-bow', 'guaba-hood', 'pink-blessing', 'ring-of-five-curses'],
  'work-blocks': ['guaba-workbench', 'guaba-charging-station'],
}
onMounted(() => {
  const { hash, search } = window.location
  const target = Object.keys(previousAnchors).find(page => previousAnchors[page].includes(hash.slice(1)))
  if (target) window.location.replace(withBase('/' + target) + search + hash)
})
</script>

# 基础材料

基础材料可用于制作联动模组的装备部件。

<!-- wiki-only -->
在 Minecraft 1.20.1 Forge 中，以下九种材料均支持匠魂、Tetra 和寂静装备。

| 材料 | 制成装备后的特性 |
| --- | --- |
| [瓜巴](#guaba) | 近战命中施加瓜巴效果 |
| [雷霆瓜巴](#thunder-guaba) | 近战命中施加雷霆瓜巴效果，并提供速度加成 |
| [云梦、瓜巴云梦](#cloud-dream) | 提高移速，瓜巴云梦另带瓜巴之触 |
| [冥梦、瓜巴冥梦](#nether-dream) | 在下界提高攻击力或护甲，瓜巴冥梦另带瓜巴之触 |
| [旮旯之魂](#galgame-soul) | 武器命中获得旮旯效果，护甲可延长效果 |
| [魔人之魂](#demon-soul) | 武器命中施加牛魔效果，护甲受击时对攻击者施加牛魔 |
| [圣天之魂](./sunseed.md#sunavalon-soul) | 植物地表上的战斗与环境伤害减免 60% |
<!-- /wiki-only -->

## 瓜巴（Guaba） {#guaba}

![瓜巴图标](/images/guaba.png)

> 一切瓜巴的起源

瓜巴是本模组 **1 级基础材料**，可用于[酿造瓜巴药水](./guaba-potions.md)和[瓜巴工作台加工](./guaba-workbench.md)。不可食用，每组最多堆叠 64 个。

获取方式：[西瓜片与泥巴合成](./recipes.md#guaba)。

<!-- guide-version: 1.20.1 -->
在海边也可以从[墨汁噫麵](./bosses.md#ink-pasta)收到瓜巴，或把瓜巴投入[榨汁机](./work-blocks.md#guaba-ink-juicer)制成墨囊。
<!-- /guide-version -->

<!-- wiki-only -->
查看[瓜巴部件与瓜巴之触](./compatibility.md#guaba)。
<!-- /wiki-only -->

## 雷霆瓜巴（Thunder Guaba） {#thunder-guaba}

![雷霆瓜巴图标](/images/thunder_guaba.png)

将[瓜巴](#guaba)丢在地上，让雷击命中掉落物，即可按 **1:1** 转为雷霆瓜巴。整组或多组可以一起转换，数量不变。

![雷击转换：瓜巴到雷霆瓜巴](/images/thunder_guaba_conversion.svg)

可在雷雨中借助避雷针把落雷引到瓜巴附近；只有实际被闪电击中的掉落物会转换，背包里的瓜巴不会变化。

安装 JEI 后，在雷霆瓜巴上按 **R**，或在瓜巴上按 **U**，可查看“雷击转换”页面。

雷霆瓜巴不可食用，每组最多 64 个。它天然耐火，也不会被后续雷击销毁，可用于[酿造雷霆瓜巴药水](./guaba-potions.md#thunder-guaba)。

<!-- wiki-only -->
查看[雷霆瓜巴部件与速度加成](./compatibility.md#thunder-guaba)。
<!-- /wiki-only -->

<!-- guide-version: 1.20.1 -->
## 云梦与瓜巴云梦 {#cloud-dream}

![云梦](/images/cloud_dream.png)
![瓜巴云梦](/images/guaba_cloud_dream.png)

在主世界把床放在 **Y=192～196**，入睡至少 5 秒后醒来获得 1 个云梦。投掷[瓜巴杂鱼](./tools.md#guaba-za-fish)也有机会获得云梦。云梦加瓜巴可[合成瓜巴云梦](./recipes.md#guaba-cloud-dream)。
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 冥梦与瓜巴冥梦 {#nether-dream}

![冥梦](/images/nether_dream.png)
![瓜巴冥梦](/images/guaba_nether_dream.png)

在下界的[瓜巴床](./tools.md#guaba-bed)上短睡至自然醒来，获得 1 个冥梦。投掷[瓜巴杂鱼](./tools.md#guaba-za-fish)也有机会获得冥梦。冥梦加瓜巴可[合成瓜巴冥梦](./recipes.md#guaba-nether-dream)。
<!-- /guide-version -->

<!-- wiki-only -->
云梦与冥梦制成部件后分别提供[轻盈与下界共鸣](./compatibility.md#dream-materials)。

## 旮旯之魂 {#galgame-soul}

![旮旯之魂](/images/galgame_soul.png)

三级装备材料。用含旮旯之魂的武器命中敌人可获得旮旯效果，穿戴相应护甲可延长效果。查看[合成配方与装备加成](./galgame.md#galgame-soul)。

## 魔人之魂 {#demon-soul}

![魔人之魂](/images/demon_soul.png)

在[牛魔台](./niumo.md#niumo-table)把旮旯之魂加工为魔人之魂。它同为三级装备材料，制成武器后命中可施加牛魔效果，制成护甲后受击可反制攻击者。查看[可制作的部件与牛魔效果](./niumo.md#demon-soul)。
<!-- /wiki-only -->
