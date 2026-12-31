# Banking Transaction Processing Demo

[Spanish version](README.es.md)

## Project Description

A personal learning project designed to explore how Apache Kafka works and how it is used in event-driven architectures.

The transaction processing demo covers asynchronous communication between applications, idempotency, the Transactional Outbox pattern, and report generation with Spring Batch.

This learning experience provides a technical foundation for a backend learning project focused on simulating a card payment processing ecosystem from the issuer's perspective, with the aim of gaining a deeper understanding of the payments domain.

## Technologies Used

- Java 26
- Spring Boot
- Apache Kafka
- Spring Batch
- Spring Data JPA
- MySQL
- Maven
- Postman

## Architecture

The project consists of two independent Spring Boot applications that communicate through Apache Kafka.

| Application        | Responsibility                                                                                                       |
| ------------------ | -------------------------------------------------------------------------------------------------------------------- |
| `banking-producer` | Receives requests through a REST API, publishes events to Kafka, and consumes processing results.                     |
| `banking-consumer` | Consumes, validates, and stores transactions, publishes their results, and generates daily reports with Spring Batch. |

### Kafka Topics

| Topic                  | Purpose              | Key             |
| ---------------------- | -------------------- | --------------- |
| `transaction-requests` | Transaction requests | `accountId`     |
| `transaction-results`  | Processing results   | `transactionId` |

## Key Features

- Asynchronous event publishing and consumption.
- Transaction validation.
- Idempotency and duplicate detection.
- Transactional Outbox pattern.
- Event publication retries.
- Daily CSV report generation with Spring Batch.

## Practical Demonstration

The following scenarios demonstrate how the project works.

| Scenario              | Result                                               |
| --------------------- | ---------------------------------------------------- |
| Valid transaction     | `APPROVED`                                           |
| Negative amount       | `REJECTED`                                           |
| Duplicate transaction | Request ignored                                      |
| Idempotency conflict  | Request ignored, preserving the original transaction |
| Spring Batch run      | Daily CSV reports generated                          |

[Download Postman collection](postman/banking-transaction-processing-demo.postman_collection.json)

## Technical Documentation

The documentation includes core Apache Kafka concepts, architecture diagrams, the patterns implemented in the project, and screenshots from testing.

- [Spanish documentation (PDF)](docs/apache-kafka-practical-guide.es.pdf)
- [English documentation (PDF)](docs/apache-kafka-practical-guide.en.pdf)

## Local Setup

The linked guides provide instructions for configuring and running the project locally.

- [Local setup guide in Spanish](docs/local-setup.es.md)
- [Local setup guide in English](docs/local-setup.en.md)

## License

The source code is distributed under the [MIT License](LICENSE).

The PDF documentation is protected by copyright.
See [LICENSE-PDF](docs/LICENSE-PDF.md).
