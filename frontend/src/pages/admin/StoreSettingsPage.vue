<template>
  <div>
    <div class="text-h5 text-weight-bold q-mb-xs">Configurações da Loja</div>
    <div class="text-caption text-grey-7 q-mb-md">Personalize como sua vitrine aparece para os clientes</div>

    <q-card flat class="vz-card bg-white q-pa-lg">
      <q-form @submit.prevent="save" class="q-gutter-md">
        <div class="row items-center justify-between bg-grey-1 q-pa-md rounded-borders">
          <div>
            <div class="text-weight-bold">Status da loja</div>
            <div class="text-caption text-grey-7">Quando fechada, os clientes veem o catálogo mas não conseguem finalizar pedidos</div>
          </div>
          <q-toggle v-model="form.open" :label="form.open ? 'Aberta' : 'Fechada'" color="positive" />
        </div>

        <div class="row q-col-gutter-md">
          <div class="col-12 col-sm-6">
            <q-input v-model="form.name" label="Nome da loja *" outlined dense />
          </div>
          <div class="col-12 col-sm-6">
            <q-input v-model="form.slug" label="Slug / Endereço *" prefix="catalogozap.app.br/loja/" outlined dense />
          </div>
          <div class="col-12 col-sm-6">
            <q-input v-model="form.whatsapp" label="WhatsApp (com DDD) *" outlined dense />
          </div>
          <div class="col-12 col-sm-6">
            <q-input v-model="deliveryFeeInput" label="Taxa de entrega (R$)" placeholder="5,00" outlined dense />
          </div>
          <div class="col-12 col-sm-6">
            <q-input v-model="form.pixKey" label="Chave Pix (para gerar Copia e Cola)" outlined dense />
          </div>
          <div class="col-12 col-sm-6">
            <q-input v-model="form.primaryColor" label="Cor principal (#RRGGBB)" outlined dense>
              <template #append>
                <q-icon name="colorize" class="cursor-pointer" :style="{ color: form.primaryColor }">
                  <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                    <q-color v-model="form.primaryColor" />
                  </q-popup-proxy>
                </q-icon>
              </template>
            </q-input>
          </div>
        </div>

        <q-input v-model="form.description" label="Descrição curta da loja" type="textarea" rows="2" outlined dense />

        <div class="row items-center q-gutter-md">
          <q-avatar size="64px" color="grey-2" rounded>
            <img v-if="form.logoUrl" :src="form.logoUrl" alt="Logo" style="object-fit: cover" />
            <q-icon v-else name="storefront" color="grey-5" />
          </q-avatar>
          <q-file
            v-model="logoFile"
            outlined
            dense
            accept=".jpg,.jpeg,.png,.webp"
            label="Enviar logo da loja"
            class="col"
            @update:model-value="uploadLogo"
          />
        </div>

        <div class="row justify-end">
          <q-btn type="submit" unelevated color="primary" label="Salvar configurações" no-caps :loading="saving" />
        </div>
      </q-form>
    </q-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { useQuasar } from 'quasar';
import { api, extractErrorMessage, type StoreDto } from '@/services/api';
import { useAuthStore } from '@/stores/auth';
import { optimizeImageForUpload } from '@/utils/imageOptimize';

const $q = useQuasar();
const auth = useAuthStore();
const saving = ref(false);
const logoFile = ref<File | null>(null);
const deliveryFeeInput = ref('0,00');

const form = reactive({
  name: '',
  slug: '',
  whatsapp: '',
  description: '' as string | null,
  logoUrl: '' as string | null,
  primaryColor: '#059669',
  pixKey: '' as string | null,
  open: true
});

function populate(store: StoreDto) {
  form.name = store.name;
  form.slug = store.slug;
  form.whatsapp = store.whatsapp;
  form.description = store.description ?? '';
  form.logoUrl = store.logoUrl ?? '';
  form.primaryColor = store.primaryColor || '#059669';
  form.pixKey = store.pixKey ?? '';
  form.open = store.open;
  deliveryFeeInput.value = (store.deliveryFeeCents / 100).toFixed(2).replace('.', ',');
}

function parseBrl(raw: string): number {
  const n = Number.parseFloat(raw.replace(/\./g, '').replace(',', '.').replace(/[^\d.]/g, ''));
  return Number.isFinite(n) ? Math.round(n * 100) : 0;
}

async function uploadLogo(file: File | null) {
  if (!file) return;
  try {
    const optimized = await optimizeImageForUpload(file, { maxSize: 512, square: true, quality: 0.85 });
    const fd = new FormData();
    fd.append('file', optimized);
    const { data } = await api.post<{ url: string }>('/admin/uploads', fd);
    form.logoUrl = data.url;
    $q.notify({ type: 'positive', message: 'Logo otimizada e enviada!' });
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err) });
  }
}

async function save() {
  saving.value = true;
  try {
    const { data } = await api.put<StoreDto>('/admin/store', {
      ...form,
      description: form.description || null,
      logoUrl: form.logoUrl || null,
      pixKey: form.pixKey || null,
      deliveryFeeCents: parseBrl(deliveryFeeInput.value)
    });
    auth.updateStore(data);
    $q.notify({ type: 'positive', message: 'Configurações salvas!' });
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err) });
  } finally {
    saving.value = false;
  }
}

onMounted(async () => {
  const store = await auth.refreshStore();
  populate(store);
});
</script>
