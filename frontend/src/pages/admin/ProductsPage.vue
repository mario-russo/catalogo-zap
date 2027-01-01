<template>
  <div>
    <div class="row items-center justify-between q-mb-md q-col-gutter-sm">
      <div class="col">
        <div class="text-h5 text-weight-bold">Produtos</div>
        <div class="text-caption text-grey-7">
          <template v-if="auth.isPro">
            {{ totalElements }} produtos cadastrados • Plano Pro (Ilimitado)
          </template>
          <template v-else>
            {{ totalElements }} de {{ auth.store?.maxProducts ?? 10 }} produtos do Plano Grátis
          </template>
        </div>
      </div>
      <div class="col-auto row q-gutter-sm">
        <q-btn
          v-if="!auth.isPro && totalElements >= (auth.store?.maxProducts ?? 10)"
          unelevated
          color="amber-9"
          text-color="white"
          icon="workspace_premium"
          label="Liberar ilimitados (Pro)"
          no-caps
          to="/admin/subscription"
        />
        <q-btn unelevated color="primary" icon="add" label="Novo produto" no-caps @click="openDialog()" />
      </div>
    </div>

    <q-card flat class="vz-card bg-white q-pa-md q-mb-md">
      <div class="row q-col-gutter-sm">
        <div class="col-12 col-sm-6">
          <q-input
            v-model="search"
            outlined
            dense
            clearable
            debounce="350"
            placeholder="Buscar produto por nome..."
            @update:model-value="resetAndLoad"
          >
            <template #prepend><q-icon name="search" /></template>
          </q-input>
        </div>
        <div class="col-12 col-sm-6">
          <q-select
            v-model="selectedCategoryId"
            :options="categoryOptions"
            emit-value
            map-options
            outlined
            dense
            clearable
            label="Filtrar por categoria"
            @update:model-value="resetAndLoad"
          />
        </div>
      </div>
    </q-card>

    <q-card flat class="vz-card bg-white">
      <q-list separator v-if="products.length">
        <q-item v-for="p in products" :key="p.id" class="q-py-sm">
          <q-item-section avatar>
            <q-avatar rounded size="52px" color="grey-2">
              <img v-if="p.imageUrl" :src="p.imageUrl" :alt="p.name" style="object-fit: cover" />
              <q-icon v-else name="fastfood" color="grey-5" />
            </q-avatar>
          </q-item-section>
          <q-item-section>
            <q-item-label class="text-weight-bold">
              {{ p.name }}
              <q-badge v-if="!p.available" color="grey-6" class="q-ml-xs">Esgotado</q-badge>
            </q-item-label>
            <q-item-label caption lines="1">{{ p.description || 'Sem descrição' }}</q-item-label>
            <q-item-label class="text-primary text-weight-bold q-mt-xs">{{ formatBrl(p.priceCents) }}</q-item-label>
          </q-item-section>
          <q-item-section side>
            <div class="row items-center q-gutter-xs">
              <q-toggle :model-value="p.available" color="positive" @update:model-value="toggleAvailable(p)" />
              <q-btn flat round dense icon="edit" color="primary" @click="openDialog(p)" />
              <q-btn flat round dense icon="delete" color="negative" @click="remove(p)" />
            </div>
          </q-item-section>
        </q-item>
      </q-list>
      <div v-else class="q-pa-xl text-center text-grey-6">
        {{ loading ? 'Carregando...' : 'Nenhum produto encontrado.' }}
      </div>

      <div v-if="totalPages > 1" class="row justify-center q-pa-md">
        <q-pagination v-model="currentPage" :max="totalPages" direction-links @update:model-value="loadProducts" />
      </div>
    </q-card>

    <q-dialog v-model="dialogOpen">
      <q-card style="width: 100%; max-width: 500px">
        <q-card-section class="text-h6 text-weight-bold">
          {{ editingId ? 'Editar produto' : 'Novo produto' }}
        </q-card-section>
        <q-card-section class="q-gutter-sm">
          <q-input v-model="form.name" label="Nome do produto *" outlined dense />
          <q-select
            v-model="form.categoryId"
            :options="categoryOptions"
            emit-value
            map-options
            clearable
            outlined
            dense
            label="Categoria"
          />
          <q-input
            v-model="priceInput"
            label="Preço (R$) *"
            placeholder="15,90"
            outlined
            dense
          />
          <q-input v-model="form.description" label="Descrição" type="textarea" rows="2" outlined dense />
          <div class="row items-center q-gutter-sm">
            <q-file
              v-model="selectedFile"
              outlined
              dense
              accept=".jpg,.jpeg,.png,.webp"
              label="Foto do produto (PNG/JPG/WEBP)"
              class="col"
              @update:model-value="uploadPhoto"
            />
            <q-avatar v-if="form.imageUrl" rounded size="44px">
              <img :src="form.imageUrl" alt="Preview" style="object-fit: cover" />
            </q-avatar>
          </div>
          <div class="row items-center justify-between">
            <q-toggle v-model="form.available" label="Disponível na vitrine" color="positive" />
            <q-input v-model.number="form.sortOrder" label="Ordem" type="number" outlined dense style="width: 100px" />
          </div>
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="Cancelar" no-caps v-close-popup />
          <q-btn unelevated color="primary" label="Salvar" no-caps :loading="saving" @click="save" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { useQuasar } from 'quasar';
