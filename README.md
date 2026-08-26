# Insurance Microservices Platform

A real-time, runnable insurance domain project built with Java 8, Spring Boot,
Spring Security + JWT (RBAC), OpenFeign, Resilience4j, MySQL/JPA, Docker and
Docker Compose, Kubernetes manifests, and a GitHub Actions CI pipeline.

No Eureka, no Redis, no Kafka, no Prometheus/Grafana — service-to-service
routing uses static URLs (docker-compose service names / env vars), by design.

## Architecture

```
Client
  |
  v
API Gateway (8080)
  |
  +---------------+----------------+
  |                |                |
  v                v                v
Auth Service   Insurance         Claim Service
(8081)         Service (8082)    (8083)
  |                |                |  (OpenFeign + Resilience4j)
MySQL          MySQL                +------> Insurance Service
(authdb)       (insurancedb)                 MySQL (claimdb)
```

Each service follows: **Controller -> Service -> ServiceImpl -> Repository**,
with DTOs, JPA entities, Bean Validation, and a `@RestControllerAdvice`
global exception handler.

## Prerequisites (on your machine)

- Java 8 (JDK 8)
- Maven 3.6+
- Docker + Docker Compose
- Git
- Postman (for testing)
- An internet connection the first time you build (Maven downloads dependencies)

## Quick Start (Docker Compose — recommended)

```bash
git clone <your-repo-url>
cd insurance-microservices
docker compose up --build
```

This starts, in order: MySQL -> auth-service (8081) -> insurance-service (8082)
-> claim-service (8083) -> api-gateway (8080). Give it 1-2 minutes on first run
while Maven resolves dependencies inside each build stage.

Check everything is up:
```bash
curl http://localhost:8080/api/auth/register   # should return 405/400, not connection refused
docker ps
```

Stop everything:
```bash
docker compose down          # keep the MySQL data volume
docker compose down -v       # also wipe the MySQL data volume
```

## Running Locally Without Docker (step by step)

1. Start MySQL locally (or `docker run -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8.0`).
2. In four separate terminals, from each service folder:
   ```bash
   cd auth-service        && mvn spring-boot:run
   cd insurance-service    && mvn spring-boot:run
   cd claim-service         && mvn spring-boot:run
   cd api-gateway            && mvn spring-boot:run
   ```
3. Services default to `localhost` for MySQL and for calling each other
   (see each `application.yml`), so no env vars are required locally.

## Role-Based Access Control (RBAC)

| Role     | Can do |
|----------|--------|
| CUSTOMER | View own policies/claims, file a claim |
| AGENT    | Create/update policies, review/approve/reject claims |
| ADMIN    | Everything, including delete |

Roles are embedded as a claim inside the JWT at login and read by each
service's `JwtAuthenticationFilter` / the gateway's `JwtAuthenticationGatewayFilterFactory`.

## Testing with Postman

Import `postman/Insurance-Microservices.postman_collection.json`. Flow:
1. Register an AGENT and a CUSTOMER.
2. Login as the AGENT, copy the `token` from the response into the collection's
   `token` variable.
3. Create a policy for the customer.
4. Login as the CUSTOMER, update `token`, file a claim against that policy.
5. Login as the AGENT again to approve/reject the claim.

## Git Branching / Commit Workflow

```
main          <- production-ready, protected
 └─ develop   <- integration branch
     └─ feature/auth-jwt
     └─ feature/policy-crud
     └─ feature/claim-feign-resilience4j
     └─ feature/api-gateway-routing
```

Typical flow:
```bash
git checkout develop
git pull
git checkout -b feature/policy-crud
# ...work, commit in small units...
git add .
git commit -m "feat(insurance-service): add policy CRUD with validation"
git push origin feature/policy-crud
# open a PR into develop, get it reviewed, squash-merge
```

Suggested commit prefixes: `feat`, `fix`, `test`, `docs`, `refactor`, `chore`.

## Kubernetes (optional)

Plain manifests (no Helm) are in `k8s/`. Build local images first, then:
```bash
docker build -t auth-service:latest ./auth-service
docker build -t insurance-service:latest ./insurance-service
docker build -t claim-service:latest ./claim-service
docker build -t api-gateway:latest ./api-gateway
kubectl apply -f k8s/
```

## CI/CD

`.github/workflows/ci.yml` runs `mvn clean verify` (compiles + runs JUnit/Mockito
tests) for each service on every push/PR, then builds the Docker images.

## Project Layout

```
insurance-microservices/
├── auth-service/         Registration, login, JWT issuing
├── insurance-service/     Policy CRUD, RBAC
├── claim-service/          Claim CRUD, Feign -> insurance-service, Resilience4j
├── api-gateway/             Spring Cloud Gateway, JWT check on every route
├── init-db/                  MySQL init SQL (creates 3 schemas)
├── k8s/                       Kubernetes manifests
├── postman/                    Postman collection
├── .github/workflows/ci.yml     GitHub Actions pipeline
└── docker-compose.yml
```
