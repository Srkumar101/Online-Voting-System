// Secrets Manager resources for DB password and JWT secret (optional)
resource "random_password" "db_password" {
  count           = var.create_secrets ? 1 : 0
  length          = 32
  special         = true
  override_special = "!@#$%&*()-_+={}[]"
}

resource "aws_secretsmanager_secret" "db_password" {
  count = var.create_secrets ? 1 : 0
  name  = "${var.project}-db-password"
  description = "Auto-generated DB master password for ${var.project}"
}

resource "aws_secretsmanager_secret_version" "db_password_version" {
  count = var.create_secrets ? 1 : 0
  secret_id     = aws_secretsmanager_secret.db_password[0].id
  secret_string = jsonencode({ password = random_password.db_password[0].result })
}

resource "random_password" "jwt_secret" {
  count   = var.create_secrets ? 1 : 0
  length  = 48
  special = true
}

resource "aws_secretsmanager_secret" "jwt_secret" {
  count = var.create_secrets ? 1 : 0
  name  = "${var.project}-jwt-secret"
  description = "Auto-generated JWT secret for ${var.project}"
}

resource "aws_secretsmanager_secret_version" "jwt_secret_version" {
  count = var.create_secrets ? 1 : 0
  secret_id     = aws_secretsmanager_secret.jwt_secret[0].id
  secret_string = jsonencode({ jwt = random_password.jwt_secret[0].result })
}


