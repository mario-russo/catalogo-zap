import axios from 'axios';

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
}

export interface UserDto {
  id: string;
  name: string;
  email: string;
  superAdmin: boolean;
}

export interface StoreDto {
  id: string;
  name: string;
  slug: string;
  whatsapp: string;
  description: string | null;
  logoUrl: string | null;
  primaryColor: string;
  deliveryFeeCents: number;
  pixKey: string | null;
  hasPixConfigured: boolean;
  open: boolean;
  plan: 'FREE' | 'PRO';
  maxProducts: number;
  showsWatermark: boolean;
  allowsDashboard: boolean;
  planExpiresAt: string | null;
  proExpired: boolean;
  expiringSoon: boolean;
  daysUntilExpiration: number | null;
}

export type BillingCycle = 'MONTHLY' | 'ANNUAL';

export interface SubscriptionInfoDto {
  store: StoreDto;
  monthlyPriceCents: number;
  annualPriceCents: number;
  pixConfigured: boolean;
  platformWhatsapp: string | null;
}

export interface UpgradePixDto {
  cycle: BillingCycle;
  days: number;
  amountCents: number;
  pixPayload: string;
  whatsappUrl: string | null;
  whatsappMessage: string;
}

export interface PlatformOverviewDto {
  totalStores: number;
  activeProStores: number;
  expiringSoonStores: number;
  freeStores: number;
}

export interface PlatformStoreDto {
  storeId: string;
  storeName: string;
  slug: string;
  whatsapp: string;
  ownerName: string;
  ownerEmail: string;
  storedPlan: 'FREE' | 'PRO';
  effectivePlan: 'FREE' | 'PRO';
  planExpiresAt: string | null;
  proExpired: boolean;
  expiringSoon: boolean;
  daysUntilExpiration: number | null;
  productsCount: number;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  user: UserDto;
  store: StoreDto;
}

export interface CategoryDto {
  id: string;
  name: string;
  sortOrder: number;
}

export interface ProductDto {
  id: string;
  categoryId: string | null;
  name: string;
  description: string | null;
  priceCents: number;
  imageUrl: string | null;
  available: boolean;
  sortOrder: number;
}

export type DeliveryType = 'DELIVERY' | 'PICKUP';
export type PaymentMethod = 'PIX' | 'CARD' | 'CASH';
export type OrderStatus = 'NEW' | 'CONFIRMED' | 'DELIVERED' | 'CANCELED';

export interface OrderItemDto {
  id: string;
  productId: string | null;
  productName: string;
  unitPriceCents: number;
  quantity: number;
  lineTotalCents: number;
  notes: string | null;
}

export interface OrderDto {
  id: string;
  code: number;
  customerName: string;
  customerPhone: string | null;
  deliveryType: DeliveryType;
  address: string | null;
  paymentMethod: PaymentMethod;
  changeForCents: number | null;
  notes: string | null;
  subtotalCents: number;
  deliveryFeeCents: number;
  totalCents: number;
  status: OrderStatus;
  createdAt: string;
  items: OrderItemDto[];
}

export interface DashboardDto {
  ordersToday: number;
  ordersThisMonth: number;
  revenueTodayCents: number;
  revenueThisMonthCents: number;
  averageTicketThisMonthCents: number;
  activeProductsCount: number;
  totalProductsCount: number;
}

export interface StorefrontCatalogDto {
  store: StoreDto;
  categories: CategoryDto[];
  products: PageResponse<ProductDto>;
}

export interface PlacedOrderResponse {
  order: OrderDto;
  whatsappUrl: string;
  whatsappMessage: string;
  pixPayload: string | null;
}

export const api = axios.create({
  baseURL: '/api',
  timeout: 15000
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('vendazap_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && window.location.pathname.startsWith('/admin')) {
      localStorage.removeItem('vendazap_token');
      localStorage.removeItem('vendazap_user');
      localStorage.removeItem('vendazap_store');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

export function formatBrl(cents: number): string {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  }).format((cents || 0) / 100);
}

export function extractErrorMessage(err: unknown, fallback = 'Ocorreu um erro inesperado.'): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string } | undefined;
    if (data?.message) return data.message;
  }
  return fallback;
}

export function isNetworkOrTimeoutError(err: unknown): boolean {
  return axios.isAxiosError(err) && !err.response;
}
