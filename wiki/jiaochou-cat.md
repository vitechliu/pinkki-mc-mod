<script setup>
import recipe from '../versions/1.20.1/src/main/resources/data/pinkkicore/recipes/cat_lover.json'
const items = Object.fromEntries(Object.entries({guaba: '瓜巴', sorrow_tear: '愁神之泪', cat_lover: '爱猫之人'}).map(([id, name]) => ['pinkkicore:' + id, {name, image: '/images/' + id + '.png'}]))
</script>

# 愁神之泪与爱猫之人

## 愁神之泪 {#sorrow-tear}

![愁神之泪](/images/sorrow_tear.png)

击杀[浇愁猫](./bosses.md#jiaochou-cat)固定掉落 1 个，可用于制作[爱猫之人](#cat-lover)。

## 爱猫之人 {#cat-lover}

<CraftingRecipe :recipe="recipe" :items="items" />

装入 Curios 的粉饰槽后，移动速度提高 10%。佩戴期间击杀猫仍会累计虐猫值，但不会引来新的浇愁猫。已经在追你的猫会继续追击。
