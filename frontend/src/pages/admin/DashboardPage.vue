<template>
  <div>
    <div class="row items-center justify-between q-mb-md">
      <div>
        <div class="text-h5 text-weight-bold">Dashboard</div>
        <div class="text-caption text-grey-7">Resumo da sua operação em tempo real</div>
      </div>
      <q-btn flat icon="refresh" label="Atualizar" no-caps @click="load" :loading="loading" />
    </div>

    <q-card v-if="auth.store" flat class="vz-card bg-white q-pa-md q-mb-md">
      <div class="row items-center justify-between q-col-gutter-sm">
        <div class="col-12 col-sm">
          <div class="text-caption text-grey-7">Link público do seu catálogo</div>
          <div class="text-subtitle1 text-weight-bold text-primary">{{ storeUrl }}</div>
        </div>
        <div class="col-auto row q-gutter-sm">
          <q-btn outline color="primary" icon="content_copy" label="Copiar link" no-caps @click="copyLink" />
          <q-btn unelevated color="primary" icon="open_in_new" label="Abrir vitrine" no-caps :to="`/loja/${auth.store.slug}`" target="_blank" />
        </div>
      </div>
    </q-card>

    <div class="row q-col-gutter-md">
      <div v-for="card in kpis" :key="card.label" class="col-12 col-sm-6 col-md-3">
        <q-card flat class="vz-card bg-white q-pa-md full-height">
          <div class="row items-center justify-between">
            <div class="text-caption text-grey-7">{{ card.label }}</div>
            <q-icon :name="card.icon" :color="card.color" size="22px" />
          </div>
          <div class="text-h5 text-weight-bolder q-mt-sm">{{ card.value }}</div>
          <div v-if="card.sub" class="text-caption text-grey-6 q-mt-xs">{{ card.sub }}</div>
        </q-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { copyToClipboard, useQuasar } from 'quasar';
import { api, formatBrl, type DashboardDto } from '@/services/api';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const auth = useAuthStore();
const loading = ref(false);
const metrics = ref<DashboardDto>({
  ordersToday: 0,
  ordersThisMonth: 0,
  revenueTodayCents: 0,
  revenueThisMonthCents: 0,
  averageTicketThisMonthCents: 0,
  activeProductsCount: 0,
  totalProductsCount: 0
});

const storeUrl = computed(() =>
  auth.store ? `${window.location.origin}/loja/${auth.store.slug}` : ''
);

const kpis = computed(() => {
  const maxLabel = auth.store?.plan === 'PRO' ? 'Ilimitado' : `${auth.store?.maxProducts ?? 15} máx.`;
  return [
    {
      label: 'Pedidos hoje',
      value: String(metrics.value.ordersToday),
      sub: `${metrics.value.ordersThisMonth} no mês`,
      icon: 'shopping_bag',
      color: 'primary'
    },
    {
      label: 'Vendas hoje',
      value: formatBrl(metrics.value.revenueTodayCents),
      sub: 'Pedidos não cancelados',
      icon: 'payments',
      color: 'positive'
    },
    {
      label: 'Vendas no mês',
      value: formatBrl(metrics.value.revenueThisMonthCents),
      sub: `Ticket médio: ${formatBrl(metrics.value.averageTicketThisMonthCents)}`,
      icon: 'trending_up',
      color: 'info'
    },
    {
      label: 'Produtos cadastrados',
      value: `${metrics.value.totalProductsCount}`,
      sub: `${metrics.value.activeProductsCount} disponíveis • ${maxLabel}`,
      icon: 'inventory_2',
      color: 'warning'
    }
  ];
});

async function load() {
  loading.value = true;
  try {
    const { data } = await api.get<DashboardDto>('/admin/dashboard');
    metrics.value = data;
  } finally {
    loading.value = false;
  }
}

async function copyLink() {
  await copyToClipboard(storeUrl.value);
  $q.notify({ type: 'positive', message: 'Link copiado para a área de transferência!' });
}

onMounted(load);
</script>
