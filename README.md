# Task Manager Microservices

> A production-ready microservices backend system built with Spring Boot, demonstrating modern backend engineering concepts including service-to-service communication, database-per-service architecture, and API Gateway patterns.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue.svg)](https://docs.docker.com/compose/)

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Installation](#installation)
- [Usage](#usage)
- [API Documentation](#api-documentation)
- [Configuration](#configuration)
- [Project Structure](#project-structure)
- [Contributing](#contributing)
- [License](#license)
- [Acknowledgments](#acknowledgments)

---

## Overview

Task Manager Microservices is a learning-focused microservices architecture implementation designed to teach and demonstrate production-grade backend engineering patterns. The project implements a complete authentication and task management system split into independently deployable services.

### Key Benefits

- **Modular Design**: Each service has clear boundaries and responsibilities
- **Independent Deployment**: Services can be built, deployed, and scaled independently
- **Database Isolation**: Each service owns its database, preventing tight coupling
- **API Gateway**: Single entry point with routing and cross-cutting concerns handled centrally
- **Production-Ready**: Includes Docker containerization, health checks, and proper error handling

---

## Features

- 🔐 **Authentication Service** — User registration, JWT-based authentication, token refresh and validation
- 📋 **Task Service** — Complete CRUD operations for tasks with user isolation and completion tracking
- 🔔 **Notification Service** — Auto-generated notifications triggered by task lifecycle events
- 🚪 **API Gateway** — Centralized routing, CORS support, single entry point for all services
- 🐳 **Docker Orchestration** — Complete containerized setup with Docker Compose

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        API GATEWAY                           │
│                    Port 8080 (Public Entry)                  │
│                    Routes requests to services              │
└──────┬─────────────────┬─────────────────┬──────────────────┘
       │                 │                 │
       ▼                 ▼                 ▼
┌─────────────┐  ┌─────────────┐  ┌──────────────────┐
│Auth Service │  │Task Service │  │Notification      │
│  Port 8081  │  │  Port 8082  │  │   Service        │
│             │  │             │  │   Port 8083      │
│ • Register  │  │ • Create    │──│                  │
│ • Login     │──│ • Update    │  │ • Create notif   │
│ • JWT       │  │ • Delete    │──│ • List notif     │
└──────┬──────┘  │ • Complete  │  └──────────────────┘
       │         └──────┬──────┘
       │                │
       ▼                ▼
┌─────────────┐  ┌─────────────┐
│  auth-db    │  │  task-db    │
│  (Postgre)  │  │  (Postgre)  │
│  Port 5433  │  │  Port 5434  │
└─────────────┘  └─────────────┘
```

### Microservices Patterns Implemented

| Pattern                         | Implementation                                           |
| ------------------------------- | -------------------------------------------------------- |
| **Database-per-Service**        | Each service owns dedicated PostgreSQL database          |
| **Inter-Service Communication** | REST calls with token propagation via NotificationClient |
| **API Gateway**                 | Spring Cloud Gateway for routing and CORS                |
| **Service Discovery**           | Docker Compose DNS-based service resolution              |
| **Graceful Degradation**        | Task creation succeeds even if notifications fail        |

---

## Tech Stack

| Component      | Technology                          |
| -------------- | ----------------------------------- |
| **Language**   | Java 21 (LTS)                       |
| **Framework**  | Spring Boot 3.x / 4.x               |
| **Security**   | Spring Security, JWT (JJWT library) |
| **Database**   | PostgreSQL 17                       |
| **Gateway**    | Spring Cloud Gateway                |
| **Build Tool** | Maven                               |
| **Containers** | Docker 25+, Docker Compose 2+       |
| **Utilities**  | Lombok, Jackson                     |

---

## Installation

### Prerequisites

- Java 21 JDK ([Download](https://openjdk.org/projects/jdk/21/))
- Maven 3.9+ ([Download](https://maven.apache.org/download.cgi))
- Docker & Docker Compose ([Install](https://docs.docker.com/get-docker/))
- Git

### Quick Start

```bash
# 1. Clone the repository
git clone https://github.com/Rancy21/task-manager-microservices.git
cd task-manager-microservices

# 2. Configure environment variables
cp .env.example .env  # Edit with your values

# 3. Start all services
docker compose up -d

# 4. Verify all containers are running
docker compose ps
```

### Environment Setup

Create a `.env` file in the project root:

```properties
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_secure_password
POSTGRES_DB=authdb
JWT_SECRET=your_jwt_secret_key_minimum_32_characters
```

> ⚠️ **Important**: Never commit `.env` to version control. The `.gitignore` file excludes it by default.

---

## Usage

### 1. Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "password123"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

Response:

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "abc123...",
  "tokenType": "Bearer"
}
```

### 3. Create a Task

```bash
export TOKEN="your_access_token_here"

curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "title": "Learn Microservices",
    "description": "Complete this tutorial project"
  }'
```

### 4. View Notifications (Auto-generated)

```bash
curl http://localhost:8080/api/notifications \
  -H "Authorization: Bearer $TOKEN"
```

---

## API Documentation

### Auth Endpoints (`/api/auth`)

| Method | Endpoint             | Description                     | Auth Required |
| ------ | -------------------- | ------------------------------- | ------------- |
| POST   | `/api/auth/register` | Create new user account         | No            |
| POST   | `/api/auth/login`    | Authenticate and receive tokens | No            |
| POST   | `/api/auth/refresh`  | Refresh access token            | No\*          |
| POST   | `/api/auth/validate` | Validate JWT token              | Yes           |
| POST   | `/api/auth/logout`   | Revoke refresh token            | Yes           |

\* Requires refresh token in request body

### Task Endpoints (`/api/tasks`)

| Method | Endpoint                   | Description           | Auth Required |
| ------ | -------------------------- | --------------------- | ------------- |
| POST   | `/api/tasks`               | Create a new task     | Yes           |
| GET    | `/api/tasks`               | List all user's tasks | Yes           |
| PUT    | `/api/tasks/{id}`          | Update task details   | Yes           |
| DELETE | `/api/tasks/{id}`          | Remove a task         | Yes           |
| PATCH  | `/api/tasks/{id}/complete` | Mark as completed     | Yes           |

### Notification Endpoints (`/api/notifications`)

| Method | Endpoint             | Description                    | Auth Required |
| ------ | -------------------- | ------------------------------ | ------------- |
| POST   | `/api/notifications` | Create notification (internal) | Yes           |
| GET    | `/api/notifications` | List user's notifications      | Yes           |

> 🔔 **Note**: Notifications are automatically created when tasks are created or completed.

---

## Configuration

### Service Ports

| Service         | Internal | External | Description               |
| --------------- | -------- | -------- | ------------------------- |
| API Gateway     | 8080     | 8080     | Single public entry point |
| Auth Service    | 8081     | 8081     | Authentication & JWT      |
| Task Service    | 8082     | 8082     | Task CRUD operations      |
| Notification    | 8083     | 8083     | Notification management   |
| auth-db         | 5432     | 5433     | Auth database             |
| task-db         | 5432     | 5434     | Task database             |
| notification-db | 5432     | 5435     | Notification database     |

### Environment Variables

| Variable            | Description                        | Example                      |
| ------------------- | ---------------------------------- | ---------------------------- |
| `POSTGRES_USER`     | Database username                  | `postgres`                   |
| `POSTGRES_PASSWORD` | Database password                  | `secret123`                  |
| `JWT_SECRET`        | JWT signing secret                 | `my_secret_key_min_32_chars` |
| `DB_HOST`           | Database host (auto-set by Docker) | `auth-db`                    |

### Docker Commands

```bash
# Start all services
docker compose up -d

# View logs
docker compose logs -f

# View specific service logs
docker compose logs -f task-service

# Stop all services
docker compose down

# Stop and remove all data
docker compose down -v

# Rebuild specific service
docker compose up -d --build task-service
```

---

## Project Structure

```
task-manager-microservices/
├── gateway/                          # API Gateway
│   ├── src/main/java/com/todo/gateway/
│   │   └── GatewayApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── auth-service/                     # Authentication Service
│   ├── src/main/java/com/todo/auth/
│   │   ├── AuthApplication.java
│   │   ├── config/
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   │   └── AuthController.java
│   │   ├── dto/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── service/
│   │   └── exception/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── task-service/                     # Task Management Service
│   ├── src/main/java/com/todo/task/
│   │   ├── TaskApplication.java
│   │   ├── client/
│   │   │   └── NotificationClient.java
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── exception/
│   ├── src/main/resources/
│   ├── Dockerfile
│   └── pom.xml
│
├── notification-service/             # Notification Service
│   ├── src/main/java/com/todo/notification/
│   │   └── ... (similar structure)
│   ├── Dockerfile
│   └── pom.xml
│
├── docker-compose.yml                # Container orchestration
├── .env.example                      # Environment template
├── .gitignore                        # Git exclusions
└── README.md                         # This file
```

### Development Tips

- Follow the existing code style and patterns
- Add meaningful commit messages
- Update documentation for new features
- Write tests for new functionality
- Ensure Docker Compose works before submitting

---

<p align="center">Built with ❤️ for learning modern backend engineering</p>
