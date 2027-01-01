<template>
  <div>
    <div class="row items-center justify-between q-mb-md">
      <div>
        <div class="text-h5 text-weight-bold">Plano Pro</div>
        <div class="text-caption text-grey-7">Desbloqueie produtos ilimitados, Dashboard financeiro e remova a marca d'água</div>
      </div>
      <q-btn flat icon="refresh" label="Atualizar status" no-caps @click="loadInfo" :loading="loading" />
    </div>

    <!-- Current Plan Status Card -->
    <q-card v-if="store" flat class="vz-card bg-white q-pa-lg q-mb-lg">
      <div class="row items-center justify-between q-col-gutter-md">
        <div class="col-12 col-sm">
          <div class="row items-center q-gutter-sm">
            <q-icon
              :name="isPro ? 'workspace_premium' : 'storefront'"
              :color="isPro ? 'primary' : 'grey-6'"
              size="32px"
            />
            <div>
              <div class="row items-center q-gutter-xs">
                <span class="text-h6 text-weight-bold">
                  {{ isPro ? 'Plano Pro Ativo' : (store.proExpired ? 'Plano Pro Expirado' : 'Plano Grátis') }}
                </span>
                <q-badge :color="isPro ? 'primary' : (store.proExpired ? 'negative' : 'grey-7')" rounded>
                  {{ isPro ? 'PRO' : 'GRÁTIS' }}
                </q-badge>
              </div>
              <div class="text-caption text-grey-7 q-mt-xs">
                <template v-if="isPro && store.planExpiresAt">
                  Válido até <strong>{{ formatDate(store.planExpiresAt) }}</strong>
                  <span v-if="store.daysUntilExpiration !== null">
                    ({{ store.daysUntilExpiration }} {{ store.daysUntilExpiration === 1 ? 'dia restante' : 'dias restantes' }})
                  </span>
                </template>
                <template v-else-if="isPro">
                  Acesso PRO vitalício sem data de vencimento.
                </template>
                <template v-else-if="store.proExpired && store.planExpiresAt">
                  Seu Plano Pro expirou em {{ formatDate(store.planExpiresAt) }}. Renove para reativar todos os recursos.
                </template>
                <template v-else>
                  Limite atual: até {{ store.maxProducts }} produtos, com marca d'água e sem Dashboard financeiro.
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>
    </q-card>

    <!-- Billing Cycle Options -->
    <div class="row q-col-gutter-md q-mb-lg">
      <div class="col-12 col-md-6">
        <q-card
          flat
          class="vz-card bg-white q-pa-lg full-height column justify-between"
          :style="selectedCycle === 'MONTHLY' ? 'border: 2px solid #059669' : ''"
        >
          <div>
            <div class="row items-center justify-between">
              <span class="text-subtitle1 text-weight-bold text-primary">Pro Mensal</span>
              <q-badge color="primary" label="30 dias" />
            </div>
            <div class="text-h4 text-weight-bolder q-my-sm">
              {{ formatBrl(monthlyPriceCents) }}<span class="text-body2 text-grey-6">/mês</span>
            </div>
            <q-list dense class="q-mt-sm">
              <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Produtos ilimitados</q-item-section></q-item>
              <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Dashboard financeiro completo</q-item-section></q-item>
              <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Sem marca d'água na vitrine</q-item-section></q-item>
            </q-list>
          </div>
          <q-btn
            unelevated
            rounded
            color="primary"
            no-caps
            class="full-width q-mt-md"
            icon="qr_code_2"
            :label="isPro ? 'Renovar +30 dias via Pix' : 'Gerar Pix Mensal (R$ 59,99)'"
            :loading="generatingCycle === 'MONTHLY'"
            @click="generatePix('MONTHLY')"
          />
        </q-card>
      </div>

      <div class="col-12 col-md-6">
        <q-card
          flat
          class="vz-card bg-white q-pa-lg full-height column justify-between"
          :style="selectedCycle === 'ANNUAL' ? 'border: 2px solid #059669' : 'border: 1px solid #d1fae5'"
        >
          <div>
            <div class="row items-center justify-between">
              <span class="text-subtitle1 text-weight-bold text-dark">Pro Anual</span>
              <q-badge color="amber-9" label="2 meses grátis" />
            </div>
            <div class="text-h4 text-weight-bolder q-my-sm">
              {{ formatBrl(annualPriceCents) }}<span class="text-body2 text-grey-6">/ano</span>
            </div>
            <div class="text-caption text-positive text-weight-bold">
              Economize {{ formatBrl(monthlyPriceCents * 12 - annualPriceCents) }} no ano (365 dias)
            </div>
            <q-list dense class="q-mt-sm">
              <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Todos os benefícios do Plano Pro</q-item-section></q-item>
              <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>12 meses completos sem mensalidades</q-item-section></q-item>
              <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Soma +365 dias ao seu saldo se já for Pro</q-item-section></q-item>
            </q-list>
          </div>
          <q-btn
            unelevated
            rounded
            color="teal-8"
            no-caps
            class="full-width q-mt-md"
            icon="qr_code_2"
            :label="isPro ? 'Renovar +1 ano via Pix' : 'Gerar Pix Anual (R$ 599,99)'"
            :loading="generatingCycle === 'ANNUAL'"
            @click="generatePix('ANNUAL')"
          />
        </q-card>
      </div>
    </div>

    <!-- Pix Payment + WhatsApp Proof Card -->
    <q-card v-if="charge" flat class="vz-card bg-white q-pa-lg" style="border: 2px solid #059669">
      <div class="text-h6 text-weight-bold q-mb-xs">
        Pagamento via Pix — {{ charge.cycle === 'ANNUAL' ? 'Pro Anual (365 dias)' : 'Pro Mensal (30 dias)' }}
      </div>
      <div class="text-body2 text-grey-7 q-mb-md">
        Valor: <strong class="text-primary">{{ formatBrl(charge.amountCents) }}</strong>
      </div>

      <div class="row q-col-gutter-lg items-center">
        <div v-if="qrDataUrl" class="col-12 col-sm-auto text-center">
          <div class="q-pa-sm bg-white inline-block rounded-borders" style="border: 1px solid #e5e7eb">
            <img :src="qrDataUrl" alt="QR Code Pix" style="width: 210px; height: 210px; display: block" />
          </div>
          <div class="text-caption text-grey-6 q-mt-xs">Aponte a câmera do app do banco</div>
        </div>

        <div class="col-12 col-sm q-gutter-md">
          <div class="bg-green-1 q-pa-md rounded-borders">
            <div class="text-subtitle2 text-weight-bold text-positive q-mb-xs">
              Passo 1: Pague pelo QR Code ou Pix Copia e Cola
            </div>
            <q-input
              :model-value="charge.pixPayload"
              readonly
              outlined
              dense
              bg-color="white"
              class="q-mb-sm"
            />
            <q-btn
              unelevated
              rounded
              color="primary"
              no-caps
              icon="content_copy"
              label="Copiar código Pix"
              @click="copyPix"
            />
          </div>

          <div class="bg-grey-1 q-pa-md rounded-borders">
            <div class="text-subtitle2 text-weight-bold text-dark q-mb-xs">
              Passo 2: Envie o comprovante no WhatsApp
            </div>
            <div class="text-caption text-grey-7 q-mb-sm">
              Assim que recebermos seu comprovante, liberamos o Plano Pro na sua loja na hora!
            </div>
            <q-btn
              v-if="charge.whatsappUrl"
              unelevated
              rounded
              color="positive"
              no-caps
              icon="chat"
              label="Enviar comprovante no WhatsApp"
              :href="charge.whatsappUrl"
              target="_blank"
            />
            <div v-else class="text-caption text-warning">
              WhatsApp de suporte ainda não configurado no servidor.
            </div>
          </div>
        </div>
      </div>
    </q-card>

    <q-banner
      v-else-if="info && !info.pixConfigured"
      rounded
      class="bg-amber-1 text-amber-10"
      style="border: 1px solid #fcd34d"
    >
      <template #avatar><q-icon name="info" color="amber-9" /></template>
      A chave Pix da plataforma ainda não foi configurada no servidor (`PLATFORM_PIX_KEY`).
    </q-banner>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { copyToClipboard, useQuasar } from 'quasar';
