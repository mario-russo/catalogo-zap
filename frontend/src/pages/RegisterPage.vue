<template>
  <q-layout view="lHh Lpr lff" class="bg-grey-1">
    <q-page-container>
      <q-page class="flex flex-center q-pa-md">
        <q-card flat class="vz-card bg-white q-pa-lg" style="width: 100%; max-width: 460px">
          <div class="text-center q-mb-md">
            <q-icon name="storefront" color="primary" size="42px" />
            <div class="text-h5 text-weight-bold q-mt-sm">Crie sua loja grátis</div>
            <div class="text-caption text-grey-7">Pronta para receber pedidos no WhatsApp em 1 minuto</div>
          </div>

          <q-form @submit.prevent="onSubmit" class="q-gutter-sm">
            <q-input
              v-model="form.ownerName"
              label="Seu nome"
              outlined
              dense
              :rules="[(v) => !!v || 'Obrigatório']"
            />
            <q-input
              v-model="form.email"
              label="Seu e-mail"
              type="email"
              outlined
              dense
              :rules="[(v) => !!v || 'Obrigatório']"
            />
            <q-input
              v-model="form.password"
              label="Senha (mín. 8 caracteres)"
              type="password"
              outlined
              dense
              :rules="[(v) => (v && v.length >= 8) || 'Mínimo 8 caracteres']"
            />
            <q-separator class="q-my-sm" />
            <q-input
              v-model="form.storeName"
              label="Nome da sua loja"
              placeholder="Ex: Doceria da Ana"
              outlined
              dense
              :rules="[(v) => !!v || 'Obrigatório']"
              @update:model-value="autoFillSlug"
            />
            <q-input
              v-model="form.storeSlug"
              label="Endereço da loja"
              prefix="catalogozap.app.br/loja/"
              outlined
              dense
              hint="Apenas letras minúsculas, números e hífen"
              :rules="[(v) => !!v || 'Obrigatório']"
            />
            <q-input
              v-model="form.whatsapp"
              label="WhatsApp da loja (com DDD)"
              placeholder="(11) 99999-8888"
              outlined
              dense
              :rules="[(v) => !!v || 'Obrigatório']"
            />

            <q-btn
              type="submit"
              color="primary"
              label="Criar minha loja"
              unelevated
              no-caps
              class="full-width q-mt-md"
              size="md"
              :loading="loading"
            />
          </q-form>

          <div class="text-center q-mt-md text-body2">
            Já tem conta?
            <router-link to="/login" class="text-primary text-weight-bold">Entrar</router-link>
          </div>
        </q-card>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useQuasar } from 'quasar';
import { api, extractErrorMessage, type AuthResponse } from '@/services/api';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const router = useRouter();
const auth = useAuthStore();

const loading = ref(false);
const slugTouched = ref(false);

const form = reactive({
  ownerName: '',
  email: '',
  password: '',
  storeName: '',
  storeSlug: '',
  whatsapp: ''
});

function autoFillSlug(val: string | number | null) {
  if (slugTouched.value || !val) return;
  form.storeSlug = String(val)
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .slice(0, 60);
}

async function onSubmit() {
  loading.value = true;
  try {
    const { data } = await api.post<AuthResponse>('/auth/register', form);
    auth.setSession(data);
    $q.notify({ type: 'positive', message: 'Loja criada com sucesso!' });
    await router.push('/admin/dashboard');
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err, 'Erro ao criar conta.') });
  } finally {
    loading.value = false;
  }
}
</script>
