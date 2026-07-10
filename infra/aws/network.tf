# Minimal network: two private subnets exist only so RDS has a subnet group and the App Runner
# VPC Connector has somewhere to place its ENIs. No NAT gateway and no internet gateway are
# needed - nothing here requires outbound internet, and App Runner's egress to ECR/SES/Google's
# JWKS uses its separate public egress path, not the VPC connector. This keeps the network layer
# effectively free (VPC/subnets are free; only the VPC Connector itself has a small hourly cost).

resource "aws_vpc" "main" {
  cidr_block           = "10.20.0.0/16"
  enable_dns_support   = true
  enable_dns_hostnames = true
  tags                 = merge(local.common_tags, { Name = "${local.name_prefix}-vpc" })
}

resource "aws_subnet" "private" {
  count             = 2
  vpc_id            = aws_vpc.main.id
  cidr_block        = cidrsubnet(aws_vpc.main.cidr_block, 8, count.index)
  availability_zone = data.aws_availability_zones.available.names[count.index]
  tags              = merge(local.common_tags, { Name = "${local.name_prefix}-private-${count.index}" })
}

resource "aws_security_group" "apprunner_connector" {
  name_prefix = "${local.name_prefix}-apprunner-"
  description = "App Runner VPC Connector ENIs - egress only, used to reach RDS."
  vpc_id      = aws_vpc.main.id

  egress {
    description = "All outbound (reaches RDS on 5432 within the VPC)"
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = local.common_tags

  lifecycle {
    create_before_destroy = true
  }
}

resource "aws_security_group" "rds" {
  name_prefix = "${local.name_prefix}-rds-"
  description = "RDS Postgres - allows only the App Runner VPC Connector."
  vpc_id      = aws_vpc.main.id

  ingress {
    description     = "Postgres from App Runner"
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [aws_security_group.apprunner_connector.id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = local.common_tags

  lifecycle {
    create_before_destroy = true
  }
}

resource "aws_apprunner_vpc_connector" "main" {
  vpc_connector_name = "${local.name_prefix}-connector"
  subnets            = aws_subnet.private[*].id
  security_groups    = [aws_security_group.apprunner_connector.id]
  tags               = local.common_tags
}
