<template>
  <q-layout view="lHh LpR lFf" class="bg-grey-1">
    <q-header bordered class="bg-white text-dark">
      <q-toolbar>
        <q-btn flat dense round icon="menu" @click="drawer = !drawer" />
        <q-toolbar-title class="text-weight-bold text-subtitle1">
          {{ auth.store?.name || 'CatálogoZap' }}
          <q-badge
            v-if="auth.store"
            :color="auth.store.open ? 'positive' : 'negative'"
            class="q-ml-sm"
          >
            {{ auth.store.open ? 'Aberta' : 'Fechada' }}
          </q-badge>
        </q-toolbar-title>

        <q-btn
          v-if="auth.store"
          flat
          dense
          no-caps
          color="primary"
          icon="content_copy"
          label="Copiar link"
          class="q-mr-xs"
          @click="copyStoreLink"
        />
        <q-btn
          v-if="auth.store"
          unelevated
          dense
          no-caps
          color="primary"
          icon="open_in_new"
          label="Ver loja"
          :to="`/loja/${auth.store.slug}`"
          target="_blank"
          class="q-px-sm"
        />
      </q-toolbar>
    </q-header>

    <q-drawer v-model="drawer" show-if-above bordered class="bg-white" :width="240">
      <div class="q-pa-md row items-center">
        <q-icon name="storefront" color="primary" size="28px" class="q-mr-sm" />
        <div>
          <div class="text-weight-bold text-subtitle1">CatálogoZap</div>
          <div class="text-caption text-grey-6">Plano {{ auth.store?.plan || 'FREE' }}</div>
        </div>
      </div>
      <q-separator />
      <q-list padding>
        <q-item v-for="item in navItems" :key="item.to" :to="item.to" clickable v-ripple active-class="bg-green-1 text-primary text-weight-bold">
          <q-item-section avatar><q-icon :name="item.icon" /></q-item-section>
          <q-item-section>{{ item.label }}</q-item-section>
        </q-item>
      </q-list>
      <q-separator class="q-my-sm" />
      <q-list>
        <q-item clickable v-ripple @click="onLogout">
          <q-item-section avatar><q-icon name="logout" color="negative" /></q-item-section>
          <q-item-section class="text-negative">Sair</q-item-section>
        </q-item>
      </q-list>
    </q-drawer>

    <q-page-container>
      <q-page class="q-pa-md q-pa-lg-lg" style="max-width: 1120px; margin: 0 auto">
        <router-view />
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { copyToClipboard, useQuasar } from 'quasar';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const router = useRouter();
const auth = useAuthStore();
const drawer = ref(false);

const navItems = [
  { label: 'Dashboard', icon: 'dashboard', to: '/admin/dashboard' },
  { label: 'Pedidos', icon: 'receipt_long', to: '/admin/orders' },
  { label: 'Produtos', icon: 'inventory_2', to: '/admin/products' },
  { label: 'Categorias', icon: 'category', to: '/admin/categories' },
  { label: 'Configurações', icon: 'settings', to: '/admin/settings' }
];

onMounted(() => {
  auth.refreshStore().catch(() => undefined);
});

async function copyStoreLink() {
  if (!auth.store) return;
  const url = `${window.location.origin}/loja/${auth.store.slug}`;
  await copyToClipboard(url);
  $q.notify({ type: 'positive', message: 'Link da loja copiado!' });
}

async function onLogout() {
  auth.logout();
  await router.push('/login');
}
</script>
