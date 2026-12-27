#!/usr/bin/env bash
set -euo pipefail

# Uso manual: ./scripts/backup.sh
# Crontab (todo dia as 03:00):
#   0 3 * * * /caminho/para/venda-sass/scripts/backup.sh >> /var/log/vendazap-backup.log 2>&1

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKUP_ROOT="${BACKUP_ROOT:-$ROOT_DIR/backups}"
RETENTION_DAYS="${RETENTION_DAYS:-14}"
TIMESTAMP="$(date +%Y-%m-%d_%H-%M-%S)"
TARGET_DIR="$BACKUP_ROOT/$TIMESTAMP"

mkdir -p "$TARGET_DIR"

echo "[$TIMESTAMP] Iniciando backup do VendaZap..."

cd "$ROOT_DIR"

# 1. Dump comprimido do PostgreSQL
docker compose exec -T postgres pg_dump -U "${POSTGRES_USER:-vendazap}" "${POSTGRES_DB:-vendazap}" \
  | gzip -9 > "$TARGET_DIR/postgres.sql.gz"

# 2. Backup dos uploads (fotos de produtos e logos)
docker compose exec -T nginx tar -czf - -C /var/www/uploads . > "$TARGET_DIR/uploads.tar.gz"

# 3. Limpeza automática de backups antigos
find "$BACKUP_ROOT" -mindepth 1 -maxdepth 1 -type d -mtime +"$RETENTION_DAYS" -exec rm -rf {} +

echo "[$TIMESTAMP] Backup concluido em: $TARGET_DIR"
ls -lh "$TARGET_DIR"

# Opcional — enviar para Cloudflare R2 / S3 (requer rclone configurado):
# rclone copy "$TARGET_DIR" "r2:vendazap-backups/$TIMESTAMP"
