System Architecture (text diagram)

Users -> CloudFront -> API Gateway / ALB -> API Gateway Layer
  - API Gateway handles TLS (ACM), auth JWT validation (lightweight), rate limiting
  - API requests routed to microservices in private subnets (ECS Fargate/EKS)

Microservices (each runs in its own container, auto-scaled):
- Auth Service (JWT, OTP) — RDS for user auth metadata; Secrets in Secrets Manager
- Voter Service (profiles, verification) — RDS PostgreSQL
- Election Service (elections, candidates) — RDS PostgreSQL
- Vote Service (casting votes) — RDS PostgreSQL (strong consistency)
- Fraud Detection Service — consumes events (Kinesis/MSK/SQS) and logs to DocumentDB
- Audit/Logging Service — MongoDB/DocumentDB for immutable audit_logs
- Notification Service — SNS/SQS for OTP and confirmations
- API Gateway / Edge — AWS API Gateway or ALB in front

Async Messaging:
- Use Amazon MSK (Kafka) for high-throughput event streams OR SQS+SNS for simpler queueing
- Events: vote_cast, vote_confirmed, fraud_alert, audit_event

Databases:
- PostgreSQL (Amazon RDS, Multi-AZ) for transactional data
- MongoDB (MongoDB Atlas on AWS or Amazon DocumentDB) for audit/fraud logs

Networking & Security:
- VPC with public and private subnets across AZs
- ALB + Security Groups + NACLs
- Private subnets for ECS tasks and DBs
- Secrets Manager for DB credentials
- ACM for TLS certs

Why this design: follows real-world production patterns (API Gateway, containerized microservices, managed DBs, event-driven pipelines) ensuring HA, scalability, and security.
