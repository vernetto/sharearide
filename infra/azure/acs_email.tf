resource "azurerm_communication_service" "main" {
  name                = "${local.name_prefix}-acs"
  resource_group_name = azurerm_resource_group.main.name
  data_location       = "Europe"
  tags                = local.common_tags
}

resource "azurerm_email_communication_service" "main" {
  name                = "${local.name_prefix}-email"
  resource_group_name = azurerm_resource_group.main.name
  data_location       = "Europe"
  tags                = local.common_tags
}

# The Azure-managed domain (a subdomain of azurecomm.net) avoids needing custom-domain DNS
# verification entirely, at the cost of sending from an azurecomm.net address rather than your
# own domain. Swap domain_management to "CustomerManaged" with your own domain (plus the manual
# DNS TXT/CNAME verification that requires - outside Terraform's reach) once ready - see
# infra/README.md.
resource "azurerm_email_communication_service_domain" "main" {
  name              = "AzureManagedDomain"
  email_service_id  = azurerm_email_communication_service.main.id
  domain_management = "AzureManaged"
}

resource "azurerm_communication_service_email_domain_association" "main" {
  communication_service_id = azurerm_communication_service.main.id
  email_service_domain_id  = azurerm_email_communication_service_domain.main.id
}
