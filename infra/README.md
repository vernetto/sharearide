# Infrastructure

Two independent, minimal-cost Terraform root modules - `infra/aws` and `infra/azure` - deploy the
exact same application to either cloud. Application code has no cloud-specific branches; the
active Spring profile (`aws` or `azure`) selects the right `EmailSender` implementation and a few
environment-specific settings (see `backend/src/main/resources/application-{aws,azure}.yml`).

| Concern            | AWS                                             | Azure                                                |
| ------------------ | ------------------------------------------------ | ----------------------------------------------------- |
| Backend compute    | App Runner (0.25 vCPU / 0.5 GB, min 1 instance)   | Container Apps, Consumption plan, **scales to zero**   |
| Database           | RDS Postgres `db.t4g.micro`, 20 GB gp3            | PostgreSQL Flexible Server `B_Standard_B1ms`, 32 GB    |
| Frontend hosting   | S3 + CloudFront                                   | Static Web Apps (Free tier)                            |
| Container registry | ECR                                                | ACR (Basic)                                             |
| Secrets            | Secrets Manager                                    | Key Vault                                                |
| Email              | SES                                                 | Communication Services (Email)                            |
| CI identity        | GitHub OIDC → IAM role                              | GitHub OIDC → Azure AD app registration                    |

Azure's Container Apps can scale to zero when idle, which AWS App Runner cannot do (it always
bills for at least one running instance) - that's the main cost asymmetry between the two.

## One-time manual steps (outside Terraform's reach)

These can't be automated because they either require a human decision (DNS control, a support
request) or create a chicken-and-egg problem (the CI identity that would normally run Terraform is
itself a Terraform resource).

1. **Bootstrap apply.** The very first `terraform apply` for each cloud must be run locally with
   your own credentials (`aws configure` / `az login`), not from CI - the GitHub OIDC role/app
   registration CI would use doesn't exist yet on a from-scratch deploy. After this first apply,
   `deploy-aws.yml` / `deploy-azure.yml` can take over.
2. **Google OAuth.** Create an OAuth 2.0 Client ID in the
   [Google Cloud Console](https://console.cloud.google.com/apis/credentials) and add every
   frontend origin you'll use as an authorized JavaScript origin: `http://localhost:5173` for
   local dev, plus the `frontend_url` Terraform output for each cloud you deploy to.
3. **SES production access (AWS only).** New AWS accounts start in the SES sandbox and can only
   send to verified addresses. After `terraform apply`, add the DKIM CNAME records from
   `terraform output ses_dkim_tokens` at your DNS provider, then request production access via an
   AWS Support ticket.
4. **ACS sender address (Azure only).** The default Azure-managed email domain needs no DNS setup,
   but its address is only known after creation. Run `terraform output acs_managed_domain_hint`,
   set `acs_from_address = "donotreply@<that value>"`, and re-apply. To send from your own domain
   instead, switch `azurerm_email_communication_service_domain.main.domain_management` to
   `CustomerManaged` and complete the DNS TXT/CNAME verification Azure gives you.
5. **Remote Terraform state (optional but recommended for a team).** Both modules default to
   local state so `terraform init` works with zero prerequisites. To share state across a team,
   create an S3 bucket + DynamoDB lock table (AWS) or a Storage Account + container (Azure)
   *outside* this module, then uncomment the `backend "s3" {}` / `backend "azurerm" {}` block in
   `versions.tf` and re-run `terraform init -migrate-state`.

## Required GitHub Actions secrets

**Both:** `GOOGLE_CLIENT_ID`

**AWS** (`deploy-aws.yml`): `AWS_DEPLOY_ROLE_ARN` (from `terraform output github_actions_role_arn`
after the bootstrap apply), `SES_FROM_ADDRESS`

**Azure** (`deploy-azure.yml`): `AZURE_CLIENT_ID` (from `terraform output github_actions_client_id`),
`AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID`, `AZURE_SWA_DEPLOYMENT_TOKEN` (from
`terraform output static_web_app_deployment_token`), `ACS_FROM_ADDRESS`

Both deploy workflows also expect a GitHub *environment* named `production` (see
`github_environment` variable) - create it under repo Settings → Environments so the OIDC subject
claim matches and so you can optionally require manual approval before infra-mutating deploys run.

## Local validation without cloud credentials

```bash
cd infra/aws   && terraform init -backend=false && terraform validate && terraform fmt -check
cd infra/azure && terraform init -backend=false && terraform validate && terraform fmt -check
```

`terraform plan`/`apply` need real credentials and will incur cost - that step is left to you.

## Rough monthly cost (single small environment, low traffic)

- **AWS:** RDS (~$12-15) + App Runner min-1-instance (~$5-25 depending on usage) + VPC Connector
  (~$10, billed per ENI-hour) + S3/CloudFront (~$1-5) + SES (pay-per-email, negligible at low
  volume) ≈ **$30-55/month**.
- **Azure:** PostgreSQL Flexible Server (~$12-15) + Container Apps (~$0-10, true scale-to-zero
  when idle) + Static Web Apps Free tier ($0) + ACS (pay-per-email) ≈ **$15-30/month**.

Neither estimate includes a custom domain/TLS certificate, which is out of scope for this MVP
(both clouds' default endpoints already serve HTTPS).
