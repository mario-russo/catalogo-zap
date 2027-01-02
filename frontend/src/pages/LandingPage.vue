<template>
  <q-layout view="lHh Lpr lff" class="bg-grey-1">
    <q-header bordered class="bg-white text-dark">
      <q-toolbar class="q-px-md q-px-sm-lg no-wrap" style="max-width: 1120px; margin: 0 auto; min-height: 60px">
        <div class="row items-center no-wrap cursor-pointer" @click="$router.push('/')">
          <q-icon name="storefront" color="primary" size="26px" class="q-mr-xs" />
          <span class="text-weight-bold text-h6 no-wrap" style="white-space: nowrap">CatálogoZap</span>
        </div>

        <q-space />

        <!-- Desktop Navigation -->
        <div class="gt-xs row items-center no-wrap q-gutter-xs">
          <q-btn flat no-caps no-wrap label="Loja Demo" to="/loja/doceria-demo" />
          <q-btn flat no-caps no-wrap label="Entrar" to="/login" />
          <q-btn unelevated no-caps no-wrap color="primary" label="Criar loja grátis" to="/register" rounded class="q-px-md" />
        </div>

        <!-- Mobile Navigation -->
        <div class="lt-sm row items-center no-wrap q-gutter-xs">
          <q-btn
            unelevated
            dense
            rounded
            no-caps
            no-wrap
            color="primary"
            label="Criar grátis"
            to="/register"
            class="q-px-md"
          />
          <q-btn flat round dense icon="menu" aria-label="Abrir menu">
            <q-menu anchor="bottom right" self="top right" style="min-width: 200px">
              <q-list padding>
                <q-item clickable v-close-popup to="/login">
                  <q-item-section avatar><q-icon name="login" color="primary" /></q-item-section>
                  <q-item-section class="text-weight-medium">Entrar no painel</q-item-section>
                </q-item>
                <q-item clickable v-close-popup to="/loja/doceria-demo">
                  <q-item-section avatar><q-icon name="visibility" color="grey-8" /></q-item-section>
                  <q-item-section>Ver Loja Demo</q-item-section>
                </q-item>
                <q-separator class="q-my-xs" />
                <q-item clickable v-close-popup to="/register">
                  <q-item-section avatar><q-icon name="rocket_launch" color="positive" /></q-item-section>
                  <q-item-section class="text-primary text-weight-bold">Criar loja grátis</q-item-section>
                </q-item>
              </q-list>
            </q-menu>
          </q-btn>
        </div>
      </q-toolbar>
    </q-header>

    <q-page-container>
      <q-page class="q-pa-md q-pa-sm-lg">
        <!-- Hero -->
        <section class="text-center q-py-lg q-py-sm-xl" style="max-width: 820px; margin: 0 auto">
          <q-badge
            color="green-1"
            text-color="positive"
            class="q-px-md q-py-xs text-caption text-sm-subtitle2 text-weight-medium q-mb-md"
            style="white-space: normal; line-height: 1.35"
            rounded
          >
            Catálogo Digital + Pedido Prontinho no WhatsApp
          </q-badge>
          <h1
            class="text-weight-bolder q-mt-none q-mb-md"
            :class="$q.screen.lt.sm ? 'text-h4' : 'text-h3'"
            style="line-height: 1.15"
          >
            Transforme seu WhatsApp em uma vitrine que vende sozinha
          </h1>
          <p class="text-subtitle1 text-grey-7 q-mb-lg">
            Chega de mandar foto solta e somar pedido na calculadora. Cadastre seus produtos em 2 minutos,
            compartilhe o link da sua loja e receba pedidos organizados com Pix Copia e Cola direto no WhatsApp.
          </p>
          <div class="row justify-center q-gutter-md">
            <q-btn
              unelevated
              rounded
              size="lg"
              color="primary"
              no-caps
              icon="rocket_launch"
              label="Criar meu catálogo grátis"
              to="/register"
            />
            <q-btn
              outline
              rounded
              size="lg"
              color="dark"
              no-caps
              icon="visibility"
              label="Ver Loja Demo"
              to="/loja/doceria-demo"
            />
          </div>
        </section>

        <!-- Features -->
        <section class="row q-col-gutter-md q-py-lg" style="max-width: 1040px; margin: 0 auto">
          <div v-for="feat in features" :key="feat.title" class="col-12 col-md-4">
            <q-card flat class="vz-card q-pa-lg full-height bg-white">
              <q-icon :name="feat.icon" color="primary" size="36px" class="q-mb-md" />
              <div class="text-h6 text-weight-bold q-mb-sm">{{ feat.title }}</div>
              <div class="text-body2 text-grey-7">{{ feat.desc }}</div>
            </q-card>
          </div>
        </section>

        <!-- Pricing -->
        <section class="q-py-xl" style="max-width: 1040px; margin: 0 auto">
          <div class="text-center q-mb-lg">
            <h2 class="text-h4 text-weight-bold q-ma-none">Preço simples, sem comissão por venda</h2>
            <p class="text-grey-7 q-mt-sm">Comece grátis e cresça no seu ritmo.</p>
          </div>
          <div class="row q-col-gutter-md">
            <div class="col-12 col-md-4">
              <q-card flat class="vz-card q-pa-lg bg-white full-height column justify-between">
                <div>
                  <div class="text-subtitle1 text-weight-bold text-grey-7">Plano Grátis</div>
                  <div class="text-h4 text-weight-bolder q-my-sm">R$ 0<span class="text-body2 text-grey-6">/mês</span></div>
                  <q-list dense class="q-mt-md">
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Até 10 produtos</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Pedidos ilimitados no WhatsApp</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Pix Copia e Cola automático</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="info_outline" color="grey-6" /></q-item-section><q-item-section class="text-grey-7">Com marca d'água CatálogoZap</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="lock" color="grey-5" /></q-item-section><q-item-section class="text-grey-6">Dashboard financeiro (somente Pro)</q-item-section></q-item>
                  </q-list>
                </div>
                <q-btn outline color="primary" no-caps rounded label="Começar grátis" to="/register" class="q-mt-lg full-width" />
              </q-card>
            </div>
            <div class="col-12 col-md-4">
              <q-card flat class="vz-card q-pa-lg bg-white full-height column justify-between" style="border: 2px solid #059669">
                <div>
                  <div class="row items-center justify-between">
                    <span class="text-subtitle1 text-weight-bold text-primary">Pro Mensal</span>
                    <q-badge color="primary" label="Mais escolhido" />
                  </div>
                  <div class="text-h4 text-weight-bolder q-my-sm">R$ 59,99<span class="text-body2 text-grey-6">/mês</span></div>
                  <q-list dense class="q-mt-md">
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Produtos ilimitados</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Dashboard financeiro completo</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Sem marca d'água no catálogo</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Ativação rápida via Pix</q-item-section></q-item>
                  </q-list>
                </div>
                <q-btn unelevated color="primary" no-caps rounded label="Criar conta e ativar Pro" to="/register" class="q-mt-lg full-width" />
              </q-card>
            </div>
            <div class="col-12 col-md-4">
              <q-card flat class="vz-card q-pa-lg bg-white full-height column justify-between" style="border: 1px solid #d1fae5">
                <div>
                  <div class="row items-center justify-between">
                    <span class="text-subtitle1 text-weight-bold text-dark">Pro Anual</span>
                    <q-badge color="amber-9" label="2 meses grátis" />
                  </div>
                  <div class="text-h4 text-weight-bolder q-my-sm">R$ 599,99<span class="text-body2 text-grey-6">/ano</span></div>
                  <div class="text-caption text-positive text-weight-bold q-mb-xs">Economize R$ 119,89 no ano</div>
                  <q-list dense class="q-mt-sm">
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Tudo do Plano Pro Mensal</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>12 meses sem se preocupar com renovação</q-item-section></q-item>
                    <q-item><q-item-section avatar><q-icon name="check" color="positive" /></q-item-section><q-item-section>Produtos ilimitados e Dashboard</q-item-section></q-item>
                  </q-list>
                </div>
                <q-btn outline color="primary" no-caps rounded label="Quero o plano anual" to="/register" class="q-mt-lg full-width" />
              </q-card>
            </div>
          </div>
        </section>
      </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
const features = [
  {
    icon: 'smartphone',
    title: 'Feito para celular',
    desc: 'Seu cliente abre o link direto do Instagram ou WhatsApp, sem baixar aplicativo nem criar senha.'
  },
  {
    icon: 'chat',
    title: 'Pedido formatado no Zap',
    desc: 'Você recebe a lista de itens, observações, endereço, troco e total certinho no seu WhatsApp.'
  },
  {
    icon: 'qr_code_2',
    title: 'Pix Copia e Cola na hora',
    desc: 'Gera automaticamente o código Pix com o valor exato do pedido para você receber mais rápido.'
  }
];
</script>
