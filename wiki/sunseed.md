<script setup>
import post from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/sunavalon_post.json'
import shrine from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/sunvine_shrine.json'
import mother from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/sunavalon_mother_sapling.json'
import soul from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/sunavalon/soul.json'
import greaves from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/sunavalon_greaves.json'
import SunavalonRecipe from './.vitepress/theme/components/SunavalonRecipe.vue'
const names = { guaba_sunavalon_log:'瓜巴圣天树原木', guaba_sunavalon_sapling:'瓜巴圣天树树苗', sunavalon_post:'圣天之桩', sunvine_shrine:'圣蔓之社', sunseed_loci:'圣种之地灵', pink_ingot:'粉红锭', thunder_guaba:'雷霆瓜巴', sunavalon_mother_sapling:'圣天母树树苗', sunavalon_soul:'圣天之魂', sunavalon_greaves:'圣天之胫' }
const items = Object.fromEntries(Object.entries(names).map(([id,name]) => ['pinkkicore:'+id,{name,image:'/images/'+id+'.png'}]))
items['minecraft:diamond_boots']={name:'钻石靴子',image:'/images/minecraft/diamond_boots.png'}
</script>

# 圣种系列

## 瓜巴种植与树木 {#planting}

打草、采瓜巴圣天树叶，或向 Specter 交易都能获得瓜巴种子。种在耕地上，按小麦的速度长到成熟后收获。每株成熟作物掉 1 件主产物，另返 1 粒种子，20% 概率再多掉 1 粒。

| 主产物 | 概率 |
| --- | --- |
| 瓜巴 | 50% |
| 圣种之地灵 | 30% |
| 瓜巴圣天树树苗 | 10% |
| 圣种之天双芽 | 10% |

瓜巴圣天树偶尔出现在主世界。两种圣天树的原木都可用斧去皮，树叶也可能掉落树苗。用剪刀或精准采集取得叶块时，收获的是叶块本身。

## Specter 交易 {#specter}

Specter 在主世界原点周围 1000 格以内出现，右键打开交易。每个商人在自己的出生点附近常驻，可以记下坐标再来。有玩家在范围内活动且地面合适时，平均每 10 个游戏日新增一名。商人死亡后永久消失，其他商人仍可交易。

| 交给 Specter | 换得 |
| --- | --- |
| 5 个粉红锭 | 瓜巴圣天树树苗 |
| 1 个粉红锭 | 瓜巴种子 |
| 3 个粉红锭 | 雷霆瓜巴 |
| 5 个粉红锭 | 牛魔 |
| 1 个圣种之天双芽 | 2 个紫水晶块 |

## 圣天树仪式 {#ritual}

把圣蔓之社放在中央。东南西北四根桩与社各隔一格，另四根桩紧挨社的四个对角。八桩与社放在同一高度。右键木桩放一件材料，再次右键可以取回。

<CraftingRecipe :recipe="post" :items="items" />

<CraftingRecipe :recipe="shrine" :items="items" />

<SunavalonRecipe :recipe="soul" :items="items" />

空手右键圣蔓之社。八桩亮起后，绿光和粉光汇入中央。约 3 秒后会响起水晶音，魂悬在社顶。空手右键领取，也可以稍后回来取。途中拆掉一根桩会中断仪式。

## 圣天母树 {#mother}

手持圣天之魂，右键已种下的瓜巴圣天树树苗，可将它原地点化。也可先在合成格做好母树树苗，再带去种植。圣天母树只由玩家培育，每块母树叶有 50% 概率掉落圣天之魂。

<CraftingRecipe :recipe="mother" :items="items" />

## 圣天之魂 {#sunavalon-soul}

![圣天之魂](/images/sunavalon_soul.png)

通过八桩仪式或采圣天母树叶获得。它是三级装备材料，偏重耐久与护甲。穿戴含该材料的护甲，或用主手、副手持有含该材料的完整工具或武器，可以获得圣天之佑。

脚踩草方块、草径、菌丝体、菌岩、灰化土、苔藓块或苔藓地毯时，攻击、着火和跌落等伤害减免 60%。树叶不能触发地面加护。多件装备共用一次减伤。

## 圣天之胫 {#greaves}

装备在粉饰槽。已经获得圣天之佑时，即使离开有效地表也能触发减伤，包括站在树冠上。仍需手持或穿戴圣天之魂装备。

<CraftingRecipe :recipe="greaves" :items="items" />
