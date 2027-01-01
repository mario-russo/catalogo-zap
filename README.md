# CatálogoZap (`catalogozap.app.br`) — Micro-SaaS de Catálogo Digital + Pedido no WhatsApp

MVP completo de catálogo digital multi-tenant com checkout direto para WhatsApp (`wa.me`) e geração automática de **Pix Copia e Cola (EMVCo BR Code)**.

> Para a visão funcional e de produto (sem termos técnicos), veja [projeto.md](./projeto.md).
> Para o manual completo de operação da VPS, segurança e backup/restore, veja [docs/README.md](./docs/README.md).

---

## Stack

- **Backend:** Java 21 + **Quarkus 4.0.2.1** (Maven Wrapper `./mvnw`, modo **Native Image** via Mandrel 25), PostgreSQL 17, Flyway, Hibernate ORM 8 (JPA 4.0), SmallRye JWT
- **Arquitetura:** Hexagonal (**Ports & Adapters**) + Clean Architecture + Domínio Rico (validado automaticamente por **ArchUnit**)
- **Frontend:** Vue 3 + **Quasar 2.36** (`@quasar/app-vite` 3.10 + Vite 8) + TypeScript strict + Pinia
- **Infra:** Nginx (Reverse Proxy + SPA + Gzip + Cache + Open Graph routing para bots do WhatsApp) + Docker Compose com limites de recursos

---

## Estrutura do Projeto

```text
venda-sass/
├── backend/
│   ├── Dockerfile                 # Build JVM (mais rápido para testes locais)
│   ├── Dockerfile.native          # Build Native Image (produção, ~32 MiB RAM, boot ~0.26s)
│   └── src/main/
│       ├── java/br/com/mariorusso/vendazap/
│       │   ├── domain/            # Java 21 puro (ZERO Quarkus/JPA/Jackson)
│       │   │   ├── model/         # Agregados e entidades ricas (Store, Product, Order...)
│       │   │   ├── vo/            # Value Objects imutáveis (Money, Slug, PhoneNumber...)
│       │   │   ├── policy/        # Regras puras (WhatsAppMessageFormatter, PixPayloadGenerator)
│       │   │   ├── exception/     # Exceções semânticas de domínio
│       │   │   ├── pagination/    # PageQuery (teto de size) e PageResult
│       │   │   └── port/
│       │   │       ├── in/        # Casos de uso (interfaces + Commands/Results)
│       │   │       └── out/       # Repositórios, TransactionPort, Security, FileStorage
│       │   ├── application/
│       │   │   └── service/       # Implementação pura dos casos de uso (ZERO framework)
│       │   └── infrastructure/
│       │       ├── config/        # UseCaseConfig (@Produces) e DemoDataSeeder
│       │       └── adapter/
│       │           ├── in/rest/   # Resources JAX-RS, RestDtos, ExceptionMapper, AuthContext
│       │           └── out/       # Persistence (JPA 4), Security (BCrypt/JWT), Storage
│       └── resources/
│           ├── db/migration/      # Migrations versionadas do Flyway (V1__, V2__...)
│           └── application.properties
├── frontend/
│   └── src/
│       ├── services/api.ts        # Cliente Axios tipado + DTOs + helpers
│       ├── stores/                # Pinia (auth.ts, cart.ts)
│       ├── utils/                 # Otimização de imagem via Canvas antes do upload
│       ├── layouts/               # AdminLayout.vue
│       └── pages/                 # Landing, Auth, StorefrontPage e páginas /admin/*
├── nginx/
│   ├── Dockerfile                 # Multi-stage: build Quasar + Nginx 1.27 Alpine
│   └── nginx.conf                 # SPA + proxy /api + /uploads + Open Graph para bots
├── docker-compose.yml             # Stack completa (PostgreSQL + Quarkus Native + Nginx)
└── projeto.md                     # Visão funcional/negócio do produto
```

---

## Como Rodar em Desenvolvimento

1. **Subir apenas o PostgreSQL (porta `5433` no host):**
   ```bash
   docker compose up -d postgres
   ```

2. **Subir o Backend (Quarkus Dev Mode com live reload):**
   ```bash
   cd backend
   ./mvnw quarkus:dev
   ```
   A aplicação sobe em `http://localhost:8080` e cria automaticamente a loja demo:
   - Vitrine: `/loja/doceria-demo`
   - Login Admin: `demo@vendazap.com.br` / `demo123`
   - Swagger UI: `http://localhost:8080/q/swagger-ui`

