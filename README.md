# Digital Identity Verification Platform

Secure identity verification platform for customer onboarding. Users upload identity documents, and the system validates authenticity, performs face matching, and integrates with a third-party verification provider.

## Tech Stack

- **Backend:** Java 11, Spring Boot 2.5.4, PostgreSQL, Redis, AWS S3
- **Frontend:** Angular 12, Bootstrap 4
- **Infrastructure:** Docker, Kubernetes, AWS EC2, Jenkins

## Verification Workflow

```
INITIATED → DOCUMENTS_UPLOADED → PROVIDER_PENDING → APPROVED / REJECTED / MANUAL_REVIEW
```

1. Customer starts a session and selects document type
2. Uploads ID document (front)
3. Uploads selfie for face matching
4. System auto-submits to provider — async result in ~2s
5. Operator reviews MANUAL_REVIEW cases

## Running Locally

```bash
docker-compose up -d
```

- Frontend: http://localhost
- Backend API: http://localhost:8080/api

## Demo Accounts

| Email | Password | Role |
|-------|----------|------|
| john.smith@example.com | password123 | Customer |
| jane.doe@example.com | password123 | Customer |
| operator@idverify.com | admin123 | Operator |
| admin@idverify.com | admin123 | Admin |

## Kubernetes Deployment

```bash
kubectl apply -f k8s/
```
