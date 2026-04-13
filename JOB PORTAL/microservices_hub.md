# 🚀 Job Portal: Microservices Hub

This document is your "Central Command" for checking the status and documentation of all backend services. 

> [!IMPORTANT]
> **Pre-requisite**: Ensure your services are running (either via your IDE or Docker) and that the shared technical services (Redis, RabbitMQ, Zipkin) are active.

---

## 🛠️ Service Documentation (Swagger)
Use these links to test APIs and see all available endpoints.

| Service Name | Swagger UI URL | Responsibility |
| :--- | :--- | :--- |
| **API Gateway** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | Main Entry Point / Routing |
| **Auth Service** | [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) | Login, Register, JWT |
| **Job Service** | [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html) | Job Postings, Search, Caching |
| **Application Service** | [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) | Job Applications, Resumes |
| **Admin Service** | [http://localhost:8084/swagger-ui.html](http://localhost:8084/swagger-ui.html) | System Stats / Management |
| **Notification Service** | [http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html) | Emails & Event Consumption |

---

## 🔍 Observability & Monitoring
Tools to track performance and debug issues.

| Tool | URL | What to check |
| :--- | :--- | :--- |
| **Eureka Discovery** | [http://localhost:8761](http://localhost:8761) | Are all services registered and "UP"? |
| **Zipkin Tracing** | [http://localhost:9411](http://localhost:9411) | Track the path of a single request across services. |
| **RabbitMQ Admin** | [http://localhost:15672](http://localhost:15672) | Monitor message queues (User: `guest`, Pass: `guest`). |
| **Prometheus** | [http://localhost:9090](http://localhost:9090) | Raw metric data and queries. |
| **Grafana** | [http://localhost:3000](http://localhost:3000) | Visual Dashboards (User: `admin`, Pass: `admin`). |

---

## 🏥 Health & Metrics (Actuator)
Check the internal "heartbeat" of each service.

| Service | Health Check | Metrics (Prometheus Format) |
| :--- | :--- | :--- |
| **Auth** | [/actuator/health](http://localhost:8081/actuator/health) | [/actuator/prometheus](http://localhost:8081/actuator/prometheus) |
| **Job** | [/actuator/health](http://localhost:8082/actuator/health) | [/actuator/prometheus](http://localhost:8082/actuator/prometheus) |
| **Application** | [/actuator/health](http://localhost:8083/actuator/health) | [/actuator/prometheus](http://localhost:8083/actuator/prometheus) |
| **Gateway** | [/actuator/health](http://localhost:8080/actuator/health) | [/actuator/prometheus](http://localhost:8080/actuator/prometheus) |

---

## 📖 Instructions: How to check these
1.  **Start the environment**: Ensure your shared services (Redis/Rabbit) are running in Docker and start your Java services.
2.  **Verify Eureka first**: Always go to [http://localhost:8761](http://localhost:8761) first. If a service doesn't show up here, its Swagger URL will likely not work through the Gateway.
3.  **Use Swagger**: Click any of the links above to see a list of API endpoints. You can click **"Try it out"** to send real requests.
4.  **Trace a Request**: If an API fails, open **Zipkin** and click "Run Query" to see exactly which service caused the error.

---
*Created by Antigravity*