3. **Subir o Frontend (Quasar Dev Server com proxy para `:8080`):**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Acesse `http://localhost:9000`.

---

## Subir Stack Completa em Modo Nativo (Docker Compose)

1. **Gerar as chaves JWT em `secrets/` (pasta ignorada no Git):**
   ```bash
   ./scripts/generate-jwt-keys.sh
   ```
   O `docker-compose.yml` monta `./secrets` em modo somente-leitura e injeta `MP_JWT_VERIFY_PUBLICKEY_LOCATION` e `SMALLRYE_JWT_SIGN_KEY_LOCATION` via variáveis de ambiente.

2. **Subir os containers:**
   ```bash
   docker compose up -d --build
   ```

Acesse `http://localhost`.

**Segurança e limites configurados:**
- **Rate limit no Nginx (HTTP `429`):** `/api/auth/` (`10 req/min`, burst 10), criação de pedidos públicos (`10 req/min`, burst 5) e API geral (`30 req/s`, burst 40), usando `CF-Connecting-IP` quando atrás da Cloudflare.
- **Limites de recursos no `docker-compose.yml`:**
  - `vendazap-backend` (Quarkus Native): máx. `500M` RAM / `1.0` CPU (`-XX:MaximumHeapSizePercent=65`)
  - `vendazap-nginx` (Nginx + Quasar SPA): máx. `300M` RAM / `0.5` CPU
  - `vendazap-postgres` (PostgreSQL 17): máx. `512M` RAM / `1.0` CPU
- **Backup automático (`./scripts/backup.sh`):** gera `postgres.sql.gz` e `uploads.tar.gz` em `backups/` (ignorado no Git) com rotação de 14 dias. Para agendar todo dia às 03:00 na VPS via `crontab -e`:
  ```cron
  0 3 * * * /caminho/para/venda-sass/scripts/backup.sh >> /var/log/vendazap-backup.log 2>&1
  ```

*(Caso queira testar no celular rapidamente, exponha a porta `80` com Cloudflare Tunnel: `docker run --rm --network host cloudflare/cloudflared:latest tunnel --url http://localhost:80`. Obs.: para o preview de logo no WhatsApp funcionar, use um domínio próprio com HTTPS em vez de `*.trycloudflare.com`.)*

---

## Deploy em Produção na VPS (4 GB / 4 vCPUs + Cloudflare Named Tunnel + CI/CD)

A produção usa [docker-compose.prod.yml](./docker-compose.prod.yml) com **imagens pré-compiladas do GHCR** (zero build nativo na VPS) e **Cloudflare Named Tunnel** embutido (zero portas públicas abertas na VPS!).

### 1. Configurar GitHub Actions CI/CD
Os workflows já estão prontos em `.github/workflows/`:
- **[ci.yml](./.github/workflows/ci.yml):** roda em todo Pull Request (`./mvnw clean test` + `npm run typecheck && npm run build`).
- **[deploy.yml](./.github/workflows/deploy.yml):** em cada `push` na `main`, testa backend/frontend, compila e publica as imagens `vendazap-backend` (Quarkus Native) e `vendazap-nginx` (Quasar SPA) no `ghcr.io` e faz deploy automático via SSH na VPS.

Cadastre estes **Secrets** em *GitHub → Settings → Secrets and variables → Actions*:
- `VPS_HOST` — IP da sua VPS *(enquanto estiver vazio, o workflow publica as imagens no GHCR e pula o deploy SSH sem falhar)*
- `VPS_USER` — usuário SSH da VPS (ex.: `ubuntu` ou `mario`)
- `VPS_SSH_KEY` — chave privada SSH de acesso à VPS
- `VPS_APP_DIR` — diretório do projeto na VPS (ex.: `/opt/vendazap`)
- `VPS_PORT` — porta SSH (opcional, padrão `22`)
- `GHCR_READ_TOKEN` — Personal Access Token com permissão `read:packages` (caso o pacote no GHCR seja privado)

### 2. Preparação única da VPS (1ª vez)
```bash
sudo mkdir -p /opt/vendazap && sudo chown "$USER":"$USER" /opt/vendazap
git clone https://github.com/mario-russo/catalogo-zap.git /opt/vendazap
cd /opt/vendazap

# 1. Gerar chaves RSA JWT exclusivas de producao (fora do Git)
./scripts/generate-jwt-keys.sh

# 2. Configurar variaveis de ambiente
cp .env.example .env
nano .env   # preencha POSTGRES_PASSWORD forte, VENDAZAP_PUBLIC_BASE_URL e CLOUDFLARE_TUNNEL_TOKEN

# 3. Subir a stack inteira (Postgres + Quarkus Native + Nginx + Cloudflared)
docker compose -f docker-compose.prod.yml pull
docker compose -f docker-compose.prod.yml up -d
```

