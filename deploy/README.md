# KnowLage Private Deployment Guide

Enterprise Private AI Knowledge Base — deployed on **customer-owned servers**. All documents, database, chat history, and knowledge indexes remain in the customer environment.

## Source Repository

```bash
git clone https://gitee.com/mcoolzh/knowlage.git
cd knowlage
```

> ????????? Gitee ?? SSH ?????? Token ? HTTPS ???????

## Architecture: Built-in AI Engine (Dify)

Dify runs as a **separate service** on the same server, intranet, or Docker network — **not merged into this codebase**.

```
Browser ? knowl-frontend (Nginx) ? knowl-backend (Java) ? Dify API (??)
                ?                           ?
           ??? Dify                  ?? API Key
```

- **Production rule:** the frontend must **never** call Dify directly.
- All AI requests go through Java APIs (`/kb/chat/*`, `/kb/space/*`, `/kb/ai-engine/config/*`).
- Configure the engine under **More ? AI ????**.

### AI Engine Config Fields

| Field | Description |
|-------|-------------|
| AI ???? | Internal URL, e.g. `http://dify-api:5001/v1` (Docker network) or `http://127.0.0.1/v1` |
| API Key | Stored server-side only; never returned to the browser |
| App ID | Chat application ID for Q&A |
| ?? Dataset ID | Optional default knowledge base |
| ???? | Only one active config at a time |
| ???? | Backend probes Dify `/datasets` via internal network |

### Co-deploy with Dify (Docker)

```bash
# 1. Start KnowLage stack
cd deploy
cp application-prod.yml.example application-prod.yml
docker compose up -d

# 2. Deploy Dify separately (official docs)
git clone https://github.com/langgenius/dify.git
cd dify/docker && docker compose up -d

# 3. Join same Docker network (example)
docker network connect knowl-net dify-api

# 4. In admin UI: More ? AI ????
#    AI ???? = http://dify-api:5001/v1
```

Optional overlay file: `docker-compose.dify-network.yml`

## Deployment Modes

### 1. Customer Cloud Private (`cloud_private`)
Deploy on customer cloud VM. Employees access via customer domain.

### 2. Intranet (`intranet`)
Deploy on company LAN. Access via intranet or VPN.

### 3. Fully Offline (`offline`)
Isolated intranet without public internet (planned).

## Quick Start

```bash
cd deploy
cp application-prod.yml.example application-prod.yml
# Import sql/knowl_db.sql + scripts/kb_*.sql
docker compose up -d
```

Services:
- `knowl-backend` — Java API (port 8080)
- `knowl-frontend` — Nginx UI (port 80)
- `mysql` — Database `knowl_db`
- `redis` — Session cache
- `minio` — Optional (`docker compose --profile minio up -d`)

Default login: `admin` / `admin123` (change immediately).

## Business Flows

### AI Q&A
Frontend chat page ? `POST /kb/chat/send` ? permission check ? Dify Chat API ? save session/messages ? return answer.

### Knowledge Base
Create space ? **?? AI ??** ? upload documents ? parse ? publish ? select space in AI Q&A.

## Backup

```bash
./backup.sh
```

Or use **More ? Backup** in the admin UI.

## Upgrade

1. Upload package in **More ? Upgrade Records**
2. Run `./upgrade.sh package.zip`
3. Apply SQL migrations in `scripts/`

## License

1. **More ? Machine Code** — copy machine code
2. Request license from vendor
3. Upload in **More ? License Info**

## Security

- API Key and license files stay on the server; UI shows **???/???** only
- Do not expose backup files or Dify admin console to the public internet
- Change default passwords after install

## Directory Layout

```
deploy/
??? docker-compose.yml
??? docker-compose.dify-network.yml
??? nginx.conf
??? application-prod.yml.example
??? init.sql
??? backup.sh
??? upgrade.sh
??? rollback.sh
??? README.md
```
