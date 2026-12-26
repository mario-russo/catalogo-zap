import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import type { ProductDto } from '@/services/api';

export interface CartItem {
  productId: string;
  name: string;
  priceCents: number;
  imageUrl: string | null;
  quantity: number;
  notes: string;
}

export const useCartStore = defineStore('cart', () => {
  const activeSlug = ref<string>('');
  const items = ref<CartItem[]>([]);

  function loadForStore(slug: string) {
    activeSlug.value = slug;
    try {
      const saved = localStorage.getItem(`vendazap_cart_${slug}`);
      items.value = saved ? JSON.parse(saved) : [];
    } catch {
      items.value = [];
    }
  }

  function persist() {
    if (activeSlug.value) {
      localStorage.setItem(`vendazap_cart_${activeSlug.value}`, JSON.stringify(items.value));
    }
  }

  function addItem(product: ProductDto, quantity = 1, notes = '') {
    const cleanNotes = notes.trim();
    const existing = items.value.find(
      (i) => i.productId === product.id && i.notes === cleanNotes
    );
    if (existing) {
      existing.quantity = Math.min(99, existing.quantity + quantity);
    } else {
      items.value.push({
        productId: product.id,
        name: product.name,
        priceCents: product.priceCents,
        imageUrl: product.imageUrl,
        quantity,
        notes: cleanNotes
      });
    }
    persist();
  }

  function updateQuantity(index: number, delta: number) {
    const item = items.value[index];
    if (!item) return;
    const next = item.quantity + delta;
    if (next <= 0) {
      items.value.splice(index, 1);
    } else {
      item.quantity = Math.min(99, next);
    }
    persist();
  }

  function getProductQuantity(productId: string): number {
    return items.value
      .filter((i) => i.productId === productId)
      .reduce((acc, i) => acc + i.quantity, 0);
  }

  function decrementProduct(productId: string) {
    const idx = items.value.findIndex((i) => i.productId === productId);
    if (idx !== -1) {
      updateQuantity(idx, -1);
    }
  }

  function clear() {
    items.value = [];
    persist();
  }

  const totalItems = computed(() => items.value.reduce((acc, i) => acc + i.quantity, 0));
  const subtotalCents = computed(() =>
    items.value.reduce((acc, i) => acc + i.priceCents * i.quantity, 0)
  );

  return {
    items,
    totalItems,
    subtotalCents,
    loadForStore,
    addItem,
    updateQuantity,
    getProductQuantity,
    decrementProduct,
    clear
  };
});
