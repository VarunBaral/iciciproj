# otel-microservice

Spring Boot microservice with OpenTelemetry (console exporters), simple in-memory auth, and a minimal frontend.

## Prerequisites
- Java 17 (Temurin 17.x)
- Maven

## Run
From project root:
```bash
mvn clean package
mvn spring-boot:run
```

Open frontend:
`http://localhost:8080/`

Test APIs (Postman / curl):
- GET /api/hello?name=Archisman
- GET /api/users
- POST /api/login  (JSON body: {"username":"archisman","password":"pass123"})

## Test users
- archisman / pass123
- soumyaranjan / abc@123
- akash / test123
- sagar / secure456
- sunil / dev999

## Telemetry
- Metrics are exported to console every 5 seconds by the LoggingMetricExporter.
- Login attempts are recorded with an attribute `username` so you can see per-user metrics in exporters that support labels.
- Traces (spans) are created for login and hello operations and include the username attribute.

## Frontend
A simple HTML page is served at `/` (located in `src/main/resources/static/index.html`) to test hello and login from the browser.

## Postman
Create a POST request to `http://localhost:8080/api/login` with Body -> raw -> JSON:
```
{
  "username": "archisman",
  "password": "pass123"
}
```

Check server logs for telemetry output and metric exports.
