resource "random_password" "db_password" {
  length  = 24
  special = false
}

resource "azurerm_postgresql_flexible_server" "main" {
  name                   = "${local.name_prefix}-pg"
  resource_group_name    = azurerm_resource_group.main.name
  location               = azurerm_resource_group.main.location
  version                = "16"
  administrator_login    = var.db_username
  administrator_password = random_password.db_password.result

  storage_mb            = 32768
  sku_name              = "B_Standard_B1ms" # cheapest burstable tier
  backup_retention_days = 7

  tags = local.common_tags
}

resource "azurerm_postgresql_flexible_server_database" "main" {
  name      = var.db_name
  server_id = azurerm_postgresql_flexible_server.main.id
  collation = "en_US.utf8"
  charset   = "UTF8"
}

# A firewall rule with start=end="0.0.0.0" is Azure's documented special case meaning "allow
# connections from Azure services" (not the public internet) - this keeps the setup simple
# (no VNet integration / delegated subnet) while still requiring valid credentials to connect.
resource "azurerm_postgresql_flexible_server_firewall_rule" "allow_azure_services" {
  name             = "allow-azure-services"
  server_id        = azurerm_postgresql_flexible_server.main.id
  start_ip_address = "0.0.0.0"
  end_ip_address   = "0.0.0.0"
}
