Security Overview

- TLS everywhere: CloudFront / ALB / API Gateway terminate TLS using ACM certs.
- JWT: short-lived access tokens (exp 5-15m) + refresh tokens; tokens stored in HttpOnly Secure cookies on frontend.
- Secrets: AWS Secrets Manager for DB creds and signing keys; rotate regularly.
- Encrypt sensitive fields: national_id_hash stored hashed (SHA-256+salt or Argon2 for PII before storing).
- SQL injection: use prepared statements / JPA parameter binding.
- Replay attacks: require Idempotency-Key header for state-changing endpoints; verify freshness via timestamps.
- Device fingerprinting: capture device info + store hashed fingerprint.
- Rate limiting: at API Gateway (per IP and per account) and service-level throttling.
- Internal service auth: mTLS or IAM Roles for tasks; services use short-lived AWS IAM roles for AWS calls.
- Logging & Audit: Immutable audit logs in DocumentDB; include cryptographic hash chain if required for non-repudiation.
- Network: restrict DB access to private subnets; minimal Security Group rules.
- DB: RDS with encryption at rest and in transit; DocumentDB encryption.
- Monitoring: CloudWatch, GuardDuty, and WAF for basic DDoS mitigation.
