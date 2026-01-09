Microservice-wise folder structure (suggested)

/services
  /auth-service
    /src
    Dockerfile
    README.md
  /voter-service
  /election-service
  /vote-service
    /src
    Dockerfile
    README.md
  /fraud-service
  /audit-service
  /notification-service

/frontend
  /react-app
    src/
    public/
    Dockerfile

/infra
  /terraform
    modules/
    envs/

/docs
  architecture.md
  db_schemas.md
  api_contracts.md
  security.md

.github/workflows/ci.yml
Dockerfiles use multi-stage builds; services expose health endpoints /actuator/health for ALB/ECS.
