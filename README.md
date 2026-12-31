<p align="center">
  <img src="assets/logo.svg" alt="SmartCampus logo" width="480" />
</p>

# SmartCampus

A comprehensive academic management platform for universities to manage departments, programs, modules, teachers, and pedagogical activities.

[![GitHub - Smart-Campus](https://img.shields.io/badge/GitHub-Smart--Campus-181717?logo=github)](https://github.com/MOHAMED-EL-HADDIOUI/Smart-Campus)
[![GitHub - AI-Powered Cloud Defense](https://img.shields.io/badge/GitHub-AI--Powered%20Cloud%20Defense%20of%20Critical%20NI-181717?logo=github)](https://github.com/MOHAMED-EL-HADDIOUI/AI-Powered-Cloud-Defense-of-Critical-National-Infrastructure-CNI-.git)
[![LinkedIn - Mohamed El-Haddioui](https://img.shields.io/badge/LinkedIn-Mohamed%20El--Haddioui-0A66C2?logo=linkedin)](https://www.linkedin.com/in/mohamed-el-haddioui-ba8ba8170/)

![Java](https://img.shields.io/badge/Java-21-green?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-6DB33F?logo=springboot)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react)
![TypeScript](https://img.shields.io/badge/TypeScript-5.4-3178C6?logo=typescript)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-24-2496ED?logo=docker)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## Overview

SmartCampus is a production-grade university academic management platform built with Clean Architecture and Domain-Driven Design. It provides comprehensive tools for managing academic institutions, including student management, course scheduling, grading, and analytics.

### Key Features

- **Department Management** - Organize academic departments and programs
- **Course Management** - Manage modules, elements, and teaching activities
- **Teacher Management** - Handle permanent and adjunct faculty
- **Student Management** - Track enrollment, grades, and attendance
- **Grade Management** - Continuous assessment with GPA calculation
- **Exam Management** - Scheduling, rooms, and invigilators
- **Attendance Tracking** - QR code and manual attendance
- **Document Generation** - PDF certificates, transcripts, reports
- **Dashboard & Analytics** - Real-time statistics and charts
- **Multi-tenant Support** - Multiple institutions on one platform
- **AI Features** - Chatbot, recommendations, risk prediction
- **Internationalization** - English, French, Arabic, Spanish

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3.3.3, Spring Security |
| Frontend | React 18, TypeScript, Vite, Material-UI |
| Database | PostgreSQL 16 with Flyway migrations |
| Cache | Caffeine (in-memory) |
| Build | Maven (backend), npm (frontend) |
| Container | Docker, Docker Compose |
| Orchestration | Kubernetes, Helm |
| IaC | Terraform (AWS) |
| CI/CD | GitHub Actions |
| Monitoring | Prometheus, Grafana |

---

## Quick Start

### Docker (Recommended)

```bash
# Clone the repository
git clone https://github.com/MOHAMED-EL-HADDIOUI/Smart-Campus.git
cd smartcampus

# Start all services
docker compose up -d

# Check status
docker compose ps
```

**Access points:**

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/api/swagger-ui.html |
| pgAdmin | http://localhost:5050 |

**Development demo account:** the development profile seeds an initial `admin` account with the temporary password `admin123`. This account is for local development only. A forward-only migration disables the seeded demo accounts when the application runs outside the `development` or `local` profiles. Never reuse the demo password.

PostgreSQL and pgAdmin credentials are supplied through your local environment configuration; the project does not ship default database or pgAdmin passwords.

---

## Local Development

### Prerequisites

- Java 21
- Node.js 20+
- PostgreSQL 16
- Maven 3.8+

### Backend Setup

```bash
cd backend
./mvnw spring-boot:run
```

### Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

---

## Project Structure

```
SmartCampus/
├── assets/                      # Logos and brand assets
├── backend/                    # Spring Boot API
│   └── src/main/java/fr/smartcampus/
│       ├── domain/entity/      # JPA entities
│       ├── application/service/ # Business logic
│       ├── infrastructure/     # Repositories, security
│       └── presentation/       # REST controllers
├── frontend/                   # React application
│   └── src/
│       ├── api/               # API client
│       ├── components/        # UI components
│       ├── pages/             # Page components
│       └── contexts/          # React contexts
├── docs/                       # Documentation
├── k8s/                        # Kubernetes manifests
├── helm/                       # Helm charts
├── terraform/                  # Infrastructure as Code
├── docker-compose.yml          # Development stack
└── docker-compose.prod.yml     # Production stack
```

---

## API Documentation

Access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api/v3/api-docs

---

## Documentation

| Document | Description |
|----------|-------------|
| [docs/ARCHITECTURE_BOOK.md](docs/ARCHITECTURE_BOOK.md) | System architecture |
| [docs/DEVELOPER_HANDBOOK.md](docs/DEVELOPER_HANDBOOK.md) | Developer guide |
| [docs/DEPLOYMENT_GUIDE.md](docs/DEPLOYMENT_GUIDE.md) | Deployment instructions |
| [docs/API_BOOK.md](docs/API_BOOK.md) | API reference |
| [docs/SECURITY_GUIDE.md](docs/SECURITY_GUIDE.md) | Security documentation |
| [docs/USER_MANUAL.md](docs/USER_MANUAL.md) | End-user guide |

---

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

---

## Security

See [SECURITY.md](SECURITY.md) for security policy and vulnerability reporting.

---

## License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## Author & Links

Created and maintained by **Mohamed El-Haddioui**.

| Resource | Link |
|----------|------|
| GitHub - SmartCampus | https://github.com/MOHAMED-EL-HADDIOUI/Smart-Campus |
| GitHub - AI-Powered Cloud Defense of Critical National Infrastructure (CNI) | https://github.com/MOHAMED-EL-HADDIOUI/AI-Powered-Cloud-Defense-of-Critical-National-Infrastructure-CNI- |
| LinkedIn | https://www.linkedin.com/in/mohamed-el-haddioui-ba8ba8170/ |
