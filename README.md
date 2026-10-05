# Event-Driven API Gateway System

An event-driven API Gateway system designed to handle asynchronous API request processing, dynamic routing, distributed caching, and real-time analytics streaming using Apache Kafka and Spring Boot microservices.

## Architecture

![System Architecture](docs/architecture/architecture-overview.png)

## Technology Stack

- **Java** (JDK 17+)
- **Spring Boot**
- **React**
- **Apache Kafka**
- **Redis**
- **MySQL**
- **MongoDB**
- **Maven**
- **Docker**
- **Postman**

## System Components

- **API Management Service:** Producer service responsible for client authentication, authorization, request validation, rate limiting, and publishing request events to Kafka.
- **Smart Gateway Service:** Consumer service that reads request events from Kafka, performs payload validation and transformation, manages Redis caching, routes traffic to downstream target services, and emits analytics events.
- **Apache Kafka:** Event backbone facilitating asynchronous communication for service requests and telemetry events.
- **Redis:** In-memory caching and state management store used for fast response retrieval and rate limit tracking.
- **Target Server:** Microservice / backend application executing core business domain logic.
- **Analytics Service:** Asynchronous metric processor consuming analytics events from Kafka and storing structured insights in MongoDB.
- **MySQL:** Relational database backing the API Management Service for user, transaction, and master data persistence.
- **MongoDB:** NoSQL document database used by the Analytics Service for storing unstructured logs and telemetry.
- **React Frontend:** Web user interface for managing gateway settings, user access, and system analytics dashboards.

## Architecture Overview

The system operates on an asynchronous event-streaming pipeline:
1. HTTP requests received by the API Management Service are authenticated, validated, and converted into event messages published to Kafka.
2. The Smart Gateway Service consumes request events from Kafka, checks Redis for cached responses, and forwards non-cached requests to the downstream Target Server.
3. Upon processing completion, response data is cached in Redis, returned to the caller, and an analytics event is published back to Kafka.
4. The Analytics Service asynchronously consumes the analytics stream from Kafka and persists operational logs and insights to MongoDB.

## Project Structure

```text
event-driven-api-gateway/
├── docs/
│   └── architecture/
│       ├── architecture-overview.png
│       └── architecture.md
├── .env.example
├── .gitignore
└── README.md
```

## Project Status

This project is currently under active initial development.

- [x] Architecture design
- [ ] API Management Service
- [ ] Kafka integration
- [ ] Smart Gateway Service
- [ ] Redis integration
- [ ] Target Server
- [ ] Analytics Service
- [ ] MongoDB integration
- [ ] React frontend
- [ ] Integration testing
- [ ] Docker deployment

## Documentation

Detailed architectural specs and request flow documentation can be found in [docs/architecture/architecture.md](docs/architecture/architecture.md).

## Author

Anurag Vijaywargiy
