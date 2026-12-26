<template>
  <q-layout view="lHh Lpr lff" class="bg-grey-1">
    <q-page-container>
      <q-page class="flex flex-center q-pa-md">
        <q-card flat class="vz-card bg-white q-pa-lg" style="width: 100%; max-width: 420px">
          <div class="text-center q-mb-lg">
            <q-icon name="storefront" color="primary" size="42px" />
            <div class="text-h5 text-weight-bold q-mt-sm">Entrar no VendaZap</div>
            <div class="text-caption text-grey-7">Acesse o painel da sua loja</div>
          </div>

          <q-form @submit.prevent="onSubmit" class="q-gutter-md">
            <q-input
              v-model="email"
              label="E-mail"
              type="email"
              outlined
              dense
              :rules="[(v) => !!v || 'Informe seu e-mail']"
            />
            <q-input
              v-model="password"
              label="Senha"
              type="password"
              outlined
              dense
              :rules="[(v) => !!v || 'Informe sua senha']"
            />
            <q-btn
              type="submit"
              color="primary"
              label="Entrar"
              unelevated
              no-caps
              class="full-width"
              size="md"
              :loading="loading"
            />
          </q-form>

          <div class="text-center q-mt-lg text-body2">
            Ainda não tem loja?
            <router-link to="/register" class="text-primary text-weight-bold">Criar grátis</router-link>
          </div>
          <div class="text-center q-mt-xs text-caption text-grey-6">
            Conta demo: demo@vendazap.com.br / demo123
          </div>
        </q-card>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useQuasar } from 'quasar';
import { api, extractErrorMessage, type AuthResponse } from '@/services/api';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const router = useRouter();
const auth = useAuthStore();

const email = ref('');
const password = ref('');
const loading = ref(false);

async function onSubmit() {
  loading.value = true;
  try {
    const { data } = await api.post<AuthResponse>('/auth/login', {
      email: email.value,
      password: password.value
    });
    auth.setSession(data);
    await router.push('/admin/dashboard');
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err, 'Falha no login.') });
  } finally {
    loading.value = false;
  }
}
</script>
