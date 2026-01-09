Single-server deployment (Docker Compose)

Goal: Run the minimal services on one Linux server (Ubuntu/CentOS) using Docker Compose.

Prerequisites on server:
- Docker Engine (latest)
- Docker Compose v2 (or use docker compose)
- Open necessary ports (reverse proxy will handle TLS): 80/443 for proxy, app ports for debugging

Files used:
- docker-compose.prod.yml (root)
- .env.prod (root) — edit values and keep secrets safe

Steps:
1. Clone repository on the server:

   git clone <your-repo-url> online-voting
   cd online-voting

2. Copy or create `.env.prod` with secure secrets. Never commit real secrets to repo.

3. Build and start services:

   docker compose -f docker-compose.prod.yml up -d --build

4. Verify services:

   docker compose -f docker-compose.prod.yml ps
   docker compose -f docker-compose.prod.yml logs -f vote-service

5. Configure a reverse proxy (Nginx) or use a cloud load balancer to provide HTTPS (Let's Encrypt). Example Nginx config should proxy `/api` to internal service ports and terminate TLS.

6. Connect frontend to API endpoints (set production API base URL to your proxy domain).

Notes & recommendations:
- For production-grade deployment you should use managed DBs (Amazon RDS, DocumentDB or MongoDB Atlas) instead of containers for durability.
- Use Docker secrets or an environment secret manager on server instead of `.env` when possible.
- Run periodic backups of Postgres and Mongo volumes.
- Add a process supervisor (systemd) or use watchtower / proper CI to update images with zero-downtime deployment.

Minimal troubleshooting:
- If Postgres initialization fails, check volume permissions and logs.
- If a service cannot connect to Postgres/Mongo, ensure `depends_on` doesn't mask startup ordering — check logs and retry.

If you want, I can:
- Provide a ready-to-use Nginx reverse-proxy config with Let's Encrypt instructions.
- Create a `systemd` unit template to run `docker compose` on boot.
