<script setup>
import blade from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/silent_blade.json'
import egg from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/silence_guaba_dragon_egg.json'
const items = Object.fromEntries(Object.entries({silence_core: '沉默之核', pink_ingot: '粉红锭', silent_blade: '无声之刃', guaba_dragon_egg: '瓜巴龙蛋', silence_guaba_dragon_egg: '默感瓜巴龙蛋'}).map(([id, name]) => ['pinkkicore:' + id, {name, image: '/images/' + id + '.png'}]))
items['minecraft:diamond_sword'] = {name: '钻石剑', image: '/images/minecraft/diamond_sword.png'}
</script>

# 默感与沉默领域

## 默感 {#mo-gan}

默感是缓慢游荡的黑色人形生物，拥有 10 点生命，受击也不会反击。在远古城市、要塞或下界要塞中可能遇到它，重访探索过的结构也有机会。创造模式下可用[默感刷怪蛋](./tools.md#mob-spawn-eggs)召唤。

进入默感周围 15 格时，越靠近它，听到的声音越轻。距离 5 格及以内时完全静音，离开后声音恢复。

## 沉默之核 {#silence-core}

![沉默之核](/images/silence_core.png)

默感死亡时掉落 1～3 枚沉默之核，可以制作无声之刃和默感瓜巴龙蛋。

## 无声之刃 {#silent-blade}

在绝对无声的环境里才能发挥出真正的效果...

<CraftingRecipe :recipe="blade" :items="items" />

这把黑色短刀拥有 666 点耐久，攻速与钻石剑相同。满蓄力的基础伤害为 25 颗心。持刀时，周围 8 格内能被幽匿感测体感知的振动会使伤害降为 1 颗心。命中的第一刀按当前伤害结算，它产生的振动会影响下一刀。

自最后一次感知振动起安静满 10 秒，伤害恢复。每把刀独立计时，未受影响的备用刀可以立即打出满伤。处于默感或默感瓜巴龙的 5 格静音区时，刀也感知不到振动，此时连续命中仍可保持满伤。

## 默感瓜巴龙 {#silence-dragon}

<CraftingRecipe :recipe="egg" :items="items" />

手持默感瓜巴龙蛋，右键上方有足够空间的坚固方块顶面即可召唤。它和普通[宠物瓜巴龙](./bosses.md#pet-guaba-dragons)的基础属性相同，只跟随主人，不会护主攻击。它的[沉默领域](#mo-gan)对周围所有玩家生效。
