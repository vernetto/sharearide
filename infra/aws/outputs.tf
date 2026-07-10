output "backend_url" {
  description = "Public URL of the backend API."
  value       = "https://${aws_apprunner_service.backend.service_url}"
}

output "frontend_url" {
  description = "Public URL of the frontend SPA."
  value       = "https://${aws_cloudfront_distribution.frontend.domain_name}"
}

output "registry_login_server" {
  description = "ECR repository URL to push backend images to."
  value       = aws_ecr_repository.backend.repository_url
}

output "frontend_bucket_name" {
  description = "S3 bucket name to sync the built frontend into."
  value       = aws_s3_bucket.frontend.id
}

output "cloudfront_distribution_id" {
  description = "CloudFront distribution ID, used for cache invalidation after each frontend deploy."
  value       = aws_cloudfront_distribution.frontend.id
}

output "ses_dkim_tokens" {
  description = "DKIM CNAME record tokens to add at your DNS provider to verify the SES sending domain."
  value       = aws_ses_domain_dkim.main.dkim_tokens
}

output "github_actions_role_arn" {
  description = "IAM role ARN for GitHub Actions to assume via OIDC (empty if github_repository was not set)."
  value       = var.github_repository != "" ? aws_iam_role.github_actions_deploy[0].arn : null
}

output "database_endpoint" {
  description = "RDS Postgres endpoint (private - only reachable from within the VPC)."
  value       = aws_db_instance.main.address
  sensitive   = true
}
