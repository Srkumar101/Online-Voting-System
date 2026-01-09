// DocumentDB / MongoDB Atlas note: prefer MongoDB Atlas for managed Mongo on AWS.
// Skeleton to create Amazon DocumentDB (not recommended for full Mongo compatibility without testing).

resource "aws_docdb_cluster" "docdb" {
  cluster_identifier = "${var.project}-docdb"
  master_username = var.db_username
  master_password = var.db_password
  skip_final_snapshot = true
}

// In production consider MongoDB Atlas provider or a managed offering for full compatibility.
