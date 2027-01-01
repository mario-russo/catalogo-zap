# Guia de Segurança da VPS e da Aplicação

Checklist prático para blindar o servidor Linux, o Cloudflare e as credenciais do **CatálogoZap** em produção.

---

## 1. Hardening do Linux na VPS (Fazer na 1ª Configuração)

### Firewall (`ufw`) — Nenhuma Porta Web ou de Banco Aberta
Como o tráfego externo entra 100% pelo **Cloudflare Named Tunnel** (conexão de saída feita pelo container `cloudflared`), **nenhuma porta de entrada além do SSH precisa ficar aberta**:

```bash
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow OpenSSH
sudo ufw enable
sudo ufw status verbose
```

> **Por que isso é crítico:** mantendo a porta `80` fechada na internet (e mapeada em `127.0.0.1:80:80` no `docker-compose.prod.yml`), ninguém consegue acessar o Nginx diretamente nem forjar o header `CF-Connecting-IP` usado no rate limit.

### SSH Somente com Chave (Sem Senha e Sem Root)
1. Primeiro, **garanta que você consegue logar com sua chave SSH** usando um usuário não-root (ex.: `ubuntu` ou `mario`) com `sudo`.
2. Edite `/etc/ssh/sshd_config`:
   ```text
   PermitRootLogin no
   PasswordAuthentication no
   PubkeyAuthentication yes
   ```
3. Valide e recarregue sem derrubar sua sessão atual:
   ```bash
   sudo sshd -t && sudo systemctl reload ssh
   ```
4. **Antes de fechar o terminal atual**, abra um segundo terminal e confirme que o login por chave funciona.

### Proteção Contra Força Bruta (`fail2ban`) e Patches Automáticos
```bash
sudo apt update && sudo apt install -y fail2ban unattended-upgrades
sudo systemctl enable --now fail2ban
sudo dpkg-reconfigure -plow unattended-upgrades
```

---

## 2. Gestão de Segredos e Chaves

- **Chaves JWT exclusivas da VPS:** rode `./scripts/generate-jwt-keys.sh` dentro de `/opt/vendazap` na VPS. **Nunca** reutilize as chaves de desenvolvimento de `backend/src/main/resources/keys/`.
- **Permissões restritas:**
  ```bash
  chmod 600 /opt/vendazap/.env
  chmod 700 /opt/vendazap/secrets
  chmod 600 /opt/vendazap/secrets/privateKey.pem
  chmod 644 /opt/vendazap/secrets/publicKey.pem
  ```
- **Senha forte no PostgreSQL:** gere com `openssl rand -base64 32` e coloque em `POSTGRES_PASSWORD` no `.env`.
- **Nunca commite** `.env`, `secrets/` ou `backups/` (todos já estão no `.gitignore`).
- **Rotação de chaves JWT (se algum dia suspeitar de vazamento):** basta rodar `./scripts/generate-jwt-keys.sh` novamente e reiniciar o `backend` (`docker compose -f docker-compose.prod.yml restart backend`). Todos os tokens antigos ficam inválidos na hora.

---

## 3. Configurações Recomendadas na Cloudflare

No painel da Cloudflare para `catalogozap.app.br`:
- **SSL/TLS → Overview:** modo **Full** (ou **Full (Strict)**).
- **SSL/TLS → Edge Certificates:** ativar **Always Use HTTPS** e **Minimum TLS Version: 1.2**.
- **Zero Trust → Networks → Tunnels:** Public Hostname `catalogozap.app.br` apontando para `http://nginx:80`.
- **WAF (opcional anti-bot gratuito):** se notar bots criando lojas falsas em massa, crie uma regra WAF em *Security → WAF → Custom rules* aplicando **Managed Challenge** para `POST` com URI `/api/auth/register`.

---

## 4. Camadas de Segurança Já Ativas no Código

| Camada | Proteção implementada |
| :--- | :--- |
| **Autenticação** | JWT RS256 (chaves montadas somente leitura via `/etc/vendazap/secrets`), TTL 12h, BCrypt com `char[]` zerado da memória, proteção contra enumeração de e-mail por tempo de resposta |
| **Autorização** | `@RolesAllowed("MERCHANT")` em `/api/admin/*` com `storeId` extraído exclusivamente do JWT; `@RolesAllowed("SUPER_ADMIN")` + revalidação em tempo real contra `PLATFORM_ADMIN_EMAILS` + log `AUDIT` em `/api/platform/*` |
| **Banco de dados** | 100% queries parametrizadas (sem SQL Injection), idempotência de pedidos com `pg_advisory_xact_lock` + índice único parcial, Postgres sem porta publicada em produção |
| **Nginx & Headers** | `server_tokens off`, CSP restritivo (`script-src 'self'`, `object-src 'none'`), `X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`, rate limit por `CF-Connecting-IP` (case-insensitive) em auth, pedidos, uploads e API geral |
| **Uploads** | Limite pré-leitura de 5 MB, validação real de magic bytes (PNG/JPG/WebP), nome aleatório UUID, proteção contra Path Traversal e bloqueio de URLs externas/de outras lojas (`StoreImagePath`) |
| **Open Graph & Erros** | `og:url` / `og:image` fixados em `VENDAZAP_PUBLIC_BASE_URL` (impede Host Header Injection), `escapeHtml`, OpenAPI/Swagger desativados em `%prod` e `GenericExceptionMapper` sem vazamento de stack trace |
| **Containers** | `no-new-privileges:true`, `cap_drop: [ALL]`, limites rígidos de CPU/RAM e rotação de logs JSON (`10m x 3`) |
