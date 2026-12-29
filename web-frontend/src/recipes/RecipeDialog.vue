<script setup lang="ts">
import { nextTick, ref, shallowRef, watch } from 'vue'
import { useRoute } from 'vue-router'
import KitchenModal from '@/components/KitchenModal.vue'
import RecipeBlocks from './RecipeBlocks.vue'
import { kitchenViewer } from '@/api/kitchen'
import { requestRecipe } from '@/api/http'
import RecipeEditor from './editor/RecipeEditor.vue'
import { currentRecipe as entry, displayRecipe, readRecipe, difficulty, type RecipeBody } from './cookbook'

const body = shallowRef<RecipeBody>()
const failed = ref(false)
const attempt = ref(0)
const editing = ref(false)
const editor = ref<InstanceType<typeof RecipeEditor>>()
const editButton = ref<HTMLButtonElement>()
const route = useRoute()
function close() {
  if (editor.value && !editor.value.canClose()) return
  entry.value = undefined
}
function cancelEdit() {
  if (!editor.value?.canClose()) return
  if (!body.value) entry.value = undefined
  editing.value = false
  nextTick(() => editButton.value?.focus({ preventScroll: true }))
}
function onSaved(recipe: RecipeBody) {
  if (!entry.value) return
  entry.value.hasRecipe = true
  body.value = displayRecipe(recipe, entry.value)
  failed.value = false
  editing.value = false
  nextTick(() => editButton.value?.focus({ preventScroll: true }))
}
watch(() => route.path, () => { entry.value = undefined })
watch([entry, attempt], async ([item], _, onCleanup) => {
  body.value = undefined
  failed.value = false
  editing.value = !!item && !item.hasRecipe && !!kitchenViewer.value?.canManage
  if (!item || editing.value) return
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
  <KitchenModal :model-value="!!entry" :title="editing ? '编辑菜谱 · ' + entry?.name : entry?.name ?? ''"
    :busy="editor?.saving" recipe @cancel="close">
    <RecipeEditor v-if="editing && entry" :key="entry.id" ref="editor" :id="entry.id" :request="requestRecipe" @saved="onSaved" />
    <template v-else>
    <div v-if="entry" class="recipe-meta">
      <span>{{ entry.categoryName }}<template v-if="body?.level && difficulty[body.level]"> · {{ difficulty[body.level] }}</template></span>
      <a v-if="body?.sourceUrl" :href="body.sourceUrl" target="_blank" rel="noopener noreferrer">{{ body.source }} 原文</a>
      <span v-else-if="body?.source">{{ body.source }}</span>
      <button v-if="kitchenViewer?.canManage && (body || failed)" ref="editButton" type="button" class="k-text-link" @click="editing = true">编辑菜谱</button>
    </div>
    <img v-if="entry && body?.imageUrl" class="recipe-cover" :src="body.imageUrl" :alt="entry.name" @error="($event.target as HTMLImageElement).hidden = true" />
    <div v-if="failed" role="alert">菜谱加载失败 <button type="button" class="k-text-link" @click="attempt++">重试</button></div>
    <div v-else-if="!body" role="status">正在加载菜谱…</div>
    <template v-else>
      <section v-if="body.quantity.length"><h4>用量</h4><RecipeBlocks :blocks="body.quantity" /></section>
      <details v-if="body.quantity.length && body.ingredients.length"><summary>原料与工具</summary><RecipeBlocks :blocks="body.ingredients" /></details>
      <section v-else-if="body.ingredients.length"><h4>原料与工具</h4><RecipeBlocks :blocks="body.ingredients" /></section>
      <section><h4>做法</h4><RecipeBlocks :blocks="body.steps" /></section>
      <details v-if="body.tips.length"><summary>小贴士</summary><RecipeBlocks :blocks="body.tips" /></details>
    </template>
    </template>
    <template v-if="editing" #actions>
      <button type="button" class="k-button k-button--secondary" :disabled="editor?.saving" @click="cancelEdit">取消</button>
      <button type="button" class="k-button k-button--primary" :disabled="!editor?.canSave" @click="editor?.save()">{{ editor?.saving ? '保存中…' : '保存菜谱' }}</button>
    </template>
  </KitchenModal>
</template>
<style scoped>
.recipe-meta { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; color: var(--ls-muted); font-size: 13px; overflow-wrap: anywhere; }
.recipe-meta a { color: var(--ls-link); }
.recipe-meta > :last-child:not(:first-child) { margin-left: auto; }
.recipe-cover { width: 100%; height: clamp(160px, 26dvh, 260px); object-fit: contain; }
h4 { margin: 0 0 12px; font-size: 16px; font-weight: 600; }
details { border-block: 1px solid var(--ls-line); }
summary { cursor: pointer; line-height: 44px; font-weight: 500; }
details[open] { padding-bottom: 16px; }
</style>
