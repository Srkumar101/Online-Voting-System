AWS Deployment Guide (concise)

This guide outlines the minimal steps to deploy the system to AWS using Terraform + ECS Fargate + RDS + DocumentDB (or MongoDB Atlas).

1) Prerequisites
- AWS account with permissions to create VPC, ECS, ECR, RDS, IAM, ALB
- Terraform installed
- Docker credentials for building images

2) Build and push images
- Build service images locally or CI
- Push images to ECR repositories created by Terraform

3) Terraform
- Edit `infra/terraform/variables.tf` and provide `db_password` and other secrets via `terraform.tfvars` or environment variables.
- Run:
  ```bash
  terraform init
  terraform plan -out plan.tf
  terraform apply plan.tf
  ```
- Terraform will create VPC modules, ECS cluster, ECR repos and RDS instance (skeletons provided).

4) ECS services
- Create Task Definitions referencing ECR images, set environment variables from AWS Secrets Manager (recommended).
- Create Service for each microservice behind an Application Load Balancer.
- Configure health checks and auto-scaling policies.

5) Networking & Security
- Place ECS tasks in private subnets; ALB in public subnets.
- Security groups: ALB -> ECS (HTTP/HTTPS), ECS -> RDS (Postgres), ECS -> DocumentDB (Mongo).
- Use ACM for TLS and forward to ALB.

6) Messaging
- Use Amazon MSK (Kafka) for production-grade event streaming or SNS/SQS as a simpler alternative.

7) Secrets & Config
- Store DB credentials and JWT secrets in AWS Secrets Manager.
- Use IAM roles for tasks to allow secure access to AWS services.

8) Monitoring
- Use CloudWatch logs for application logs and metrics. Configure alarms for unhealthy tasks, high CPU, RDS storage, etc.

9) Cost optimizations
- Use t3/t3a classes for non-prod; right-size instances for prod.
- Use RDS provisioned or serverless Aurora for scale (cost tradeoffs).

Notes:
- The terraform provided in this repo is a skeleton. Production deployment requires completing subnet lists, IAM roles, task definitions, and load balancer wiring.
- If you prefer a managed Mongo, use MongoDB Atlas and connect via VPC peering (recommended).
