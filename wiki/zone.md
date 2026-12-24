<script setup>
import r0 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/zone_ingot.json'
import r1 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/zone_ingot_from_zone_nugget.json'
import r2 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/zone_nugget_from_zone_ingot.json'
import r3 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/zone_block_from_zone_ingot.json'
import r4 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/zone_ingot_from_zone_block.json'
import r5 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/guaba_compression/zone_soul.json'
import r6 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/ecole_de_zone.json'
import r7 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/exit_picture.json'
import r8 from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/mysterious_call.json'
const items = {
  'pinkkicore:zone_ingot': {name: '忘我锭', image: '/images/zone_ingot.png'},
  'pinkkicore:zone_nugget': {name: '忘我粒', image: '/images/zone_nugget.png'},
  'pinkkicore:zone_block': {name: '忘我块', image: '/images/zone_block.png'},
  'pinkkicore:ecole_de_zone': {name: '忘我画派', image: '/images/ecole_de_zone.png'},
  'pinkkicore:exit_picture': {name: '出局画片', image: '/images/exit_picture.png'},
  'pinkkicore:mysterious_call': {name: '神秘呼唤', image: '/images/mysterious_call.png'},
  'pinkkicore:demon_soul': {name: '魔人之魂', image: '/images/demon_soul.png'},
  'pinkkicore:sunavalon_soul': {name: '圣天之魂', image: '/images/sunavalon_soul.png'},
  'pinkkicore:pink_singularity': {name: '粉红奇点', image: '/images/pink_singularity.png'},
  'pinkkicore:guaba_soul': {name: '瓜巴之魂', image: '/images/guaba_soul.png'},
  'pinkkicore:galgame_soul': {name: '旮旯之魂', image: '/images/galgame_soul.png'},
  'pinkkicore:zone_soul': {name: '忘我之魂', image: '/images/zone_soul.png'},
  'pinkkicore:snake_skin': {name: '蛇蛇皮', image: '/images/snake_skin.png'},
  'pinkkicore:guaba_neutron_compressor': {name: '瓜巴中子态素压缩机', image: '/images/guaba_neutron_compressor.png'},
  'minecraft:stick': {name: '木棍', image: '/images/zone_recipe_stick.png'}
}
</script>

# 忘我界与忘我系列

## 忘我锭与忘我之魂 {#materials}

将四种魂与粉红奇点摆成十字，合成第一块忘我锭。忘我粒、锭、块按九进一互换。

<CraftingRecipe :recipe="r0" :items="items" />

<CraftingRecipe :recipe="r1" :items="items" />

<CraftingRecipe :recipe="r2" :items="items" />

<CraftingRecipe :recipe="r3" :items="items" />

<CraftingRecipe :recipe="r4" :items="items" />

![忘我之魂](/images/zone_soul.png)

瓜巴中子态素压缩机每累计 1000 个忘我锭产出 1 个忘我之魂。击败太空酱也能得到忘我之魂。

<GuabaCharging :recipe="r5" :items="items" />

<!-- wiki-only -->
匠魂、Tetra 和寂静装备均支持忘我之魂。
<!-- /wiki-only -->

<!-- guide-mod: silentgear,tconstruct,tetra -->
忘我之魂可用作四级材料。忘我武器实际命中使目标陷入忘我 I，持续 10 秒。穿戴忘我护甲实际受伤时，伤害来源会陷入同样的效果。完全用盾格挡不会触发。衔尾蛇免疫忘我。
<!-- /guide-mod -->

## 进画与回程 {#travel}

<CraftingRecipe :recipe="r6" :items="items" />

在主世界找一面能挂下 2×2 画作的墙，挂好忘我画派，右键画面即可进入。在两界之间移动会保留当前所在列，进画优先落在接近忘我界原始地面的安全位置。平原通常是白昼，槌子蛇、朱罗纪瓜巴龙和牛人会自然出现，战斗时也会刷新。挖穿 50 层地面后就是虚空。

