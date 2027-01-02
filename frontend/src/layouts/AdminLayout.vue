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
          :round="$q.screen.lt.sm"
          no-caps
          color="primary"
          icon="content_copy"
          :label="$q.screen.lt.sm ? undefined : 'Copiar link'"
          aria-label="Copiar link da loja"
          class="q-mr-xs"
          @click="copyStoreLink"
        >
          <q-tooltip>Copiar link da loja</q-tooltip>
        </q-btn>
        <q-btn
          v-if="auth.store"
          unelevated
          dense
          :round="$q.screen.lt.sm"
          no-caps
          color="primary"
          icon="open_in_new"
          :label="$q.screen.lt.sm ? undefined : 'Ver loja'"
          aria-label="Ver loja"
          :to="`/loja/${auth.store.slug}`"
          target="_blank"
          :class="$q.screen.lt.sm ? '' : 'q-px-sm'"
        >
          <q-tooltip>Ver vitrine da loja</q-tooltip>
        </q-btn>
      </q-toolbar>
    </q-header>

    <q-drawer v-model="drawer" show-if-above bordered class="bg-white" :width="245">
      <div class="q-pa-md row items-center">
        <q-icon name="storefront" color="primary" size="28px" class="q-mr-sm" />
        <div>
          <div class="text-weight-bold text-subtitle1">CatálogoZap</div>
          <div class="row items-center q-gutter-xs">
            <q-badge :color="auth.isPro ? 'primary' : 'grey-7'" rounded>
              {{ auth.isPro ? 'PRO' : 'GRÁTIS' }}
            </q-badge>
            <span v-if="auth.store?.planExpiresAt && auth.isPro" class="text-caption text-grey-6">
              até {{ formatDateShort(auth.store.planExpiresAt) }}
            </span>
          </div>
        </div>
      </div>
      <q-separator />
      <q-list padding>
        <q-item
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          clickable
          v-ripple
          active-class="bg-green-1 text-primary text-weight-bold"
        >
          <q-item-section avatar><q-icon :name="item.icon" /></q-item-section>
          <q-item-section>{{ item.label }}</q-item-section>
          <q-item-section v-if="item.proOnly && !auth.isPro" side>
            <q-badge color="amber-9" text-color="white" label="PRO" rounded />
          </q-item-section>
          <q-item-section v-else-if="item.highlight && !auth.isPro" side>
            <q-badge color="primary" label="Upgrade" rounded />
          </q-item-section>
        </q-item>
      </q-list>

      <template v-if="auth.isSuperAdmin">
        <q-separator class="q-my-sm" />
        <q-list>
          <q-item-label header class="text-caption text-weight-bold text-uppercase text-grey-6 q-py-xs">
            Plataforma
          </q-item-label>
          <q-item
            to="/admin/platform"
            clickable
            v-ripple
            active-class="bg-green-1 text-primary text-weight-bold"
          >
            <q-item-section avatar><q-icon name="admin_panel_settings" color="deep-purple" /></q-item-section>
            <q-item-section>Assinaturas</q-item-section>
          </q-item>
        </q-list>
      </template>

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
        <!-- 5-day Renewal Warning Banner -->
        <q-banner
          v-if="auth.store?.expiringSoon && auth.isPro"
          rounded
          class="bg-amber-1 text-amber-10 q-mb-md"
          style="border: 1px solid #fcd34d"
        >
          <template #avatar>
            <q-icon name="schedule" color="amber-9" />
          </template>
          <div class="text-weight-bold">
            Seu Plano Pro vence em {{ auth.store.daysUntilExpiration }}
            {{ auth.store.daysUntilExpiration === 1 ? 'dia' : 'dias' }}
            <span v-if="auth.store.planExpiresAt">({{ formatDateShort(auth.store.planExpiresAt) }})</span>.
          </div>
          <div class="text-caption">
            Renove via Pix para manter o Dashboard financeiro e o cadastro ilimitado de produtos sem interrupção.
          </div>
          <template #action>
            <q-btn unelevated no-caps color="amber-9" text-color="white" label="Renovar agora" to="/admin/subscription" />
          </template>
        </q-banner>

        <!-- Expired PRO Notice Banner -->
        <q-banner
          v-else-if="auth.store?.proExpired"
          rounded
          class="bg-red-1 text-negative q-mb-md"
          style="border: 1px solid #fca5a5"
        >
          <template #avatar>
            <q-icon name="warning" color="negative" />
          </template>
          <div class="text-weight-bold">Seu Plano Pro expirou.</div>
          <div class="text-caption">
            Sua vitrine continua no ar normalmente, mas o Dashboard e o cadastro acima de 10 produtos estão pausados até a renovação.
          </div>
          <template #action>
            <q-btn unelevated no-caps color="negative" label="Renovar Plano Pro" to="/admin/subscription" />
          </template>
        </q-banner>

        <router-view />
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { copyToClipboard, useQuasar } from 'quasar';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const router = useRouter();
const auth = useAuthStore();
const drawer = ref(false);

const navItems = [
  { label: 'Dashboard', icon: 'dashboard', to: '/admin/dashboard', proOnly: true },
  { label: 'Pedidos', icon: 'receipt_long', to: '/admin/orders' },
  { label: 'Produtos', icon: 'inventory_2', to: '/admin/products' },
  { label: 'Categorias', icon: 'category', to: '/admin/categories' },
  { label: 'Plano Pro', icon: 'workspace_premium', to: '/admin/subscription', highlight: true },
  { label: 'Configurações', icon: 'settings', to: '/admin/settings' }
];

let lastRefresh = 0;

function refreshOnFocus() {
  const now = Date.now();
  if (now - lastRefresh < 15000) return;
  lastRefresh = now;
  auth.refreshStore().catch(() => undefined);
}

onMounted(() => {
  lastRefresh = Date.now();
  auth.refreshStore().catch(() => undefined);
  window.addEventListener('focus', refreshOnFocus);
});

onUnmounted(() => {
  window.removeEventListener('focus', refreshOnFocus);
});

function formatDateShort(iso: string) {
  return new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(new Date(iso));
}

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
