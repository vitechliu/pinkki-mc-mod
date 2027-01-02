<script setup>
import sauceBread from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/xingke_sauce_bread.json'
const sauceItems = {
  'pinkkicore:xingke_sauce': {name: '星可酱', image: '/images/xingke_sauce.png'},
  'minecraft:bread': {name: '面包', image: '/images/minecraft/bread.png'},
  'pinkkicore:xingke_sauce_bread': {name: '星可酱面包', image: '/images/xingke_sauce_bread.png'},
}
import zhaoba from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/zhaoba.json'
const clawItems = {
  'pinkkicore:chicken_claw': {name: '爪子', image: '/images/chicken_claw.png'},
  'minecraft:mud': {name: '泥巴', image: '/images/minecraft/mud.svg'},
  'pinkkicore:zhaoba': {name: '爪巴', image: '/images/zhaoba.png'},
}
import cookedFish from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/cooked_za_fish_from_smelting.json'
import throwableFish from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_za_fish.json'
import convertedFish from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_conversion/za_fish_to_guaba_za_fish.json'
const fishItems = Object.fromEntries(Object.entries({za_fish: '杂鱼', cooked_za_fish: '熟杂鱼', guaba_za_fish: '瓜巴杂鱼', guaba: '瓜巴'}).map(([id, name]) => ['pinkkicore:' + id, {name, image: '/images/' + id + '.png'}]))
</script>

# 道具

