<script setup lang="ts">
import type { Dish } from '@/api/kitchen'
import KitchenIcon from '@/components/KitchenIcon.vue'
import { currentRecipe } from './cookbook'

defineProps<{ name: string; dish?: Dish }>()
</script>

<template>
  <button v-if="dish?.hasRecipe" type="button" class="recipe-link" :aria-label="'查看' + name + '的做法'" aria-haspopup="dialog" @click="currentRecipe = dish">
    <span>{{ name }}</span><KitchenIcon name="book-open" :size="16" />
  </button>
  <template v-else>{{ name }}</template>
</template>

<style scoped>
.recipe-link { display: inline-flex; align-items: center; gap: 8px; text-align: left; color: inherit; max-width: 100%; padding: 0; border: none; background: none; font: inherit; vertical-align: top; position: relative; }
.recipe-link::after { content: ""; position: absolute; inset: -10px 0; }
.recipe-link svg { flex-shrink: 0; color: var(--ls-accent); }
.recipe-link:hover { color: var(--ls-link); }
</style>