import QRCode from 'qrcode';
import {
  api,
  extractErrorMessage,
  formatBrl,
  type BillingCycle,
  type SubscriptionInfoDto,
  type UpgradePixDto
} from '@/services/api';
import { useAuthStore } from '@/stores/auth';

const $q = useQuasar();
const auth = useAuthStore();

const loading = ref(false);
const generatingCycle = ref<BillingCycle | null>(null);
const selectedCycle = ref<BillingCycle | null>(null);
const info = ref<SubscriptionInfoDto | null>(null);
const charge = ref<UpgradePixDto | null>(null);
const qrDataUrl = ref<string>('');

const store = computed(() => info.value?.store ?? auth.store);
const isPro = computed(() => store.value?.plan === 'PRO');
const monthlyPriceCents = computed(() => info.value?.monthlyPriceCents ?? 5999);
const annualPriceCents = computed(() => info.value?.annualPriceCents ?? 59999);

function formatDate(iso: string) {
  return new Intl.DateTimeFormat('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(new Date(iso));
}

async function loadInfo() {
  loading.value = true;
  try {
    const { data } = await api.get<SubscriptionInfoDto>('/admin/subscription');
    info.value = data;
    auth.updateStore(data.store);
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err, 'Erro ao carregar dados do plano.') });
  } finally {
    loading.value = false;
  }
}

async function generatePix(cycle: BillingCycle) {
  generatingCycle.value = cycle;
  selectedCycle.value = cycle;
  try {
    const { data } = await api.post<UpgradePixDto>('/admin/subscription/pix', { cycle });
    charge.value = data;
    qrDataUrl.value = await QRCode.toDataURL(data.pixPayload, {
      width: 220,
      margin: 1,
      errorCorrectionLevel: 'M'
    });
  } catch (err) {
    $q.notify({ type: 'negative', message: extractErrorMessage(err, 'Não foi possível gerar o Pix.') });
  } finally {
    generatingCycle.value = null;
  }
}

async function copyPix() {
  if (!charge.value?.pixPayload) return;
  await copyToClipboard(charge.value.pixPayload);
  $q.notify({ type: 'positive', message: 'Código Pix copiado!' });
}

onMounted(loadInfo);
</script>
