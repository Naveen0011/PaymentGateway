---

# 📊 Project Diagrams

The following diagrams provide a high-level overview of the application architecture, request flow, class relationships, deployment, and observability.

## 🏛 Overall Architecture

Illustrates the interaction between the REST API, service layer, payment providers, repository, and database.

![Architecture](docs/architecture.png)

---

## 🧩 Component Diagram

Shows how different modules of the application collaborate with each other.

![Component Diagram](docs/component-diagram.png)

---

## 🔄 Payment Processing Sequence

Demonstrates the complete payment processing lifecycle from the client request to persistence.

![Sequence Diagram](docs/sequence-diagram.png)

---

## 📚 Class Diagram

Shows the important classes, interfaces, and their relationships.

![Class Diagram](docs/class-diagram.png)

---

## 🚀 Deployment Diagram

Illustrates how the application is deployed along with its database.

![Deployment Diagram](docs/deployment-diagram.png)

---

## 📈 Observability & Metrics

The application uses **Micrometer** to collect application metrics and exposes them through **Spring Boot Actuator**. A **Prometheus Server** periodically scrapes these metrics, and **Grafana** can be used to visualize dashboards.

### Metrics Collection Flow

![Prometheus Architecture](docs/prometheus-architecture.png)

### Exposed Metrics

The application exposes the following custom metrics:

| Metric | Description |
|---------|-------------|
| `payments.total` | Total payment requests received |
| `payments.success` | Successfully processed payments |
| `payments.failed` | Failed payment requests |
| `payments.provider.calls` | Number of external payment provider calls |
| `payments.processing.time` | End-to-end payment processing time |

### Prometheus Endpoint

Metrics are available at:

```
GET /actuator/prometheus
```

Example metrics include:

```
payments_total
payments_success
payments_failed
payments_provider_calls
payments_processing_time
```

---

## 📖 Swagger API

Interactive API documentation.

![Swagger UI](docs/swagger-ui.png)

---

## ❤️ Spring Boot Actuator

Application health and operational endpoints.

![Actuator Health](docs/actuator-health.png)

---

## 📊 JaCoCo Test Coverage

Code coverage generated during the build.

![JaCoCo Report](docs/jacoco-report.png)

---