No painel **Cloudflare Zero Trust → Networks → Tunnels → Public Hostname**:
- Aponte o domínio `catalogozap.app.br` (e opcionalmente `www.catalogozap.app.br`) para o serviço **`http://nginx:80`**.
- No firewall da VPS (`ufw`), deixe **apenas a porta SSH** aberta — nem `80`, nem `443`, nem `8080`, nem `5432` precisam ficar expostas na internet!

### 3. Agendar Backup Diário na VPS (`crontab -e`)
```cron
0 3 * * * COMPOSE_FILE=docker-compose.prod.yml /opt/vendazap/scripts/backup.sh >> /var/log/vendazap-backup.log 2>&1
```

---

## Guia para Implementar Novas Funcionalidades

Toda nova funcionalidade deve seguir o fluxo abaixo de **dentro para fora** (Domínio → Aplicação → Infraestrutura → Testes → Frontend), preservando a arquitetura hexagonal, a performance e a compatibilidade com **Quarkus Native Image**.

### 1. Comece pelo Domínio Rico (`backend/.../domain/`)
- **Regra inegociável (garantida pelo `HexagonalArchitectureTest`):** nenhuma classe em `domain/` pode importar `io.quarkus.*`, `jakarta.*`, `org.hibernate.*`, `tools.jackson.*` ou `infrastructure.*`.
- Modele regras de negócio, invariantes e transições de estado nos **Agregados** (`domain/model/`) e **Value Objects** (`domain/vo/`). Nunca crie entidades anêmicas cheias de `set*()` com regra solta em Resource REST.
- Sempre represente valores monetários em centavos usando `Money` (nunca `double`/`float`).
- Lance exceções de domínio específicas (`InvalidDomainValueException` → `400`, `UnauthorizedException` → `401`, `ForbiddenOperationException` → `403`, `ResourceNotFoundException` → `404`, `ConflictException` → `409`, `BusinessRuleException` → `422`).
- Mantenha a formatação independente de locale/ICU (como em `Money.formatBrl()`) para o binário nativo ficar pequeno e previsível.

### 2. Defina as Portas (`domain/port/in/` e `domain/port/out/`)
- **Inbound Port (`domain/port/in/`):** crie ou estenda uma interface `*UseCase` usando `record` para Commands e Results.
- **Outbound Port (`domain/port/out/`):** defina os métodos de persistência/integração necessários.
- **Paginação obrigatória:** qualquer listagem que possa crescer (produtos, pedidos, cupons, clientes, movimentações) deve receber `PageQuery` e retornar `PageResult<T>` (o `PageQuery` já limita o tamanho máximo por página a `100`).

### 3. Implemente o Caso de Uso (`application/service/`)
- **Regra inegociável (garantida pelo `HexagonalArchitectureTest`):** `application/` também é Java 21 puro (sem `@ApplicationScoped`, `@Inject` ou `@Transactional`).
- Controle transações explicitamente via `TransactionPort.runInTransaction(...)` apenas nas operações de escrita.
- **Nunca** execute chamadas HTTP externas ou upload/gravação de arquivos dentro de `TransactionPort.runInTransaction(...)` para não segurar conexão do pool do banco.
- **Isolamento multi-tenant obrigatório:** toda operação por `id` no painel admin deve validar `assertBelongsTo(storeId)` antes de retornar ou alterar dados.

### 4. Evolua o Banco, Índices e Persistência (`db/migration/` e `infrastructure/adapter/out/persistence/`)
- **Flyway:** nunca edite uma migration já existente (`V1__initial_schema.sql`). Crie sempre uma nova migration sequencial (`V2__descricao_curta.sql`, `V3__...`).
- **Schema validation:** mantenha as entidades JPA (`infrastructure/adapter/out/persistence/entity/`) 100% alinhadas com o SQL (`quarkus.hibernate-orm.schema-management.strategy=validate`).
- **Indexação desde o dia 1:**
  - Crie índices compostos acompanhando os filtros e ordenações das queries reais (ex.: `(store_id, created_at DESC)`).
  - Use **índices parciais** (`WHERE ...`) quando a vitrine pública consultar apenas um subconjunto (ex.: itens ativos).
  - Use índice **GIN `pg_trgm`** em colunas com busca `ILIKE '%termo%'`.
