Student Registration - Java Spring Boot (minimal)

How to run:
- Requires Java 17+, Maven.
- From project root run:
  mvn spring-boot:run
- H2 console available at http://localhost:8080/h2-console
- Default seeded users:
  admin@example.com / adminpass (ROLE_ADMIN)
  verifier@example.com / verifierpass (ROLE_VERIFIER)

API highlights:
- POST /api/auth/register {email,password,fullName,phone}
- POST /api/auth/login {email,password} -> returns X-Auth-Token
- Use header X-Auth-Token: <token> for authenticated requests
- POST /api/applications/create {course}
- GET /api/applications/mine
- GET /api/applications/pending  (admin/verifier)
- POST /api/applications/{id}/review {status,notes}  (admin/verifier)
- POST /api/documents/upload/{applicationId} multipart file (student)
- GET /api/admin/export  (admin)
