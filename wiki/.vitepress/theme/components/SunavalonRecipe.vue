<script setup lang="ts">
import { withBase } from 'vitepress'
const props = defineProps<{
  recipe: {cardinal:{item:string}, diagonal:{item:string}, result:{item:string,count?:number}},
  items: Record<string,{name:string,image:string}>
}>()
function input(index:number) {
  const x = index%5-2, z = Math.floor(index/5)-2
  if (!x && !z) return props.items['pinkkicore:sunvine_shrine']
  if (Math.abs(x)+Math.abs(z)!==2) return null
  return props.items[(x && z ? props.recipe.diagonal : props.recipe.cardinal).item]
}
</script>
<template>
  <figure aria-label="圣天树仪式俯视图">
    <div class="ritual-grid">
      <div v-for="i in 25" :key="i">
        <img v-if="input(i-1)" :src="withBase(input(i-1)!.image)" :alt="input(i-1)!.name" :title="input(i-1)!.name"/>
      </div>
    </div>
    <span>→</span>
    <img :src="withBase(items[recipe.result.item].image)" :alt="items[recipe.result.item].name"/>
    <figcaption>{{ items[recipe.result.item].name }} × {{ recipe.result.count ?? 1 }}</figcaption>
  </figure>
</template>
<style scoped>
figure {display:flex;align-items:center;gap:12px;flex-wrap:wrap}
.ritual-grid {display:grid;grid-template-columns:repeat(5,32px);gap:2px}
.ritual-grid div {height:32px;background:var(--vp-c-bg-soft)}
img {width:32px;height:32px;image-rendering:pixelated}
</style>