![遗忘碎块](/images/forgotten_fragment.png)

遗忘碎块构成忘我界的地面。用带精准采集的铁镐或更好的镐可取回方块，用同级的普通镐有 10% 概率获得 1 个忘我粒。

每次进画获得 1 张出局画片，背包已满时掉在脚边。在忘我界右键使用会立即消耗画片，回到主世界当前坐标列最接近自己进画高度的安全位置。没有高度记录时优先地表。如果对应列是虚空，两端都会生成落脚平台。

床可设置忘我界重生点。出局画片遵循普通物品的死亡掉落规则。丢失后可以击败槌子蛇，用 1 张蛇蛇皮徒手合成新画片。

<CraftingRecipe :recipe="r7" :items="items" />

## 衔尾蛇与太空酱 {#boss}

<CraftingRecipe :recipe="r8" :items="items" />

进入[忘我界](#travel)后，在开阔地手持神秘呼唤右键召唤衔尾蛇。打完蛇身的三个阶段，太空酱会在第四阶段出现。整个维度同时只能进行一场挑战。撤退直接使用出局画片。最后一人离开战场或阵亡后，战斗进度保留 3 分钟。在时限内，任何玩家靠近当前 Boss 64 格内都能接手，超时后需重新召唤。

1. 衔尾蛇挺身狩猎，拥有 2000 点生命。看到白色鳞甲收拢、蛇颈向后折起就往侧面躲，紧随其后的冲刺会造成 35 颗心的基础伤害并附加一分钟中毒 II。平时碰到蛇身也有 20 颗心的基础伤害。
2. 蛇身匍匐，恢复到 2000 点生命并获得 90% 减伤。每位不同玩家首次造成伤害，都能永久削掉本阶段 10 个百分点的减伤。它会连续追赶约 15 秒，追击接触造成 25 颗心伤害并附毒。随后六枚青金弯刃升起并绕蛇身加速。听见旋刃提示音时，距离召龙还有约一秒。看到刃尖转向外侧、六刃散开时，约 10 秒的召唤施法结束。衔尾蛇会按整场打伤过它的人数，每人召来 3 只十倍生命与伤害的瓜巴龙，至少召来 3 只。再过约 10 秒，它开始回复已损生命的 10%。
3. 天色转黑，衔尾蛇获得 4000 点生命并失去减伤。连续三发粉色追踪光炮可以躲开，炸开时范围内每人损失 5 颗心，护甲和减伤无法抵挡。拉开到 15 格外可躲开长啸，否则会受到 20 颗心基础伤害及 5 秒忘我。之后它会再次召龙、回血。续战期保持黑夜，睡床只设置重生点。
4. 蛇身炸开、太空酱落下时天亮。太空酱有 500 颗心，受击会逃跑。击败她后，全队共获一份战利品，包含 3～7 个忘我之魂、64 个忘我锭和 1～3 个管理员之证。群主之证和年 SVIP7 各有独立的 30% 掉落机会。

<!-- wiki-only -->
![忘我效果](/images/zone_trance.png)
<!-- /wiki-only -->

忘我会让你低头朝随机方向缓慢前进，仍可攻击、使用道具。忘我 I 至 IV 的差别是画面边缘白色光晕的亮度。

## 忘我系列粉饰 {#accessories}

安装 Curios 后，把饰品戴在粉饰槽即可生效。同款戴多件只生效一次。

![年 SVIP7](/images/annual_svip7.png)

年 SVIP7 增加 10 点最大生命，并使本模组生物造成的普通伤害减半。

![管理员之证](/images/admin_badge.png)

管理员之证增加 20% 攻击伤害，对本模组生物造成的伤害另外提高 20%。

![群主之证](/images/owner_badge.png)

群主之证使本模组生物放弃对你的锁定，主动打伤它们也不会引来锁定。蛇身接触、长啸和瞄准队友的光炮仍可能波及你。
