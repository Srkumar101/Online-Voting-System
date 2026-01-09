Terraform Backend Bootstrap
==========================

This folder contains a small Terraform configuration to provision an S3 bucket and DynamoDB table used for Terraform remote state and locking.

Usage
-----

1. Provide values for `bucket_name` and `dynamodb_table` (choose globally-unique S3 bucket name).

2. Initialize and apply:

```bash
cd infra/terraform/bootstrap
terraform init
terraform apply -var 'bucket_name=your-unique-bucket-name' -var 'dynamodb_table=your-lock-table' -auto-approve
```

3. After creation, configure your other Terraform runs to use the S3 backend with `-backend-config` flags or update `terraform init` command in CI.

Notes
-----
- The S3 bucket is created with server-side encryption (AES256), versioning enabled, and lifecycle rules to expire old objects and noncurrent versions.

Security hardening applied:

- Public access is blocked via `aws_s3_bucket_public_access_block`.
- A bucket policy denies requests that do not use TLS (enforces `aws:SecureTransport`).
- Lifecycle rules: incomplete multipart uploads aborted after 7 days, noncurrent versions expire after 30 days, and objects expire after 365 days.
