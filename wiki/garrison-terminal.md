<script setup>
import recipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/garrison_terminal.json'
const items = {
  'minecraft:redstone_torch': { name: '红石火把', image: '/images/redstone_torch.png' },
  'pinkkicore:pink_ingot': { name: '粉红锭', image: '/images/pink_ingot.png' },
  'pinkkicore:guaba': { name: '瓜巴', image: '/images/guaba.png' },
  'pinkkicore:garrison_terminal': { name: '卫戍终端', image: '/images/garrison_terminal.png' }
}
</script>

# 卫戍终端与盟约

## 卫戍终端 {#garrison-terminal}

<CraftingRecipe :recipe="recipe" :items="items" />

把卫戍终端戴入粉饰栏即可获得其中的盟约加成，同时最多佩戴一台。取下后层数随终端保留，加成停止。

手持盟约右键，将手中整组存入已佩戴的终端。未佩戴时，优先存入快捷栏、再到主背包里的第一台，最后检查副手。每种盟约最多 999 层，超出的道具也会消耗。

手持终端右键可查看这台的八种盟约层数。在游戏的按键设置中绑定“打开卫戍终端”，即可用快捷键查看已佩戴的终端；未佩戴时按上述顺序查看随身的第一台。

### 每层的效果

| 盟约 | 每层增加的效果 |
| --- | --- |
| 精准 | 弓、弩及投掷物造成的远程伤害增加 0.1%。 |
| 迅捷 | 移动速度增加 0.1%。 |
| 奥术 | 可以存入层数，当前没有伤害加成。 |
| 灵巧 | 攻击速度增加 0.1%。 |
| 远见 | 亲自击杀生物时，额外掉落 1 个粉红锭的概率增加 0.1 个百分点。宠物补刀不触发。 |
| 奇迹 | 自己造成的伤害翻倍的概率增加 0.1 个百分点。 |
| 坚守 | 护甲增加 1/30 点，总护甲受整合包的护甲上限约束。 |
| 聚合 | 每 10 秒的生命回复量增加 0.1 点。 |
