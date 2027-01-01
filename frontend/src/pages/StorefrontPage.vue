<template>
  <q-layout view="lHh Lpr lff" class="vz-storefront-page">
    <!-- Mobile-only Top Sticky Navigation -->
    <q-header v-if="store && !notFound" class="lt-sm vz-topbar text-dark" height-hint="60">
      <q-toolbar class="q-px-md" style="min-height: 60px">
        <div class="row items-center no-wrap q-gutter-sm">
          <q-avatar size="38px" color="grey-2" class="shadow-1">
            <img v-if="store.logoUrl" :src="store.logoUrl" :alt="store.name" style="object-fit: cover" />
            <q-icon v-else name="storefront" color="primary" size="20px" />
          </q-avatar>
          <div class="column">
            <span class="text-subtitle1 text-weight-bolder" style="line-height: 1.15">{{ store.name }}</span>
            <span class="vz-status-pill q-mt-xs" :class="store.open ? 'vz-status-pill--open' : 'vz-status-pill--closed'" style="width: fit-content">
              <span class="vz-status-dot" />
              {{ store.open ? 'Aberto' : 'Fechado' }}
            </span>
          </div>
        </div>

        <q-space />

        <div class="row items-center q-gutter-xs">
          <q-btn
            flat
            round
            dense
            color="positive"
            icon="chat"
            :href="`https://wa.me/${store.whatsapp}`"
            target="_blank"
            aria-label="Falar no WhatsApp"
          />
          <q-btn
            flat
            round
            dense
            color="dark"
            icon="shopping_bag"
            :disable="!store.open || cart.totalItems === 0"
            aria-label="Abrir sacola"
            @click="checkoutOpen = true"
          >
            <q-badge v-if="cart.totalItems > 0" color="primary" floating rounded>
              {{ cart.totalItems }}
            </q-badge>
          </q-btn>
        </div>
      </q-toolbar>
    </q-header>

    <q-page-container>
      <q-page class="vz-storefront-shell q-px-md q-pt-lg-lg q-pt-md" style="padding-bottom: 112px">
        <!-- Loading -->
        <div v-if="initialLoading" class="flex flex-center q-py-xl">
          <q-spinner color="primary" size="42px" />
        </div>

        <!-- Not Found -->
        <q-card v-else-if="notFound" flat class="vz-card bg-white q-pa-xl text-center q-mt-lg" style="max-width: 480px; margin: 40px auto">
          <q-icon name="store_mall_directory" size="56px" color="grey-5" />
          <div class="text-h6 text-weight-bold q-mt-md">Loja não encontrada</div>
          <div class="text-body2 text-grey-7 q-mt-xs">Verifique o link informado ou volte para a página inicial.</div>
          <q-btn unelevated rounded color="primary" label="Ir para o CatálogoZap" no-caps to="/" class="q-mt-md" />
        </q-card>

        <template v-else-if="store">
          <!-- Desktop Unified Store Header Card + Full-Width Search -->
          <section class="gt-xs q-mb-md">
            <div class="vz-hero-banner q-pa-lg q-mb-md">
              <div class="row items-center no-wrap q-gutter-md">
                <q-avatar size="78px" rounded class="shadow-2 bg-white" style="border: 1px solid #ede4d6">
                  <img v-if="store.logoUrl" :src="store.logoUrl" :alt="store.name" style="object-fit: cover" />
                  <q-icon v-else name="storefront" color="primary" size="38px" />
                </q-avatar>

                <div class="col">
                  <div class="row items-center q-gutter-sm">
                    <h1 class="text-h5 text-weight-bolder q-ma-none" style="color: #1c1917">
                      {{ store.name }}
                    </h1>
                    <q-badge
                      :color="store.open ? 'positive' : 'negative'"
                      rounded
                      class="q-px-sm q-py-xs text-weight-bold"
                    >
                      <span class="vz-status-dot q-mr-xs" />
                      {{ store.open ? 'Aberto' : 'Fechado' }}
                    </q-badge>
                  </div>

                  <p v-if="store.description" class="text-body2 q-mt-xs q-mb-sm" style="color: #57534e; max-width: 680px">
                    {{ store.description }}
                  </p>

                  <div class="row items-center q-gutter-sm q-mt-xs">
                    <span class="vz-info-chip">
                      <q-icon name="delivery_dining" size="16px" color="primary" />
                      Entrega {{ store.deliveryFeeCents > 0 ? formatBrl(store.deliveryFeeCents) : 'grátis' }}
                    </span>
                    <span v-if="store.hasPixConfigured" class="vz-info-chip">
                      <q-icon name="qr_code_2" size="16px" color="primary" />
                      Aceita Pix
                    </span>
                    <a
                      :href="`https://wa.me/${store.whatsapp}`"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="vz-info-chip vz-info-chip--whatsapp"
                    >
                      <q-icon name="chat" size="15px" />
                      Pedidos via WhatsApp
                    </a>
                  </div>
                </div>
              </div>
            </div>

            <q-input
              v-model="search"
              outlined
              dense
              clearable
              debounce="300"
              placeholder="Buscar no catálogo..."
              class="vz-desktop-search"
              @update:model-value="resetAndLoad"
            >
              <template #prepend><q-icon name="search" size="20px" color="grey-6" /></template>
            </q-input>
          </section>

          <!-- Mobile Compact Info + Search -->
          <section class="lt-sm q-mb-md">
            <div class="row items-center q-gutter-sm text-caption q-mb-sm q-px-xs" style="color: #57534e">
              <span class="row items-center no-wrap text-weight-medium">
                <q-icon name="delivery_dining" size="16px" color="primary" class="q-mr-xs" />
                {{ store.deliveryFeeCents > 0 ? formatBrl(store.deliveryFeeCents) : 'Entrega grátis' }}
              </span>
              <span v-if="store.hasPixConfigured" class="row items-center no-wrap text-weight-medium">
                • <q-icon name="qr_code_2" size="15px" color="primary" class="q-mx-xs" /> Pix
              </span>
              <span class="row items-center no-wrap text-weight-medium">
                • <q-icon name="chat" size="14px" color="positive" class="q-mx-xs" /> WhatsApp
              </span>
            </div>
            <div v-if="store.description" class="text-caption q-mb-sm q-px-xs" style="color: #78716c">
              {{ store.description }}
            </div>
            <q-input
              v-model="search"
              outlined
              dense
              clearable
              debounce="300"
              placeholder="Buscar no catálogo..."
              class="vz-search-input"
              @update:model-value="resetAndLoad"
            >
              <template #prepend><q-icon name="search" size="18px" color="grey-6" /></template>
            </q-input>
          </section>

          <!-- Closed Banner -->
          <q-banner v-if="!store.open" dense rounded class="bg-red-1 text-negative q-mb-md">
            <template #avatar><q-icon name="schedule" /></template>
            Esta loja está fechada no momento. Você pode consultar o catálogo, mas novos pedidos estão pausados.
          </q-banner>

          <!-- Category Pills -->
          <div v-if="categories.length" class="vz-chips-scroll q-mb-md">
            <button
              type="button"
              class="vz-cat-pill"
              :class="{ 'vz-cat-pill--active': selectedCategory === 'ALL' }"
              @click="selectCategory('ALL')"
            >
              Todos
            </button>
            <button
              v-for="cat in categories"
              :key="cat.id"
              type="button"
              class="vz-cat-pill"
              :class="{ 'vz-cat-pill--active': selectedCategory === cat.id }"
              @click="selectCategory(cat.id)"
            >
              {{ cat.name }}
            </button>
          </div>

          <!-- Products: Unified Modern Horizontal Cards (3/row desktop, 2/row tablet, 1/row mobile) -->
          <template v-if="products.length">
            <div class="row q-col-gutter-md">
              <div v-for="product in products" :key="product.id" class="col-12 col-sm-6 col-md-4">
                <div class="vz-product-card-h" @click="openProductModal(product)">
                  <div class="vz-product-thumb-modern">
                    <img v-if="product.imageUrl" :src="product.imageUrl" :alt="product.name" loading="lazy" />
                    <div v-else class="vz-placeholder-art">
                      <div class="vz-placeholder-badge vz-placeholder-badge--sm">
                        <q-icon name="local_mall" size="22px" color="primary" />
                      </div>
                    </div>
                  </div>

                  <div class="col column justify-between" style="min-width: 0">
                    <div>
                      <div class="text-subtitle2 text-weight-bold ellipsis-2-lines" style="color: #1c1917; line-height: 1.25">
                        {{ product.name }}
                      </div>
                      <div
                        class="text-caption q-mt-xs ellipsis-2-lines"
                        style="color: #78716c; line-height: 1.3"
                      >
                        {{ product.description || 'Clique para ver detalhes e adicionar à sacola.' }}
                      </div>
                      <span v-if="categoryName(product.categoryId)" class="vz-cat-tag q-mt-xs">
                        {{ categoryName(product.categoryId) }}
                      </span>
                    </div>

                    <div class="row items-center justify-between no-wrap q-mt-sm">
                      <span class="text-subtitle2 text-weight-bolder" style="color: #1c1917">
                        {{ formatBrl(product.priceCents) }}
                      </span>

                      <template v-if="store.open">
                        <div
                          v-if="cart.getProductQuantity(product.id) > 0"
                          class="vz-pill-stepper"
                          @click.stop
                        >
                          <button type="button" aria-label="Diminuir" @click="cart.decrementProduct(product.id)">−</button>
                          <span>{{ cart.getProductQuantity(product.id) }}</span>
                          <button type="button" aria-label="Aumentar" @click="quickAdd(product)">+</button>
                        </div>
                        <button
                          v-else
                          type="button"
                          class="vz-pill-add-btn"
                          @click.stop="quickAdd(product)"
                        >
                          + Adicionar
                        </button>
                      </template>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Pagination -->
            <div v-if="totalPages > 1" class="row justify-center q-pt-lg">
              <q-pagination v-model="currentPage" :max="totalPages" direction-links color="primary" @update:model-value="loadCatalog" />
            </div>
          </template>

          <q-card v-else flat class="vz-card bg-white q-pa-xl text-center" style="color: #78716c">
            <q-icon name="search_off" size="42px" color="grey-5" class="q-mb-sm" />
            <div>Nenhum produto disponível encontrado.</div>
          </q-card>

          <!-- Free Plan Organic Watermark -->
          <div v-if="store.showsWatermark" class="text-center q-mt-xl text-caption" style="color: #78716c">
            Catálogo feito com
            <router-link to="/" class="text-primary text-weight-bold">CatálogoZap</router-link>
            — Crie o da sua loja grátis
          </div>
        </template>

        <!-- Mobile Sticky Bottom Cart Bar -->
        <div v-if="store && store.open && cart.totalItems > 0" class="lt-sm vz-sticky-cart-mobile">
          <q-btn
            unelevated
            rounded
            color="primary"
            class="full-width q-py-sm shadow-8"
            no-caps
            @click="checkoutOpen = true"
          >
            <div class="row items-center justify-between full-width q-px-sm">
              <div class="row items-center q-gutter-xs">
                <q-icon name="shopping_bag" size="20px" />
                <span class="text-weight-bold">Ver sacola ({{ cart.totalItems }})</span>
              </div>
              <span class="text-weight-bolder">{{ formatBrl(cart.subtotalCents) }}</span>
            </div>
          </q-btn>
        </div>

        <!-- Desktop Floating Bag Pill -->
        <div v-if="store && store.open" class="gt-xs vz-floating-cart-desktop">
          <q-btn
            unelevated
            rounded
            color="primary"
            size="md"
            class="q-px-lg q-py-sm shadow-8"
            no-caps
            @click="openCheckoutOrHint"
          >
            <q-icon name="shopping_bag" size="20px" class="q-mr-sm" />
            <span class="text-weight-bold">
              Ver sacola • {{ formatBrl(cart.subtotalCents) }}
            </span>
            <q-badge
              v-if="cart.totalItems > 0"
              color="white"
              text-color="primary"
              class="text-weight-bolder q-ml-sm"
              rounded
            >
              {{ cart.totalItems }}
            </q-badge>
          </q-btn>
        </div>

        <!-- Product Detail Modal -->
        <q-dialog v-model="productModalOpen" :position="$q.screen.lt.sm ? 'bottom' : 'standard'">
          <q-card
            v-if="selectedProduct"
            style="width: 100%; max-width: 520px; border-radius: 20px; overflow: hidden"
          >
            <div class="vz-product-media" style="aspect-ratio: 16 / 9; max-height: 260px">
              <img v-if="selectedProduct.imageUrl" :src="selectedProduct.imageUrl" :alt="selectedProduct.name" />
              <div v-else class="vz-placeholder-art">
                <div class="vz-placeholder-badge">
                  <q-icon name="local_mall" size="28px" color="primary" />
                </div>
              </div>
              <q-btn
                round
                flat
                dense
                icon="close"
                color="dark"
                class="bg-white shadow-2"
                style="position: absolute; top: 12px; right: 12px"
                v-close-popup
              />
            </div>

            <q-card-section>
              <div class="text-h6 text-weight-bold" style="color: #1c1917">{{ selectedProduct.name }}</div>
              <div v-if="selectedProduct.description" class="text-body2 q-mt-xs" style="color: #57534e">
                {{ selectedProduct.description }}
              </div>
              <div class="text-h6 text-primary text-weight-bolder q-mt-sm">
                {{ formatBrl(selectedProduct.priceCents) }}
              </div>
              <q-input
                v-model="modalNotes"
                label="Alguma observação? (opcional)"
                placeholder="Ex: Sem cebola, tamanho M, colherzinha..."
                outlined
                dense
                class="q-mt-md"
              />
            </q-card-section>

            <q-card-actions class="q-px-md q-pb-md row items-center justify-between">
              <div class="row items-center q-gutter-sm">
                <q-btn round outline size="sm" color="grey-8" icon="remove" :disable="modalQty <= 1" @click="modalQty--" />
                <span class="text-subtitle1 text-weight-bold q-px-xs">{{ modalQty }}</span>
                <q-btn round outline size="sm" color="grey-8" icon="add" @click="modalQty++" />
              </div>
              <q-btn
                unelevated
                rounded
                color="primary"
                no-caps
                class="q-px-lg"
                :disable="!store?.open"
                :label="`Adicionar • ${formatBrl(selectedProduct.priceCents * modalQty)}`"
                @click="addFromModal"
              />
            </q-card-actions>
          </q-card>
        </q-dialog>

        <!-- Checkout Modal -->
        <q-dialog v-model="checkoutOpen" :position="$q.screen.lt.sm ? 'bottom' : 'standard'">
          <q-card
            style="width: 100%; max-width: 560px; border-radius: 20px; max-height: 90vh"
            class="scroll"
          >
            <q-card-section class="row items-center justify-between">
              <div class="text-h6 text-weight-bold">Finalizar Pedido</div>
              <q-btn flat round dense icon="close" v-close-popup />
            </q-card-section>
            <q-separator />

            <q-card-section class="q-gutter-md">
              <q-list bordered separator class="rounded-borders">
                <q-item v-for="(item, idx) in cart.items" :key="`${item.productId}-${idx}`">
                  <q-item-section>
                    <q-item-label class="text-weight-medium">{{ item.name }}</q-item-label>
                    <q-item-label v-if="item.notes" caption>Obs: {{ item.notes }}</q-item-label>
                    <q-item-label caption class="text-primary text-weight-bold">
                      {{ formatBrl(item.priceCents * item.quantity) }}
                    </q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <div class="row items-center q-gutter-xs">
                      <q-btn flat round dense size="sm" icon="remove" @click="cart.updateQuantity(idx, -1)" />
                      <span class="text-weight-bold">{{ item.quantity }}</span>
                      <q-btn flat round dense size="sm" icon="add" @click="cart.updateQuantity(idx, 1)" />
                    </div>
                  </q-item-section>
                </q-item>
              </q-list>

              <q-btn-toggle
                v-model="checkout.deliveryType"
                spread
                no-caps
                unelevated
                rounded
                toggle-color="primary"
                color="grey-2"
                text-color="dark"
                :options="[
                  { label: 'Entrega', value: 'DELIVERY' },
                  { label: 'Retirar na loja', value: 'PICKUP' }
                ]"
              />

              <q-input v-model="checkout.customerName" label="Seu nome *" outlined dense />
              <q-input v-model="checkout.customerPhone" label="Seu WhatsApp (opcional)" placeholder="(11) 99999-8888" outlined dense />
              <q-input
                v-if="checkout.deliveryType === 'DELIVERY'"
                v-model="checkout.address"
                label="Endereço completo para entrega *"
                placeholder="Rua, número, complemento e bairro"
                outlined
                dense
              />

              <q-select
                v-model="checkout.paymentMethod"
                :options="paymentOptions"
                emit-value
                map-options
                outlined
                dense
                label="Forma de pagamento"
              />

              <q-input
                v-if="checkout.paymentMethod === 'CASH'"
                v-model="changeForInput"
                label="Troco para quanto? (opcional)"
                placeholder="50,00"
                outlined
                dense
              />

              <q-input v-model="checkout.notes" label="Observação geral (opcional)" outlined dense />

              <div class="q-pa-md rounded-borders" style="background: #faf7f2; border: 1px solid #ede7dd">
                <div class="row justify-between text-body2">
                  <span>Subtotal</span>
                  <span>{{ formatBrl(cart.subtotalCents) }}</span>
                </div>
                <div v-if="checkout.deliveryType === 'DELIVERY'" class="row justify-between text-body2 q-mt-xs">
                  <span>Taxa de entrega</span>
                  <span>{{ formatBrl(store?.deliveryFeeCents || 0) }}</span>
                </div>
                <q-separator class="q-my-sm" />
                <div class="row justify-between text-subtitle1 text-weight-bolder">
                  <span>Total</span>
                  <span class="text-primary">{{ formatBrl(checkoutTotalCents) }}</span>
                </div>
              </div>

              <q-btn
                unelevated
                rounded
                color="primary"
                size="lg"
                no-caps
                class="full-width"
                icon="send"
                label="Enviar pedido no WhatsApp"
                :loading="submittingOrder"
                :disable="submittingOrder"
                @click="submitOrder"
              />
            </q-card-section>
          </q-card>
        </q-dialog>

        <!-- Order Confirmed Modal -->
        <q-dialog v-model="confirmationOpen" persistent>
          <q-card v-if="placedOrder" style="width: 100%; max-width: 440px; border-radius: 20px">
            <q-card-section class="text-center q-pt-lg">
              <q-icon name="check_circle" color="positive" size="56px" />
              <div class="text-h6 text-weight-bold q-mt-sm">Pedido #{{ placedOrder.order.code }} registrado!</div>
              <div class="text-body2 text-grey-7 q-mt-xs">
                Total: <strong>{{ formatBrl(placedOrder.order.totalCents) }}</strong>
              </div>
            </q-card-section>

            <q-card-section v-if="placedOrder.pixPayload" class="q-pt-none">
              <div class="bg-green-1 q-pa-md rounded-borders text-center">
                <div class="text-subtitle2 text-weight-bold text-positive">Passo 1: Pague via Pix Copia e Cola</div>
                <div class="text-caption text-grey-8 q-mb-sm">
                  Copie o código abaixo, pague no app do seu banco e envie o comprovante no WhatsApp.
                </div>
                <q-btn
                  outline
                  rounded
                  color="positive"
                  icon="content_copy"
                  label="Copiar código Pix"
                  no-caps
                  class="full-width"
                  @click="copyPix"
                />
              </div>
            </q-card-section>

            <q-card-section class="q-gutter-sm">
              <q-btn
                unelevated
                rounded
                color="positive"
                icon="chat"
                :label="placedOrder.pixPayload ? 'Passo 2: Enviar pedido no WhatsApp' : 'Abrir WhatsApp e enviar pedido'"
                no-caps
                class="full-width"
                size="md"
                :href="placedOrder.whatsappUrl"
                target="_blank"
              />
              <q-btn flat rounded no-caps label="Voltar ao catálogo" class="full-width" v-close-popup />
            </q-card-section>
          </q-card>
        </q-dialog>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import { copyToClipboard, setCssVar, useQuasar } from 'quasar';
