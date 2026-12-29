<script setup lang="ts">
import { nextTick, ref } from 'vue'
import { renumber, type Block } from './model'

const props = defineProps<{ lines: Block[]; label: string; numbered?: boolean; hint: string }>()
const container = ref<HTMLElement>()
const actions = ref<number>()
const keys = new WeakMap<Block, number>()
let counter = 0
function keyOf(line: Block) {
  if (!keys.has(line)) keys.set(line, ++counter)
  return keys.get(line)!
}

function focusLine(index: number) {
  actions.value = undefined
  nextTick(() => container.value?.querySelector<HTMLElement>('[data-index="' + index + '"] textarea')?.focus())
}

function add(index: number, heading = false) {
  props.lines.splice(index, 0, { type: heading ? 'heading' : props.numbered ? '1' : 'bullet', text: '' })
  renumber(props.lines)
  focusLine(index)
}

function remove(index: number) {
  props.lines.splice(index, 1)
  renumber(props.lines)
  focusLine(Math.min(index, props.lines.length - 1))
}

function move(index: number, to: number) {
  const [line] = props.lines.splice(index, 1)
  props.lines.splice(to, 0, line!)
  renumber(props.lines)
  focusLine(to)
}

function enter(event: KeyboardEvent, index: number) {
  if (event.isComposing || event.shiftKey || props.lines[index]?.type === 'code') return
  const input = event.target as HTMLTextAreaElement
  if (input.selectionStart !== input.value.length) return
  event.preventDefault()
  add(index + 1)
}
</script>

<template>
  <section ref="container" class="recipe-section" :aria-label="label">
    <div v-for="(line, i) in lines" :key="keyOf(line)" class="recipe-item" :data-index="i">
      <div class="recipe-line" :class="{ nested: line.nested }">
        <span aria-hidden="true" class="marker">{{ /^\d+$/.test(line.type) ? line.type : line.type === 'heading' ? '#' : '·' }}</span>
        <div v-if="line.rows" class="table-wrap">
          <table>
            <tbody>
              <tr v-for="(row, r) in line.rows" :key="r">
                <td v-for="(_, c) in row" :key="c">
                  <textarea v-model="row[c]" rows="1" :aria-label="label + ' 表格 ' + (r + 1) + ' 行 ' + (c + 1) + ' 列'" />
                </td>
                <td v-if="line.rows.length > 1">
                  <button type="button" :aria-label="'移除表格第 ' + (r + 1) + ' 行'" @click="line.rows.splice(r, 1)">−</button>
                </td>
              </tr>
            </tbody>
          </table>
          <button type="button" @click="line.rows.push(line.rows[0]!.map(() => ''))">＋ 添加一行</button>
        </div>
        <textarea
          v-else v-model="line.text" rows="1" :placeholder="line.type === 'heading' ? '小标题' : hint"
          :aria-label="label + ' ' + (i + 1)" :class="{ heading: line.type === 'heading' }"
          @keydown.enter="enter($event, i)"
        />
        <button class="more" type="button" :aria-expanded="actions === i"
          :aria-label="label + ' ' + (i + 1) + ' 的操作'" @click="actions = actions === i ? undefined : i">•••</button>
      </div>
      <div v-if="actions === i" class="line-tools">
        <button type="button" :disabled="i === 0" @click="move(i, i - 1)">上移</button>
        <button type="button" :disabled="i === lines.length - 1" @click="move(i, i + 1)">下移</button>
        <button type="button" @click="add(i + 1)">下方插入</button>
        <button v-if="!line.rows" type="button" @click="line.nested = !line.nested">{{ line.nested ? '取消缩进' : '缩进' }}</button>
        <button type="button" class="remove" @click="remove(i)">删除</button>
      </div>
    </div>
    <div class="add-row">
      <button type="button" @click="add(lines.length)">＋ 添加{{ label }}</button>
      <button v-if="numbered" type="button" @click="add(lines.length, true)">＋ 小标题</button>
    </div>
  </section>
</template>

<style scoped>
.recipe-section { min-width: 0; }
.recipe-item { border-bottom: 1px solid var(--ls-faint); }
.recipe-line { display: grid; align-items: start; grid-template-columns: 24px minmax(0, 1fr) 36px; gap: 4px; padding: 4px 0; }
.nested { margin-left: 16px; }
.marker { line-height: 36px; font-size: 13px; text-align: center; color: var(--ls-brand-accent); font-variant-numeric: tabular-nums; }
.recipe-section textarea {
  display: block; min-width: 0; box-sizing: border-box; width: 100%; min-height: 36px;
  margin: 0; padding: 6px 8px; field-sizing: content; resize: vertical; color: inherit;
  background: transparent; font: inherit; line-height: 22px; border: 1px solid transparent;
  border-radius: var(--ls-radius-control); overflow-wrap: anywhere;
}
@supports (field-sizing: content) { .recipe-section textarea { resize: none; } }
@supports not (field-sizing: content) { .recipe-section textarea { min-height: 72px; } }
.recipe-section textarea:hover, .recipe-section textarea:placeholder-shown { background: var(--ls-surface); }
.recipe-section textarea:focus { border-color: var(--ls-focus-ring); outline: none; background: var(--ls-paper); }
.recipe-section .heading { font-weight: 600; }
.recipe-section button { padding: 0 8px; min-height: 36px; color: var(--ls-muted); border: 0; background: transparent; border-radius: var(--ls-radius-control); cursor: pointer; font: inherit; }
.recipe-section button:focus-visible { outline: 2px solid var(--ls-focus-ring); }
.recipe-section button:disabled { opacity: .4; cursor: default; }
.recipe-section button:not(:disabled):hover, .recipe-section button[aria-expanded=true] { background: var(--ls-surface); color: var(--ls-brand-accent); }
.recipe-section .more { padding: 0; font-size: 12px; letter-spacing: 1px; }
.add-row, .line-tools { display: flex; flex-wrap: wrap; gap: 4px; }
.add-row { margin-top: 8px; }
.add-row button:first-child { color: var(--ls-brand-accent); }
.line-tools { justify-content: flex-end; padding-bottom: 4px; }
.line-tools .remove { color: var(--ls-error); }
.table-wrap { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; }
td { min-width: 100px; border: 1px solid var(--ls-faint); }
td:has(button) { min-width: 44px; text-align: center; }
@media (max-width: 760px) {
  .recipe-line { grid-template-columns: 20px minmax(0, 1fr) 44px; }
  .recipe-section button, .recipe-section textarea { min-width: 44px; min-height: 44px; }
  .recipe-section textarea { padding-block: 10px; }
  .marker { line-height: 44px; }
}
</style>
