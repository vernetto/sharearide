output "backend_url" {
  description = "Public URL of the backend API."
  value       = "https://${azurerm_container_app.backend.latest_revision_fqdn}"
}

output "frontend_url" {
  description = "Public URL of the frontend SPA."
  value       = "https://${azurerm_static_web_app.frontend.default_host_name}"
}

output "registry_login_server" {
  description = "ACR login server to push backend images to."
  value       = azurerm_container_registry.main.login_server
}

output "static_web_app_deployment_token" {
  description = "Deployment token for the Static Web Apps GitHub Action. Feed this into CI as a secret."
  value       = azurerm_static_web_app.frontend.api_key
  sensitive   = true
}

output "acs_managed_domain_hint" {
  description = "The Azure-managed email sending domain. Set acs_from_address to an address at this domain (e.g. donotreply@<this value>) and re-apply."
  value       = azurerm_email_communication_service_domain.main.from_sender_domain
}

output "github_actions_client_id" {
  description = "Azure AD application (client) ID for GitHub Actions OIDC login (empty if github_repository was not set)."
  value       = var.github_repository != "" ? azuread_application.github_actions[0].client_id : null
}

output "database_fqdn" {
  description = "PostgreSQL Flexible Server FQDN."
  value       = azurerm_postgresql_flexible_server.main.fqdn
  sensitive   = true
}
