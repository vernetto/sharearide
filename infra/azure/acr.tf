resource "azurerm_container_registry" "main" {
  # ACR names must be globally unique and alphanumeric only (no hyphens).
  name                = substr(replace("${local.name_prefix}acr", "-", ""), 0, 50)
  resource_group_name = azurerm_resource_group.main.name
  location            = azurerm_resource_group.main.location
  sku                 = "Basic"
  admin_enabled       = false
  tags                = local.common_tags
}
