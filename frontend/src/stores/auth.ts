import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { api, type AuthResponse, type StoreDto, type UserDto } from '@/services/api';

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('vendazap_token'));
  const user = ref<UserDto | null>(JSON.parse(localStorage.getItem('vendazap_user') || 'null'));
  const store = ref<StoreDto | null>(JSON.parse(localStorage.getItem('vendazap_store') || 'null'));

  const isAuthenticated = computed(() => Boolean(token.value));
  const isSuperAdmin = computed(() => Boolean(user.value?.superAdmin));
  const isPro = computed(() => store.value?.plan === 'PRO');

  function setSession(data: AuthResponse) {
    token.value = data.accessToken;
    user.value = data.user;
    store.value = data.store;
    localStorage.setItem('vendazap_token', data.accessToken);
    localStorage.setItem('vendazap_user', JSON.stringify(data.user));
    localStorage.setItem('vendazap_store', JSON.stringify(data.store));
  }

  function updateStore(updated: StoreDto) {
    store.value = updated;
    localStorage.setItem('vendazap_store', JSON.stringify(updated));
  }

  async function refreshStore() {
    const { data } = await api.get<StoreDto>('/admin/store');
    updateStore(data);
    return data;
  }

  function logout() {
    token.value = null;
    user.value = null;
    store.value = null;
    localStorage.removeItem('vendazap_token');
    localStorage.removeItem('vendazap_user');
    localStorage.removeItem('vendazap_store');
  }

  return { token, user, store, isAuthenticated, isSuperAdmin, isPro, setSession, updateStore, refreshStore, logout };
});
