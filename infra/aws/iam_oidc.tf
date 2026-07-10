# GitHub Actions OIDC federation: deploy.yml assumes this role via short-lived tokens, no
# long-lived AWS access keys stored as GitHub secrets. Skipped entirely if github_repository
# is left empty (e.g. before the repo has been pushed anywhere).

resource "aws_iam_openid_connect_provider" "github" {
  count = var.github_repository != "" ? 1 : 0

  url             = "https://token.actions.githubusercontent.com"
  client_id_list  = ["sts.amazonaws.com"]
  thumbprint_list = ["6938fd4d98bab03faadb97b34396831e3780aea1"]

  tags = local.common_tags
}

data "aws_iam_policy_document" "github_actions_trust" {
  count = var.github_repository != "" ? 1 : 0

  statement {
    actions = ["sts:AssumeRoleWithWebIdentity"]
    principals {
      type        = "Federated"
      identifiers = [aws_iam_openid_connect_provider.github[0].arn]
    }

    condition {
      test     = "StringEquals"
      variable = "token.actions.githubusercontent.com:aud"
      values   = ["sts.amazonaws.com"]
    }

    condition {
      test     = "StringEquals"
      variable = "token.actions.githubusercontent.com:sub"
      values   = ["repo:${var.github_repository}:environment:${var.github_environment}"]
    }
  }
}

resource "aws_iam_role" "github_actions_deploy" {
  count = var.github_repository != "" ? 1 : 0

  name               = "${local.name_prefix}-github-actions-deploy"
  assume_role_policy = data.aws_iam_policy_document.github_actions_trust[0].json
  tags               = local.common_tags
}

# Broad-but-scoped-to-these-services access: this role runs `terraform apply` for this exact
# module (VPC/RDS/ECR/App Runner/S3/CloudFront/IAM/Secrets Manager), so it needs to manage all of
# those resource types. This is intentionally wider than least-privilege for a single-service
# small-project deploy role - tighten to specific resource ARNs if this is promoted beyond MVP use.
locals {
  github_deploy_policy_arns = var.github_repository == "" ? [] : [
    "arn:aws:iam::aws:policy/AmazonEC2ContainerRegistryFullAccess",
    "arn:aws:iam::aws:policy/AWSAppRunnerFullAccess",
    "arn:aws:iam::aws:policy/AmazonS3FullAccess",
    "arn:aws:iam::aws:policy/CloudFrontFullAccess",
    "arn:aws:iam::aws:policy/AmazonRDSFullAccess",
    "arn:aws:iam::aws:policy/AmazonVPCFullAccess",
    "arn:aws:iam::aws:policy/SecretsManagerReadWrite",
    "arn:aws:iam::aws:policy/IAMFullAccess",
    "arn:aws:iam::aws:policy/AmazonSESFullAccess",
  ]
}

resource "aws_iam_role_policy_attachment" "github_actions_deploy" {
  for_each   = toset(local.github_deploy_policy_arns)
  role       = aws_iam_role.github_actions_deploy[0].name
  policy_arn = each.value
}