<!-- wiki-only -->
制作专用道具时，还会用到[张哥之爱](./galgame.md#zhang-fav)、[牛魔](./niumo.md#pinkki-nm)和[愁神之泪](./jiaochou-cat.md#sorrow-tear)。
<!-- /wiki-only -->

## 粉红矿 {#pink-ore}

![粉红锭](/images/pink_ingot.png)

粉红锭用于制作[瓜巴头套](./equipment.md#guaba-hood)、[粉红之祝](./equipment.md#pink-blessing)等装备。

<!-- guide-summary: 主世界深处的粉红矿可用铁镐开采，矿石或掉落的粗粉红锭可熔炼成粉红锭，粉红粒和储存块可与锭或粗锭互相拆合。 -->

### 矿石与获取 {#pink-ore-mining}

![粉红矿石](/images/pink_ore.png)

![深层粉红矿石](/images/deepslate_pink_ore.png)

粉红矿石与深层粉红矿石生成于主世界地下，高度分布、矿脉大小与避开空气的规则沿用原版钻石矿，生成频率约高 25%，越靠近世界底部越常见。已有世界需要探索尚未生成的区块。

使用铁镐或更好的镐挖掘，通常掉落 1 个粗粉红锭，时运可增加数量；精准采集获得矿石本身。

### 粗粉红锭与粉红锭 {#pink-ingot}

![粗粉红锭](/images/raw_pink.png)

粗粉红锭或两种粉红矿石均可用[熔炉或高炉](./recipes.md#pink-smelting)炼成粉红锭，每份原料产出 1 锭。

### 粉红粒与储存块 {#pink-storage}

![粉红粒](/images/pink_nugget.png)

![粉红块](/images/pink_block.png)

![粗粉红块](/images/raw_pink_block.png)

9 个粉红粒可合成 1 个粉红锭；9 个粉红锭可合成 1 个粉红块；9 个粗粉红锭可合成 1 个粗粉红块。均可反向拆分，见[压缩与拆分](./recipes.md#pink-storage)。以上物品与方块物品每组最多 64 个。

<!-- guide-version: 1.20.1 -->
## 蛇蛇皮 {#snake-skin}

![蛇蛇皮](/images/snake_skin.png)

[槌子蛇](./bosses.md#hammer-snake)死亡时有 50% 概率掉落 1 张蛇蛇皮。
<!-- /guide-version -->

<!-- guide-target: 1.20.1 -->
## 饼蛙的橘子 {#bingwa-orange}

![饼蛙的橘子](/images/bingwa_orange.png)

[饼蛙](./bosses.md#bingwa)死亡时必掉 1 个。吃下后与苹果一样，恢复 4 点饥饿值和 2.4 点饱和度。

<!-- /guide-target -->

<!-- guide-version: 1.20.1 -->
## 杂鱼与熟杂鱼 {#za-fish}

![杂鱼](/images/za_fish.png)

各类水域都能钓到杂鱼，普通鱼竿每次成功收竿约有两成机会。生吃恢复 2 点饥饿值。用熔炉、烟熏炉或营火烤成熟杂鱼，食用恢复 4 点。

<SmeltingRecipe :recipe="cookedFish" :items="fishItems" />

## 新蛋 {#new-egg}

![新蛋](/images/new_egg.png)

右键投掷，也可以用发射器发射。新蛋撞到方块或生物时会碎开，掉落 3～5 个瓜巴，并有与普通鸡蛋相同的机会孵出小鸡。

## 星可酱与星可酱面包 {#xingke-sauce-bread}

将星可酱和面包放进合成栏即可制成星可酱面包。吃一个恢复 4 点饥饿值（两格鸡腿），并补充 8 点饱和度。

<CraftingRecipe :recipe="sauceBread" :items="sauceItems" />

## 码丽丝&lt;代码&gt;TB-11 {#maliss-tb-11}

![TB-11 陷阱卡](/images/maliss_tb_11.png)

手持卡牌右键投掷，每次消耗一张。命中造成 2 颗心的基础投掷伤害；命中张哥或张小弟时直接将其击杀。

## 瓜巴杂鱼 {#guaba-za-fish}

手持瓜巴杂鱼右键投出。砸中生物或方块时溅开彩色粒子，伤害与雪球相同。每次命中随机掉落 1～3 件道具，每件独立抽取，可以重复。

| 掉落物 | 每件抽取概率 |
| --- | --- |
| 瓜巴 | 50% |
| 雷霆瓜巴 | 20% |
| 粉红锭 | 10% |
| 牛魔、杂鱼、云梦、冥梦 | 各 5% |

捡回的杂鱼和瓜巴可以继续制作下一批。安装 JEI 后，在任一掉落物上按 **R** 可查到这条获取途径，在瓜巴杂鱼上按 **U** 可查看完整掉落池。

<CraftingRecipe :recipe="throwableFish" :items="fishItems" />

<GuabaConversion :recipe="convertedFish" :items="fishItems" />
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 瓜巴床 {#guaba-bed}

![瓜巴床](/images/guaba_bed.png)

用任意颜色的床和瓜巴[合成或加工](./recipes.md#guaba-bed)。瓜巴床在下界和末地使用时不会爆炸，入睡时会设置当地的重生点。约 3 秒后自然醒来，世界时间照常流逝。在下界完成短睡还会获得[冥梦](./items.md#nether-dream)。
<!-- /guide-version -->

## 瓜巴手册 {#guide-book}

使用书和瓜巴[无序合成](./recipes.md#guide-book)，右键打开。可离线查阅道具、生物、工作台与配方，使用方法见[瓜巴手册](./handbook.md)。

<!-- guide-version: 1.20.1 -->
## 瓜巴龙蛋 {#guaba-dragon-eggs}

![瓜巴龙蛋](/images/guaba_dragon_egg.png)
![粉红瓜巴龙蛋](/images/pink_guaba_dragon_egg.png)
![雷霆瓜巴龙蛋](/images/thunder_guaba_dragon_egg.png)
![云梦瓜巴龙蛋](/images/cloud_guaba_dragon_egg.png)
![冥梦瓜巴龙蛋](/images/nether_guaba_dragon_egg.png)

![默感瓜巴龙蛋](/images/silence_guaba_dragon_egg.png)

手持龙蛋右键地面，召唤对应的[宠物瓜巴龙](./bosses.md#pet-guaba-dragons)。需要留出足够的放置空间。

击杀[朱罗纪瓜巴龙](./bosses.md#guaba-dragon)可获得 1–2 枚普通龙蛋，也可用瓜巴与鸡蛋制作。普通龙蛋可进一步[合成或加工为其他龙蛋](./recipes.md#guaba-dragon-eggs)。也可用沉默之核制作[默感瓜巴龙蛋](./silence.md#silence-dragon)。云梦和冥梦配方各需八份同一种材料。
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 刷怪蛋 {#spawn-eggs}

在创造模式的「刷怪蛋」分类中选择对应的蛋，对方块使用即可召唤。

- [闪电苦力怕](#charged-creeper-spawn-egg)、[朱罗纪瓜巴龙](#guaba-dragon-spawn-egg)、[粉红妹](#pinkki-spawn-egg)、[瓜巴影融](#guaba-yingrong-spawn-egg)、[饼蛙](#bingwa-spawn-egg)
- [其他生物刷怪蛋](#mob-spawn-eggs)包括张小弟、张哥、牛人、又菜又爱玩、槌子蛇、墨汁噫麵、默感、浇愁猫、牢寒和无主的瓜巴龙。
<!-- /guide-version -->

## 闪电苦力怕刷怪蛋 {#charged-creeper-spawn-egg}

![闪电苦力怕刷怪蛋](/images/charged_creeper_spawn_egg.png)

由[瓜巴充电桩](./recipes.md#guaba-charging)加工苦力怕刷怪蛋获得。对方块使用或由发射器发射，生成带电的苦力怕；不改变原版苦力怕刷怪蛋。对着刷怪笼使用时生成苦力怕，不修改刷怪笼。

## 朱罗纪瓜巴龙刷怪蛋 {#guaba-dragon-spawn-egg}

适用：Minecraft 1.20.1 Forge。注册 ID：`pinkkicore:guaba_dragon_spawn_egg`。使用后生成[朱罗纪瓜巴龙](./bosses.md#guaba-dragon)，位于创造模式的刷怪蛋分类。

## 粉红妹刷怪蛋 {#pinkki-spawn-egg}

注册 ID：`pinkkicore:pinkki_spawn_egg`。使用后生成[粉红妹](./bosses.md#pinkki)，位于创造模式的刷怪蛋分类。

## 瓜巴影融刷怪蛋 {#guaba-yingrong-spawn-egg}

注册 ID：`pinkkicore:guaba_yingrong_spawn_egg`。使用后生成[瓜巴影融](./bosses.md#guaba-yingrong)，位于创造模式的刷怪蛋分类。

## 饼蛙刷怪蛋 {#bingwa-spawn-egg}

注册 ID：`pinkkicore:bingwa_spawn_egg`。

功能：对方块使用，召唤一只[饼蛙](./bosses.md#bingwa)。

<!-- guide-version: 1.20.1 -->
## 其他生物刷怪蛋 {#mob-spawn-eggs}

| 刷怪蛋 | 注册 ID |
| --- | --- |
| [槌子蛇](./bosses.md#hammer-snake)刷怪蛋 | `pinkkicore:hammer_snake_spawn_egg` |
| [墨汁噫麵](./bosses.md#ink-pasta)刷怪蛋 | `pinkkicore:ink_pasta_spawn_egg` |
| [默感](./silence.md#mo-gan)刷怪蛋 | `pinkkicore:silence_mo_gan_spawn_egg` |
| [浇愁猫](./bosses.md#jiaochou-cat)刷怪蛋 | `pinkkicore:jiaochou_cat_spawn_egg` |
| [牢寒](./yue-tian-han.md#yue-tian-han)刷怪蛋 | `pinkkicore:yue_tian_han_spawn_egg` |
| [张小弟](./galgame.md#zhang)刷怪蛋 | `pinkkicore:little_zhang_spawn_egg` |
| [张哥](./galgame.md#zhang)刷怪蛋 | `pinkkicore:big_zhang_spawn_egg` |
| [牛人](./niumo.md#bullman)刷怪蛋 | `pinkkicore:bullman_spawn_egg` |
| [又菜又爱玩](./niumo.md#lao-cai)刷怪蛋 | `pinkkicore:lao_cai_spawn_egg` |
| [瓜巴龙](./bosses.md#pet-guaba-dragons)刷怪蛋 | `pinkkicore:pet_guaba_dragon_spawn_egg` |

刷怪蛋召唤的[浇愁猫](./bosses.md#jiaochou-cat)没有仇恨目标，受到攻击也不会还手。

瓜巴龙刷怪蛋召唤无主的普通瓜巴龙。要让它认主并跟随你，请使用[瓜巴龙蛋](#guaba-dragon-eggs)。
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 碎玻璃与雨水 {#rain-materials}

![碎玻璃](/images/glass_shards.png)

徒手或用没有精准采集的工具打破玻璃或玻璃板，每块掉落 1 个碎玻璃。普通、染色和遮光玻璃都适用。

![雨水](/images/rainwater.png)

在露天下雨的地方手持玻璃瓶，朝空气右键即可接一瓶雨水。用它和碎玻璃制作[碎雨相](./equipment.md#shattered-rain)。

## 爪子与爪巴 {#zhaoba}

![爪子](/images/chicken_claw.png)

杀死鸡有 50% 概率掉落 1 个爪子。将爪子与泥巴放进合成栏即可做出爪巴。

<CraftingRecipe :recipe="zhaoba" :items="clawItems" />
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 瓜巴幸运方块 {#guaba-lucky-block}

![瓜巴幸运方块](/images/guaba_lucky_block.png)

在工作台[合成瓜巴幸运方块](./recipes.md#guaba-lucky-block)，也可以在主世界的露天陆地偶尔找到一个。挖开后只触发一种结果。想换个地方开，用精准采集把它带走。

| 概率 | 结果 |
| --- | --- |
| 50% | 从[探索奖励](./structures.md#rewards)中抽取一项，掉在方块旁。 |
| 16% | 瓜巴上头。挖开者获得 15 秒瓜巴 I，移速和护甲每秒波动。 |
| 12% | 杂鱼礼花。彩色鱼影跃起，在空中散成礼花。 |
| 10% | 冤家碰头。饼蛙和瓜巴影融出现，照常追逐、反击和掉落材料。 |
| 8% | 瓜巴起飞。挖开者被弹上半空，再缓慢落下。 |
| 3% | 瓜巴爆了。原位冒烟并发出嘶嘶声，3 秒后爆炸，能炸出小坑。 |
| 1% | 雷霆点名。原位闪光，2 秒后落雷，可能引燃周围的方块。 |

想保住木屋和附近的宠物，可以带到空地再开。
<!-- /guide-version -->
