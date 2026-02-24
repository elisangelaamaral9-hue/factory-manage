<script setup lang="ts">
import { reactive, ref, computed, nextTick } from 'vue'
import { apiGet } from './api'

type Material = { id?: number; code: string; name: string; qtyValue: number; qtyUnit: string }
type RecipeLine = { materialId: number | null; qty: number }
type Product = { id?: number; code: string; name: string; price: number; recipe: RecipeLine[] }

const loading = ref(false)
const error = ref<string | null>(null)

const materials = reactive<Material[]>([
  { id: 1, code: 'M-001', name: 'Aço', qtyValue: 120, qtyUnit: 'un' },
  { id: 2, code: 'M-002', name: 'Plástico', qtyValue: 300, qtyUnit: 'un' },
  { id: 3, code: 'M-003', name: 'Parafuso', qtyValue: 1000, qtyUnit: 'un' }
])

const products = reactive<Product[]>([
  { id: 1, code: 'P-001', name: 'Máquina A', price: 400, recipe: [{ materialId: 1, qty: 20 }, { materialId: 3, qty: 40 }] },
  { id: 2, code: 'P-002', name: 'Produto B', price: 120, recipe: [{ materialId: 2, qty: 10 }, { materialId: 3, qty: 6 }] },
  { id: 3, code: 'P-003', name: 'Kit C', price: 220, recipe: [{ materialId: 1, qty: 5 }, { materialId: 2, qty: 12 }] }
])

// try fetch from API, fallback to local sample data above
async function loadFromApi() {
  loading.value = true
  error.value = null
  try {
    const m = await apiGet<Material[]>('/materials')
    const p = await apiGet<Product[]>('/products')
    if (m) {
      materials.splice(0)
      m.forEach((x, idx) => materials.push({ ...x, id: x.id ?? Date.now() + idx }))
    }
    if (p) {
      products.splice(0)
      // Expect API to return products with recipe as array or object; normalize to array of {materialId, qty}
      p.forEach(x => {
        const recipeArr: RecipeLine[] = []
        if (Array.isArray((x as any).recipe)) {
          (x as any).recipe.forEach((r: any) => recipeArr.push({ materialId: r.materialId ?? null, qty: Number(r.qty ?? 0) }))
        } else if (typeof (x as any).recipe === 'object') {
          // object keyed by material name -> qty; try to map to ids by name
          for (const [matName, q] of Object.entries((x as any).recipe)) {
            const found = materials.find(mm => mm.name === matName || mm.code === matName)
            recipeArr.push({ materialId: found?.id ?? null, qty: Number(q as any) })
          }
        }
        products.push({ ...(x as any), recipe: recipeArr, id: (x as any).id ?? Date.now() + Math.floor(Math.random() * 1000) })
      })
    }
  } catch (e: any) {
    // fallback to samples already present
    error.value = null // no noisy error
  } finally {
    loading.value = false
  }
}

// simple greedy optimizer: pick highest profit per total material units
function computePlan() {
  // copy stock
  const stock: Record<number, number> = {}
  materials.forEach(m => (stock[m.id as number] = (stock[m.id as number] ?? 0) + Number(m.qtyValue)))

  const plan: Record<string, number> = {}

  // compute score = profit / sum(recipe qty)
  const pool = products
    .map(p => ({ p, cost: p.recipe.reduce((s, line) => s + (line?.qty ?? 0), 0) }))
    .filter(x => x.cost > 0)
    .sort((a, b) => (b.p.price / b.cost) - (a.p.price / a.cost))

  for (const item of pool) {
    const p = item.p
    // max units limited by each material
    let maxUnits = Infinity
    for (const line of p.recipe) {
      const matId = line.materialId as number
      const need = line.qty
      const available = stock[matId] ?? 0
      maxUnits = Math.min(maxUnits, Math.floor(available / need))
    }
    if (maxUnits === Infinity || maxUnits <= 0) continue
    // produce all possible units for this greedy approach
    plan[p.name] = (plan[p.name] ?? 0) + maxUnits
    // reduce stock
    for (const line of p.recipe) {
      const matId = line.materialId as number
      stock[matId] = (stock[matId] ?? 0) - line.qty * maxUnits
    }
  }

  return { plan, remaining: stock, totalProfit: Object.entries(plan).reduce((s, [name, q]) => {
    const prod = products.find(p => p.name === name)
    return s + (prod ? prod.price * q : 0)
  }, 0) }
}

