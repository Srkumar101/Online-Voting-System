PostgreSQL Schemas

Tables (strong consistency, FK and UNIQUE constraints):

1) voters
- id UUID PRIMARY KEY
- national_id_hash VARCHAR(128) NOT NULL UNIQUE -- hashed government id
- full_name VARCHAR(200)
- email VARCHAR(200) UNIQUE
- phone VARCHAR(32)
- verified BOOLEAN DEFAULT FALSE
- created_at TIMESTAMP
- updated_at TIMESTAMP

2) elections
- id UUID PRIMARY KEY
- name VARCHAR(255)
- description TEXT
- start_time TIMESTAMP
- end_time TIMESTAMP
- status VARCHAR(32) -- DRAFT, ACTIVE, ENDED
- created_by UUID (admin)

3) candidates
- id UUID PRIMARY KEY
- election_id UUID REFERENCES elections(id) ON DELETE CASCADE
- name VARCHAR(200)
- party VARCHAR(200)
- metadata JSONB

4) votes
- id UUID PRIMARY KEY
- voter_id UUID REFERENCES voters(id) ON DELETE CASCADE
- election_id UUID REFERENCES elections(id) ON DELETE CASCADE
- candidate_id UUID REFERENCES candidates(id)
- cast_at TIMESTAMP
- idempotency_key VARCHAR(128)
- device_fingerprint VARCHAR(256)
- ip_address CIDR
- CONSTRAINT unique_vote_per_voter UNIQUE (voter_id, election_id)
- CONSTRAINT unique_idempotency UNIQUE (idempotency_key, voter_id)

Indexes: votes(election_id), votes(voter_id)

MongoDB Collections (audit & fraud):
- audit_logs: { _id, timestamp, actor_id, action, resource, metadata, hash }
- fraud_events: { _id, timestamp, voter_id, election_id, reason, score, details }
- login_attempts: { _id, timestamp, voter_id, ip, device, success }

Audit logs in Mongo must be append-only; write-once semantics enforced by service layer and immutable retention policy.
