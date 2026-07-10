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

variable "azure_location" {
  description = "Azure region to deploy into. Must be a region that supports Static Web Apps (e.g. westeurope, eastus2, centralus)."
  type        = string
  default     = "westeurope"
}

variable "db_name" {
  description = "PostgreSQL database name."
  type        = string
  default     = "sharearide"
}

variable "db_username" {
  description = "PostgreSQL administrator username."
  type        = string
  default     = "sharearide"
}

variable "google_client_id" {
  description = "Google OAuth2 client ID used to verify Google ID tokens on the backend."
  type        = string
  sensitive   = true
}

variable "acs_from_address" {
  description = "Sender address for transactional email. With the default Azure-managed email domain this is only known after the first apply - see the acs_managed_domain_hint output and infra/README.md."
  type        = string
  default     = ""
}

variable "backend_image_tag" {
  description = "Tag of the backend image in ACR to deploy. CI pushes a new tag and updates this on each deploy."
  type        = string
  default     = "latest"
}

variable "github_repository" {
  description = "GitHub repository allowed to assume the CI deploy identity, in \"owner/repo\" form. Leave empty to skip creating the OIDC federation (e.g. before the repo is pushed)."
  type        = string
  default     = ""
}

variable "github_environment" {
  description = "GitHub Actions environment name the OIDC federation is scoped to."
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
