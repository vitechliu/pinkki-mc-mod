<script setup>
import recipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/counter_bracelet.json'
const items = Object.fromEntries(Object.entries({pink_ingot: '粉红锭', chuan_zi: '串子', counter_bracelet: '反串手镯'}).map(([id, name]) => ['pinkkicore:' + id, {name, image: '/images/' + id + '.png'}]))
</script>

# 牢寒与反串手镯

## 牢寒 {#yue-tian-han}

牢寒是下界少见的红色小僵尸，也可用[牢寒刷怪蛋](./tools.md#mob-spawn-eggs)召唤。它会追赶玩家。身体相碰就会受伤，同一只牢寒对你每秒最多命中一次。

每次命中有 20% 概率从你的背包偷走 1 件物品，快捷栏里的物品不会被偷。每只牢寒最多偷成一次，击杀它可取回失物。

每次命中还有 20% 概率把你主手的 1 件物品打落在地，可以捡回。偷窃和缴械可以同时发生，已经偷过东西的牢寒仍会缴械。

## 串子 {#chuan-zi}

![串子](/images/chuan_zi.png)

牢寒死亡时掉落 1–3 个串子，可用于合成[反串手镯](#counter-bracelet)。

## 反串手镯 {#counter-bracelet}

<CraftingRecipe :recipe="recipe" :items="items" />

安装 Curios 后，玩家默认获得 1 格手镯槽。把反串手镯戴在手镯槽或粉饰槽，就能防住牢寒的偷窃和缴械。接触牢寒时仍会受伤。