import {
  api,
  extractErrorMessage,
  formatBrl,
  isNetworkOrTimeoutError,
  type CategoryDto,
  type DeliveryType,
  type PaymentMethod,
  type PlacedOrderResponse,
  type ProductDto,
  type StoreDto,
  type StorefrontCatalogDto
} from '@/services/api';
import { useCartStore } from '@/stores/cart';

const $q = useQuasar();
const route = useRoute();
const cart = useCartStore();

const slug = computed(() => String(route.params.slug || ''));
const initialLoading = ref(true);
const notFound = ref(false);

const store = ref<StoreDto | null>(null);
const categories = ref<CategoryDto[]>([]);
const products = ref<ProductDto[]>([]);
const selectedCategory = ref<string>('ALL');
const search = ref<string | null>(null);
const currentPage = ref(1);
const totalPages = ref(1);

const productModalOpen = ref(false);
const selectedProduct = ref<ProductDto | null>(null);
const modalQty = ref(1);
const modalNotes = ref('');

const checkoutOpen = ref(false);
const submittingOrder = ref(false);
const changeForInput = ref('');
const checkout = reactive({
  customerName: '',
  customerPhone: '',
  deliveryType: 'DELIVERY' as DeliveryType,
  address: '',
  paymentMethod: 'PIX' as PaymentMethod,
  notes: ''
});

