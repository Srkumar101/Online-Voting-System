// Terraform skeleton for AWS infra (ECS Fargate, RDS, DocumentDB, VPC, ALB)
// NOTE: This is a high-level skeleton. Fill in variables, modules and provider config.

terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.region
}

module "vpc" {
  source = "terraform-aws-modules/vpc/aws"
  version = "~> 4.0"
  name = "ov-vpc"
  cidr = "10.0.0.0/16"
  azs  = slice(data.aws_availability_zones.available.names, 0, 2)
  public_subnets  = ["10.0.1.0/24", "10.0.2.0/24"]
  private_subnets = ["10.0.10.0/24", "10.0.11.0/24"]
}

// RDS, ECS cluster, ECR, ALB, and DocumentDB modules go here.