- **Performance e JPA 4.0 (zero warnings):**
  - Evite N+1 usando buscas em lote (`WHERE id IN :ids`) ou `JOIN FETCH`.
  - Em listagens paginadas de entidades com coleções (`@OneToMany`), faça **paginação em 2 etapas** (como em `OrderRepositoryAdapter.findPageByStore`): primeiro pagine apenas os `UUID` via índice e depois faça `LEFT JOIN FETCH` só nos IDs da página.
  - Para `UPDATE`/`DELETE` em lote no JPA 4.0, use `em.createStatement(...).execute()` (não `executeUpdate()`).
  - Para queries nativas, passe sempre o tipo de retorno: `em.createNativeQuery(sql, Long.class)` ou `Object[].class`.
  - Em operações concorrentes críticas (como sequencial de pedidos ou futura baixa de estoque), prefira `UPDATE ... WHERE ... RETURNING ...` atômico no PostgreSQL.

### 5. Conecte o CDI, Endpoints REST e Native Image (`infrastructure/`)
- **Wiring CDI:** exponha novos casos de uso em `infrastructure/config/UseCaseConfig.java` via `@Produces @ApplicationScoped`.
- **Segurança multi-tenant no REST:** em rotas `/api/admin/**`, obtenha sempre o `storeId` do JWT via `AuthenticatedStoreContext.currentStoreId()` — nunca aceite `storeId` vindo do body/query do cliente.
- **Regras obrigatórias para Quarkus Native Image:**
  - Todo novo DTO (`record`) em `RestDtos.java` **precisa** ser adicionado em `@RegisterForReflection(targets = { ... })`.
  - Retorne tipos explícitos nos Resources (`RestResponse<RestDtos.MeuDto>` ou `RestDtos.MeuDto`), evitando `Response` sem tipo genérico.
  - Se adicionar novos arquivos estáticos em `src/main/resources/` lidos em runtime (chaves, templates, JSON), registre o padrão em `quarkus.native.resources.includes` no `application.properties`.
  - Não use bibliotecas baseadas em reflexão dinâmica ou proxy runtime sem extensão oficial do Quarkus.

### 6. Escreva os Testes (`backend/src/test/`)
- **Testes de Unidade (`domain/` e `application/`):** teste invariantes dos novos VOs/Agregados e regras dos casos de uso usando JUnit 5 + AssertJ + Mockito (rodam em milissegundos, sem subir Quarkus).
- **Arquitetura (`HexagonalArchitectureTest`):** garante automaticamente que nenhum import de framework vazou para `domain/` ou `application/`.
- **Testes de Integração (`VendaZapIntegrationTest` + `VendaZapNativeIT`):**
  - Adicione os novos cenários em `VendaZapIntegrationTest` (cobrindo sucesso, paginação/filtro, bloqueio multi-tenant `403` e erro de regra de negócio `422`).
  - Como `VendaZapNativeIT` (`@QuarkusIntegrationTest`) estende `VendaZapIntegrationTest`, qualquer cenário adicionado passa a ser validado automaticamente também no **binário nativo**!

### 7. Implemente o Frontend Quasar (`frontend/src/`)
- Adicione interfaces TypeScript em `src/services/api.ts` espelhando exatamente os DTOs do backend.
- Use sempre o alias `@/` para imports internos (padrão do `@quasar/app-vite` v3) e `import.meta.env` no lugar de `process.env`.
- Para novos uploads de imagem, passe o arquivo por `optimizeImageForUpload` (`src/utils/imageOptimize.ts`).
- Na vitrine pública (`StorefrontPage.vue`), use `var(--q-primary)` para respeitar a cor dinâmica da loja e garanta boa experiência tanto no mobile quanto no desktop.

---

## Checklist de Validação Antes de Subir Alterações

```bash
# 1. Backend — compilação sem warnings + testes de unidade, ArchUnit e integração (PostgreSQL real)
cd backend && ./mvnw clean test

# 2. Frontend — checagem estrita de TypeScript + build SPA de produção
cd ../frontend && npm run typecheck && npm run build

# 3. Backend Nativo — compila binário Mandrel 25 e roda VendaZapNativeIT (antes de release/deploy)
cd ../backend && ./mvnw verify -Dnative

# 4. Stack completa no Docker (Nginx + Quasar + Quarkus Native + PostgreSQL)
cd .. && docker compose up -d --build
```
