<script setup lang="ts">
import { kitchenViewer, type Dish } from '@/api/kitchen'
import KitchenIcon from '@/components/KitchenIcon.vue'
import { currentRecipe } from './cookbook'

defineProps<{ name: string; dish?: Dish }>()
</script>

<template>
  <button v-if="dish && (dish.hasRecipe || (dish.isAvailable && kitchenViewer?.canManage))" type="button" class="recipe-link"
    :aria-label="dish.hasRecipe ? '查看' + name + '的做法' : '为' + name + '添加菜谱'" aria-haspopup="dialog" @click="currentRecipe = dish">
    <span>{{ name }}</span><KitchenIcon v-if="dish.hasRecipe" name="book-open" :size="16" /><small v-else>添加菜谱</small>
  </button>
  <template v-else>{{ name }}</template>
</template>

<style scoped>
.recipe-link { display: inline-flex; align-items: center; gap: 8px; text-align: left; color: inherit; max-width: 100%; padding: 0; border: none; background: none; font: inherit; vertical-align: top; position: relative; }
.recipe-link::after { content: ""; position: absolute; inset: -10px 0; }
.recipe-link svg { flex-shrink: 0; color: var(--ls-accent); }
.recipe-link small { flex-shrink: 0; color: var(--ls-link); font-size: 12px; font-weight: 400; }
.recipe-link:hover { color: var(--ls-link); }
</style>