const result = ref<any>(null)

// refs map to focus newly created inputs
const materialRefs: Record<number, HTMLInputElement | null> = {} as any
const productNameRefs: Record<number, HTMLInputElement | null> = {} as any

const confirmState = reactive<{ open: boolean; type: 'material'|'product'|''; id: number | null; name: string }>({ open: false, type: '', id: null, name: '' })

function runOptimizer() {
  result.value = computePlan()
}

function addMaterial() {
  const uid = Date.now() + Math.floor(Math.random() * 1000)
  materials.push({ id: uid, code: `M-${uid % 10000}`, name: 'Novo insumo', qtyValue: 0, qtyUnit: 'un' })
  nextTick(() => {
    try { materialRefs[uid]?.focus() } catch {}
  })
}

function addProduct() {
  const uid = Date.now() + Math.floor(Math.random() * 1000)
  products.push({ id: uid, code: `P-${uid % 10000}`, name: 'Novo produto', price: 0, recipe: [] })
  nextTick(() => {
    try { productNameRefs[uid]?.focus() } catch {}
  })
}

function addRecipeLine(p: Product) {
  p.recipe.push({ materialId: materials[0]?.id ?? null, qty: 1 })
}

function removeRecipeLine(p: Product, idx: number) {
  p.recipe.splice(idx, 1)
}

function askRemoveMaterial(i: number) {
  const m = materials[i]
  confirmState.open = true
  confirmState.type = 'material'
  confirmState.id = m.id ?? null
  confirmState.name = m.name
}

function askRemoveProduct(i: number) {
  const p = products[i]
  confirmState.open = true
  confirmState.type = 'product'
  confirmState.id = p.id ?? null
  confirmState.name = p.name
}

function cancelRemove() {
  confirmState.open = false
  confirmState.type = ''
  confirmState.id = null
  confirmState.name = ''
}

function confirmRemove() {
  if (confirmState.type === 'material') {
    const idx = materials.findIndex(x => x.id === confirmState.id)
    if (idx >= 0) materials.splice(idx, 1)
  } else if (confirmState.type === 'product') {
    const idx = products.findIndex(x => x.id === confirmState.id)
    if (idx >= 0) products.splice(idx, 1)
  }
  cancelRemove()
}

</script>

