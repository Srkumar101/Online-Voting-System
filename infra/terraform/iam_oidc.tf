data "aws_caller_identity" "current" {}

data "aws_iam_policy_document" "github_oidc_assume_role" {
  count = var.enable_oidc ? 1 : 0

  statement {
    actions = ["sts:AssumeRoleWithWebIdentity"]
    effect  = "Allow"

    principals {
      type        = "Federated"
      identifiers = ["arn:aws:iam::${data.aws_caller_identity.current.account_id}:oidc-provider/token.actions.githubusercontent.com"]
    }

    condition {
      test     = "StringLike"
      variable = "token.actions.githubusercontent.com:sub"
      values   = ["repo:${var.github_oidc_repo}:ref:refs/heads/${var.github_oidc_branch}"]
    }

    condition {
      test     = "StringEquals"
      variable = "token.actions.githubusercontent.com:aud"
      values   = ["sts.amazonaws.com"]
    }
  }
}

resource "aws_iam_role" "github_actions_deploy" {
  count               = var.enable_oidc ? 1 : 0
  name                = var.deploy_role_name
  assume_role_policy  = data.aws_iam_policy_document.github_oidc_assume_role[0].json
  description         = "Role assumed by GitHub Actions for deploying the ${var.project} stack via OIDC"
}

resource "aws_iam_role_policy" "github_deploy_policy" {
  count = var.enable_oidc ? 1 : 0

  name = "${var.deploy_role_name}-policy"
  role = aws_iam_role.github_actions_deploy[0].id

  policy = jsonencode({
    Version = "2012-10-17",
    Statement = [
      {
        Effect = "Allow",
        Action = [
          "ecr:GetAuthorizationToken",
          "ecr:BatchCheckLayerAvailability",
          "ecr:GetDownloadUrlForLayer",
          "ecr:BatchGetImage",
          "ecr:PutImage",
          "ecr:InitiateLayerUpload",
          "ecr:UploadLayerPart",
          "ecr:CompleteLayerUpload",
          "ecr:CreateRepository"
        ],
        Resource = [for r in values(aws_ecr_repository.services) : r.arn]
      },
      {
        Effect = "Allow",
        Action = [
          "ecs:RegisterTaskDefinition",
          "ecs:DescribeTaskDefinition",
          "ecs:UpdateService",
          "ecs:DescribeServices",
          "ecs:ListClusters",
          "ecs:ListServices"
        ],
        Resource = concat([aws_ecs_cluster.this.arn], [for s in values(aws_ecs_service.service) : s.arn])
      },
      {
        Effect = "Allow",
        Action = ["iam:PassRole"],
        Resource = [aws_iam_role.ecs_task_execution.arn]
      },
      {
        Effect = "Allow",
        Action = [
          "logs:CreateLogStream",
          "logs:PutLogEvents",
          "logs:CreateLogGroup"
        ],
        Resource = "arn:aws:logs:*:*:log-group:/ecs/*"
      },
      {
        Effect = "Allow",
        Action = [
          "secretsmanager:GetSecretValue",
          "secretsmanager:DescribeSecret"
        ],
        Resource = ["arn:aws:secretsmanager:${data.aws_caller_identity.current.account_id}:secret:${var.project}*"]
      },
      {
        Effect = "Allow",
        Action = [
          "s3:GetObject",
          "s3:ListBucket",
          "s3:PutObject"
        ],
        Resource = []
      }
    ]
  })
}

output "github_actions_role_arn" {
  value = length(aws_iam_role.github_actions_deploy) > 0 ? aws_iam_role.github_actions_deploy[0].arn : ""
  description = "ARN of the role for GitHub Actions OIDC deploy (when enabled)"
}
