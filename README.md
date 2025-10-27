# Plateforme de Défis de Programmation (Java, no Spring)

Project skeleton implementing the layered + microservices architecture using plain Java (no Spring Boot).

Modules:
- api-gateway (port 8080) — simple HTTP proxy to services
- user-service (port 8081) — in-memory user CRUD
- judge-service (port 8084) — simulate evaluation pipeline (Chain of Responsibility)

Build & run (with Maven):

1) Build everything:

```powershell
mvn -v ; mvn -T 1C clean package
```

2) Run each service (in separate terminals) via exec plugin for development:

```powershell
# User service
mvn -pl user-service exec:java

# Judge service
mvn -pl judge-service exec:java

# API Gateway
mvn -pl api-gateway exec:java
```

Try it:
- Create user:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/users -Body (@{username='alice';email='a@b.com'} | ConvertTo-Json) -ContentType 'application/json'
```

- Evaluate submission (simulate passing tests by including expected outputs in code):

```powershell
$body = @{
  language = 'java'
  code = 'print("OK") // EXPECTED: OK'
  testCases = @(@{input=''; expectedOutput='OK'})
} | ConvertTo-Json -Depth 10

Invoke-RestMethod -Method Post -Uri http://localhost:8080/judge/evaluate -Body $body -ContentType 'application/json'
```

Notes:
- This is a minimal, educational skeleton to demonstrate the architecture without Spring Boot.
- The Judge service simulates syntax/compilation/test validators. Replace simulation with real sandboxed compilation/execution for production.