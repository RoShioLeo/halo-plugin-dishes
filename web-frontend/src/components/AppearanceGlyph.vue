<script setup lang="ts">
import KitchenIcon from './KitchenIcon.vue'
defineProps<{ mode: 'light' | 'dark' | 'system' }>()
</script>
<template>
  <KitchenIcon :name="mode === 'system' ? 'system' : mode === 'light' ? 'sun' : 'moon'" :size="18" />
</template>
