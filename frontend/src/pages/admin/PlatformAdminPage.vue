<template>
  <div>
    <div class="row items-center justify-between q-mb-md q-col-gutter-sm">
      <div class="col">
        <div class="text-h5 text-weight-bold">Gestão de Assinaturas</div>
        <div class="text-caption text-grey-7">Ative, renove ou rebaixe lojas após confirmar o Pix no WhatsApp</div>
      </div>
      <div class="col-auto">
        <q-btn flat icon="refresh" label="Atualizar" no-caps @click="loadAll" :loading="loading" />
      </div>
    </div>

    <!-- Platform Overview KPIs -->
    <div class="row q-col-gutter-md q-mb-md">
      <div v-for="card in overviewCards" :key="card.label" class="col-6 col-md-3">
        <q-card flat class="vz-card bg-white q-pa-md full-height">
          <div class="row items-center justify-between">
            <div class="text-caption text-grey-7">{{ card.label }}</div>
            <q-icon :name="card.icon" :color="card.color" size="20px" />
          </div>
          <div class="text-h5 text-weight-bolder q-mt-xs">{{ card.value }}</div>
        </q-card>
      </div>
    </div>

    <!-- Search & Status Filters -->
    <q-card flat class="vz-card bg-white q-pa-md q-mb-md">
      <div class="row q-col-gutter-sm items-center">
        <div class="col-12 col-md-5">
          <q-input
            v-model="search"
            outlined
            dense
            clearable
            debounce="350"
            placeholder="Buscar loja, slug ou e-mail..."
            @update:model-value="resetAndLoad"
          >
            <template #prepend><q-icon name="search" /></template>
          </q-input>
        </div>
        <div class="col-12 col-md-7 row q-gutter-xs">
          <q-btn
            v-for="opt in filterOptions"
            :key="opt.value"
            :unelevated="filter === opt.value"
            :outline="filter !== opt.value"
            :color="filter === opt.value ? 'primary' : 'grey-7'"
            rounded
            dense
            no-caps
            size="sm"
            class="q-px-md"
            :label="opt.label"
            @click="selectFilter(opt.value)"
          />
        </div>
      </div>
    </q-card>

    <!-- Stores List (Mobile + Desktop friendly cards) -->
    <div v-if="loading && !stores.length" class="flex flex-center q-py-xl">
      <q-spinner color="primary" size="36px" />
    </div>

    <div v-else-if="stores.length" class="q-gutter-md">
      <q-card v-for="s in stores" :key="s.storeId" flat class="vz-card bg-white q-pa-md">
        <div class="row items-start justify-between q-col-gutter-md">
          <div class="col-12 col-md">
            <div class="row items-center q-gutter-xs">
              <span class="text-subtitle1 text-weight-bold">{{ s.storeName }}</span>
              <q-badge :color="statusColor(s)" rounded>{{ statusLabel(s) }}</q-badge>
              <q-badge v-if="s.expiringSoon" color="amber-9" rounded>
                Vence em {{ s.daysUntilExpiration }}d
              </q-badge>
            </div>
            <div class="text-caption text-grey-7 q-mt-xs">
              <a :href="`/loja/${s.slug}`" target="_blank" class="text-primary text-weight-medium">
                /loja/{{ s.slug }}
              </a>
              • {{ s.ownerName }} ({{ s.ownerEmail }})
            </div>
            <div class="row items-center q-gutter-md text-caption text-grey-7 q-mt-xs">
              <span><q-icon name="inventory_2" size="14px" class="q-mr-xs" />{{ s.productsCount }} produtos</span>
              <span v-if="s.planExpiresAt">
                <q-icon name="event" size="14px" class="q-mr-xs" />
                {{ s.proExpired ? 'Expirou em' : 'Válido até' }} {{ formatDate(s.planExpiresAt) }}
              </span>
              <span v-else-if="s.effectivePlan === 'PRO'" class="text-positive text-weight-medium">
                <q-icon name="all_inclusive" size="14px" class="q-mr-xs" />Vitalício
              </span>
              <a
                :href="buildReminderWhatsAppUrl(s)"
                target="_blank"
                rel="noopener noreferrer"
                class="text-positive text-weight-medium"
              >
                <q-icon name="chat" size="14px" class="q-mr-xs" />WhatsApp
              </a>
            </div>
          </div>

          <div class="col-12 col-md-auto row q-gutter-xs items-center">
            <q-btn
              unelevated
              dense
              no-caps
              color="primary"
              label="+30 dias"
              :loading="busyStoreId === s.storeId"
              @click="confirmActivate(s, 30, 'Mensal (+30 dias)')"
            />
            <q-btn
              unelevated
              dense
              no-caps
              color="teal-8"
              label="+365 dias"
              :loading="busyStoreId === s.storeId"
              @click="confirmActivate(s, 365, 'Anual (+365 dias)')"
            />
            <q-btn
              outline
              dense
              no-caps
              color="deep-purple"
              label="Vitalício"
              :loading="busyStoreId === s.storeId"
              @click="confirmActivate(s, null, 'PRO Vitalício')"
            />
            <q-btn
              v-if="s.storedPlan === 'PRO'"
              flat
              dense
              no-caps
              color="negative"
              label="Grátis"
              :loading="busyStoreId === s.storeId"
              @click="confirmDowngrade(s)"
            />
          </div>
        </div>
      </q-card>

      <div v-if="totalPages > 1" class="row justify-center q-pt-sm">
        <q-pagination v-model="currentPage" :max="totalPages" direction-links color="primary" @update:model-value="loadStores" />
      </div>
    </div>

    <q-card v-else flat class="vz-card bg-white q-pa-xl text-center text-grey-6">
      Nenhuma loja encontrada para este filtro.
    </q-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useQuasar } from 'quasar';
