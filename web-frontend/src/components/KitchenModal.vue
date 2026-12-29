<script setup lang="ts">
import KitchenIcon from '@/components/KitchenIcon.vue'
import { nextTick, onUnmounted, ref, watch } from 'vue'
const props = defineProps<{ modelValue: boolean; title: string; busy?: boolean; recipe?: boolean }>()
const emit = defineEmits<{ cancel: [] }>()
const panel = ref<HTMLElement | null>(null)
let returnFocus: HTMLElement | null = null
let previousInert: boolean | undefined
function restore() {
  const app = document.getElementById('app')
  if (app && previousInert !== undefined) app.inert = previousInert
  previousInert = undefined
}
watch(() => props.modelValue, async (open) => {
  if (open) {
    returnFocus = document.activeElement instanceof HTMLElement ? document.activeElement : null
    const app = document.getElementById('app')
    if (app) { previousInert = app.inert; app.inert = true }
    await nextTick()
    panel.value?.querySelector<HTMLElement>('[data-autofocus]')?.focus()
  } else {
    restore()
    const target = returnFocus
    await nextTick()
    if (target?.isConnected) target.focus({ preventScroll: true })
  }
}, { flush: 'post' })
function keydown(event: KeyboardEvent) {
  if (event.key === 'Escape') { event.preventDefault(); if (!props.busy) emit('cancel'); return }
  if (event.key !== 'Tab' || !panel.value) return
  const controls = [...panel.value.querySelectorAll<HTMLElement>('button, input, textarea, select, a[href], summary, [tabindex]:not([tabindex="-1"])')].filter((item) => !item.matches(':disabled') && item.getClientRects().length)
  const first = controls[0], last = controls[controls.length - 1]
  if (!first || !last) { event.preventDefault(); panel.value.focus(); return }
  if (event.shiftKey && (document.activeElement === first || !panel.value.contains(document.activeElement))) { event.preventDefault(); last.focus() }
  if (!event.shiftKey && (document.activeElement === last || !panel.value.contains(document.activeElement))) { event.preventDefault(); first.focus() }
}
onUnmounted(restore)
</script>
<template>
  <Teleport to="body">
    <div v-if="modelValue" class="k-modal-root">
      <button class="k-modal-backdrop" type="button" tabindex="-1" aria-label="关闭弹窗" :disabled="busy" @click="emit('cancel')" />
      <section ref="panel" class="k-modal-panel" :class="{ 'k-recipe-panel': recipe }" role="dialog" aria-modal="true" :aria-label="title" tabindex="-1" @keydown="keydown">
        <header><h3>{{ title }}</h3><button type="button" class="k-icon-button" :data-autofocus="recipe ? '' : undefined" :disabled="busy" aria-label="关闭" @click="emit('cancel')"><KitchenIcon name="close-line" /></button></header>
        <div class="k-modal-body"><slot /></div>
        <footer v-if="$slots.actions"><slot name="actions" /></footer>
      </section>
    </div>
  </Teleport>
</template>

<style>
.k-modal-panel.k-recipe-panel { display: flex; flex-direction: column; width: min(100%, 620px); overflow: hidden; padding: 0; }
.k-recipe-panel > header { padding: 12px 24px; border-bottom: 1px solid var(--ls-line); }
.k-recipe-panel > .k-modal-body { overflow-y: auto; overscroll-behavior: contain; padding: 16px 24px 28px; }
.k-recipe-panel > header h3 { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.k-recipe-panel > header, .k-recipe-panel > footer { flex: none; }
.k-recipe-panel > footer { padding: 8px 24px; border-top: 1px solid var(--ls-faint); }
.k-recipe-panel:has(.recipe-editor) { height: min(80dvh, 640px); }
.k-recipe-panel > .k-modal-body:has(.recipe-editor) { flex: 1; padding-block: 0 16px; }
@media (max-width: 640px) {
  .k-recipe-panel > header, .k-recipe-panel > .k-modal-body, .k-recipe-panel > footer { padding-inline: 16px; }
}
</style>
