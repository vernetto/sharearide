# --- IAM: role App Runner assumes to pull the image from ECR at deploy time ---

data "aws_iam_policy_document" "apprunner_build_trust" {
  statement {
    actions = ["sts:AssumeRole"]
    principals {
      type        = "Service"
      identifiers = ["build.apprunner.amazonaws.com"]
    }
  }
}

resource "aws_iam_role" "apprunner_ecr_access" {
  name               = "${local.name_prefix}-apprunner-ecr-access"
  assume_role_policy = data.aws_iam_policy_document.apprunner_build_trust.json
  tags               = local.common_tags
}

resource "aws_iam_role_policy_attachment" "apprunner_ecr_access" {
  role       = aws_iam_role.apprunner_ecr_access.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AWSAppRunnerServicePolicyForECRAccess"
}

# --- IAM: role the running backend instance assumes (application permissions) ---

data "aws_iam_policy_document" "apprunner_instance_trust" {
  statement {
    actions = ["sts:AssumeRole"]
    principals {
      type        = "Service"
      identifiers = ["tasks.apprunner.amazonaws.com"]
    }
  }
}

resource "aws_iam_role" "apprunner_instance" {
  name               = "${local.name_prefix}-apprunner-instance"
  assume_role_policy = data.aws_iam_policy_document.apprunner_instance_trust.json
  tags               = local.common_tags
}

data "aws_iam_policy_document" "apprunner_instance_permissions" {
  statement {
    sid       = "ReadAppSecrets"
    actions   = ["secretsmanager:GetSecretValue"]
    resources = [aws_secretsmanager_secret.app.arn]
  }

  statement {
    sid       = "SendEmail"
    actions   = ["ses:SendEmail", "ses:SendRawEmail"]
    resources = ["*"]
  }
}

resource "aws_iam_role_policy" "apprunner_instance" {
  name   = "${local.name_prefix}-apprunner-instance-permissions"
  role   = aws_iam_role.apprunner_instance.id
  policy = data.aws_iam_policy_document.apprunner_instance_permissions.json
}

# --- App Runner service ---

resource "aws_apprunner_auto_scaling_configuration_version" "main" {
  auto_scaling_configuration_name = "${local.name_prefix}-backend"
  min_size                        = 1
  max_size                        = 2
  max_concurrency                 = 100
  tags                            = local.common_tags
}

resource "aws_apprunner_service" "backend" {
  service_name = "${local.name_prefix}-backend"

  source_configuration {
    auto_deployments_enabled = true

    authentication_configuration {
      access_role_arn = aws_iam_role.apprunner_ecr_access.arn
    }

    image_repository {
      image_identifier      = "${aws_ecr_repository.backend.repository_url}:${var.backend_image_tag}"
      image_repository_type = "ECR"

      image_configuration {
        port = "8080"

        runtime_environment_variables = {
          SPRING_PROFILES_ACTIVE = "aws"
          DB_HOST                = aws_db_instance.main.address
          DB_PORT                = tostring(aws_db_instance.main.port)
          DB_NAME                = var.db_name
          DB_USERNAME            = var.db_username
          MAIL_FROM_ADDRESS      = var.ses_from_address
          CORS_ALLOWED_ORIGINS   = "https://${aws_cloudfront_distribution.frontend.domain_name}"
          FRONTEND_BASE_URL      = "https://${aws_cloudfront_distribution.frontend.domain_name}"
          AWS_REGION             = var.aws_region
        }

        runtime_environment_secrets = {
          DB_PASSWORD      = "${aws_secretsmanager_secret.app.arn}:DB_PASSWORD::"
          JWT_SECRET       = "${aws_secretsmanager_secret.app.arn}:JWT_SECRET::"
          GOOGLE_CLIENT_ID = "${aws_secretsmanager_secret.app.arn}:GOOGLE_CLIENT_ID::"
        }
      }
    }
  }

  instance_configuration {
    cpu               = var.backend_cpu
    memory            = var.backend_memory
    instance_role_arn = aws_iam_role.apprunner_instance.arn
  }

  auto_scaling_configuration_arn = aws_apprunner_auto_scaling_configuration_version.main.arn

  network_configuration {
    egress_configuration {
      egress_type       = "VPC"
      vpc_connector_arn = aws_apprunner_vpc_connector.main.arn
    }
  }

  health_check_configuration {
    protocol            = "HTTP"
    path                = "/actuator/health"
    interval            = 10
    timeout             = 5
    healthy_threshold   = 1
    unhealthy_threshold = 5
  }

  tags = local.common_tags

  depends_on = [aws_iam_role_policy_attachment.apprunner_ecr_access, aws_iam_role_policy.apprunner_instance]
}
