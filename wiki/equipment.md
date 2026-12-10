<script setup>
import shatteredRain from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/shattered_rain.json'
const rainItems = {
  'pinkkicore:guaba': {name: '瓜巴', image: '/images/guaba.png'},
  'pinkkicore:glass_shards': {name: '碎玻璃', image: '/images/glass_shards.png'},
  'pinkkicore:rainwater': {name: '雨水', image: '/images/rainwater.png'},
  'minecraft:oak_log': {name: '橡树原木', image: '/images/minecraft/oak_log.svg'},
  'pinkkicore:shattered_rain': {name: '碎雨相', image: '/images/shattered_rain.png'},
}
</script>

# 武器与饰品

## 瓜巴剑 {#guaba-sword}

![瓜巴剑](/images/guaba_sword.png)

在[瓜巴工作台](./recipes.md#guaba-sword)中消耗 1 个瓜巴，将钻石剑转为瓜巴剑，耗时 1 秒，保留附魔、名称和已消耗耐久。

玩家每次攻击的基础攻击力在钻石剑基础上随机增减 0～3 点；普通满蓄力攻击为 4～10 点。攻击速度、耐久和修理材料与钻石剑相同。命中赋予目标 5 秒瓜巴 I，重复命中刷新时间，不降低已有更强的瓜巴效果。

## 瓜巴弓 {#guaba-bow}

![瓜巴弓](/images/guaba_bow.png)

用弓与 1 个瓜巴在[瓜巴工作台加工](./recipes.md#guaba-bow)获得，耗时 1 秒，保留附魔、名称和已消耗耐久。

箭矢每次命中在原版伤害上随机 −3～+3 点，最低为 0，并赋予目标 5 秒瓜巴 I；再次命中刷新时间，不降低已有更强效果。蓄力、箭种、耐久及力量、冲击、火矢、无限等附魔沿用原版弓。放箭后切换武器不影响已射出箭矢的瓜巴效果。

## 瓜巴头套 {#guaba-hood}

![瓜巴头套](/images/guaba_hood.png)

用粉红锭与瓜巴[有序合成](./recipes.md#guaba-hood)。安装 Curios 后，放入**头饰（head）**槽生效：免疫瓜巴、雷霆瓜巴及其他瓜巴类效果，佩戴时也会清除已有的此类效果。不占用原版头盔栏，每组 1 个。

## 粉红之祝 {#pink-blessing}

![粉红之祝](/images/pink_blessing.png)

用粉红锭[有序合成](./recipes.md#pink-blessing)。安装 Curios 后，放入**护符（charm）**槽，获得 **+2 护甲、+2 最大生命值（1 颗心）**；卸下后移除加成，不直接回复生命。每组 1 个。整合包增加槽位后，多件的属性可叠加。

<!-- guide-version: 1.20.1 -->
## 伍咒之戒 {#ring-of-five-curses}

![伍咒之戒](/images/ring_of_five_curses.png)

安装 Curios 后，首次进入世界时，伍咒之戒会自动戴在粉饰槽中。已有角色也会补戴一次。戴上后无法手动取下，死亡后仍会保留。需要经过神秘的仪式才能销毁。
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 碎雨相 {#shattered-rain}

![碎雨相](/images/shattered_rain.png)

将碎雨相戴入 Curios 的**粉饰槽**。受到伤害时，4 枚碎玻璃各自随机选一个水平方向飞出，最远飞 5 格。每枚击中第一个生物即碎裂，造成 3 颗心的基础伤害，并施加 5 秒瓜巴 I。撞到方块也会碎裂。每 3 秒最多触发一次。

用[碎玻璃和雨水](./tools.md#rain-materials)搭配瓜巴、橡树原木在工作台合成。

<CraftingRecipe :recipe="shatteredRain" :items="rainItems" />
<!-- /guide-version -->
