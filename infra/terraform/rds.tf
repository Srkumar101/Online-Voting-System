// RDS PostgreSQL (Multi-AZ) skeleton
resource "aws_db_subnet_group" "rds_subnets" {
  name       = "${var.project}-rds-subnets"
  subnet_ids = module.vpc.private_subnets
  description = "RDS subnet group - private subnets"
}

resource "aws_db_instance" "postgres" {
  identifier = "${var.project}-postgres"
  engine = "postgres"
  instance_class = "db.t3.medium"
  allocated_storage = 20
  username = var.db_username
  password = var.db_password
  db_subnet_group_name = aws_db_subnet_group.rds_subnets.name
  multi_az = true
  skip_final_snapshot = true
  storage_encrypted = true
}
