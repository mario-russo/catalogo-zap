# VendaZap — Micro-SaaS de Catálogo Digital + Pedido no WhatsApp

MVP completo de catálogo digital multi-tenant com checkout direto para WhatsApp (`wa.me`) e geração automática de **Pix Copia e Cola (EMVCo BR Code)**.

## Stack

- **Backend:** Java 21 + **Quarkus 4.0.2.1** (Maven Wrapper `./mvnw`), PostgreSQL 17, Flyway, Hibernate ORM 8, SmallRye JWT
- **Arquitetura:** Hexagonal (**Ports & Adapters**) + Clean Architecture + Domínio Rico (validado por **ArchUnit**)
- **Frontend:** Vue 3 + **Quasar 2.36** (`@quasar/app-vite` 3.10) + TypeScript + Pinia
- **Infra:** Nginx (Reverse Proxy + SPA + Gzip + Cache + Open Graph routing para bots do WhatsApp) + Docker Compose

## Como rodar em desenvolvimento

1. **Subir o PostgreSQL:**
   ```bash
   docker compose up -d postgres
   ```

2. **Subir o Backend (Quarkus Dev Mode):**
   ```bash
   cd backend
   ./mvnw quarkus:dev
   ```
   A aplicação sobe em `http://localhost:8080` e cria automaticamente uma loja demo:
   - Vitrine: `/loja/doceria-demo`
   - Login Admin: `demo@vendazap.com.br` / `demo123`

3. **Subir o Frontend (Quasar):**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Acesse `http://localhost:9000`.

## Rodar testes do Backend

### Modo JVM (Unidade + ArchUnit + Integração PostgreSQL real)
```bash
cd backend
./mvnw test
```

### Modo Nativo (compila executável nativo via Mandrel/Docker e roda `VendaZapNativeIT`)
```bash
cd backend
./mvnw verify -Dnative
```

## Subir stack completa em Modo Nativo (PostgreSQL + Quarkus Native + Quasar + Nginx)

```bash
docker compose up --build
```
Acesse `http://localhost` *(o `Dockerfile` JVM continua disponível em `backend/Dockerfile` caso queira build rápido sem compilação nativa)*.
