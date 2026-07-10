terraform {
  required_version = ">= 1.6"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.60"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }

  # Local state by default so `terraform init` works with no prerequisites. Upgrade to a remote
  # backend before using this in a real team setting - see infra/README.md.
  # backend "s3" {}
}