import {
  api,
  extractErrorMessage,
  type PageResponse,
  type PlatformOverviewDto,
  type PlatformStoreDto
} from '@/services/api';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const auth = useAuthStore();

const loading = ref(false);
const busyStoreId = ref<string | null>(null);
const search = ref('');
const filter = ref('ALL');
const currentPage = ref(1);
const totalPages = ref(1);
const stores = ref<PlatformStoreDto[]>([]);
const overview = ref<PlatformOverviewDto>({
  totalStores: 0,
  activeProStores: 0,
  expiringSoonStores: 0,
  freeStores: 0
});

const filterOptions = [
  { label: 'Todas', value: 'ALL' },
  { label: 'PRO Ativo', value: 'PRO_ACTIVE' },
  { label: 'Vencendo (5d)', value: 'EXPIRING_SOON' },
  { label: 'Expirado', value: 'EXPIRED' },
  { label: 'Grátis', value: 'FREE' }
];

const overviewCards = computed(() => [
  { label: 'Total de lojas', value: overview.value.totalStores, icon: 'storefront', color: 'dark' },
  { label: 'PRO Ativas', value: overview.value.activeProStores, icon: 'workspace_premium', color: 'primary' },
  { label: 'Vencendo (≤ 5d)', value: overview.value.expiringSoonStores, icon: 'schedule', color: 'amber-9' },
  { label: 'Plano Grátis', value: overview.value.freeStores, icon: 'person_outline', color: 'grey-7' }
]);

function statusColor(s: PlatformStoreDto) {
  if (s.effectivePlan === 'PRO') return 'primary';
  if (s.proExpired) return 'negative';
  return 'grey-7';
}

function statusLabel(s: PlatformStoreDto) {
  if (s.effectivePlan === 'PRO') return 'PRO';
  if (s.proExpired) return 'PRO EXPIRADO';
  return 'GRÁTIS';
}

function formatDate(iso: string) {
  return new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(new Date(iso));
}

function buildReminderWhatsAppUrl(s: PlatformStoreDto) {
  const msg = s.expiringSoon || s.proExpired
    ? `Olá ${s.ownerName}! Tudo bem? Passando para lembrar da renovação do Plano Pro da loja ${s.storeName} no CatálogoZap.`
    : `Olá ${s.ownerName}! Tudo bem? Aqui é do CatálogoZap falando sobre a loja ${s.storeName}.`;
  return `https://wa.me/${s.whatsapp}?text=${encodeURIComponent(msg)}`;
}

async function loadOverview() {
  const { data } = await api.get<PlatformOverviewDto>('/platform/overview');
  overview.value = data;
}

async function loadStores() {
  loading.value = true;
  try {
    const { data } = await api.get<PageResponse<PlatformStoreDto>>('/platform/stores', {
      params: {
        page: currentPage.value - 1,
        size: 20,
        search: search.value || undefined,
        filter: filter.value
      }
    });
    stores.value = data.items;
    totalPages.value = Math.max(1, data.totalPages);
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err, 'Erro ao carregar lojas.') });
  } finally {
    loading.value = false;
  }
}

async function loadAll() {
  await Promise.all([loadOverview(), loadStores()]);
}

function resetAndLoad() {
  currentPage.value = 1;
  void loadStores();
}

function selectFilter(value: string) {
  filter.value = value;
  resetAndLoad();
}

function confirmActivate(s: PlatformStoreDto, days: number | null, label: string) {
  $q.dialog({
    title: `Ativar ${label}`,
    message: `Confirmar ativação do Plano Pro (${label}) para "${s.storeName}"?`,
    cancel: { label: 'Cancelar', flat: true, noCaps: true },
    ok: { label: 'Confirmar', color: 'primary', unelevated: true, noCaps: true }
  }).onOk(async () => {
    busyStoreId.value = s.storeId;
    try {
      await api.post(`/platform/stores/${s.storeId}/activate-pro`, { days });
      $q.notify({ type: 'positive', message: `${s.storeName} atualizada (${label})!` });
      await loadAll();
      if (auth.store?.id === s.storeId) {
        await auth.refreshStore();
      }
    } catch (err) {
      $q.notify({ type: 'negative', message: extractErrorMessage(err) });
    } finally {
      busyStoreId.value = null;
    }
  });
}

function confirmDowngrade(s: PlatformStoreDto) {
  $q.dialog({
    title: 'Rebaixar para Plano Grátis',
    message: `Voltar "${s.storeName}" para o Plano Grátis imediatamente?`,
    cancel: { label: 'Cancelar', flat: true, noCaps: true },
    ok: { label: 'Rebaixar', color: 'negative', unelevated: true, noCaps: true }
  }).onOk(async () => {
    busyStoreId.value = s.storeId;
    try {
      await api.post(`/platform/stores/${s.storeId}/downgrade`);
      $q.notify({ type: 'info', message: `${s.storeName} voltou para o Plano Grátis.` });
      await loadAll();
      if (auth.store?.id === s.storeId) {
        await auth.refreshStore();
      }
    } catch (err) {
      $q.notify({ type: 'negative', message: extractErrorMessage(err) });
    } finally {
      busyStoreId.value = null;
    }
  });
}

onMounted(loadAll);
</script>
