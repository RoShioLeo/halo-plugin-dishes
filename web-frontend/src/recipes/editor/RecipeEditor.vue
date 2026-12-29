<script setup lang="ts">
import { computed, nextTick, onMounted, ref } from 'vue'
import RecipeSection from './RecipeSection.vue'
import { difficulty, emptyRecipe, hasContent, prepareRecipe, type RecipeBody, type RecipeRequest } from './model'

const props = defineProps<{ id: number; request: RecipeRequest }>()
const emit = defineEmits<{ saved: [body: RecipeBody] }>()
const tabs = ['做法', '食材', '小贴士', '资料']
const active = ref(0)
const body = ref<RecipeBody>()
const loading = ref(false)
const saving = ref(false)
const error = ref('')
const message = ref<HTMLElement>()
let version = ''
let initial = ''
const dirty = computed(() => !!body.value && initial !== JSON.stringify(body.value))
const canSave = computed(() => dirty.value && !saving.value)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const current = await props.request(props.id)
    if (!current.version) throw new Error('未能获取菜谱版本')
    version = current.version
    body.value = current.recipe ?? emptyRecipe()
    initial = JSON.stringify(body.value)
  } catch (e) {
    error.value = e instanceof Error ? e.message : '菜谱加载失败'
  } finally {
    loading.value = false
  }
}

function warn(text: string) {
  error.value = text
  nextTick(() => message.value?.scrollIntoView?.({ block: 'nearest' }))
}

async function save() {
  if (!body.value || !canSave.value) return
  const recipe = prepareRecipe(body.value)
  if (!recipe.steps.some(step => step.type !== 'heading' && hasContent(step))) {
    active.value = 0
    return warn('请至少填写一个做法步骤')
  }
  if (JSON.stringify(recipe).length > 65536) return warn('菜谱超过 65536 字符，请精简后保存')
  saving.value = true
  error.value = ''
  try {
    const result = await props.request(props.id, { version, recipe })
    if (!result.recipe) throw new Error('保存结果异常，请重新核对菜谱')
    initial = JSON.stringify(body.value)
    emit('saved', result.recipe)
  } catch (e) {
    const text = e instanceof Error ? e.message : '保存失败，请重试'
    if (/详情图|原文|难度/.test(text)) active.value = 3
    warn(text)
  } finally {
    saving.value = false
  }
}

function canClose() {
  return !saving.value && (!dirty.value || window.confirm('放弃未保存的菜谱修改？'))
}

onMounted(load)
defineExpose({ canClose, save, saving, canSave })
</script>

<template>
  <div class="recipe-editor">
    <p v-if="loading" role="status">正在读取菜谱…</p>
    <p v-if="error" ref="message" role="alert">
      {{ error }}
      <button v-if="!body" type="button" @click="load">重试</button>
    </p>
    <fieldset v-if="body" :disabled="saving">
      <div role="group" aria-label="编辑内容" class="recipe-tabs">
        <button v-for="(name, index) in tabs" :key="name" type="button"
          :aria-pressed="active === index" @click="active = index">{{ name }}</button>
      </div>
      <RecipeSection v-if="active === 0" key="steps" :lines="body.steps" label="步骤" hint="写下这一步的做法" numbered />
      <template v-else-if="active === 1">
        <h4>用量</h4>
        <RecipeSection key="quantity" :lines="body.quantity" label="用量" hint="番茄 2 个" />
        <h4>原料与工具</h4>
        <RecipeSection key="ingredients" :lines="body.ingredients" label="原料或工具" hint="番茄" />
      </template>
      <RecipeSection v-else-if="active === 2" key="tips" :lines="body.tips" label="小贴士" hint="写下烹饪要点" />
      <div v-else class="recipe-info">
        <label>难度
          <select v-model="body.level">
            <option :value="undefined">未设置</option>
            <option v-for="(name, i) in difficulty.slice(1)" :key="name" :value="i + 1">{{ name }}</option>
          </select>
        </label>
        <label>详情图
          <input v-model="body.imageUrl" type="text" placeholder="默认使用菜品图片" />
        </label>
        <label>来源
          <input v-model="body.source" type="text" placeholder="作者或网站" />
        </label>
        <label>原文链接
          <input v-model="body.sourceUrl" type="url" placeholder="https://" />
        </label>
      </div>
    </fieldset>
  </div>
</template>

<style scoped>
.recipe-editor { color: var(--ls-ink); font: 400 14px/1.6 var(--ls-font-sans); min-width: 0; }
fieldset { padding: 0; margin: 0; min-width: 0; border: 0; }
.recipe-tabs { position: sticky; top: 0; z-index: 1; background: var(--ls-paper); display: grid; grid-template-columns: repeat(4, 1fr); border-bottom: 1px solid var(--ls-faint); margin-bottom: 8px; }
.recipe-tabs button, [role=alert] button { font: inherit; min-height: 44px; padding: 0; cursor: pointer; background: transparent; color: var(--ls-muted); border: 0; border-bottom: 2px solid transparent; }
.recipe-tabs button[aria-pressed=true] { font-weight: 600; color: var(--ls-ink); border-bottom-color: var(--ls-brand-accent); }
.recipe-tabs button:hover { color: var(--ls-brand-accent); }
h4 { margin: 16px 0 4px; font-size: 14px; font-weight: 600; }
.recipe-info { display: grid; grid-template-columns: minmax(0, 1fr); padding-block: 8px; gap: 16px; }
.recipe-info label { display: grid; grid-template-columns: minmax(0, 1fr); gap: 8px; margin: 0; }
.recipe-info input, .recipe-info select {
  box-sizing: border-box; padding: 0 8px; font: inherit; height: var(--ls-control-height);
  background: var(--ls-paper); border: 1px solid var(--ls-control-border);
  color: var(--ls-ink); border-radius: var(--ls-radius-control);
}
.recipe-editor :focus-visible { outline: 2px solid var(--ls-focus-ring); outline-offset: 1px; }
[role=alert] { color: var(--ls-error); margin: 0 0 8px; overflow-wrap: anywhere; }
[role=alert] button { color: var(--ls-link); padding-inline: 8px; }
</style>
