# Guia de Backup e Restore (Recuperação de Desastres)

> **Regra prática:** backup que mora só dentro da mesma VPS **não** protege contra falha de disco ou perda do servidor. E backup que nunca foi testado em restore é apenas esperança.

---

## 1. Backup Automático Diário na VPS

O script [../scripts/backup.sh](../scripts/backup.sh) gera, em cada execução, uma pasta `backups/AAAA-MM-DD_HH-MM-SS/` contendo:
- `postgres.sql.gz` — dump completo comprimido do banco PostgreSQL.
- `uploads.tar.gz` — todas as fotos de produtos e logos enviadas pelos lojistas.
- Retenção automática dos últimos **14 dias** (`RETENTION_DAYS=14`).

### Rodar manualmente (antes de qualquer deploy importante)
```bash
cd /opt/vendazap
COMPOSE_FILE=docker-compose.prod.yml ./scripts/backup.sh
```

### Agendar todo dia às 03:00 (`crontab -e`)
```cron
0 3 * * * COMPOSE_FILE=docker-compose.prod.yml /opt/vendazap/scripts/backup.sh >> /var/log/vendazap-backup.log 2>&1
```

Confira o log do backup na manhã seguinte:
```bash
tail -n 30 /var/log/vendazap-backup.log
```

---

## 2. Cópia Externa (Fora da VPS)

Escolha pelo menos **uma** das duas opções abaixo:

### Opção A — Cloudflare R2 (Recomendado: 10 GB grátis/mês, automático)
1. No painel da Cloudflare, vá em **R2 Object Storage** → crie um bucket privado chamado `catalogozap-backups` e gere um API Token com permissão de escrita nesse bucket.
2. Na VPS, instale e configure o `rclone`:
   ```bash
   sudo apt install -y rclone
   rclone config
   # Crie um remote chamado "r2" do tipo "s3", provider "Cloudflare", usando Access Key + Secret Key + Endpoint do R2
   ```
3. Agende o sync diário às 03:15 (`crontab -e`), logo após o backup das 03:00:
   ```cron
   15 3 * * * rclone sync /opt/vendazap/backups r2:catalogozap-backups >> /var/log/vendazap-backup-r2.log 2>&1
   ```

### Opção B — Copiar para o seu PC pessoal via `rsync`
No seu PC Linux (pode rodar 1 vez por semana):
```bash
mkdir -p ~/backups-catalogozap
rsync -avz --progress seu-usuario@IP-DA-VPS:/opt/vendazap/backups/ ~/backups-catalogozap/
```

---

## 3. Como Fazer Restore Completo (Passo a Passo)

Use este procedimento para **testar seu backup** ou para **recuperar o sistema** em caso de desastre (substitua `<PASTA>` pela data do backup, ex.: `2027-01-01_03-00-01`).

### 3.1. Restaurar o PostgreSQL (`postgres.sql.gz`)
1. Pare o `backend` temporariamente para não haver conexões gravando durante o restore:
   ```bash
   cd /opt/vendazap
   docker compose -f docker-compose.prod.yml stop backend
   ```
2. Recrie o schema limpo e restaure o dump:
   ```bash
   source .env

   # Limpa o banco atual e recria vazio
   docker compose -f docker-compose.prod.yml exec -T postgres \
     psql -U "${POSTGRES_USER:-vendazap}" -d "${POSTGRES_DB:-vendazap}" \
     -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"

   # Restaura o backup comprimido
   gunzip -c backups/<PASTA>/postgres.sql.gz | \
     docker compose -f docker-compose.prod.yml exec -T postgres \
     psql -U "${POSTGRES_USER:-vendazap}" -d "${POSTGRES_DB:-vendazap}"
   ```
3. Suba o `backend` novamente e confira os logs:
   ```bash
   docker compose -f docker-compose.prod.yml start backend
   docker logs vendazap-backend --tail 30
   ```

### 3.2. Restaurar as Imagens (`uploads.tar.gz`)
```bash
cd /opt/vendazap
docker compose -f docker-compose.prod.yml exec -T backend sh -c "rm -rf /var/www/uploads/*"
docker compose -f docker-compose.prod.yml exec -T backend tar -xzf - -C /var/www/uploads < backups/<PASTA>/uploads.tar.gz
```

*(Usamos o container `backend` porque o volume `vendazap_uploads` está montado como leitura/escrita nele e somente leitura `:ro` no `nginx`.)*

### 3.3. Validar após o Restore
```bash
# Confirmar contagem de lojas e pedidos restaurados
source .env
docker compose -f docker-compose.prod.yml exec -T postgres \
  psql -U "${POSTGRES_USER:-vendazap}" -d "${POSTGRES_DB:-vendazap}" \
  -c "SELECT (SELECT COUNT(*) FROM stores) AS lojas, (SELECT COUNT(*) FROM products) AS produtos, (SELECT COUNT(*) FROM orders) AS pedidos;"
```
Abra `https://catalogozap.app.br` e verifique se uma vitrine carrega com fotos e se o login no painel funciona normalmente.

---

## 4. Migração para uma Nova VPS (Se Precisar Trocar de Servidor)

1. Na VPS nova, clone o repositório em `/opt/vendazap`, copie o `.env` e a pasta `secrets/` (ou gere chaves novas com `./scripts/generate-jwt-keys.sh`).
2. Copie a última pasta de backup (`postgres.sql.gz` + `uploads.tar.gz`).
3. Suba primeiro só o banco (`docker compose -f docker-compose.prod.yml up -d postgres`), faça o restore do banco (passo 3.1), suba o restante (`docker compose -f docker-compose.prod.yml up -d`) e restaure os uploads (passo 3.2).
4. Como o domínio usa **Cloudflare Named Tunnel**, basta usar o mesmo `CLOUDFLARE_TUNNEL_TOKEN` no `.env` da VPS nova (e desligar o `cloudflared` da antiga) — **zero propagação de DNS**!