<template>
  <div class="page">
    <header class="topbar">
      <div class="logo">
        <div class="mark" aria-hidden>FP</div>
        <div>
          <div class="app-name">Factory Planner</div>
          <div class="help small">Controle de Estoque & Produção</div>
        </div>
      </div>
      <div class="help">Use os dados abaixo e clique em "Calcular plano"</div>
    </header>

    <div style="padding:18px">
      <div class="grid grid-cols-12 gap-6">
        <!-- Materials -->
        <section class="col-span-12 md:col-span-4">
          <div class="mb-3 flex items-center justify-between">
            <div class="section-title">
              <h2 class="text-lg font-medium">Estoque de Matérias-Primas</h2>
              <span class="result-badge small">Estoque atual</span>
            </div>
            <div class="flex gap-2">
              <button @click="addMaterial" class="btn btn-primary">
                <span class="icon" aria-hidden>
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </span>
                Adicionar
              </button>
              <button @click="loadFromApi" class="btn btn-ghost">Carregar API</button>
            </div>
          </div>

          <div class="space-y-2">
            <div v-for="(m, i) in materials" :key="m.id ?? i" class="p-3 rounded border bg-white/3 flex gap-2 items-center product-item">
              <div style="flex:1;display:flex;gap:8px;align-items:center">
                <input :ref="el => (materialRefs[m.id ?? i] = el)" v-model="m.code" class="controls-input w-28" placeholder="Código" />
                <input v-model="m.name" class="controls-input" placeholder="Nome" />
                <input type="number" v-model.number="m.qtyValue" class="w-24 controls-input" placeholder="Qtd" />
                <input v-model="m.qtyUnit" class="controls-input w-24" placeholder="Unidade (ex: g, un)" />
              </div>
              <button @click="askRemoveMaterial(i)" class="ml-auto btn-trash-text" title="Remover matéria-prima">
                <svg viewBox="0 0 24 24" fill="none" width="14" height="14" aria-hidden><path d="M3 6h18M8 6v14a2 2 0 0 0 2 2h4a2 2 0 0 0 2-2V6M10 11v6M14 11v6" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>
                <span>Remover</span>
              </button>
            </div>
          </div>
        </section>

        <!-- Products -->
        <section class="col-span-12 md:col-span-5">
          <div class="mb-3 flex items-center justify-between">
            <div class="section-title">
              <h2 class="text-lg font-medium">Produtos (Lucro e Receita)</h2>
              <span class="help small">Defina lucro e receita por produto</span>
            </div>
            <button @click="addProduct" class="btn btn-primary">Novo Produto</button>
          </div>

          <div class="space-y-3">
            <div v-for="(p, i) in products" :key="p.id ?? i" class="p-3 rounded border bg-white/3">
              <div class="flex gap-2 items-center mb-2">
                <input :ref="el => (productNameRefs[p.id ?? i] = el)" v-model="p.code" class="controls-input w-28" placeholder="Código" />
                <input v-model="p.name" class="controls-input" placeholder="Nome do produto" />
                <input type="number" v-model.number="p.price" class="w-28 controls-input" placeholder="Valor" />
                <button @click="askRemoveProduct(i)" class="ml-auto btn-trash-text" title="Remover produto">
                  <svg viewBox="0 0 24 24" fill="none" width="14" height="14" aria-hidden><path d="M3 6h18M8 6v14a2 2 0 0 0 2 2h4a2 2 0 0 0 2-2V6M10 11v6M14 11v6" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>
                  <span>Remover</span>
                </button>
              </div>
              <div class="text-sm muted mb-2">Composição (materiais por 1 unidade)</div>
              <div class="space-y-2">
                <div v-for="(line, idx) in p.recipe" :key="idx" class="flex items-center gap-2">
                  <select v-model.number="line.materialId" class="controls-input">
                    <option v-for="m in materials" :key="m.id" :value="m.id">{{ m.code }} — {{ m.name }}</option>
                  </select>
                  <input type="number" v-model.number="line.qty" class="w-24 controls-input" placeholder="Qtd" />
                  <div class="muted">un</div>
                  <button @click.prevent="removeRecipeLine(p, idx)" class="btn btn-ghost">Remover</button>
                </div>
                <button @click.prevent="addRecipeLine(p)" class="btn btn-sm btn-primary">Adicionar material</button>
              </div>
            </div>
          </div>
        </section>

        <!-- Optimizer -->
        <section class="col-span-12 md:col-span-3">
          <div class="mb-3 flex items-center justify-between">
            <h2 class="text-lg font-medium">Otimizador</h2>
            <button @click="runOptimizer" class="btn btn-primary">Calcular plano</button>
          </div>

          <div class="p-3 rounded border bg-white/3">
            <div class="mb-2">Resultado:</div>
            <div v-if="result">
              <div class="text-sm mb-2">Lucro total estimado: <strong>{{ result.totalProfit }}</strong></div>
              <div class="text-sm mb-2">Plano sugerido:</div>
              <ul class="list-disc ml-5">
                <li v-for="(q,name) in result.plan" :key="name">{{ name }}: {{ q }} unidades</li>
              </ul>
              <div class="text-sm mt-3">Estoque restante:</div>
              <ul class="list-disc ml-5">
                <li v-for="(v,k) in result.remaining" :key="k">{{ k }}: {{ v }}</li>
              </ul>
            </div>
            <div v-else class="muted">Clique em "Calcular plano" para ver uma sugestão.</div>
          </div>
        </section>
      </div>
    </div>

    <div v-if="confirmState.open" class="modal-overlay">
      <div class="modal">
        <div class="modal-header">Confirmar remoção</div>
        <div class="modal-body">Tem certeza que deseja remover {{ confirmState.type === 'material' ? 'matéria-prima' : 'produto' }} "<strong>{{ confirmState.name }}</strong>"?</div>
        <div class="modal-actions" style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
          <button @click="confirmRemove" class="btn btn-danger">Remover</button>
          <button @click="cancelRemove" class="btn btn-ghost">Cancelar</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.controls-input{background:transparent;border:1px solid rgba(255,255,255,0.06);padding:8px;border-radius:8px;color:inherit}
.muted{color:rgba(255,255,255,0.6)}
</style>
