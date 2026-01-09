Online Voting System — Microservices reference implementation

This repository contains a reference architecture and starter templates for a secure, scalable online voting platform suitable for production deployment on AWS.

Scope (initial scaffold):
- Architecture description and AWS choices
- DB schemas and API contracts
- Sample Spring Boot Vote Service (core enforcement logic)
- Dockerfile and GitHub Actions CI skeleton
- Terraform/infra skeleton and deployment guidance

Next steps:
- Review architecture and DB schemas in /docs
- Iterate other service templates (Auth, Voter, Election, Fraud, Audit, Notification)
- Implement CI/CD and Terraform to deploy to AWS (ECS/ECR, RDS, DocumentDB)

Files of interest:
- docs/architecture.md
- docs/db_schemas.md
- docs/api_contracts.md
- services/vote-service/ (sample service)
- .github/workflows/ci.yml

For production-readiness see docs/AWS_DEPLOYMENT.md and docs/security.md
