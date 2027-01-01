# Guia de Releases, Versionamento e Imagens Docker

O **CatálogoZap** usa **Release explícita por Tag SemVer (`v*.*.*`)**, separando completamente o desenvolvimento do dia a dia da publicação em produção.

---

## 1. Como funciona o CI/CD agora

| Evento | Workflow | O que acontece | Tempo médio |
| :--- | :--- | :--- | :---: |
| `git push` na `main` ou Pull Request | [ci.yml](../.github/workflows/ci.yml) | Roda testes do backend (JVM + Postgres 17 + ArchUnit) e `typecheck + build` do frontend. **Ignora `docs/` e `*.md`**. Não altera produção. | ~1–2 min |
| `git push origin v1.1.0` (Tag SemVer) | [deploy.yml](../.github/workflows/deploy.yml) | Roda testes, compila Quarkus Native + Quasar/Nginx, publica tags imutáveis no GHCR (`v1.1.0`, `sha-...`, `latest`), cria a **GitHub Release** com changelog e atualiza a VPS fixando `IMAGE_TAG=v1.1.0`. | ~5–10 min |

---

## 2. Regra de Versionamento Semântico (SemVer)

Use o formato `vMAJOR.MINOR.PATCH`:
- **PATCH (`v1.0.1`):** correções de bugs ou ajustes visuais pequenos sem novas funcionalidades.
- **MINOR (`v1.1.0`):** funcionalidades novas compatíveis (ex.: Planos + QR Code Pix + Super Admin).
- **MAJOR (`v2.0.0`):** mudanças estruturais grandes ou quebra de compatibilidade.

---

## 3. Passo a Passo para Publicar uma Nova Release

### 1) Desenvolva e valide na `main`
```bash
git add .
git commit -m "feat: planos pro com pix manual e painel super admin"
git push origin main
```
Aguarde o workflow **CI — Testes** ficar verde no GitHub.

### 2) (Se houver migration Flyway nova) Faça backup na VPS antes
```bash
ssh seu-usuario@IP-DA-VPS "COMPOSE_FILE=docker-compose.prod.yml /opt/vendazap/scripts/backup.sh"
```

### 3) Crie e envie a Tag da Release
```bash
# Exemplo para a primeira versão estável com planos e idempotência:
git tag -a v1.1.0 -m "v1.1.0 - Idempotencia de pedidos, Planos Pro/Anual com Pix e Super Admin"
git push origin v1.1.0
```

O GitHub Actions vai automaticamente:
1. Rodar todos os testes de backend e frontend.
2. Publicar no GHCR:
   - `ghcr.io/mario-russo/vendazap-backend:v1.1.0` (e `sha-...`, `latest`)
   - `ghcr.io/mario-russo/vendazap-nginx:v1.1.0` (e `sha-...`, `latest`)
3. Criar a **GitHub Release `CatálogoZap v1.1.0`** com o changelog automático dos commits desde a última tag.
4. (Se `VPS_HOST` estiver configurado) Atualizar `IMAGE_TAG=v1.1.0` no `.env` da VPS, puxar as imagens e reiniciar os containers.

> **Se você atualiza a VPS manualmente (sem SSH no Actions):**
> ```bash
> cd /opt/vendazap
> sed -i 's/^IMAGE_TAG=.*/IMAGE_TAG=v1.1.0/' .env
> docker compose -f docker-compose.prod.yml pull
> docker compose -f docker-compose.prod.yml up -d --remove-orphans
> docker image prune -f
> ```

---

## 4. Rollback Rápido (Voltar para uma Tag Estável)

Se a versão `v1.2.0` apresentar qualquer problema em produção, você volta para a `v1.1.0` estável em **10 segundos** (sem esperar 10 minutos de build!):

```bash
cd /opt/vendazap
sed -i 's/^IMAGE_TAG=.*/IMAGE_TAG=v1.1.0/' .env
docker compose -f docker-compose.prod.yml pull backend nginx
docker compose -f docker-compose.prod.yml up -d backend nginx
docker logs vendazap-backend --tail 30
```

> **Dica de ouro:** mantenha sempre migrations Flyway **aditivas** (adicionar colunas/índices novos, nunca remover colunas em uso na mesma release). Assim a imagem antiga (`v1.1.0`) continua rodando perfeitamente com o banco já migrado!

---

## 5. Boas Práticas de Higiene de Imagens

- **Consultar qual versão está rodando agora na VPS:**
  ```bash
  docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Status}}"
  ```
- **Limpar imagens antigas na VPS** (libera disco automaticamente):
  ```bash
  docker image prune -f
  ```
- **Limpar versões antigas no GHCR (mensalmente):**
  - Acesse `https://github.com/mario-russo?tab=packages`.
  - Em `vendazap-backend` e `vendazap-nginx` → **Package versions**:
    - **Mantenha sempre as últimas 3 a 5 tags `v*.*.*` estáveis** (para rollback rápido).
    - Pode apagar versões `untagged` antigas que não possuem mais tag associada.
