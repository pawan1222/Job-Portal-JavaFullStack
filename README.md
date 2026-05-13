# 🎯 Job Portal - Full Stack Application

[![Java](https://img.shields.io/badge/Java-17%2B-orange?style=flat-square&logo=java)](https://www.java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-21-red?style=flat-square&logo=angular)](https://angular.io)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=flat-square&logo=mysql)](https://www.mysql.com)
[![Docker](https://img.shields.io/badge/Docker-Containerized-2496ED?style=flat-square&logo=docker)](https://www.docker.com)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

A **production-ready microservices-based job portal platform** built with modern Java/Spring Boot backend and Angular frontend. This application demonstrates enterprise-grade architecture with distributed systems concepts, event-driven processing, and comprehensive observability.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Project Structure](#project-structure)
- [Service Documentation](#service-documentation)
- [Environment Configuration](#environment-configuration)
- [Running Locally](#running-locally)
- [Docker & Deployment](#docker--deployment)
- [Monitoring & Observability](#monitoring--observability)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Development Guidelines](#development-guidelines)
- [Contributing](#contributing)
- [Troubleshooting](#troubleshooting)

---

## 🎨 Overview

**Job Portal** is a comprehensive job search and application platform that connects job seekers with employers. The application is built on a **microservices architecture** with the following key characteristics:

- ✅ **Microservices Architecture**: 6 independent backend services with independent databases
- ✅ **Distributed System**: Service discovery, circuit breaking, distributed tracing
- ✅ **Event-Driven**: Asynchronous communication via RabbitMQ message queues
- ✅ **Caching Layer**: Redis for high-performance data access
- ✅ **API Gateway**: Single entry point for all client requests
- ✅ **Comprehensive Monitoring**: Prometheus, Grafana, and Zipkin integration
- ✅ **Cloud-Ready**: Containerized with Docker, easily deployable

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Angular Frontend                        │
│                   (Port 4200)                               │
└─────────────────────────┬───────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────┐
│                     API Gateway                             │
│              (Port 8080 - Spring Cloud)                     │
├─────────────────────────────────────────────────────────────┤
│    Routing │ JWT Auth │ Rate Limiting │ CORS                │
└─────────────────────────┬───────────────────────────────────┘
              │
    ┌─────────┼─────────┬──────────┬────────────┬──────────┐
    │         │         │          │            │          │
    ▼         ▼         ▼          ▼            ▼          ▼
  Auth    Job      Application  Admin     Notification  Eureka
  (8081)  (8082)    (8083)      (8084)     (8085)      (8761)
    │         │         │          │            │
    └─────────┼─────────┼──────────┼────────────┘
              │
    ┌─────────┴────────────────────┐
    │                              │
    ▼                              ▼
  MySQL                    Shared Services
  Database              (Redis, RabbitMQ, Zipkin)
```

### Microservices Description

| Service | Port | Responsibility | Database |
|---------|------|-----------------|----------|
| **API Gateway** | 8080 | Request routing, JWT validation, CORS | - |
| **Auth Service** | 8081 | User login, registration, JWT tokens | `job_portal_db` |
| **Job Service** | 8082 | Job listings, search, filtering, caching | `jobdb` |
| **Application Service** | 8083 | Job applications, resumes, resume uploads | `applicationdb` |
| **Admin Service** | 8084 | System statistics, analytics, management | - |
| **Notification Service** | 8085 | Email notifications, event consumption | - |
| **Eureka Server** | 8761 | Service discovery and registration | - |

---

## 🛠️ Tech Stack

### Backend
```
Java 17+
├── Spring Boot 3.x
│   ├── Spring Web (REST APIs)
│   ├── Spring Data JPA (ORM)
│   ├── Spring Security (Authentication & Authorization)
│   ├── Spring Cloud (Microservices)
│   └── Spring Boot Actuator (Health & Metrics)
├── Microservices Patterns
│   ├── Service Discovery (Netflix Eureka)
│   ├── API Gateway (Spring Cloud Gateway)
│   ├── Circuit Breaking
│   └── Distributed Tracing (Zipkin)
├── Messaging (RabbitMQ)
├── Caching (Redis)
├── Database (MySQL)
├── Security (JWT, Spring Security)
├── Validation (Jakarta Bean Validation)
├── Documentation (SpringDoc OpenAPI/Swagger)
└── Utilities
    ├── Lombok (Boilerplate Reduction)
    ├── ModelMapper (DTO Mapping)
    └── JaCoCo (Test Coverage)
```

### Frontend
```
Angular 21+
├── Angular CLI
├── Angular Material Design
├── RxJS (Reactive Programming)
├── TypeScript 5.9+
├── Vitest (Unit Testing)
└── Prettier (Code Formatting)
```

### Infrastructure & DevOps
```
Docker & Docker Compose
├── Containerization
└── Local Development Environment

Monitoring & Observability
├── Prometheus (Metrics Collection)
├── Grafana (Visualization & Dashboards)
├── Zipkin (Distributed Tracing)
└── Spring Boot Actuator (Health Checks)

Message Queue
├── RabbitMQ (Event-driven Communication)

Cache
├── Redis (In-memory Data Store)

Service Discovery
├── Netflix Eureka
```

---

## ⭐ Features

### 👥 User Management
- User registration and authentication
- JWT-based secure session management
- Role-based access control (Job Seeker, Employer, Admin)
- Password encryption and validation

### 💼 Job Management
- Post and manage job listings
- Advanced job search and filtering
- Job details with rich formatting
- Caching layer for optimal performance

### 📝 Applications
- Submit job applications
- Resume upload and storage (Cloudinary integration)
- Application tracking and status management
- Application history and analytics

### 📧 Notifications
- Email notifications for applications
- Event-driven notification system
- Asynchronous processing via message queues

### 📊 Admin Dashboard
- System statistics and analytics
- User and job metrics
- Application management

### 🔐 Security
- JWT token-based authentication
- Spring Security integration
- Input validation and sanitization
- CORS configuration for frontend

### 📈 Observability
- Health checks for all services
- Prometheus metrics collection
- Grafana dashboards
- Distributed tracing with Zipkin

---

## 📦 Prerequisites

### System Requirements
- **Java Development Kit (JDK)**: Version 17 or higher
- **Node.js**: Version 18+ and npm 11+
- **MySQL Server**: Version 8.0+
- **Docker & Docker Compose**: Latest stable version
- **Git**: For version control

### Recommended Tools
- **IDE**: IntelliJ IDEA, VS Code, or Eclipse
- **API Client**: Postman or Insomnia (for API testing)
- **Database Client**: MySQL Workbench or DataGrip

---

## 🚀 Quick Start

### 1️⃣ Clone the Repository
```bash
git clone https://github.com/pawan1222/Job-Portal-JavaFullStack.git
cd Job-Portal-JavaFullStack
```

### 2️⃣ Start Infrastructure Services
```bash
cd "JOB PORTAL"
docker-compose up -d
```
This will start:
- Redis (port 6379)
- RabbitMQ (port 5672, Admin: 15672)
- Zipkin (port 9411)
- Eureka Server (port 8761)
- MySQL (via local installation)
- Prometheus (port 9090)
- Grafana (port 3000)

### 3️⃣ Configure Environment Variables
```bash
# In the JOB PORTAL directory, create .env file
DB_HOST=localhost
DB_PORT=3306
DB_USERNAME=root
DB_PASSWORD=root
JWT_SECRET=your-secret-key-here
RABBITMQ_USER=guest
RABBITMQ_PASS=guest
RABBITMQ_HOST=localhost
REDIS_HOST=localhost
REDIS_PORT=6379
CORS_ALLOWED_ORIGIN=http://localhost:4200
```

### 4️⃣ Start Backend Services
```bash
# Terminal 1 - Eureka Server
cd "JOB PORTAL/eureka-server"
mvn spring-boot:run

# Terminal 2 - API Gateway
cd "JOB PORTAL/api-gateway"
mvn spring-boot:run

# Terminal 3 - Auth Service
cd "JOB PORTAL/auth-service"
mvn spring-boot:run

# Terminal 4 - Job Service
cd "JOB PORTAL/job-service"
mvn spring-boot:run

# Terminal 5 - Application Service
cd "JOB PORTAL/application-service"
mvn spring-boot:run

# Terminal 6 - Admin Service
cd "JOB PORTAL/admin-service"
mvn spring-boot:run

# Terminal 7 - Notification Service
cd "JOB PORTAL/notification-service"
mvn spring-boot:run
```

### 5️⃣ Start Frontend
```bash
cd job-portal-frontend
npm install
npm start
```
The application will be available at `http://localhost:4200`

---

## 📁 Project Structure

```
Job-Portal-JavaFullStack/
├── JOB PORTAL/
│   ├── eureka-server/              # Service Discovery Server
│   │   ├── src/
│   │   └── pom.xml
│   ├── api-gateway/                # API Gateway Service
│   │   ├── src/
│   │   └── pom.xml
│   ├── auth-service/               # Authentication Service
│   │   ├── src/
│   │   └── pom.xml
│   ├── job-service/                # Job Management Service
│   │   ├── src/
│   │   └── pom.xml
│   ├── application-service/        # Job Application Service
│   │   ├── src/
│   │   └── pom.xml
│   ├── admin-service/              # Admin Service
│   │   ├── src/
│   │   └── pom.xml
│   ├── notification-service/       # Notification Service
│   │   ├── src/
│   │   └── pom.xml
│   ├── docker-compose.yml          # Docker Compose Configuration
│   ├── prometheus.yml              # Prometheus Configuration
│   ├── annotations_guide.md        # Java Annotations Documentation
│   ├── microservices_hub.md        # Microservices Hub Documentation
│   └── .gitignore
├── job-portal-frontend/            # Angular Frontend
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/
│   │   │   ├── services/
│   │   │   ├── models/
│   │   │   └── app.component.*
│   │   ├── assets/
│   │   ├── styles/
│   │   └── main.ts
│   ├── angular.json
│   ├── package.json
│   ├── tsconfig.json
│   └── README.md
├── README.md                       # This file
└── .gitignore
```

---

## 🔗 Service Documentation

### API Documentation (Swagger UI)

| Service | Swagger URL | Port |
|---------|-------------|------|
| **API Gateway** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | 8080 |
| **Auth Service** | [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) | 8081 |
| **Job Service** | [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html) | 8082 |
| **Application Service** | [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) | 8083 |
| **Admin Service** | [http://localhost:8084/swagger-ui.html](http://localhost:8084/swagger-ui.html) | 8084 |
| **Notification Service** | [http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html) | 8085 |

### Discovery & Health Checks

| Tool | URL | Purpose |
|------|-----|---------|
| **Eureka Console** | [http://localhost:8761](http://localhost:8761) | Service discovery and registration |
| **Prometheus** | [http://localhost:9090](http://localhost:9090) | Metrics collection and querying |
| **Grafana** | [http://localhost:3000](http://localhost:3000) | Dashboard visualization (Admin/Admin) |
| **Zipkin** | [http://localhost:9411](http://localhost:9411) | Distributed tracing |
| **RabbitMQ Admin** | [http://localhost:15672](http://localhost:15672) | Message queue management (guest/guest) |

---

## 🔑 Environment Configuration

### Backend Configuration (.env)

```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_USERNAME=root
DB_PASSWORD=root

# Database Names (Auto-created if not exist)
AUTH_DB_NAME=job_portal_db
JOB_DB_NAME=jobdb
APPLICATION_DB_NAME=applicationdb

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key-change-in-production

# RabbitMQ Configuration
RABBITMQ_USER=guest
RABBITMQ_PASS=guest
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379

# Eureka Server URL
EUREKA_SERVER_URL=http://localhost:8761/eureka

# Zipkin Configuration (Distributed Tracing)
ZIPKIN_ENDPOINT=http://localhost:9411/api/v2/spans

# CORS Configuration
CORS_ALLOWED_ORIGIN=http://localhost:4200

# Email Configuration (for Notification Service)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# Cloudinary Configuration (for Resume Upload)
CLOUDINARY_CLOUD_NAME=your-cloud-name
CLOUDINARY_API_KEY=your-api-key
CLOUDINARY_API_SECRET=your-api-secret

# Grafana Configuration
GRAFANA_ADMIN_USER=admin
GRAFANA_ADMIN_PASSWORD=admin
```

### Frontend Configuration (environment.ts)

```typescript
export const environment = {
  production: false,
  apiGatewayUrl: 'http://localhost:8080',
  apiTimeout: 30000,
  // Add other frontend configurations
};
```

---

## 💻 Running Locally

### Option 1: Using Docker Compose (Recommended)

```bash
# Navigate to backend directory
cd "JOB PORTAL"

# Start all services
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f api-gateway

# Stop all services
docker-compose down
```

### Option 2: Manual Setup

#### Backend Services Setup

1. **Start Eureka Server** (Terminal 1)
   ```bash
   cd "JOB PORTAL/eureka-server"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ Eureka Console: http://localhost:8761

2. **Start API Gateway** (Terminal 2)
   ```bash
   cd "JOB PORTAL/api-gateway"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ API Gateway: http://localhost:8080

3. **Start Auth Service** (Terminal 3)
   ```bash
   cd "JOB PORTAL/auth-service"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ Auth Service: http://localhost:8081/swagger-ui.html

4. **Start Job Service** (Terminal 4)
   ```bash
   cd "JOB PORTAL/job-service"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ Job Service: http://localhost:8082/swagger-ui.html

5. **Start Application Service** (Terminal 5)
   ```bash
   cd "JOB PORTAL/application-service"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ Application Service: http://localhost:8083/swagger-ui.html

6. **Start Admin Service** (Terminal 6)
   ```bash
   cd "JOB PORTAL/admin-service"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ Admin Service: http://localhost:8084/swagger-ui.html

7. **Start Notification Service** (Terminal 7)
   ```bash
   cd "JOB PORTAL/notification-service"
   mvn clean install
   mvn spring-boot:run
   ```
   ✅ Notification Service: http://localhost:8085/swagger-ui.html

#### Frontend Setup

```bash
cd job-portal-frontend

# Install dependencies
npm install

# Start development server
npm start

# Application will open at http://localhost:4200
```

---

## 🐳 Docker & Deployment

### Building Docker Images

```bash
# Navigate to JOB PORTAL directory
cd "JOB PORTAL"

# Build all services
docker-compose build

# Build specific service
docker-compose build auth-service

# Push to Docker Hub
docker-compose push
```

### Container Management

```bash
# Start services
docker-compose up -d

# View running containers
docker-compose ps

# View service logs
docker-compose logs -f <service-name>

# Execute command in container
docker-compose exec api-gateway bash

# Stop services
docker-compose stop

# Remove services and volumes
docker-compose down -v

# Restart specific service
docker-compose restart job-service
```

### Production Deployment

For production deployment, consider:

1. **Remove hardcoded credentials** - Use secrets management (AWS Secrets Manager, HashiCorp Vault)
2. **Enable SSL/TLS** - Use HTTPS for all communications
3. **Configure proper database backups** - Set up automated MySQL backups
4. **Use managed services** - Consider AWS RDS for MySQL, AWS ElastiCache for Redis
5. **CI/CD Pipeline** - Integrate with GitHub Actions, Jenkins, or GitLab CI
6. **Load Balancing** - Use load balancers for API Gateway and microservices
7. **Auto-scaling** - Configure Kubernetes for horizontal scaling

---

## 📊 Monitoring & Observability

### Prometheus Metrics

Access metrics endpoint for each service:
```
http://localhost:8080/actuator/prometheus    # API Gateway
http://localhost:8081/actuator/prometheus    # Auth Service
http://localhost:8082/actuator/prometheus    # Job Service
http://localhost:8083/actuator/prometheus    # Application Service
http://localhost:8084/actuator/prometheus    # Admin Service
http://localhost:8085/actuator/prometheus    # Notification Service
```

### Health Checks

```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Auth Service
curl http://localhost:8081/actuator/health

# Job Service
curl http://localhost:8082/actuator/health

# Application Service
curl http://localhost:8083/actuator/health
```

### Distributed Tracing with Zipkin

1. Make an API request
2. Visit Zipkin: http://localhost:9411
3. Click "Find Traces" to view distributed requests
4. Click on a trace to see inter-service communication

### Grafana Dashboards

1. Login to Grafana: http://localhost:3000 (admin/admin)
2. Click "Add Data Source" → Select "Prometheus"
3. Configure URL: `http://prometheus:9090`
4. Create custom dashboards to visualize metrics

---

## 📖 API Documentation

### Authentication Flow

```
1. POST /api/auth/register          → Register new user
2. POST /api/auth/login             → Get JWT token
3. Include token in headers: Authorization: Bearer <token>
4. Access protected endpoints
5. Token expires after configurable time (default: 24 hours)
```

### Example Requests

```bash
# Register User
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "fullName": "John Doe",
    "role": "JOB_SEEKER"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'

# Get Job Listings
curl http://localhost:8080/api/jobs \
  -H "Authorization: Bearer <token>"

# Create Job Application
curl -X POST http://localhost:8080/api/applications \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "jobId": 1,
    "coverLetter": "I am interested in this position..."
  }'
```

---

## 🗄️ Database Schema

### Tables Overview

Each service maintains its own database:

- **Auth Service** (`job_portal_db`)
  - `users` - User accounts and credentials
  - `roles` - User roles

- **Job Service** (`jobdb`)
  - `jobs` - Job postings
  - `job_categories` - Job categories

- **Application Service** (`applicationdb`)
  - `applications` - Job applications
  - `resumes` - User resumes

### ER Diagram

```
users (1) ──── (N) jobs
  │
  └──── (N) applications ──── (1) jobs
            │
            └──── (1) resumes
```

---

## 👨‍💻 Development Guidelines

### Code Standards

1. **Java Naming Conventions**
   - Classes: `PascalCase` (e.g., `UserService`)
   - Methods: `camelCase` (e.g., `getUserById()`)
   - Constants: `UPPER_SNAKE_CASE` (e.g., `MAX_RETRIES`)

2. **Package Structure**
   ```
   com.jobportal.<service>
   ├── controller
   ├── service
   ├── repository
   ├── entity
   ├── dto
   ├── exception
   ├── config
   └── util
   ```

3. **REST API Standards**
   - Use proper HTTP verbs (GET, POST, PUT, DELETE)
   - Return appropriate HTTP status codes
   - Use `/api/v1/` versioning in URLs
   - Include request/response examples in Swagger

### Annotations Guide

Refer to `JOB PORTAL/annotations_guide.md` for comprehensive documentation on:
- Spring annotations
- Validation annotations
- Lombok annotations
- OpenAPI/Swagger annotations
- JPA annotations

### Testing

```bash
# Run unit tests
mvn test

# Run tests with coverage
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

### Building

```bash
# Clean build
mvn clean install

# Skip tests during build
mvn clean install -DskipTests

# Build specific module
mvn clean install -pl :auth-service
```

---

## 🤝 Contributing

### Getting Started with Contributing

1. **Fork the repository** on GitHub
2. **Clone your fork** locally
   ```bash
   git clone https://github.com/<your-username>/Job-Portal-JavaFullStack.git
   ```
3. **Create a feature branch**
   ```bash
   git checkout -b feature/amazing-feature
   ```
4. **Make your changes** following the development guidelines
5. **Commit your changes**
   ```bash
   git commit -m "Add amazing feature"
   ```
6. **Push to your fork**
   ```bash
   git push origin feature/amazing-feature
   ```
7. **Create a Pull Request** on the main repository

### Pull Request Guidelines

- Write clear PR title and description
- Reference related issues
- Ensure all tests pass
- Update documentation if needed
- Follow code style guidelines

---

## 🔧 Troubleshooting

### Common Issues & Solutions

#### 1. **Services Not Connecting to Eureka**
```
Issue: Services show as DOWN in Eureka console
Solution:
- Verify Eureka server is running (http://localhost:8761)
- Check service configuration: eureka.client.serviceUrl.defaultZone
- Ensure network connectivity between services
```

#### 2. **Database Connection Errors**
```
Issue: "Communications link failure" with MySQL
Solution:
- Verify MySQL server is running
- Check connection string in application.yml
- Verify credentials in .env file
- Ensure database exists (auto-creation should happen)
```

#### 3. **RabbitMQ Connection Issues**
```
Issue: Cannot connect to RabbitMQ
Solution:
- Verify RabbitMQ container is running: docker-compose ps
- Check RabbitMQ credentials
- Access RabbitMQ admin: http://localhost:15672
```

#### 4. **Frontend Cannot Reach Backend**
```
Issue: CORS error or 404 responses from API
Solution:
- Verify API Gateway is running (port 8080)
- Check CORS_ALLOWED_ORIGIN in .env
- Verify frontend environment.ts has correct API URL
- Check browser console for detailed error messages
```

#### 5. **Port Already in Use**
```
Issue: "Address already in use" error
Solution:
- Find process using port: lsof -i :8080 (macOS/Linux)
- Kill process: kill -9 <PID>
- Or change port in application.yml
```

#### 6. **JWT Token Expired/Invalid**
```
Issue: 401 Unauthorized responses
Solution:
- Refresh token by logging in again
- Verify JWT_SECRET matches across services
- Check token expiration time configuration
```

### Enable Debug Logging

```yaml
# In application.yml
logging:
  level:
    root: INFO
    com.jobportal: DEBUG
    org.springframework.web: DEBUG
    org.springframework.security: DEBUG
```

### Performance Optimization

```yaml
# Database Connection Pool
spring.datasource.hikari.maximum-pool-size: 20
spring.datasource.hikari.minimum-idle: 5

# JPA Batch Processing
spring.jpa.properties.hibernate.jdbc.batch_size: 20
spring.jpa.properties.hibernate.jdbc.fetch_size: 50

# Redis Caching
spring.cache.type: redis
spring.redis.timeout: 60000ms
```

---

## 📞 Support & Resources

- **Documentation**: Check `JOB PORTAL/` directory for detailed guides
- **Microservices Hub**: `JOB PORTAL/microservices_hub.md`
- **Annotations Guide**: `JOB PORTAL/annotations_guide.md`
- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Angular Docs**: https://angular.io/docs
- **Docker Docs**: https://docs.docker.com

---

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👨‍🏫 About

This is a comprehensive full-stack application demonstrating:
- Enterprise microservices architecture
- Spring Boot best practices
- Angular modern web development
- Distributed system patterns
- Production-ready observability

Perfect for learning and implementing large-scale job portal systems.

---

**Last Updated**: May 2026  
**Maintained By**: Pawan Kumar  
**Repository**: https://github.com/pawan1222/Job-Portal-JavaFullStack

---

## 📈 Project Statistics

| Metric | Value |
|--------|-------|
| **Language Composition** | Java (55.4%), TypeScript (16.8%), CSS (13.7%), HTML (13.5%), Other (0.6%) |
| **Total Services** | 7 (6 business services + 1 discovery server) |
| **Database Services** | 3 (Auth, Job, Application) |
| **Infrastructure Services** | Redis, RabbitMQ, MySQL, Prometheus, Grafana, Zipkin |
| **API Endpoints** | 50+ RESTful endpoints |
| **Frontend Components** | Built with Angular Material Design |

---

**⭐ If you find this helpful, please star the repository!**