const confirmationOpen = ref(false);
const placedOrder = ref<PlacedOrderResponse | null>(null);

const paymentOptions = [
  { label: 'Pix', value: 'PIX' },
  { label: 'Cartão na entrega', value: 'CARD' },
  { label: 'Dinheiro', value: 'CASH' }
];

const categoryMap = computed(() => {
  const map = new Map<string, string>();
  for (const c of categories.value) {
    map.set(c.id, c.name);
  }
  return map;
});

function categoryName(categoryId: string | null): string | null {
  if (!categoryId) return null;
  return categoryMap.value.get(categoryId) ?? null;
}

const checkoutTotalCents = computed(() => {
  const fee = checkout.deliveryType === 'DELIVERY' ? (store.value?.deliveryFeeCents ?? 0) : 0;
  return cart.subtotalCents + fee;
});

async function loadCatalog() {
  try {
    const { data } = await api.get<StorefrontCatalogDto>(`/public/stores/${slug.value}`, {
      params: {
        categoryId: selectedCategory.value === 'ALL' ? undefined : selectedCategory.value,
        search: search.value || undefined,
        page: currentPage.value - 1,
        size: 20
      }
    });
    store.value = data.store;
    categories.value = data.categories;
    products.value = data.products.items;
    totalPages.value = Math.max(1, data.products.totalPages);
    setCssVar('primary', data.store.primaryColor || '#059669');
    document.title = `${data.store.name} — Catálogo Online`;
  } catch {
    notFound.value = true;
  } finally {
    initialLoading.value = false;
  }
}

