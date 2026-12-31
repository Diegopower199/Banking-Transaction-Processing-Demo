# Banking Transaction Processing Demo

[English version](README.md)

## Descripción del proyecto

Proyecto personal de formación desarrollado con el objetivo de comprender el funcionamiento de Apache Kafka y su aplicación en arquitecturas basadas en eventos.

Mediante una demostración de procesamiento de transacciones, se exploran la comunicación asíncrona entre aplicaciones, la idempotencia, el patrón Transactional Outbox y la generación de informes mediante Spring Batch.

Este aprendizaje sirve como base técnica para un proyecto formativo de backend centrado en la simulación de un ecosistema de procesamiento de pagos con tarjeta desde la perspectiva del emisor (Issuer), con el objetivo de profundizar en el dominio de los medios de pago.

## Tecnologías utilizadas

- Java 26
- Spring Boot
- Apache Kafka
- Spring Batch
- Spring Data JPA
- MySQL
- Maven
- Postman

## Arquitectura

El proyecto está compuesto por dos aplicaciones Spring Boot independientes que se comunican mediante Apache Kafka.

| Aplicación         | Responsabilidad                                                                                                       |
| ------------------ | --------------------------------------------------------------------------------------------------------------------- |
| `banking-producer` | Recibe solicitudes mediante una API REST, publica eventos en Kafka y consume los resultados del procesamiento.        |
| `banking-consumer` | Consume, valida y almacena las transacciones, publica sus resultados y genera informes diarios mediante Spring Batch. |

### Topics de Kafka

| Topic                  | Propósito                    | Key             |
| ---------------------- | ---------------------------- | --------------- |
| `transaction-requests` | Solicitudes de transacciones | `accountId`     |
| `transaction-results`  | Resultados del procesamiento | `transactionId` |

## Funcionalidades principales

- Publicación y consumo asíncrono de eventos.
- Validación de transacciones.
- Idempotencia y detección de duplicados.
- Patrón Transactional Outbox.
- Reintentos de publicación de eventos.
- Generación de informes diarios en formato CSV mediante Spring Batch.

## Demostración práctica

El funcionamiento del proyecto se demuestra mediante los siguientes casos:

| Caso                      | Resultado                                                |
| ------------------------- | -------------------------------------------------------- |
| Transacción válida        | `APPROVED`                                               |
| Importe negativo          | `REJECTED`                                               |
| Transacción duplicada     | Solicitud ignorada                                       |
| Conflicto de idempotencia | Solicitud ignorada sin modificar la transacción original |
| Ejecución de Spring Batch | Generación de informes diarios en CSV                    |

[Descargar colección de Postman](postman/banking-transaction-processing-demo.postman_collection.json)

## Documentación técnica

La documentación incluye los conceptos esenciales de Apache Kafka, diagramas de arquitectura, patrones implementados y capturas de las pruebas realizadas.

- [Documentación en español (PDF)](docs/apache-kafka-practical-guide.es.pdf)
- [Documentación en inglés (PDF)](docs/apache-kafka-practical-guide.en.pdf)

## Ejecución local

Las instrucciones de configuración y ejecución del proyecto están disponibles en:

- [Guía de ejecución local en español](docs/local-setup.es.md)
- [Guía de ejecución local en inglés](docs/local-setup.en.md)

## Licencia

El código fuente se distribuye bajo la [licencia MIT](LICENSE).

La documentación PDF está protegida por derechos de autor.
Consulta [LICENSE-PDF](docs/LICENSE-PDF.md).