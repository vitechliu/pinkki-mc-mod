<script setup lang="ts">
import { withBase } from 'vitepress'

type Stack = { item: string; count?: number; chance?: number }
type Step = { type: string; ingredients: Stack[] }
type Recipe = {
  type: string; ingredients?: Stack[]; ingredient?: Stack; results?: Stack[]; result?: Stack
  template?: Stack; base?: Stack; addition?: Stack; heatRequirement?: string; loops?: number; sequence?: Step[]
}
const props = defineProps<{ recipe: Recipe; items: Record<string, { name: string; image: string }> }>()
const r = props.recipe
const names = {
  'create:crushing': '粉碎轮', 'create:pressing': '辊压机', 'create:splashing': '鼓风机洗涤',
  'create:mixing': '工作盆搅拌', 'create:sequenced_assembly': '序列装配', 'minecraft:smithing_transform': '锻造台'
}
const title = names[r.type as keyof typeof names]
const inputs = r.ingredients ?? (r.ingredient ? [r.ingredient] : [r.template!, r.base!, r.addition!])
const outputs = r.results ?? [r.result!]
const steps = r.sequence?.map(step => step.type === 'create:pressing' ? null : step.ingredients[1]) ?? []
if (!title || [...inputs, ...outputs, ...steps].some(s => s && !props.items[s.item])) throw Error('缺少加工设备或材料图标')
</script>

<template>
  <figure>
    <strong>{{ title }}<template v-if="r.heatRequirement === 'superheated'"> · 超级加热</template></strong>
    <ol v-if="r.sequence">
      <li v-for="(step, i) in steps" :key="i">
        <template v-if="step"><img :src="withBase(items[step.item].image)" :alt="items[step.item].name" />安装{{ items[step.item].name }}</template>
        <template v-else>辊压机冲压</template>
      </li>
    </ol>
    <div class="flow">
      <template v-for="(group, side) in [inputs, outputs]" :key="side">
        <strong v-if="side">{{ r.loops ? '× ' + r.loops + ' 轮' : '' }} →</strong>
        <div class="group">
          <span v-for="(s, i) in group" :key="i">
            <img :src="withBase(items[s.item].image)" :alt="items[s.item].name" :title="items[s.item].name" />
            <b>{{ s.count ?? 1 }}</b>
            <small v-if="s.chance">{{ s.chance * 100 }}%</small>
          </span>
        </div>
      </template>
    </div>
    <figcaption>{{ inputs.map(s => items[s.item].name).join(' + ') }} → {{ outputs.map(s => (s.chance ? s.chance*100+'% ' : '') + items[s.item].name + ' × ' + (s.count ?? 1)).join(' + ') }}</figcaption>
  </figure>
</template>

<style scoped>
figure { margin: 1.5em 0; max-width: 500px; }
.flow, .group { display: flex; flex-wrap: wrap; align-items: center; justify-content: center; gap: 4px; }
.flow { margin: 10px 0; gap: 14px; background: var(--vp-c-bg-soft); border: 1px solid var(--vp-c-divider); border-radius: 8px; padding: 22px 8px; }
.group { max-width: 164px; }
span { display: grid; position: relative; place-items: center; background: #8b8b8b; border: 2px solid; border-color: #373737 #fff #fff #373737; }
img { width: 36px; image-rendering: pixelated; display: inline-block; vertical-align: middle; }
li img { width: 24px; margin-right: 6px; }
b { position: absolute; right: 1px; bottom: 0; color: #fff; text-shadow: 1px 1px 2px black; line-height: 1; }
small { color: white; background: #3a302f; text-align: center; width: 100%; font-size: 11px; line-height: 1.5; }
span:has(small) b { bottom: 17px; }
figcaption { color: var(--vp-c-text-2); font-size: 14px; text-align: center; }
</style>
