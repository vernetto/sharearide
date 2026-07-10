# Terraform can create the SES identity and DKIM records, but two steps remain manual and are
# outside Terraform's reach: (1) adding the DKIM CNAME records at your DNS provider, and (2)
# requesting SES production access (AWS support ticket) - new accounts start in the SES sandbox,
# which can only send to verified addresses. See infra/README.md for the runbook.

locals {
  ses_domain = split("@", var.ses_from_address)[1]
}

resource "aws_ses_domain_identity" "main" {
  domain = local.ses_domain
}

resource "aws_ses_domain_dkim" "main" {
  domain = aws_ses_domain_identity.main.domain
}
