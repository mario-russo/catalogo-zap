<template>
  <div>
    <div class="row items-center justify-between q-mb-md">
      <div>
        <div class="row items-center q-gutter-sm">
          <div class="text-h5 text-weight-bold">Dashboard</div>
          <q-badge v-if="!allowsDashboard" color="amber-9" label="Exclusivo PRO" rounded />
        </div>
        <div class="text-caption text-grey-7">Resumo da sua operação em tempo real</div>
      </div>
      <q-btn
        v-if="allowsDashboard"
        flat
        icon="refresh"
        label="Atualizar"
        no-caps
        @click="load"
        :loading="loading"
      />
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

    <!-- Locked Dashboard Preview for FREE / Expired PRO -->
    <template v-if="!allowsDashboard">
      <div class="relative-position q-mt-md">
        <div class="row q-col-gutter-md" style="filter: blur(5px); opacity: 0.45; pointer-events: none; user-select: none">
          <div v-for="card in previewKpis" :key="card.label" class="col-12 col-sm-6 col-md-3">
            <q-card flat class="vz-card bg-white q-pa-md full-height">
              <div class="row items-center justify-between">
                <div class="text-caption text-grey-7">{{ card.label }}</div>
                <q-icon :name="card.icon" :color="card.color" size="22px" />
              </div>
              <div class="text-h5 text-weight-bolder q-mt-sm">{{ card.value }}</div>
              <div class="text-caption text-grey-6 q-mt-xs">{{ card.sub }}</div>
            </q-card>
          </div>
        </div>

        <q-card flat class="vz-card bg-white q-pa-lg q-mt-md text-center" style="border: 2px solid #059669">
          <q-icon name="workspace_premium" color="primary" size="48px" />
          <div class="text-h6 text-weight-bold q-mt-sm">
            Dashboard financeiro exclusivo do Plano Pro
          </div>
          <p class="text-body2 text-grey-7 q-mt-xs q-mb-md" style="max-width: 520px; margin-left: auto; margin-right: auto">
            Acompanhe vendas do dia, faturamento mensal, ticket médio e libere cadastro ilimitado de produtos sem marca d'água no seu catálogo.
          </p>
          <div class="row justify-center q-gutter-sm">
            <q-btn
              unelevated
              rounded
              color="primary"
              no-caps
              icon="rocket_launch"
              label="Ativar Plano Pro — R$ 59,99/mês"
              to="/admin/subscription"
            />
            <q-btn
              outline
              rounded
              color="dark"
              no-caps
              icon="receipt_long"
              label="Ver meus pedidos"
              to="/admin/orders"
            />
          </div>
        </q-card>
      </div>
    </template>

    <!-- Full PRO Dashboard -->
    <div v-else class="row q-col-gutter-md">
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
import { computed, onMounted, ref, watch } from 'vue';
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

const allowsDashboard = computed(() => Boolean(auth.store?.allowsDashboard));

const storeUrl = computed(() =>
  auth.store ? `${window.location.origin}/loja/${auth.store.slug}` : ''
);

const previewKpis = [
  { label: 'Pedidos hoje', value: '18', sub: '142 no mês', icon: 'shopping_bag', color: 'primary' },
  { label: 'Vendas hoje', value: 'R$ 742,00', sub: 'Pedidos não cancelados', icon: 'payments', color: 'positive' },
  { label: 'Vendas no mês', value: 'R$ 6.890,00', sub: 'Ticket médio: R$ 48,50', icon: 'trending_up', color: 'info' },
  { label: 'Produtos cadastrados', value: '34', sub: 'Ilimitado no Pro', icon: 'inventory_2', color: 'warning' }
];

const kpis = computed(() => [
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
    sub: `${metrics.value.activeProductsCount} disponíveis • Ilimitado`,
    icon: 'inventory_2',
    color: 'warning'
  }
]);

async function load() {
  if (!allowsDashboard.value) return;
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

watch(allowsDashboard, (allowed) => {
  if (allowed) void load();
});

onMounted(async () => {
  await auth.refreshStore().catch(() => undefined);
  if (allowsDashboard.value) {
    await load();
  }
});
</script>