import {
  api,
  extractErrorMessage,
  formatBrl,
  type CategoryDto,
  type PageResponse,
  type ProductDto
} from '@/services/api';
import { optimizeImageForUpload } from '@/utils/imageOptimize';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const auth = useAuthStore();
const categories = ref<CategoryDto[]>([]);
const products = ref<ProductDto[]>([]);
const loading = ref(false);
const saving = ref(false);
const dialogOpen = ref(false);
const editingId = ref<string | null>(null);

const search = ref<string | null>(null);
const selectedCategoryId = ref<string | null>(null);
const currentPage = ref(1);
const totalPages = ref(1);
const totalElements = ref(0);
const pageSize = 10;

const selectedFile = ref<File | null>(null);
const priceInput = ref('0,00');

const form = reactive({
  categoryId: null as string | null,
  name: '',
  description: '' as string | null,
  imageUrl: '' as string | null,
  available: true,
  sortOrder: 0
});

const categoryOptions = computed(() =>
  categories.value.map((c) => ({ label: c.name, value: c.id }))
);

function parsePriceToCents(raw: string): number {
  const normalized = raw.replace(/\./g, '').replace(',', '.').replace(/[^\d.]/g, '');
  const val = Number.parseFloat(normalized);
  return Number.isFinite(val) ? Math.round(val * 100) : 0;
}

async function loadCategories() {
  const { data } = await api.get<CategoryDto[]>('/admin/categories');
  categories.value = data;
}

async function loadProducts() {
  loading.value = true;
  try {
    const { data } = await api.get<PageResponse<ProductDto>>('/admin/products', {
      params: {
        page: currentPage.value - 1,
        size: pageSize,
        categoryId: selectedCategoryId.value || undefined,
        search: search.value || undefined
      }
    });
    products.value = data.items;
    totalPages.value = Math.max(1, data.totalPages);
    totalElements.value = data.totalElements;
  } finally {
    loading.value = false;
  }
}

function resetAndLoad() {
  currentPage.value = 1;
  void loadProducts();
}

function openDialog(product?: ProductDto) {
  editingId.value = product?.id ?? null;
  form.categoryId = product?.categoryId ?? null;
  form.name = product?.name ?? '';
  form.description = product?.description ?? '';
  form.imageUrl = product?.imageUrl ?? null;
  form.available = product?.available ?? true;
  form.sortOrder = product?.sortOrder ?? 0;
  priceInput.value = product ? (product.priceCents / 100).toFixed(2).replace('.', ',') : '';
  selectedFile.value = null;
  dialogOpen.value = true;
}

async function uploadPhoto(file: File | null) {
  if (!file) return;
  try {
    const optimized = await optimizeImageForUpload(file, { maxSize: 900, square: false, quality: 0.82 });
    const fd = new FormData();
    fd.append('file', optimized);
    const { data } = await api.post<{ url: string }>('/admin/uploads', fd);
    form.imageUrl = data.url;
    $q.notify({ type: 'positive', message: 'Imagem otimizada e enviada!' });
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err, 'Falha no upload.') });
  }
}

async function save() {
  saving.value = true;
  const payload = {
    categoryId: form.categoryId,
    name: form.name,
    description: form.description || null,
    priceCents: parsePriceToCents(priceInput.value),
    imageUrl: form.imageUrl || null,
    available: form.available,
    sortOrder: form.sortOrder
  };
  try {
    if (editingId.value) {
      await api.put(`/admin/products/${editingId.value}`, payload);
    } else {
      await api.post('/admin/products', payload);
    }
    dialogOpen.value = false;
    $q.notify({ type: 'positive', message: 'Produto salvo!' });
    await loadProducts();
  } catch (err) {
    const msg = extractErrorMessage(err);
    if (msg.toLowerCase().includes('plano pro')) {
      $q.dialog({
        title: 'Limite do Plano Grátis atingido',
        message: `${msg} Deseja ir para a página do Plano Pro para liberar produtos ilimitados?`,
        ok: { label: 'Ver Plano Pro', color: 'primary', unelevated: true, noCaps: true },
        cancel: { label: 'Agora não', flat: true, noCaps: true }
      }).onOk(() => {
        window.location.href = '/admin/subscription';
      });
    } else {
      $q.notify({ type: 'negative', message: msg });
    }
  } finally {
    saving.value = false;
  }
}

async function toggleAvailable(p: ProductDto) {
  try {
    await api.put(`/admin/products/${p.id}`, {
      categoryId: p.categoryId,
      name: p.name,
      description: p.description,
      priceCents: p.priceCents,
      imageUrl: p.imageUrl,
      available: !p.available,
      sortOrder: p.sortOrder
    });
    await loadProducts();
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err) });
  }
}

function remove(p: ProductDto) {
  $q.dialog({
    title: 'Excluir produto',
    message: `Remover "${p.name}" do catálogo?`,
    cancel: true
  }).onOk(async () => {
    try {
      await api.delete(`/admin/products/${p.id}`);
      $q.notify({ type: 'positive', message: 'Produto removido.' });
      await loadProducts();
    } catch (err) {
      $q.notify({ type: 'negative', message: extractErrorMessage(err) });
    }
  });
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadProducts()]);
});
</script>
