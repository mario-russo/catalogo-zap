#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SECRETS_DIR="$ROOT_DIR/secrets"

mkdir -p "$SECRETS_DIR"
chmod 700 "$SECRETS_DIR"

TMP_KEY="$SECRETS_DIR/rsaPrivateKey.tmp.pem"
openssl genrsa -out "$TMP_KEY" 2048
openssl pkcs8 -topk8 -nocrypt -inform pem -in "$TMP_KEY" -outform pem -out "$SECRETS_DIR/privateKey.pem"
openssl rsa -pubout -in "$TMP_KEY" -out "$SECRETS_DIR/publicKey.pem"
rm -f "$TMP_KEY"

chmod 600 "$SECRETS_DIR/privateKey.pem"
chmod 644 "$SECRETS_DIR/publicKey.pem"

echo "Chaves JWT geradas em: $SECRETS_DIR"
echo "  - $SECRETS_DIR/privateKey.pem"
echo "  - $SECRETS_DIR/publicKey.pem"
