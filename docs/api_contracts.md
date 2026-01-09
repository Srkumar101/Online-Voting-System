API Contracts (summaries)

Auth Service
- POST /auth/register
  - body: { fullName, email, phone, nationalId (hashed client-side?) }
  - response: { registrationId, status }
- POST /auth/verify-otp
  - body: { registrationId, otp }
  - response: { jwt, refreshToken }
- POST /auth/login
  - body: { username, password }
  - response: { jwt, refreshToken }
- POST /auth/refresh
  - body: { refreshToken }
  - response: { jwt, refreshToken }

Voter Service
- GET /voters/{id}
- POST /voters/{id}/verify-id -> triggers government ID simulation check

Election Service
- POST /elections
- GET /elections
- POST /elections/{id}/candidates
- PATCH /elections/{id}/status (start/stop)

Vote Service
- POST /votes
  - headers: Authorization: Bearer <jwt>, Idempotency-Key: <key>
  - body: { electionId, candidateId }
  - response: { voteId, status }
  - errors: 409 if duplicate vote or already voted
- GET /votes/{voterId}?electionId= -> only allowed for admin/audit

Fraud Service
- POST /fraud/scan
  - body: event payload (vote_cast, login)
- GET /fraud/alerts

Audit Service
- GET /audit?resource=&actor=&from=&to=

Notes:
- All services accept and emit events on Kafka/MSK or SNS for cross-service audit.
- API Gateway performs JWT validation and basic rate limiting; services still validate tokens.
