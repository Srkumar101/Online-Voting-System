variable "region" {
  type    = string
  default = "us-east-1"
}

variable "project" {
  type    = string
  default = "online-voting"
}

variable "vpc_cidr" {
  type    = string
  default = "10.0.0.0/16"
}

variable "db_username" {
  type    = string
  default = "voting_user"
}

variable "db_password" {
  type = string
  description = "Postgres master password"
}

variable "images" {
  type = map(string)
  description = "Map of service -> image URI for ECS task definitions"
  default = {}
}

variable "domain_name" {
  type = string
  default = ""
  description = "Optional domain name for ACM certificate and ALB (e.g. example.com). If empty, ACM/HTTPS setup is skipped."
}

variable "acm_certificate_arn" {
  type = string
  default = ""
  description = "If provided, use this ACM certificate ARN for ALB HTTPS listener."
}

variable "rds_endpoint" {
  type = string
  default = ""
  description = "RDS endpoint populated after RDS creation or provided externally"
}

variable "aws_region" {
  type    = string
  default = "us-east-1"
}

variable "task_cpu" {
  type    = number
  default = 512
}

variable "task_memory" {
  type    = number
  default = 1024
}

variable "desired_count" {
  type    = number
  default = 1
}

variable "common_env" {
  type    = map(string)
  default = {}
  description = "Common environment variables injected into all tasks (e.g. DB host keys)."
}

variable "service_env" {
  type = map(map(string))
  default = {}
  description = "Per-service environment variables. Example: {\"vote-service\" = { DB_HOST = \"...\" } }"
}

variable "service_secrets" {
  type = map(map(string))
  default = {}
  description = "Per-service secrets mapping. Each value should be the Secrets Manager ARN or valueFrom string. Example: {\"auth-service\" = { JWT_SECRET = \"arn:aws:secretsmanager:...\" } }"
}

variable "service_port" {
  type = map(number)
  default = {}
  description = "Per-service container port overrides. Example: {\"frontend\" = 80 }"
}

variable "aws_account_id" {
  type        = string
  default     = ""
  description = "AWS Account ID used in IAM policies (CI should provide this as TF_VAR_aws_account_id or use data.aws_caller_identity)"
}

variable "enable_oidc" {
  type    = bool
  default = true
}

variable "github_oidc_repo" {
  type    = string
  default = ""
  description = "GitHub repo in format org/repo for OIDC trust (used in assume role condition)."
}

variable "github_oidc_branch" {
  type    = string
  default = "main"
  description = "Branch ref for OIDC condition"
}

variable "deploy_role_name" {
  type    = string
  default = "${var.project}-github-deploy-role"
}

variable "create_secrets" {
  type    = bool
  default = true
  description = "When true, Terraform will create Secrets Manager secrets for DB password and JWT secret."
}