function selectCategory(id: string) {
  selectedCategory.value = id;
  resetAndLoad();
}

function resetAndLoad() {
  currentPage.value = 1;
  void loadCatalog();
}

function openProductModal(p: ProductDto) {
  selectedProduct.value = p;
  modalQty.value = 1;
  modalNotes.value = '';
  productModalOpen.value = true;
}

function quickAdd(p: ProductDto) {
  cart.addItem(p, 1, '');
  $q.notify({ type: 'positive', message: `${p.name} adicionado à sacola`, timeout: 1400 });
}

function openCheckoutOrHint() {
  if (cart.totalItems === 0) {
    $q.notify({ type: 'info', message: 'Adicione um item ao catálogo para iniciar seu pedido.', timeout: 1800 });
    return;
  }
  checkoutOpen.value = true;
}

function addFromModal() {
  if (!selectedProduct.value) return;
  cart.addItem(selectedProduct.value, modalQty.value, modalNotes.value);
  productModalOpen.value = false;
  $q.notify({ type: 'positive', message: 'Adicionado à sacola!', timeout: 1400 });
}

function parseChangeCents(): number | null {
  if (checkout.paymentMethod !== 'CASH' || !changeForInput.value.trim()) return null;
  const parsed = Number.parseFloat(changeForInput.value.replace(/\./g, '').replace(',', '.').replace(/[^\d.]/g, ''));
  return Number.isFinite(parsed) ? Math.round(parsed * 100) : null;
}

