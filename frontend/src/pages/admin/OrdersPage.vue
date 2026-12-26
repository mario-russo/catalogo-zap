<template>
  <div>
    <div class="row items-center justify-between q-mb-md">
      <div>
        <div class="text-h5 text-weight-bold">Pedidos</div>
        <div class="text-caption text-grey-7">{{ totalElements }} pedidos registrados</div>
      </div>
      <q-btn flat icon="refresh" label="Atualizar" no-caps @click="loadOrders" :loading="loading" />
    </div>

    <q-tabs
      v-model="statusFilter"
      dense
      align="left"
      active-color="primary"
      indicator-color="primary"
      class="bg-white vz-card q-mb-md"
      @update:model-value="resetAndLoad"
    >
      <q-tab name="ALL" label="Todos" no-caps />
      <q-tab name="NEW" label="Novos" no-caps />
      <q-tab name="CONFIRMED" label="Confirmados" no-caps />
      <q-tab name="DELIVERED" label="Entregues" no-caps />
      <q-tab name="CANCELED" label="Cancelados" no-caps />
    </q-tabs>

    <div v-if="orders.length" class="q-gutter-md">
      <q-card v-for="order in orders" :key="order.id" flat class="vz-card bg-white q-pa-md">
        <div class="row items-center justify-between q-mb-sm">
          <div class="row items-center q-gutter-sm">
            <span class="text-subtitle1 text-weight-bolder">#{{ order.code }}</span>
            <q-badge :color="statusColor(order.status)">{{ statusLabel(order.status) }}</q-badge>
            <span class="text-caption text-grey-6">{{ formatDate(order.createdAt) }}</span>
          </div>
          <div class="text-subtitle1 text-weight-bolder text-primary">
            {{ formatBrl(order.totalCents) }}
          </div>
        </div>

        <div class="text-body2 q-mb-xs">
          <strong>{{ order.customerName }}</strong>
          <span v-if="order.customerPhone" class="text-grey-7"> • {{ order.customerPhone }}</span>
        </div>
        <div class="text-caption text-grey-7 q-mb-sm">
          {{ order.deliveryType === 'DELIVERY' ? `Entrega: ${order.address}` : 'Retirada na loja' }}
          • Pagamento: {{ paymentLabel(order.paymentMethod) }}
          <span v-if="order.changeForCents"> (Troco p/ {{ formatBrl(order.changeForCents) }})</span>
        </div>

        <q-list dense bordered class="rounded-borders q-mb-sm">
          <q-item v-for="item in order.items" :key="item.id">
            <q-item-section>
              <q-item-label>{{ item.quantity }}x {{ item.productName }}</q-item-label>
              <q-item-label v-if="item.notes" caption>Obs: {{ item.notes }}</q-item-label>
            </q-item-section>
            <q-item-section side class="text-weight-medium">
              {{ formatBrl(item.lineTotalCents) }}
            </q-item-section>
          </q-item>
        </q-list>

        <div v-if="order.notes" class="text-caption text-orange-9 q-mb-sm">
          Observação: {{ order.notes }}
        </div>

        <div class="row justify-end q-gutter-xs">
          <q-btn
            v-if="order.status === 'NEW'"
            unelevated
            size="sm"
            color="info"
            no-caps
            label="Confirmar"
            @click="changeStatus(order, 'CONFIRMED')"
          />
          <q-btn
            v-if="order.status === 'NEW' || order.status === 'CONFIRMED'"
            unelevated
            size="sm"
            color="positive"
            no-caps
            label="Marcar entregue"
            @click="changeStatus(order, 'DELIVERED')"
          />
          <q-btn
            v-if="order.status === 'NEW' || order.status === 'CONFIRMED'"
            flat
            size="sm"
            color="negative"
            no-caps
            label="Cancelar"
            @click="changeStatus(order, 'CANCELED')"
          />
        </div>
      </q-card>

      <div v-if="totalPages > 1" class="row justify-center q-pt-md">
        <q-pagination v-model="currentPage" :max="totalPages" direction-links @update:model-value="loadOrders" />
      </div>
    </div>

    <q-card v-else flat class="vz-card bg-white q-pa-xl text-center text-grey-6">
      {{ loading ? 'Carregando pedidos...' : 'Nenhum pedido encontrado nesta aba.' }}
    </q-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useQuasar } from 'quasar';
import {
  api,
  extractErrorMessage,
  formatBrl,
  type OrderDto,
  type OrderStatus,
  type PageResponse,
  type PaymentMethod
} from '@/services/api';

const $q = useQuasar();
const orders = ref<OrderDto[]>([]);
const loading = ref(false);
const statusFilter = ref<'ALL' | OrderStatus>('ALL');
const currentPage = ref(1);
const totalPages = ref(1);
const totalElements = ref(0);

async function loadOrders() {
  loading.value = true;
  try {
    const { data } = await api.get<PageResponse<OrderDto>>('/admin/orders', {
      params: {
        page: currentPage.value - 1,
        size: 10,
        status: statusFilter.value === 'ALL' ? undefined : statusFilter.value
      }
    });
    orders.value = data.items;
    totalPages.value = Math.max(1, data.totalPages);
    totalElements.value = data.totalElements;
  } finally {
    loading.value = false;
  }
}

function resetAndLoad() {
  currentPage.value = 1;
  void loadOrders();
}

async function changeStatus(order: OrderDto, target: OrderStatus) {
  try {
    await api.patch(`/admin/orders/${order.id}/status`, { status: target });
    $q.notify({ type: 'positive', message: `Pedido #${order.code} atualizado.` });
    await loadOrders();
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err) });
  }
}

function statusLabel(s: OrderStatus): string {
  return { NEW: 'Novo', CONFIRMED: 'Confirmado', DELIVERED: 'Entregue', CANCELED: 'Cancelado' }[s];
}

function statusColor(s: OrderStatus): string {
  return { NEW: 'orange', CONFIRMED: 'info', DELIVERED: 'positive', CANCELED: 'negative' }[s];
}

function paymentLabel(p: PaymentMethod): string {
  return { PIX: 'Pix', CARD: 'Cartão', CASH: 'Dinheiro' }[p];
}

function formatDate(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

onMounted(loadOrders);
</script>
