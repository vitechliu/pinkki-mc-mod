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

<!-- guide-version: 1.20.1 -->
## 粉饰 {#accessories}

安装 Curios 后，打开饰品栏，找到默认的 4 个粉饰槽。
<!-- guide-target: 1.20.1 -->
[伍咒之戒](#ring-of-five-curses)和[原始伍咒之戒](#original-ring)可以同时佩戴，各占一格。
<!-- /guide-target -->

- 想安全接近张家角色，戴上[最爱之人](./galgame.md#favorite-person)。要增强旮旯效果，选[旮旯之心](./galgame.md#galgame-heart)。
- 用[牛魔头盔](./niumo.md#niumo-helmet)免疫牛魔，或用[反串手镯](./yue-tian-han.md#counter-bracelet)防住牢寒的偷窃和缴械。它们也能分别戴在头饰槽和手镯槽。
- [爱猫之人](./jiaochou-cat.md#cat-lover)能提速并避免引来浇愁猫，[碎雨相](#shattered-rain)会在受伤时射出碎玻璃。
- [圣天之胫](./sunseed.md#greaves)让圣天之佑不受地面限制。[卫戍终端](./garrison-terminal.md#garrison-terminal)可佩戴多种盟约。
- 击败太空酱可获得[年 SVIP7、管理员之证和群主之证](./zone.md#accessories)，分别用于增强生存、提高伤害和避免被锁定。
<!-- /guide-version -->

## 瓜巴头套 {#guaba-hood}

![瓜巴头套](/images/guaba_hood.png)

用粉红锭与瓜巴[有序合成](./recipes.md#guaba-hood)。安装 Curios 后，放入**头饰（head）**槽生效：免疫瓜巴、雷霆瓜巴及其他瓜巴类效果，佩戴时也会清除已有的此类效果。不占用原版头盔栏，每组 1 个。

## 粉红之祝 {#pink-blessing}

![粉红之祝](/images/pink_blessing.png)

用粉红锭[有序合成](./recipes.md#pink-blessing)。安装 Curios 后，放入**护符（charm）**槽，获得 **+2 护甲、+2 最大生命值（1 颗心）**；卸下后移除加成，不直接回复生命。每组 1 个。整合包增加槽位后，多件的属性可叠加。

<!-- guide-version: 1.20.1 -->
## 伍咒之戒 {#ring-of-five-curses}

![伍咒之戒](/images/ring_of_five_curses.png)

戴入 Curios 的粉饰槽后，死亡仍会保留。
<!-- guide-target: 1.20.1 -->
**1.20.1** 可佩戴一枚伍咒之戒。戴上时所有未解的诅咒同时生效。按住 Shift 查看规则和材料，在[伍神像](./work-blocks.md#wu-statue)处按任意顺序解咒。每解一项，惩罚立即结束，佩戴期间获得相应奖励。全部解除后可以自由取下，戒指会保留。

同一存档中，死亡、重登和换戒都保留你的进度和夜视设置。把戒指送给其他人后，对方按自己的进度使用。两种戒指都没有常规获取途径。

下表的受击包括怪物和其他玩家的近战攻击与有明确来源的远程攻击。环境伤害和持续燃烧不会触发。

| 诅咒 | 提交材料 | 解除前 | 解除后 |
| --- | --- | --- | --- |
| 恶意 | 5 个绿宝石块 | 无法与原版普通村民和流浪商人交易 | 持续获得村庄英雄 III，喝牛奶后会恢复。同名效果取较高等级 |
| 恐怖 | 5 个幽匿块 | 受击有 10% 概率陷入黑暗 5 秒，再次触发刷新时间 | 持续夜视，可在神像处开关 |
| 愤怒 | 5 个岩浆块 | 受击有 50% 概率燃烧 5 秒 | 每次受击为下一次攻击增加 10% 伤害，最多 50%，每次受击刷新 5 秒期限 |
| 憎恶 | 5 个南瓜 | 原版和本模组能战斗的中立生物会主动攻击你。宠物和特殊阵营除外，群主之证仍能保护你免受本模组生物锁定 | 你不会触发村庄袭击。其他玩家、已有袭击和巡逻队不受影响 |
| 绝望 | 5 个粉红锭 | 普通公屏发言变为哭声，命令、私聊和队伍聊天照常 | 生命低于上限一半时获得附魔金苹果的全部效果，无需持有或消耗苹果。每 20 秒可触发一次，换戒不重置冷却 |

愤怒的加成在实际造成伤害时一次用完。挥空或没有造成伤害会保留层数。远程、特殊攻击和普通范围攻击都能增伤，同一次横扫可惠及多个目标。按生命百分比结算的攻击（包括两把牛魔刀的蓄力斩）不会增伤，也不消耗层数。

### 原始伍咒之戒 {#original-ring}

原有的戒指仍然绑定在粉饰槽中，死亡后保留。只能通过神秘仪式销毁，仪式不会影响新版戒指。
<!-- /guide-target -->
<!-- /guide-version -->

<!-- guide-version: 1.20.1 -->
## 碎雨相 {#shattered-rain}

![碎雨相](/images/shattered_rain.png)

将碎雨相戴入 Curios 的**粉饰槽**。受到伤害时，4 枚碎玻璃各自随机选一个水平方向飞出，最远飞 5 格。每枚击中第一个生物即碎裂，造成 3 颗心的基础伤害，并施加 5 秒瓜巴 I。撞到方块也会碎裂。每 3 秒最多触发一次。

用[碎玻璃和雨水](./tools.md#rain-materials)搭配瓜巴、橡树原木在工作台合成。

<CraftingRecipe :recipe="shatteredRain" :items="rainItems" />
<!-- /guide-version -->
