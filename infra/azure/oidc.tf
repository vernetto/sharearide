# GitHub Actions OIDC federation: deploy.yml exchanges a short-lived GitHub token for an Azure AD
# token via this federated credential, no client secret stored as a GitHub secret. Skipped
# entirely if github_repository is left empty (e.g. before the repo has been pushed anywhere).

resource "azuread_application" "github_actions" {
  count        = var.github_repository != "" ? 1 : 0
  display_name = "${local.name_prefix}-github-actions"
}

resource "azuread_service_principal" "github_actions" {
  count     = var.github_repository != "" ? 1 : 0
  client_id = azuread_application.github_actions[0].client_id
}

resource "azuread_application_federated_identity_credential" "github_actions" {
  count          = var.github_repository != "" ? 1 : 0
  application_id = azuread_application.github_actions[0].id
  display_name   = "github-actions-${var.github_environment}"
  audiences      = ["api://AzureADTokenExchange"]
  issuer         = "https://token.actions.githubusercontent.com"
  subject        = "repo:${var.github_repository}:environment:${var.github_environment}"
}

# Contributor covers deploying container images / updating the container app. User Access
# Administrator (scoped narrowly to this one resource group, not the subscription) is added on
# top because this Terraform module also manages IAM role assignments and Key Vault access
# policies, which Contributor alone does not grant - without it, CI's `terraform apply` would
# fail on those specific resources.
resource "azurerm_role_assignment" "github_actions_contributor" {
  count                = var.github_repository != "" ? 1 : 0
  scope                = azurerm_resource_group.main.id
  role_definition_name = "Contributor"
  principal_id         = azuread_service_principal.github_actions[0].object_id
}

resource "azurerm_role_assignment" "github_actions_user_access_admin" {
  count                = var.github_repository != "" ? 1 : 0
  scope                = azurerm_resource_group.main.id
  role_definition_name = "User Access Administrator"
  principal_id         = azuread_service_principal.github_actions[0].object_id
}

# ACR push/pull are data-plane operations that Contributor does not grant - CI needs this
# explicitly to push built images with `az acr login` (admin_enabled is deliberately left off).
resource "azurerm_role_assignment" "github_actions_acr_push" {
  count                = var.github_repository != "" ? 1 : 0
  scope                = azurerm_container_registry.main.id
  role_definition_name = "AcrPush"
  principal_id         = azuread_service_principal.github_actions[0].object_id
}
