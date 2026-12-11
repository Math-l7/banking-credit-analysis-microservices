# Banking Credit Analysis Microservices

A distributed financial application designed for customer management, credit proposal processing and fraud analysis.

Built with Java, Spring Boot and Spring Cloud, the project explores microservices architecture, asynchronous messaging, centralized authentication and independent data persistence.

## Tech Stack

| Area | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.x |
| Distributed Systems | Spring Cloud, Eureka, Spring Cloud Gateway, OpenFeign |
| Messaging | RabbitMQ |
| Security | Keycloak, OAuth2, JWT, RBAC |
| Database | PostgreSQL |
| Infrastructure | Docker, Docker Compose |

## System Architecture

The application follows a microservices architecture, separating business responsibilities into independent services.

| Service | Responsibility |
|---|---|
| API Gateway | Centralized entry point and request routing |
| Customer Service | Customer registration and management |
| Credit Service | Credit proposal processing and analysis orchestration |
| Fraud Service | Asynchronous fraud risk analysis |
| Notification Service | Asynchronous notification processing |
| Service Discovery | Service registration and discovery through Eureka |

## Technical Highlights

- **Microservices architecture:** separation of business domains into independent services.
- **Asynchronous communication:** RabbitMQ integration between credit, fraud and notification services.
- **Service discovery:** dynamic service registration and discovery using Eureka.
- **API Gateway:** centralized request routing through Spring Cloud Gateway.
- **Inter-service communication:** synchronous communication using OpenFeign.
- **Authentication and authorization:** centralized identity management using Keycloak, OAuth2, JWT and role-based access control.
- **Database per Service:** independent PostgreSQL persistence for business services.
- **Containerization:** environment management using Docker and Docker Compose.

## Architectural Decisions

The project explores architectural patterns commonly used in distributed financial applications:

- Database per Service.
- API Gateway.
- Service Discovery.
- Message-driven communication.
- Centralized identity management.
- Separation of business responsibilities.

## Future Improvements

- Implement distributed tracing and centralized logging.
- Expand automated unit and integration test coverage.
- Introduce resilience patterns and fault tolerance.
- Improve message reliability and idempotency.
- Implement CI/CD pipelines.
- Deploy the distributed environment to AWS.

## Author

**Matheus Luiz Roza Rodrigues**

Computer Science student and software developer.

[LinkedIn](https://www.linkedin.com/in/matheus-luiz-05a3a237b/) | [GitHub](https://github.com/Math-l7)
