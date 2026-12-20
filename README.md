
# Pulse – Incident Intelligence

Pulse is a backend incident simulation and intelligence platform built using Java and Spring Boot.

The project aims to simulate microservice incidents, ingest system events, and eventually provide intelligent incident investigation and root-cause analysis using distributed systems technologies and AI agents.

## Problem Statement

In distributed systems, multiple services communicate with each other. When one service fails, it can affect other services and create cascading failures.

Identifying the source of an incident can be difficult because events are distributed across multiple services.

Pulse aims to explore how such incidents can be simulated, collected, processed, and investigated through a unified platform.

## Current Features

- Simulates incidents across multiple microservices.
- Supports four simulated services:
  - Payment
  - Order
  - Authentication
  - Inventory
- Generates five event types:
  - Request Success
  - Request Failed
  - Request Timeout
  - High Latency
  - Database Connection Error
- Generates unique event IDs and trace IDs.
- Exposes a REST API to retrieve simulated incidents.
- Uses Spring Dependency Injection.
- Includes automated tests using JUnit and Spring Boot testing tools.

## Architecture

Current implementation:

```text
                 Client
                   |
                   v
          IncidentController
                   |
                   v
           SimulationService
                   |
                   v
            EventGenerator
                   |
                   v
             IncidentEvent
                   |
                   v
              JSON Response
```

### Event Generation Flow

1. Client sends a GET request to the simulation endpoint.
2. IncidentController receives the request.
3. SimulationService coordinates event generation.
4. EventGenerator creates events for each service.
5. Generated events are returned as JSON.

Currently, the simulator generates 20 events:
- 4 services
- 5 event types per service

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot 4.2.1 | Application framework |
| Spring WebMVC | REST API |
| Maven | Dependency management and build |
| JUnit 5 | Unit testing |
| Mockito | Mocking dependencies during tests |

## API Documentation

### Generate Incident Events

**Endpoint**

```http
GET /api/incidents/simulate
```

**Local URL**

```text
http://localhost:8080/api/incidents/simulate
```

**Response**

Returns a JSON array containing 20 simulated incident events.

Example:

```json
[
  {
    "eventId": "unique-event-id",
    "serviceName": "PAYMENT",
    "eventType": "REQUEST_SUCCESS",
    "severity": "INFO",
    "timestamp": "2026-12-20T10:00:00Z",
    "traceId": "unique-trace-id",
    "message": "PAYMENT request completed successfully",
    "latencyMs": 120
  }
]
```

*The response above is an illustrative example.*

## Running Locally

### Prerequisites

- Java 21
- Git
- Maven (optional, as the project includes Maven Wrapper)

### Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd pulse-incident-intelligence
```

### Run the Application

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

### Run Tests

```powershell
.\mvnw.cmd clean test
```

## Testing

Automated tests currently cover:

- Verifying that exactly 20 events are generated.
- Verifying that all four services receive events.
- Verifying event ID uniqueness.
- Verifying that all expected event types are generated for each service.
- Verifying the incident simulation REST endpoint.
- Verifying Spring application context startup.

## Planned Enhancements

The project will evolve into a distributed incident intelligence platform.

- [ ] More realistic incident simulation using configurable probabilities.
- [ ] Event ingestion API.
- [ ] Kafka-based event streaming.
- [ ] PostgreSQL for persistent event storage.
- [ ] Redis for caching and fast incident lookups.
- [ ] Python-based event processing and analytics.
- [ ] Distributed tracing and correlation.
- [ ] MCP server integration.
- [ ] AI-powered incident investigation agent.
- [ ] Automated root-cause analysis.

## Project Goal

The long-term goal is to build an end-to-end incident intelligence platform that combines backend engineering, distributed systems, data engineering, and AI-driven investigation.

---

**Status:** Under active development.