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

export type RecipeDocument = { version: string; recipe: RecipeBody | null }
export type RecipeRequest = (id: number, changes?: RecipeDocument) => Promise<RecipeDocument>
export const difficulty = ['', '入门', '简单', '适中', '进阶', '挑战']

export function emptyRecipe(): RecipeBody {
  return { ingredients: [], quantity: [], steps: [{ type: '1', text: '' }], tips: [] }
}

export function hasContent(line: Block) {
  return line.rows ? line.rows.some(row => row.some(cell => cell.trim())) : !!line.text?.trim()
}

// Only renumber after structural edits. Imported sections can restart at one.
export function renumber(lines: Block[]) {
  let number = 0
  for (const line of lines) {
    if (line.type === 'heading') number = 0
    if (/^\d+$/.test(line.type)) line.type = String(++number)
  }
}

export function prepareRecipe(body: RecipeBody) {
  const copy = { ...body }
  for (const key of ['ingredients', 'quantity', 'steps', 'tips'] as const) {
    copy[key] = body[key].filter(line => line.rows || hasContent(line))
    if (copy[key].length !== body[key].length) {
      copy[key] = copy[key].map(line => ({ ...line }))
      renumber(copy[key])
    }
  }
  for (const key of ['source', 'sourceUrl', 'imageUrl'] as const) {
    if (typeof copy[key] === 'string') copy[key] = copy[key].trim()
  }
  return copy
}
