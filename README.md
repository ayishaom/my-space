# My Space

**A personal workspace for managing opportunities, responsibilities and growth.**

My Space is an independently developed full-stack application designed to bring personal organisation, career development and intelligent assistance together in one central workspace.

The first version focuses on helping early-career technology professionals discover relevant opportunities, manage job applications and organise career-related responsibilities.

![Version](https://img.shields.io/badge/version-0.1.0-8B7D9B)
![Java](https://img.shields.io/badge/Java-21-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-Backend-6DB33F)
![React](https://img.shields.io/badge/React-TypeScript-61DAFB)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1)
![Tests](https://img.shields.io/badge/backend%20tests-109%20passed-2E8B57)

![My Space Dashboard](docs/screenshots/overview.png)

## The Vision

Modern life involves managing multiple responsibilities, opportunities, deadlines and personal goals across disconnected tools.

My Space aims to create a unified personal workspace that gradually evolves into a proactive personal assistant capable of supporting planning, decision-making, organisation and personal growth.

The initial release establishes the technical foundation through career management, task organisation, reminders and rule-based automation.

Future development will introduce dedicated personal spaces, beginning with **My Career Space**, alongside more advanced planning and intelligent assistance capabilities.

## Features

### Career Management

- Personal dashboard with career activity and application statistics.
- Job discovery and filtering.
- Personalised, rule-based job matching.
- Application tracking and status management.
- Technology opportunities across Sweden, Norway and eligible European remote markets.

### Organisation and Automation

- Personal tasks, priorities and deadlines.
- Scheduled reminders.
- Rule-based follow-up automation.
- Notifications and activity tracking.
- Centralised management of career-related responsibilities.

### Job Discovery and Data Reliability

- Integration with Arbetsförmedlingen / JobTech and Remotive.
- Automated eligibility filtering.
- Duplicate vacancy detection.
- Existing Swedish vacancy refresh.
- Incremental Swedish vacancy availability verification.
- Expired and inactive vacancy filtering.
- Preservation of historical application records.

### Security

- User registration and authentication.
- User-specific application and task data.
- Environment-based database credential configuration.
- Spring Security integration.

## Application Preview

### Dashboard

A central overview of opportunities, applications, tasks and recent activity.

![Dashboard](docs/screenshots/overview.png)

### Explore Jobs

Discover and filter relevant technology opportunities from integrated job providers.

![Explore Jobs](docs/screenshots/explore-jobs.png)

### Best Matches

Explore personalised job recommendations based on eligibility and matching criteria.

![Best Matches](docs/screenshots/best-matches.png)

### Application Tracker

Organise job applications and monitor their progress throughout the recruitment process.

![Application Tracker](docs/screenshots/applications.png)

### Tasks and Reminders

Manage priorities, deadlines and career-related responsibilities.

![Tasks and Reminders](docs/screenshots/tasks.png)

### Authentication

A minimal authentication interface for accessing a personal workspace.

![Authentication](docs/screenshots/login.png)

## Technology Stack

| Layer | Technology |
| --- | --- |
| Frontend | React, TypeScript, Vite |
| Backend | Java 21, Spring Boot |
| API | REST |
| Database | PostgreSQL 18 |
| Persistence | Spring Data JPA, Hibernate |
| Database migrations | Flyway |
| Security | Spring Security |
| Build tools | Maven, npm |
| Containerisation | Docker, Docker Compose |
| Continuous integration | GitHub Actions |
| Backend testing | JUnit, Mockito |
| Frontend quality checks | ESLint, TypeScript |

## System Architecture

```text
                 My Space
                     |
            React + TypeScript
                     |
                 REST API
                     |
             Spring Boot Backend
                     |
    +----------------+----------------+
    |                |                |
 Job Discovery   Career Services   Automation
 & Matching      & User Data       & Reminders
    |                |                |
    |                +----------------+
    |                         |
External Job APIs         PostgreSQL
    |
    +-- JobTech
    +-- Remotive
```

The application follows a layered architecture that separates presentation, business logic, persistence and external integrations.

The backend handles authentication, job imports, eligibility filtering, personalised matching, application management, tasks and automation.

The frontend communicates with the backend through REST APIs and provides a unified interface for managing personal career activities.

Flyway manages version-controlled database schema migrations.

## Engineering Highlights

### Vacancy Lifecycle Management

Swedish job listings are identified using provider-specific identifiers where available.

Existing listings can be refreshed without creating duplicate records. Vacancy availability is verified incrementally in bounded batches to manage external API requests.

Unavailable vacancies are marked inactive rather than deleted, preserving historical application records and associated data.

### Eligibility and Matching

The matching system combines rule-based eligibility checks with personalised scoring.

Filtering considers geographical eligibility, experience requirements, job titles, application deadlines and vacancy availability.

The current implementation prioritises transparency and predictable behaviour over opaque recommendation models.

### Reliability

External provider failures are handled independently, allowing the application to communicate import outcomes without treating every provider failure as a complete system failure.

Backend tests cover eligibility rules, matching behaviour, vacancy identifiers, deadline parsing, listing updates and vacancy verification.

### Deployment and Configuration

Docker Compose provides a containerised environment for the frontend, backend and database.

Database credentials are supplied through environment variables rather than hardcoded application configuration.

A GitHub Actions workflow is included for automated quality checks.

## Getting Started

### Prerequisites

- Git
- Docker Desktop with Docker Compose

For local development:

- Java 21 or a compatible newer JDK
- Node.js and npm

### Run with Docker

From the project root, create your local environment configuration.

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux or macOS:

```bash
cp .env.example .env
```

Open `.env` and replace the example database password with your own strong password.

Do not commit the `.env` file to version control.

Build and start the application:

```bash
docker compose up -d --build
```

The application is available at:

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080

Check container status:

```bash
docker compose ps
```

Stop the application while preserving database data:

```bash
docker compose stop
```

## Local Development

The following commands are intended for Windows PowerShell.

Stop the containerised frontend and backend if they are running:

```powershell
docker compose stop frontend backend
```

Start PostgreSQL:

```powershell
docker compose up -d postgres
```

### Backend

Open a terminal in the project root.

Set `ORBIC_DB_PASSWORD` in your terminal environment to the same password configured in your local `.env` file.

Then start the backend:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend runs on port 8080.

### Frontend

Open a separate terminal in the project root:

```powershell
cd frontend
npm install
npm run dev
```

The development frontend is available at:

http://localhost:5173

## Testing and Quality Assurance

### Backend Tests

From the project root:

```powershell
cd backend
.\mvnw.cmd test
```

### Frontend Quality Checks

From the project root:

```powershell
cd frontend
npm install
npm run lint
npm run build
```

### Release Validation

| Validation | Result |
| --- | --- |
| Backend tests | 109 passed |
| Test failures | 0 |
| Test errors | 0 |
| Frontend lint | Passed |
| Frontend production build | Passed |
| Docker build and startup | Passed |
| Flyway database migrations | 11 validated |
| Live job provider integration | Verified |
| Live Swedish vacancy verification | Verified |

These results reflect local development and release preparation testing.

## External Job Providers

### Arbetsförmedlingen / JobTech

Provides Swedish job opportunities through the JobTech API.

My Space imports relevant vacancies, refreshes existing listings, applies eligibility rules and verifies vacancy availability incrementally.

Website: https://jobtechdev.se/

### Remotive

Provides remote technology job opportunities.

Imported vacancies are filtered according to relevance, experience requirements and geographical eligibility.

Website: https://remotive.com/

Job listing coverage, availability and accuracy depend on the respective external providers.

## Known Limitations

- Job matching currently uses rule-based eligibility and scoring.
- External job provider coverage and availability may vary.
- Job discovery does not represent every available opportunity in the supported markets.
- Swedish vacancy verification is incremental rather than continuous.
- Automatic Remotive vacancy deactivation is not yet implemented.
- Growth Garden is reserved for a future release.
- Advanced autonomous assistant capabilities are not part of the current version.

## Roadmap

### v0.1.0 — Core Platform

- [x] Personal dashboard
- [x] Job discovery and filtering
- [x] Personalised job matching
- [x] Application tracking
- [x] Tasks and reminders
- [x] Rule-based automation
- [x] Notifications and activity tracking
- [x] User authentication
- [x] External job provider integration
- [x] Swedish vacancy lifecycle management
- [x] Docker deployment
- [x] Automated backend testing
- [x] GitHub Actions workflow

### v0.2.0 — Career Growth

Planned development:

- [ ] Growth Garden
- [ ] Expanded career planning functionality
- [ ] Improved remote vacancy lifecycle management
- [ ] Enhanced job matching
- [ ] Further development of My Career Space

### Long-Term Vision

- Dedicated workspaces for different areas of personal life.
- Intelligent weekly planning and task decomposition.
- Proactive reminders and follow-up assistance.
- Workload balancing and priority management.
- Personal growth and progress tracking.
- Context-aware recommendations.
- User-authorised delegation of routine actions.
- Increasingly proactive personal assistant capabilities.

The roadmap represents intended development directions rather than currently available functionality.

## Project Status

My Space is an independently developed full-stack portfolio project with a long-term product vision.

The project demonstrates practical experience in full-stack development, REST API design, relational database management, external API integration, authentication, automation, software testing, containerisation and continuous integration.

Originally developed under the working name **Orbic**, the application has evolved into **My Space** to reflect its broader purpose beyond career management.

## Author

**Ayisha**

Independent developer and creator of My Space.

## Copyright

Copyright © 2026 Ayisha. All rights reserved.

No open-source license is currently granted for this project.