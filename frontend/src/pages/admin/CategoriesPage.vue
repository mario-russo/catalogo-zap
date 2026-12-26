<template>
  <div>
    <div class="row items-center justify-between q-mb-md">
      <div>
        <div class="text-h5 text-weight-bold">Categorias</div>
        <div class="text-caption text-grey-7">Organize os produtos da sua vitrine</div>
      </div>
      <q-btn unelevated color="primary" icon="add" label="Nova categoria" no-caps @click="openDialog()" />
    </div>

    <q-card flat class="vz-card bg-white">
      <q-list separator v-if="categories.length">
        <q-item v-for="cat in categories" :key="cat.id">
          <q-item-section avatar>
            <q-avatar color="green-1" text-color="primary" size="36px">{{ cat.sortOrder }}</q-avatar>
          </q-item-section>
          <q-item-section>
            <q-item-label class="text-weight-medium">{{ cat.name }}</q-item-label>
          </q-item-section>
          <q-item-section side>
            <div class="row q-gutter-xs">
              <q-btn flat round dense icon="edit" color="primary" @click="openDialog(cat)" />
              <q-btn flat round dense icon="delete" color="negative" @click="remove(cat)" />
            </div>
          </q-item-section>
        </q-item>
      </q-list>
      <div v-else class="q-pa-xl text-center text-grey-6">
        Nenhuma categoria cadastrada ainda.
      </div>
    </q-card>

    <q-dialog v-model="dialogOpen">
      <q-card style="width: 100%; max-width: 400px">
        <q-card-section class="text-h6 text-weight-bold">
          {{ editingId ? 'Editar categoria' : 'Nova categoria' }}
        </q-card-section>
        <q-card-section class="q-gutter-md">
          <q-input v-model="form.name" label="Nome" outlined dense autofocus />
          <q-input v-model.number="form.sortOrder" label="Ordem de exibição" type="number" outlined dense />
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
import { onMounted, reactive, ref } from 'vue';
import { useQuasar } from 'quasar';
import { api, extractErrorMessage, type CategoryDto } from '@/services/api';

const $q = useQuasar();
const categories = ref<CategoryDto[]>([]);
const dialogOpen = ref(false);
const saving = ref(false);
const editingId = ref<string | null>(null);
const form = reactive({ name: '', sortOrder: 0 });

async function load() {
  const { data } = await api.get<CategoryDto[]>('/admin/categories');
  categories.value = data;
}

function openDialog(cat?: CategoryDto) {
  editingId.value = cat?.id ?? null;
  form.name = cat?.name ?? '';
  form.sortOrder = cat?.sortOrder ?? categories.value.length + 1;
  dialogOpen.value = true;
}

async function save() {
  saving.value = true;
  try {
    if (editingId.value) {
      await api.put(`/admin/categories/${editingId.value}`, form);
    } else {
      await api.post('/admin/categories', form);
    }
    dialogOpen.value = false;
    $q.notify({ type: 'positive', message: 'Categoria salva!' });
    await load();
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err) });
  } finally {
    saving.value = false;
  }
}

function remove(cat: CategoryDto) {
  $q.dialog({
    title: 'Excluir categoria',
    message: `Remover "${cat.name}"? Os produtos ficarão sem categoria.`,
    cancel: true
  }).onOk(async () => {
    try {
      await api.delete(`/admin/categories/${cat.id}`);
      $q.notify({ type: 'positive', message: 'Categoria excluída.' });
      await load();
    } catch (err) {
      $q.notify({ type: 'negative', message: extractErrorMessage(err) });
    }
  });
}

onMounted(load);
</script>
