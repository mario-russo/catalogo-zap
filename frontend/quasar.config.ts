import { defineConfig } from '#q-app';

export default defineConfig(() => {
  return {
    boot: [],
    css: ['app.scss'],
    extras: ['roboto-font', 'material-icons'],

    build: {
      target: {
        browser: ['es2022', 'firefox115', 'chrome115', 'safari14'],
        node: 'node20'
      },
      vueRouterMode: 'history',
      typescript: {
        strict: true,
        vueShim: true
      }
    },

    devServer: {
      port: 9000,
      open: false,
      proxy: {
        '/api': {
          target: 'http://localhost:8080',
          changeOrigin: true
        },
        '/uploads': {
          target: 'http://localhost:8080',
          changeOrigin: true
        }
      }
    },

    framework: {
      config: {
        brand: {
          primary: '#059669',
          secondary: '#0f172a',
          accent: '#10b981',
          positive: '#16a34a',
          negative: '#dc2626',
          warning: '#d97706',
          info: '#0284c7'
        },
        notify: {
          position: 'top',
          timeout: 3000
        }
      },
      iconSet: 'material-icons',
      lang: 'pt-BR',
      plugins: ['Notify', 'Dialog', 'Loading']
    },

    animations: []
  };
});
