# Transaction Risk Engine

![Java CI](https://github.com/Shreyadeshmukh15/transaction-risk-engine/actions/workflows/maven.yml/badge.svg)

A backend REST API built using **Java 17 and Spring Boot 3.5.6** to process financial transactions, calculate risk scores, classify transactions into risk levels, and automatically flag potentially risky transactions.

The application provides RESTful APIs, relational database persistence, advanced filtering, pagination, sorting, request validation, structured error handling, and event-driven processing using Apache Kafka.

The project also demonstrates containerization using Docker and Docker Compose, automated testing with GitHub Actions, and cloud deployment on AWS EC2.

## Key Features

- Create and persist financial transactions.
- Rule-based transaction risk scoring.
- Automatic LOW, MEDIUM, and HIGH risk classification.
- Automatic flagging of high-risk transactions.
- Retrieve individual transactions by ID.
- Advanced filtering by risk level, channel, currency, amount, international status, and transaction date.
- Pagination and sorting.
- Request validation and structured API error responses.
- REST API documentation using Swagger / OpenAPI.
- Apache Kafka producers and consumers for transaction events.
- Event retry and Dead Letter Topic (DLT) handling.
- Database-backed duplicate-event prevention.
- Unit, controller, and integration testing.
- Dockerized application and database.
- Environment-based database credentials.
- Automated build and test execution using GitHub Actions.
- AWS EC2 deployment with Amazon S3, IAM roles, and Systems Manager.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.5.6, Spring Web |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL 8, MariaDB, H2 |
| Messaging | Apache Kafka, Spring Kafka |
| Build Tool | Maven |
| API Documentation | Swagger / OpenAPI |
| Testing | JUnit 5, Mockito, MockMvc |
| Containerization | Docker, Docker Compose |
| Cloud | AWS EC2, Amazon S3, IAM, Systems Manager (SSM) |
| CI/CD | GitHub Actions |
| Version Control | Git, GitHub |

## Risk Scoring Logic

The application calculates transaction risk scores using business-rule logic implemented in the service layer.

| Risk Rule | Score |
|---|---:|
| Transaction amount >= 50,000 | +40 |
| Transaction channel is ONLINE | +20 |
| International transaction | +30 |

### Risk Classification

| Risk Score | Risk Level |
|---|---|
| Below 30 | LOW |
| 30–59 | MEDIUM |
| 60 and above | HIGH |

Transactions classified as HIGH are automatically flagged.

### Example

An international online transaction of INR 85,000 receives:

- Amount rule: +40
- Online channel: +20
- International transaction: +30
- **Total risk score: 90**
- **Risk level: HIGH**
- **Flagged: true**

## Event-Driven Processing with Apache Kafka

The application integrates Apache Kafka and Spring Kafka to publish and consume transaction events.

### Kafka Features

- Kafka producer publishes transaction-created events.
- Kafka consumer processes events asynchronously.
- Transaction events are published to the `transaction-events` topic.
- Consumer group: `transaction-risk-consumer-group`.
- Configured retry handling for failed event processing.
- Failed messages are routed to a Dead Letter Topic (`transaction-events-dlt`).
- Database-backed duplicate-event prevention to avoid processing the same event more than once.

### Event Processing Flow

```text
Transaction REST API
        |
        v
Transaction Service
        |
        v
Transaction Event Producer
        |
        v
Kafka Topic
(transaction-events)
        |
        v
Kafka Consumer
        |
        v
Event Processing
        |
        +------------------+
        |                  |
        v                  v
   Successful          Processing
   Processing            Failure
                           |
                           v
                      Retry Handling
                           |
                           v
                     Dead Letter Topic
                   (transaction-events-dlt)
```

Kafka messaging is exercised locally using Docker-based Kafka infrastructure. The lightweight AWS deployment profile disables Kafka to conserve EC2 resources.

## API Endpoints

Base URL: `http://localhost:8080`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions` | Create a transaction |
| GET | `/api/transactions` | Retrieve transactions |
| GET | `/api/transactions/{id}` | Retrieve a transaction by ID |

### Filtering, Pagination and Sorting

The transaction listing API supports the following query parameters:

| Parameter | Description |
|---|---|
| `riskLevel` | Filter by LOW, MEDIUM, or HIGH |
| `channel` | Filter by transaction channel |
| `currency` | Filter by currency |
| `minAmount` | Minimum transaction amount |
| `maxAmount` | Maximum transaction amount |
| `international` | Filter by international status |
| `fromDate` | Filter transactions from a date |
| `toDate` | Filter transactions up to a date |
| `page` | Page number |
| `size` | Number of records per page |
| `sort` | Sort field and direction |

Example requests:

```http
GET /api/transactions?riskLevel=HIGH
```

```http
GET /api/transactions?channel=ONLINE&currency=INR
```

```http
GET /api/transactions?minAmount=10000&maxAmount=50000
```

```http
GET /api/transactions?page=0&size=10&sort=amount,desc
```

## Sample API Request

**POST** `/api/transactions`

```json
{
  "amount": 85000,
  "currency": "INR",
  "channel": "ONLINE",
  "international": true
}
```

Expected calculated values:

```json
{
  "riskScore": 90,
  "riskLevel": "HIGH",
  "flagged": true
}
```

*The response also contains the transaction's other fields and generated identifier.*

## Application Architecture

The application follows a layered architecture with asynchronous event processing.

```text
              Client / Swagger UI
                       |
                       v
                REST Controller
                       |
                       v
                 Service Layer
              (Risk Scoring Logic)
                       |
              +--------+--------+
              |                 |
              v                 v
        Repository Layer   Kafka Producer
              |                 |
              v                 v
         SQL Database       Kafka Topic
                                |
                                v
                          Kafka Consumer
                                |
                                v
                         Event Processing
                                |
                                v
                         Retry / DLT
```

### Layer Responsibilities

- **Controller:** Handles HTTP requests and responses.
- **Service:** Implements business logic and risk-scoring rules.
- **Repository:** Handles database operations and transaction filtering.
- **Entity / DTO:** Separates database models from API request and response objects.
- **Kafka Producer:** Publishes transaction events.
- **Kafka Consumer:** Processes transaction events asynchronously.
- **Exception Handling:** Provides consistent error responses and validation feedback.

## Running the Application with Docker

### Prerequisites

- Java 17
- Maven
- Docker Desktop
- Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/Shreyadeshmukh15/transaction-risk-engine.git
cd transaction-risk-engine
```

### 2. Configure environment variables

Create a `.env` file in the project root:

```env
MYSQL_ROOT_PASSWORD=your_secure_password
DB_USERNAME=root
DB_PASSWORD=your_secure_password
```

Use a strong private password. Do not commit `.env` to GitHub.

### 3. Build and start the application

```bash
docker compose up --build -d
```

### 4. Verify running containers

```bash
docker compose ps
```

The application will be available at:

- API: `http://localhost:8080/api/transactions`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

MySQL is exposed on host port `3307`.

The database uses a Docker named volume for persistence, so transaction data is retained when containers are stopped and restarted.

## Running Tests

Run the complete test suite using Maven:

```bash
mvn clean verify
```

The project includes:

- Unit tests using JUnit 5 and Mockito.
- Controller tests using MockMvc.
- JPA repository integration tests.
- API integration tests.
- Request validation and error-handling tests.

Kafka publishing and listener startup are disabled in the test configuration so that the API and database tests can run without requiring a Kafka broker.

## Continuous Integration

GitHub Actions automatically builds the project and runs tests on:

- Pushes to the `main` branch.
- Pull requests targeting the `main` branch.

The workflow uses Java 17 and Maven to execute:

```bash
mvn -B -ntp clean verify
```

The CI pipeline validates compilation and test execution before changes are integrated.

## AWS Deployment

The Spring Boot application has been deployed to an AWS EC2 instance.

### AWS Services Used

| AWS Service | Purpose |
|---|---|
| EC2 | Hosts the Spring Boot application |
| Amazon S3 | Stores and transfers the application JAR |
| IAM | Provides role-based permissions to the EC2 instance |
| Systems Manager (SSM) | Enables secure instance access and management |

### Deployment Overview

1. Built the Spring Boot application using Maven.
2. Generated the executable JAR.
3. Uploaded the JAR artifact to an Amazon S3 bucket.
4. Configured an EC2 instance with an IAM role.
5. Used AWS Systems Manager for secure instance access.
6. Configured MariaDB and environment-based database credentials.
7. Started the Spring Boot application on EC2.
8. Validated REST API operations and transaction persistence after deployment.

**Note:** Kafka functionality was tested locally. The AWS deployment uses a profile with Kafka disabled to keep the EC2 deployment lightweight.

## Swagger API Documentation

Swagger UI provides an interactive interface to explore and test the REST endpoints.

After starting the application, visit:

`http://localhost:8080/swagger-ui/index.html`

## Screenshots

### Swagger API Documentation

![Swagger UI](screenshots/swagger-ui.png)

### High-Risk Transaction

![High-Risk Transaction](screenshots/high-risk-transaction.png)

### Validation Error

![Validation Error](screenshots/validation-error.png)

## Future Enhancements

- MySQL integration testing using Testcontainers.
- Configurable risk-scoring rules.
- Authentication and authorization using Spring Security.
- Improved transaction monitoring and reporting.
- Cloud-based Kafka deployment.

## Author

**Shreya Deshmukh**

[GitHub](https://github.com/Shreyadeshmukh15) | [Project Repository](https://github.com/Shreyadeshmukh15/transaction-risk-engine)
