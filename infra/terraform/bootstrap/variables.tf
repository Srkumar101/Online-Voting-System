variable "region" {
  type    = string
  default = "us-east-1"
}

variable "bucket_name" {
  type        = string
  description = "S3 bucket name for Terraform remote state"
}

variable "dynamodb_table" {
  type        = string
  description = "DynamoDB table name for Terraform state locking"
}

variable "tags" {
  type    = map(string)
  default = {}
}
