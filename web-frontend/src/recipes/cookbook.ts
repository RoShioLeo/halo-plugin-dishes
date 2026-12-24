import { shallowRef } from 'vue'
import { apiGet } from '@/api/http'
import type { Dish } from '@/api/kitchen'
import { resolveMediaUrl } from '@/utils/mediaUrl'

export type Block = { type: string; text?: string; nested?: boolean; rows?: string[][] }
export type RecipeBody = {
  source?: string
  sourceUrl?: string
  imageUrl?: string
  level?: number
  ingredients: Block[]
  quantity: Block[]
  steps: Block[]
  tips: Block[]
}

export const currentRecipe = shallowRef<Dish>()
export const difficulty = ['', '入门', '简单', '适中', '进阶', '挑战']

export function dishCategories(dish: Dish) {
  return [{ id: dish.categoryId, name: dish.categoryName || '其他菜品' }, ...(dish.additionalCategories ?? [])]
}

export function matchesDish(text: string, query: string) {
  const normalize = (s: string) => s.toLowerCase().replaceAll('番茄', '西红柿').replaceAll('炒鸡蛋', '炒蛋')
  const all = normalize(text)
  return normalize(query).split(/\s+/).every(word => all.includes(word))
}

function validBlock(line: Block) {
  if (!line || typeof line.type !== 'string') return false
  if (line.rows != null) return Array.isArray(line.rows) && line.rows.every(row =>
    Array.isArray(row) && row.every(cell => typeof cell === 'string'))
  return typeof line.text === 'string'
}

export async function readRecipe(dish: Dish): Promise<RecipeBody> {
  const data = JSON.parse(await apiGet<string>('/recipe?dishId=' + dish.id)) as RecipeBody
  if (![data.ingredients, data.quantity, data.steps, data.tips].every(lines =>
    Array.isArray(lines) && lines.every(validBlock)) || !data.steps.length) throw new Error('菜谱格式无效')
  if (typeof data.sourceUrl !== 'string' || !/^https:\/\/[^\s]+$/i.test(data.sourceUrl)) delete data.sourceUrl
  if (typeof data.imageUrl !== 'string' || !/^(?:\/upload\/|https:\/\/)/i.test(data.imageUrl)) delete data.imageUrl
  data.imageUrl = resolveMediaUrl(data.imageUrl || dish.imageUrl)
  return data
}
