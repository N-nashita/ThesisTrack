# ThesisTrack

ThesisTrack is a web application for managing undergraduate thesis projects. It provides separate workflows for administrators, supervisors, and students, including thesis assignment, milestone tracking, report submission, reviews, and final results.

## System Architecture

Save the supplied architecture image at `docs/images/ThesisTrack_System_Architecture.png`.

![ThesisTrack system architecture](docs/images/ThesisTrack_System_Architecture.png)

## Features

- **Admin:** Create student and supervisor accounts, assign supervisors to students, and view thesis results.
- **Supervisor:** Manage assigned theses, schedule meetings, create milestones, and review student submissions.
- **Student:** View thesis progress and submit milestone reports.
- **Authentication:** Spring Security form login for the web application and JWT-based authentication for the REST API.
- **Reports:** Upload PDF, DOC, or DOCX files. Downloads are restricted to the admin and the thesis's student or supervisor.
- **Results:** Calculate marks and generate final results after all thesis milestones are approved.
- **Monitoring:** Spring Boot Actuator metrics can be scraped by Prometheus; Grafana is available for dashboards.

## Technology Stack

- Java 17
- Spring Boot 4.1.2
- Maven
- Spring MVC and Thymeleaf
- Spring Security
- Spring Data JPA
- PostgreSQL
- JWT (JJWT)
- Spring Boot Actuator, Micrometer, and Prometheus
- Docker and Docker Compose
- GitHub Actions

## Requirements

For local development:

- Java 17
- Docker Desktop with Docker Compose, for PostgreSQL
- Git (optional)

For the Docker-based setup, Docker Desktop is sufficient.

## Run Locally

From the repository root, start PostgreSQL:

```powershell
docker compose up -d db
```

Set local admin credentials and a JWT secret in the current PowerShell session. Choose your own values:

```powershell
$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "change-this-password"
$env:JWT_SECRET = "replace-with-a-long-random-secret"
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Open the login page:

- Web application: <http://localhost:8081/login>
- Actuator health: <http://localhost:8081/actuator/health>

The application creates an initial admin account from `ADMIN_EMAIL` and `ADMIN_PASSWORD` if that email does not already exist.

## Run with Docker Compose

Build and start the application, database, Prometheus, and Grafana:

```powershell
docker compose --profile app up -d --build app prometheus grafana
```

Check container status and application logs:

```powershell
docker compose --profile app ps
docker compose --profile app logs -f app
```

Open the services:

- ThesisTrack: <http://localhost:8081/login>
- Prometheus: <http://localhost:9090>
- Prometheus targets: <http://localhost:9090/targets>
- Grafana: <http://localhost:3000>

The `app` service uses the Compose `app` profile. Starting only `prometheus` and `grafana` does not start the application target they scrape.

Stop the services:

```powershell
docker compose --profile app down
```

The PostgreSQL data is stored in the `pgdata` Docker volume. Avoid `docker compose down -v` unless you intend to delete that data.

## Configuration

The application reads the following environment variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL for PostgreSQL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `ADMIN_EMAIL` | Email for the initial admin account |
| `ADMIN_PASSWORD` | Password for the initial admin account |
| `JWT_SECRET` | Secret used to sign JWTs |
| `PORT` | HTTP port; defaults to `8081` |
| `UPLOAD_DIR` | Directory for uploaded reports; defaults to `uploads` |

For local development, the Compose database uses the settings in `compose.yaml`. These are development defaults; use secure credentials and secrets for any shared or production deployment.

When configuring Docker, pass application variables through the `app` service's Compose `environment` or `env_file` configuration. A local `.env` file is not automatically passed to the container unless Compose references those variables.

## REST API

- `POST /api/auth/login` — authenticate with an email and password; returns a JWT.
- `GET /api/me` — return the authenticated user's details. Send the token as `Authorization: Bearer <token>`.

Role-specific API routes are grouped under `/api/admin`, `/api/supervisor`, and `/api/student`.

## Monitoring

Actuator exposes health and Prometheus metrics:

- `/actuator/health`
- `/actuator/prometheus`

Prometheus is configured in `monitoring/prometheus.yml` to scrape `app:8081/actuator/prometheus` from within the Docker Compose network. Start the application with the `app` profile so the `app` service is available to Prometheus.

## Tests

Run the test suite and verification build:

```powershell
.\mvnw.cmd verify
```

GitHub Actions also runs Maven verification with Java 17 for pushes and pull requests to `develop`, `main`, and `master`.

## Project Structure

```text
ThesisTrack/
├── .github/
│   └── workflows/
│       └── ci.yml
├── .mvn/
│   └── wrapper/
├── docs/                              # Add documentation images here
│   └── images/
│       └── ThesisTrack_System_Architecture.png
├── monitoring/
│   ├── grafana/
│   │   └── provisioning/
│   └── prometheus.yml
├── src/
│   ├── main/
│   │   ├── java/com/example/thesistrack/
│   │   │   ├── config/                # Security, grading, and data seeding
│   │   │   ├── controller/            # Web and REST controllers
│   │   │   ├── dto/                   # Request and response objects
│   │   │   ├── exception/             # Application exceptions and handlers
│   │   │   ├── factory/               # User factory
│   │   │   ├── grading/               # Grade calculation strategies
│   │   │   ├── model/                 # JPA entities and enums
│   │   │   ├── repository/            # Spring Data repositories
│   │   │   ├── security/              # Authentication and JWT components
│   │   │   ├── service/               # Application business logic
│   │   │   └── ThesisTrackApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   └── css/
│   │       ├── templates/
│   │       │   ├── admin/
│   │       │   ├── student/
│   │       │   ├── supervisor/
│   │       │   ├── fragments.html
│   │       │   └── login.html
│   │       └── application.properties
│   └── test/
│       ├── java/com/example/thesistrack/  # Unit and integration tests
│       └── resources/
│           └── application-test.properties
├── uploads/                            # Uploaded thesis reports
├── .dockerignore
├── .gitignore
├── compose.yaml
├── Dockerfile
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Security and Deployment Notes

- Do not use development credentials or the default JWT secret outside local development.
- Supply secrets through the deployment environment; do not commit them to the repository.
- Uploaded reports are stored under `UPLOAD_DIR`. The current Compose configuration does not mount that directory to persistent storage, so configure a persistent volume before relying on Docker uploads.
- The application uses JPA schema auto-update for development. Use an appropriate schema migration and backup strategy for production.