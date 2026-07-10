variable "project_name" {
  description = "Short name used to prefix all created resources."
  type        = string
  default     = "sharearide"
}

variable "environment" {
  description = "Deployment environment name (e.g. production, staging)."
  type        = string
  default     = "production"
}

variable "aws_region" {
  description = "AWS region to deploy into."
  type        = string
  default     = "eu-central-1"
}

variable "db_name" {
  description = "PostgreSQL database name."
  type        = string
  default     = "sharearide"
}

variable "db_username" {
  description = "PostgreSQL master username."
  type        = string
  default     = "sharearide"
}

variable "google_client_id" {
  description = "Google OAuth2 client ID used to verify Google ID tokens on the backend."
  type        = string
  sensitive   = true
}

variable "ses_from_address" {
  description = "Verified SES sender address for transactional email (e.g. noreply@yourdomain.com). The domain must be verified in SES separately - see infra/README.md."
  type        = string
}

variable "backend_image_tag" {
  description = "Tag of the backend image in ECR to deploy. CI pushes a new tag and updates this on each deploy."
  type        = string
  default     = "latest"
}

variable "backend_cpu" {
  description = "App Runner vCPU allocation (App Runner units, e.g. \"0.25 vCPU\")."
  type        = string
  default     = "0.25 vCPU"
}

variable "backend_memory" {
  description = "App Runner memory allocation (e.g. \"0.5 GB\")."
  type        = string
  default     = "0.5 GB"
}

variable "github_repository" {
  description = "GitHub repository allowed to assume the CI deploy role, in \"owner/repo\" form. Leave empty to skip creating the OIDC trust (e.g. before the repo is pushed)."
  type        = string
  default     = ""
}

variable "github_environment" {
  description = "GitHub Actions environment name the OIDC trust is scoped to."
  type        = string
  default     = "production"
}

locals {
  name_prefix = "${var.project_name}-${var.environment}"
  common_tags = {
    Project     = var.project_name
    Environment = var.environment
    ManagedBy   = "terraform"
  }
}