async function submitOrder() {
  if (submittingOrder.value) return;
  if (!checkout.customerName.trim()) {
    $q.notify({ type: 'warning', message: 'Informe seu nome.' });
    return;
  }
  if (checkout.deliveryType === 'DELIVERY' && !checkout.address.trim()) {
    $q.notify({ type: 'warning', message: 'Informe o endereço de entrega.' });
    return;
  }

  submittingOrder.value = true;
  try {
    const idempotencyKey = cart.getOrCreateCheckoutKey();
    const { data } = await api.post<PlacedOrderResponse>(
      `/public/stores/${slug.value}/orders`,
      {
        customerName: checkout.customerName,
        customerPhone: checkout.customerPhone || null,
        deliveryType: checkout.deliveryType,
        address: checkout.deliveryType === 'DELIVERY' ? checkout.address : null,
        paymentMethod: checkout.paymentMethod,
        changeForCents: parseChangeCents(),
        notes: checkout.notes || null,
        items: cart.items.map((i) => ({
          productId: i.productId,
          quantity: i.quantity,
          notes: i.notes || null
        }))
      },
      {
        timeout: 25000,
        headers: { 'Idempotency-Key': idempotencyKey }
      }
    );
    placedOrder.value = data;
    cart.clear();
    checkoutOpen.value = false;
    confirmationOpen.value = true;
  } catch (err) {
    const message = isNetworkOrTimeoutError(err)
      ? 'Conexão instável. Toque novamente para confirmar sem duplicar seu pedido.'
      : extractErrorMessage(err, 'Erro ao enviar pedido.');
    $q.notify({ type: 'negative', message });
  } finally {
    submittingOrder.value = false;
  }
}

async function copyPix() {
  if (!placedOrder.value?.pixPayload) return;
  await copyToClipboard(placedOrder.value.pixPayload);
  $q.notify({ type: 'positive', message: 'Código Pix copiado!' });
}

onMounted(() => {
  cart.loadForStore(slug.value);
  void loadCatalog();
});

onUnmounted(() => {
  setCssVar('primary', '#059669');
});
</script>
