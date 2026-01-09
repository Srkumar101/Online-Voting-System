# CI/CD: GitHub Secrets and IAM guidance

This document lists the GitHub secrets the workflows expect and recommended AWS IAM policies/roles for least-privilege CI/CD.

Required GitHub Secrets (minimum):

- `AWS_REGION` — e.g. `us-east-1`
- `AWS_ACCOUNT_ID` — your AWS account ID (used to build ECR URIs)
- `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` — (or use OIDC role; see below)
- `TF_VAR_db_password` — Postgres master password (if used by Terraform)
- `TF_VAR_jwt_secret` — JWT secret used by services
- `GITHUB_SHA` is provided by Actions automatically; used for image tags

Optional/Helpful secrets:

- `AWS_CLUSTER_NAME` — ECS cluster name if different from default
- `DOCKERHUB_USERNAME` / `DOCKERHUB_TOKEN` — if pushing to Docker Hub
- `TF_BACKEND_S3_BUCKET`, `TF_BACKEND_DDB_TABLE` — if you configure remote Terraform state
 - `TF_BACKEND_S3_BUCKET`, `TF_BACKEND_DDB_TABLE`, `TF_BACKEND_TFSTATE_KEY` — if you configure remote Terraform state

Quick backend setup steps:

1. Run the bootstrap module to create the bucket and DynamoDB table:

```bash
cd infra/terraform/bootstrap
terraform init
terraform apply -var 'bucket_name=your-unique-bucket' -var 'dynamodb_table=your-lock-table' -auto-approve
```

2. Set repository secrets: `TF_BACKEND_S3_BUCKET`, `TF_BACKEND_DDB_TABLE`, `TF_BACKEND_TFSTATE_KEY` (e.g. `state/online-voting.tfstate`). The CI will pass these into `terraform init -backend-config=...`.

Prefer OIDC over long-lived keys
- Best practice: configure GitHub Actions OIDC trust to assume an IAM role for the runner. This avoids embedding long-lived access keys in GitHub secrets.
- Create an IAM role with a trust policy allowing `sts:AssumeRoleWithWebIdentity` for GitHub's OIDC provider and restrict `sub` to your repo or org.

Example OIDC trust policy (replace `YOUR_REPO`):

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Federated": "arn:aws:iam::YOUR_ACCOUNT_ID:oidc-provider/token.actions.githubusercontent.com"
      },
      "Action": "sts:AssumeRoleWithWebIdentity",
      "Condition": {
        "StringLike": {
          "token.actions.githubusercontent.com:sub": "repo:YOUR_ORG/YOUR_REPO:ref:refs/heads/main"
        }
      }
    }
  ]
}
```

Minimal deploy IAM policy for GitHub Actions (least-privilege example)
- Attach this policy to the role used by the workflow. Adjust ARNs and resources to your environment.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ecr:GetAuthorizationToken",
        "ecr:BatchCheckLayerAvailability",
        "ecr:CompleteLayerUpload",
        "ecr:UploadLayerPart",
        "ecr:InitiateLayerUpload",
        "ecr:PutImage",
        "ecr:CreateRepository"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "ecs:RegisterTaskDefinition",
        "ecs:DescribeTaskDefinition",
        "ecs:UpdateService",
        "ecs:DescribeServices",
        "ecs:ListClusters",
        "ecs:ListServices"
      ],
      "Resource": "arn:aws:ecs:${aws_region}:${aws_account_id}:cluster/*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "iam:PassRole"
      ],
      "Resource": "arn:aws:iam::${aws_account_id}:role/${var.project}-*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "logs:CreateLogStream",
        "logs:PutLogEvents",
        "logs:CreateLogGroup"
      ],
      "Resource": "arn:aws:logs:*:*:log-group:/ecs/*"
    },
    {
      "Effect": "Allow",
      "Action": [
        "secretsmanager:GetSecretValue",
        "secretsmanager:DescribeSecret"
      ],
      "Resource": "arn:aws:secretsmanager:*:*:secret:*"
    }
  ]
}
```

Notes and adjustments:
- Replace `${aws_region}` and `${aws_account_id}` placeholders in the policy when creating it.
- If you use a centralized Terraform service role or remote state in S3/DynamoDB, add `s3:*` and `dynamodb:*` permissions scoped to the state bucket/table.
- The `iam:PassRole` permission must reference the task/execution role(s) your ECS tasks will use.

Task execution role (ECS tasks)
- ECS tasks require an execution role with `AmazonECSTaskExecutionRolePolicy` (managed) and permissions to pull images from ECR and read secrets from Secrets Manager (or SSM Parameter Store).

Example minimal actions for task execution role:

- `ecr:GetAuthorizationToken`, `ecr:BatchGetImage`, `ecr:GetDownloadUrlForLayer`
- `secretsmanager:GetSecretValue` (for any secrets the containers need)
- `logs:CreateLogStream` / `logs:PutLogEvents` (for awslogs driver)

Recommendations
- Use OIDC where possible and grant only the actions the pipeline needs.
- Scope resources narrowly (specific repo, cluster, log groups, secrets) rather than `*`.
- Rotate any long-lived credentials frequently and prefer scoped roles for Actions.
- Test policies in a sandbox account before applying in production.

Where this ties into the repo
- The workflows in `.github/workflows/deploy.yml` expect either GitHub Actions environment credentials or OIDC role setup. Set the mentioned secrets in the GitHub repository settings.
- Terraform can accept secrets as `TF_VAR_*` environment variables. We pass `TF_VAR_db_password` and other sensitive vars from GitHub Secrets.

OIDC and Secrets automation
- If you create the `github_actions_deploy` role via Terraform (see `infra/terraform/iam_oidc.tf`), the role ARN will be emitted as `github_actions_role_arn`. After creation, configure GitHub Actions to use OIDC to assume that role for short-lived credentials.

Creating Secrets via Terraform
- The repo includes `infra/terraform/secrets_manager.tf` which can optionally generate a DB password and JWT secret (controlled by `var.create_secrets`). If enabled, Terraform will create Secrets Manager entries you can reference from `var.service_secrets` when deploying ECS tasks.
