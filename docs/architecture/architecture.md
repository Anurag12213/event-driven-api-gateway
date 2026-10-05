# System Architecture

## Overview

The Event-Driven API Gateway System is a scalable, asynchronous API management and routing platform. Built around an event-driven architecture, the system decouples API management, request routing, authentication, and analytics processing through Apache Kafka message streams.

## Architecture Diagram

![System Architecture](architecture-overview.png)

## Main Components

The system architecture consists of the following core components:

- **API Management Service (Producer)**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Serves as the administrative entry point and producer in the event pipeline. Handles client authentication and authorization, rate limiting configuration, request validation, and event payload creation before publishing request events to Apache Kafka. Interacts with MySQL for persistent master data storage.

- **Smart Gateway Service (Consumer)**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Acts as the primary runtime consumer of request events from Kafka. Validates and transforms event payloads, routes requests downstream to the target business server, manages cached responses and rate limiting counters in Redis, and returns final responses to clients.

- **Apache Kafka**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Provides high-throughput, fault-tolerant event streaming. Serves as the central message queue passing service request events from the API Management Service to the Smart Gateway Service, as well as publishing analytics events downstream to the Analytics Service.

- **Redis**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Functions as an in-memory data store for the Smart Gateway Service, caching backend responses, managing session state, and storing dynamic rate-limiting counters.

- **Target Server**
  - *Status:* Planned / External Service
  - *Responsibilities:* Represents the downstream backend server that processes core domain business logic and generates application responses for routed requests.

- **Analytics Service**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Consumes analytics events asynchronously from Kafka, processes telemetry data, generates operational insights, and persists metric records in MongoDB for reporting and dashboard visualizations.

- **MySQL**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Relational database supporting the API Management Service. Stores structured transactional and configuration data including user records, API definitions, request logs, and master data.

- **MongoDB**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Document-oriented database supporting the Analytics Service. Stores unstructured analytics events, execution logs, and system performance metrics.

- **React Frontend**
  - *Status:* Planned / Under Development
  - *Responsibilities:* Web-based user interface for administrators and clients to manage API configurations, monitor system activity, view rate limits, and inspect analytics reports.

## Request Flow

The high-level request lifecycle flows through the system components as follows:

1. **Client Submission:** The client (or React Frontend) initiates an HTTP request to the API Management Service.
2. **Event Publishing:** The API Management Service validates the request, applies rate limits and authentication checks, constructs a request event, and publishes it to the Apache Kafka message queue.
3. **Gateway Processing:** The Smart Gateway Service consumes the request event from Kafka, validates and transforms the payload, checks Redis for cached responses or rate limit state, and routes the request to the Target Server if necessary.
4. **Target Response & Caching:** The Target Server processes the request and returns the business response. The Smart Gateway Service caches response data in Redis and responds to the client.
5. **Analytics Event:** The Smart Gateway Service publishes an analytics event to Kafka upon completing the request.
6. **Analytics Persistence:** The Analytics Service consumes the analytics event from Kafka, processes insights, and writes the telemetry data to MongoDB.
