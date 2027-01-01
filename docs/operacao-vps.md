# Manual de Operação da VPS em Produção

Este guia cobre o dia a dia para manter o **CatálogoZap** (`https://catalogozap.app.br`) estável, rápido e fácil de recuperar em caso de incidente.

---

## 1. Regra de Ouro: Nunca Desenvolva Dentro da VPS

O servidor de produção deve ser tratado como **ambiente imutável**:

```text
Seu PC (código + testes locais)
   └──▶ git push na main
           └──▶ GitHub Actions (testa JVM/Postgres + build Quarkus Native + build Quasar/Nginx)
                   └──▶ Publica imagens prontas no GHCR (ghcr.io/mario-russo/...)
                           └──▶ VPS apenas puxa as imagens e reinicia (pull + up -d)
```

Na VPS existem apenas **4 itens de estado** que não estão no Git:
1. `/opt/vendazap/.env` — senhas, token do Cloudflare Tunnel, e-mail de Super Admin e chave Pix da plataforma (`chmod 600 .env`).
2. `/opt/vendazap/secrets/` — chaves RSA exclusivas de produção (`privateKey.pem` e `publicKey.pem`).
3. Volume Docker `vendazap_pgdata` — banco de dados PostgreSQL 17.
4. Volume Docker `vendazap_uploads` — fotos de produtos e logos das lojas.

---

## 2. Variáveis de Ambiente Essenciais (`.env` na VPS)

Confira o modelo completo em [../.env.example](../.env.example). Os campos críticos em produção são:

```env
GHCR_OWNER=mario-russo
IMAGE_TAG=latest

POSTGRES_DB=vendazap
POSTGRES_USER=vendazap
POSTGRES_PASSWORD=<senha-forte-32-caracteres>

VENDAZAP_PUBLIC_BASE_URL=https://catalogozap.app.br
VENDAZAP_SEED_DEMO=false

CLOUDFLARE_TUNNEL_TOKEN=<token-do-named-tunnel>

# Super Admin + Cobrança Manual via Pix (Plano Pro)
PLATFORM_ADMIN_EMAILS=seu-email@exemplo.com
PLATFORM_PIX_KEY=+5521999998888
PLATFORM_PIX_NAME=CATALOGOZAP
PLATFORM_WHATSAPP=21999998888
```

> Sempre que alterar qualquer variável do `.env`, recrie o container afetado para recarregar o ambiente:
> ```bash
> docker compose -f docker-compose.prod.yml up -d backend
> ```
> *(Alterar `PLATFORM_ADMIN_EMAILS` também exige fazer logout e login novamente no site para gerar um novo JWT com a role `SUPER_ADMIN`.)*

---

## 3. Deploy Seguro e Migrations (Flyway)

### Antes de publicar uma release com migration nova (`V4__...`, `V5__...`)
1. **Rode um backup manual na VPS antes do deploy:**
   ```bash
   COMPOSE_FILE=docker-compose.prod.yml /opt/vendazap/scripts/backup.sh
   ```
2. **Mantenha migrations sempre aditivas:**
   - Nunca altere uma migration já aplicada (`V1`, `V2`, `V3`).
   - Prefira adicionar colunas/índices opcionais em vez de remover colunas na mesma release. Assim, se precisar de rollback, a imagem anterior continua compatível com o banco.

### Deploy manual (caso não use SSH automático do Actions)
```bash
cd /opt/vendazap
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d --remove-orphans
docker image prune -f
docker compose -f docker-compose.prod.yml ps
```

---

## 4. Rollback em Emergência (Voltar Versão em 10 Segundos)

O workflow [../.github/workflows/deploy.yml](../.github/workflows/deploy.yml) publica toda build com **duas tags** no GHCR:
- `latest`
- `sha-<7-digitos-do-commit>` (ex.: `sha-a1b2c3d`)

Se uma atualização nova apresentar erro em produção:
1. Pegue os 7 primeiros caracteres do commit anterior estável no GitHub (ex.: `a1b2c3d`).
2. Na VPS, altere no `.env`:
   ```env
   IMAGE_TAG=sha-a1b2c3d
   ```
3. Puxe e suba a versão anterior:
   ```bash
   cd /opt/vendazap
   docker compose -f docker-compose.prod.yml pull backend nginx
   docker compose -f docker-compose.prod.yml up -d backend nginx
   ```
4. Depois de corrigir o problema no código e dar novo `git push`, volte `IMAGE_TAG=latest` no `.env`.

---

## 5. Monitoramento Leve (Sem Gastar RAM da VPS)

### Alerta externo gratuito (Uptime)
Cadastre `https://catalogozap.app.br` em um monitor gratuito como **UptimeRobot** ou **Better Stack**:
- Checa o site a cada 5 minutos de fora da sua rede.
- Envia alerta imediato por e-mail/Telegram/push se o domínio ficar fora do ar.

### Comandos de Raio-X na VPS (Dia a Dia)
```bash
# 1. Status dos 4 containers (devem estar "Up" e postgres "healthy")
docker compose -f docker-compose.prod.yml ps

# 2. Consumo real de CPU e RAM (backend nativo costuma ficar entre 35–100 MiB)
docker stats --no-stream

# 3. Logs ao vivo do backend (mostra Flyway, erros 500 e logs AUDIT do Super Admin)
docker logs -f --tail 100 vendazap-backend

# 4. Filtrar somente auditoria de ativações/rebaixamentos de planos
docker logs vendazap-backend 2>&1 | grep "AUDIT "

# 5. Logs do Nginx (requisições, erros 429 de rate limit, 5xx)
docker logs --tail 100 vendazap-nginx

# 6. Logs do túnel Cloudflare (confirmar conexão ativa)
docker logs --tail 50 vendazap-cloudflared

# 7. Espaço em disco do sistema e do Docker
df -h && docker system df
```

---

## 6. Rotina Semanal de 2 Minutos

1. **Disco livre (`df -h`):** mantenha sempre **mais de 20% livre**. Se o disco chegar a 100%, o PostgreSQL para de gravar.
2. **Backups (`ls -lh /opt/vendazap/backups/`):** confirme que as pastas da madrugada estão sendo criadas com `postgres.sql.gz` e `uploads.tar.gz` não vazios.
3. **Renovações de clientes:** abra `https://catalogozap.app.br/admin/platform` no celular, filtre por **Vencendo (5d)** e envie lembrete pelo link do WhatsApp.
4. **Limpeza de imagens antigas** (caso faça deploys manuais):
   ```bash
   docker image prune -f
   ```

---

## 7. Quando Pensar em Escalar?

Não perca tempo nem dinheiro migrando para Kubernetes/múltiplos servidores cedo demais. Sua VPS de **4 GB RAM / 4 vCPUs** com Quarkus Native segura dezenas a centenas de lojistas com folga.

Sinais reais de que está na hora de escalar (upgrade vertical primeiro — ex.: 8 GB / 4–8 vCPUs):
- `docker stats` mostrando **PostgreSQL** ou **Backend** acima de **70% de CPU constante** em horários normais.
- Uso de disco acima de **75%** (nesse caso, considere mover `/uploads` para Cloudflare R2 ou aumentar o volume).
- Mais de **300–500 lojas ativas simultaneamente** exigindo alta disponibilidade (2 réplicas).
