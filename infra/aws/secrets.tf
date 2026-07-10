resource "random_password" "jwt_secret" {
  length  = 48
  special = false
}

resource "aws_secretsmanager_secret" "app" {
  name                    = "${local.name_prefix}-app-secrets"
  recovery_window_in_days = 0 # allow immediate re-creation during iteration; raise for real prod use
  tags                    = local.common_tags
}

resource "aws_secretsmanager_secret_version" "app" {
  secret_id = aws_secretsmanager_secret.app.id
  secret_string = jsonencode({
    DB_PASSWORD      = random_password.db_password.result
    JWT_SECRET       = random_password.jwt_secret.result
    GOOGLE_CLIENT_ID = var.google_client_id
  })
}
