<script setup lang="ts">
import { ref, shallowRef, watch } from 'vue'
import { useRoute } from 'vue-router'
import KitchenModal from '@/components/KitchenModal.vue'
import RecipeBlocks from './RecipeBlocks.vue'
import { currentRecipe as entry, readRecipe, difficulty, type RecipeBody } from './cookbook'

const body = shallowRef<RecipeBody>()
const failed = ref(false)
const attempt = ref(0)
const route = useRoute()
watch(() => route.path, () => { entry.value = undefined })
watch([entry, attempt], async ([item], _, onCleanup) => {
  body.value = undefined
  failed.value = false
  if (!item) return
  let cancelled = false
  onCleanup(() => { cancelled = true })
  try {
    const recipe = await readRecipe(item)
    if (!cancelled) body.value = recipe
  } catch {
    if (!cancelled) failed.value = true
  }
})
</script>

<template>
  <KitchenModal :model-value="!!entry" :title="entry?.name ?? ''" recipe @cancel="entry = undefined">
    <div v-if="entry" class="recipe-meta">
      <span>{{ entry.categoryName }}<template v-if="body?.level && difficulty[body.level]"> · {{ difficulty[body.level] }}</template></span>
      <a v-if="body?.sourceUrl" :href="body.sourceUrl" target="_blank" rel="noopener noreferrer">{{ body.source }} 原文</a>
    </div>
    <img v-if="entry && body?.imageUrl" class="recipe-cover" :src="body.imageUrl" :alt="entry.name" @error="($event.target as HTMLImageElement).hidden = true" />
    <div v-if="failed" role="alert">菜谱加载失败 <button type="button" class="k-text-link" @click="attempt++">重试</button></div>
    <div v-else-if="!body" role="status">正在加载菜谱…</div>
    <template v-else>
      <section v-if="body.quantity.length"><h4>用量</h4><RecipeBlocks :blocks="body.quantity" /></section>
      <details v-if="body.quantity.length"><summary>原料与工具</summary><RecipeBlocks :blocks="body.ingredients" /></details>
      <section v-else><h4>原料与工具</h4><RecipeBlocks :blocks="body.ingredients" /></section>
      <section><h4>做法</h4><RecipeBlocks :blocks="body.steps" /></section>
      <details v-if="body.tips.length"><summary>小贴士</summary><RecipeBlocks :blocks="body.tips" /></details>
    </template>
  </KitchenModal>
</template>
<style scoped>
.recipe-meta { display: flex; justify-content: space-between; gap: 8px; color: var(--ls-muted); font-size: 13px; }
.recipe-meta a { color: var(--ls-link); }
.recipe-cover { width: 100%; height: clamp(160px, 26dvh, 260px); object-fit: contain; }
h4 { margin: 0 0 12px; font-size: 16px; font-weight: 600; }
details { border-block: 1px solid var(--ls-line); }
summary { cursor: pointer; line-height: 44px; font-weight: 500; }
details[open] { padding-bottom: 16px; }
</style>
