# Documentação Operacional — CatálogoZap (`catalogozap.app.br`)

Guia prático de operação, segurança e recuperação do servidor em produção (**VPS 4 GB / 4 vCPUs + Docker Compose + Quarkus Native + PostgreSQL 17 + Nginx + Cloudflare Named Tunnel**).

## Guias disponíveis

| Guia | Quando consultar |
| :--- | :--- |
| [operacao-vps.md](./operacao-vps.md) | Fluxo de deploy, variáveis `.env`, rollback em emergência (`sha-...`), monitoramento, comandos do dia a dia e rotina semanal |
| [releases-e-imagens.md](./releases-e-imagens.md) | Versionamento SemVer (`v1.0.0`), publicação por tag, criação automática de GitHub Release, rollback rápido e higiene de imagens no GHCR |
| [seguranca-vps.md](./seguranca-vps.md) | Hardening do Linux (`ufw`, SSH por chave, `fail2ban`), chaves JWT, Cloudflare SSL/WAF e proteções da aplicação |
| [backup-e-restore.md](./backup-e-restore.md) | Backup automático diário (`cron`), cópia externa no Cloudflare R2 / PC e passo a passo de **restore completo** |

> Para a visão de produto (não técnica), veja [../projeto.md](../projeto.md).
> Para setup de desenvolvimento e guia de novas funcionalidades, veja [../README.md](../README.md).
