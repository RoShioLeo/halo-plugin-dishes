<script setup lang="ts">
import type { Block } from './cookbook'
defineProps<{ blocks: Block[] }>()
</script>
<template>
  <div class="recipe-blocks">
    <template v-for="(line, i) in blocks" :key="i">
      <div v-if="line.rows" class="recipe-table">
        <table><tbody><tr v-for="(row, ri) in line.rows" :key="ri">
          <component :is="ri ? 'td' : 'th'" v-for="(cell, ci) in row" :key="ci">{{ cell }}</component>
        </tr></tbody></table>
      </div>
      <h5 v-else-if="line.type === 'heading'">{{ line.text }}</h5>
      <pre v-else-if="line.type === 'code'">{{ line.text }}</pre>
      <div v-else-if="line.type === 'bullet' && line.text?.match(/^[^=]{1,12} = .+/)" class="measure">
        <span>{{ line.text.split(' = ')[0] }}</span><span>{{ line.text.split(' = ').slice(1).join(' = ').replaceAll(' * ', ' × ') }}</span>
      </div>
      <p v-else :class="{ sub: line.nested, step: /^\d+$/.test(line.type), bullet: line.type === 'bullet' }">
        <b v-if="/^\d+$/.test(line.type)">{{ line.type }}</b>{{ line.text }}
      </p>
    </template>
  </div>
</template>
<style scoped>
.recipe-blocks { display: grid; grid-template-columns: minmax(0, 1fr); gap: 8px; overflow-wrap: anywhere; line-height: 1.8; }
.recipe-blocks p, h5, pre { margin: 0; }
h5 { font-size: 14px; font-weight: 600; padding-top: 8px; }
pre { white-space: pre-wrap; }
.bullet, .step { position: relative; padding-left: 16px; }
.bullet::before { content: ""; width: 4px; height: 4px; border-radius: 50%; background: var(--ls-accent); position: absolute; top: .75em; left: 2px; }
.step { padding-left: 32px; }
.measure { display: grid; grid-template-columns: 24% 1fr; gap: 12px; border-bottom: 1px solid var(--ls-line); padding-bottom: 6px; }
.measure span:first-child { color: var(--ls-muted); }
.step b { position: absolute; left: 0; color: var(--ls-accent); font-variant-numeric: tabular-nums; font-weight: 600; }
.sub, .step + .bullet { margin-left: 24px; color: var(--ls-muted); }
.recipe-table { overflow-x: auto; }
table { border-collapse: collapse; width: 100%; }
td, th { padding: 8px; border-bottom: 1px solid var(--ls-line); min-width: 6em; }
th { background: var(--ls-soft); }
</style>
