<script setup>
import recipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_source.json'
const items = {
  'pinkkicore:guaba': {name: '瓜巴', image: '/images/guaba.png'},
  'pinkkicore:pink_ingot': {name: '粉红锭', image: '/images/pink_ingot.png'},
  'minecraft:white_wool': {name: '白色羊毛', image: '/images/minecraft/white_wool.png'},
  'pinkkicore:guaba_source': {name: '瓜巴之源', image: '/images/guaba_source.png'}
}
</script>

# 小白与白圣帝君

## 瓜巴之源 {#guaba-source}

<CraftingRecipe :recipe="recipe" :items="items" />

手持瓜巴之源右键地面召唤[小白](#little-white-rat)。生存模式下，召唤成功才会消耗 1 个瓜巴之源。

## 小白 {#little-white-rat}

手持[瓜巴之源](#guaba-source)，右键坚固方块的顶面即可召唤小白。上方留出两格高的空间，自己和其他生物都要让开落脚点。

小白有 100 点生命，站在原地，受到攻击时身体从白色逐渐变黑。血量首次降至 75、50、25 和 0 点时，会响起一声清脆的锁定音。小白说出一句台词，随后无敌 5 秒。四次锁定音逐次降低。即使一击打出 200 点伤害，也只能推进一段。

听到「所以我会赢，一直赢下去!」就拉开距离。5 秒后小白会原地爆炸，中心伤害约 10 颗心，5 格外安全。爆炸保留方块，[白圣帝君](#white-saint-emperor)随即现身。

## 白圣帝君 {#white-saint-emperor}

先用[瓜巴之源](#guaba-source)召唤[小白](#little-white-rat)，每次锁血结束后继续攻击，直到它的生命降到 0 点。最后一次锁血结束时，小白爆炸，白圣帝君在原地出现。

白圣帝君有 1000 点生命，近地悬浮，追击附近的生物。常态持续 10 秒，碰撞造成 5 颗心的基础伤害。每轮第 3 秒，20 格内的生物受到 5 颗心的范围伤害。

奇数轮第 6 秒发射白色炮弹。炮弹命中后在 3 格半径内爆炸，中心基础伤害 5 颗心，越靠边缘越低。被波及会同时获得中毒 II 和凋零 II，各持续 10 秒。炮弹不会破坏方块。

偶数轮第 6 秒，帝君选定一个目标，每隔半秒依次施加饥饿 II、虚弱 II、缓慢 II、失明 II，各持续 30 秒。

听到绷弦般的颤鸣、看到各束白线开始剧烈扭动并各自变色时，帝君进入 10 秒疯狂期。它免疫攻击、高速随机移动，每次碰撞造成 10 颗心的基础伤害。两个阶段中，同一目标每秒最多受一次碰撞伤害。此时仍需留意已经飞出的炮弹。彩线全部恢复白色时，疯狂期结束，可以继续攻击。

## 瓜巴之魂 {#guaba-soul}

![瓜巴之魂](/images/guaba_soul.png)

击败白圣帝君掉落 5–11 个瓜巴之魂，也可用[瓜巴中子态素压缩机](./work-blocks.md#guaba-neutron-compressor)将 1000 个瓜巴压成 1 个。
