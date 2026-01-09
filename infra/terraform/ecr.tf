// ECR repositories (already partially defined) - ensure lifecycle policy and encryption
resource "aws_ecr_repository" "services" {
  for_each = toset(["auth-service","voter-service","election-service","vote-service","fraud-service","audit-service","frontend"])
  name = "${var.project}/${each.value}"
  image_tag_mutability = "MUTABLE"
  image_scanning_configuration { scan_on_push = true }
}

resource "aws_ecr_repository_policy" "allow_ci" {
  for_each = aws_ecr_repository.services
  repository = each.value.name
  policy = data.aws_iam_policy_document.ecr_policy.json
}

data "aws_iam_policy_document" "ecr_policy" {
  statement {
    actions = ["ecr:GetDownloadUrlForLayer","ecr:BatchGetImage","ecr:BatchCheckLayerAvailability"]
    principals { type = "AWS"; identifiers = ["*"] }
    resources = ["*"]
    effect = "Allow"
  }
}
