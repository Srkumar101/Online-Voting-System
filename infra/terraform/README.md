Terraform infra skeleton

This folder contains a deployable skeleton for AWS resources used by the Online Voting platform.

Important notes before use:
- Fill `variables.tf` (supply `db_password`, `jwt_secret`) in `terraform.tfvars` or use env vars.
- Module subnet IDs and exact instance sizes must be chosen for your environment.
- This skeleton creates ECR repos, ECS cluster, RDS instance, Secrets Manager secrets, ALB and CloudWatch alarms.

Quick start (example):

export AWS_PROFILE=your-profile
export AWS_REGION=us-east-1
terraform init
terraform plan -out plan.tf
terraform apply plan.tf

Production: replace the simple RDS/DocumentDB with managed, hardened variants and review IAM policies for least privilege.
