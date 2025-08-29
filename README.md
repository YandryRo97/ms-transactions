# ms-transactions

Servicio de **transacciones** (Spring Boot 3 / Java 21) que:
- Expone reportes (`/reportes/**`) vía **WebFlux**.
- Persiste movimientos con **JPA/Hibernate + PostgreSQL**.
- Consume mensajes de **RabbitMQ** (cola `movimientos.queue`).
- Usa **Redis** para idempotencia de mensajes.
- Empaquetado con **Docker**.

## Stack
- Java 21, Spring Boot (WebFlux, Data JPA, AMQP, Validation)
- PostgreSQL 15, RabbitMQ, Redis
- Gradle
- Docker / Docker Compose

## Requisitos
- JDK 21
- Docker + Docker Compose
- Gradle wrapper incluido (`./gradlew`)

## Estructura (resumen)
ms-transactions/
├─ src/main/java/com/bank/ms_transactions/...
├─ src/main/resources/application.properties
├─ build.gradle
├─ Dockerfile
└─ README.md


## Configuración (variables de entorno)

**En Docker/Compose** (recomendado):
- `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-transactions:5432/bank-transactions`
- `SPRING_DATASOURCE_USERNAME=postgres`
- `SPRING_DATASOURCE_PASSWORD=pass123`
- `SPRING_RABBITMQ_HOST=rabbitmq`
- `SPRING_RABBITMQ_PORT=5672`
- `SPRING_RABBITMQ_USERNAME=guest`
- `SPRING_RABBITMQ_PASSWORD=guest`
- `SPRING_DATA_REDIS_HOST=redis`
- `SPRING_DATA_REDIS_PORT=6379`
- `WEBCLIENT_BASE_URL=http://ms-clients:8080`  ← **IMPORTANTE** (no `localhost` dentro de Docker)

> Si corres **sin Docker**, ajusta hosts a `localhost` y puertos publicados.

## Compilación y empaquetado

```bash
# Compilar y generar JAR
./gradlew clean bootJar

# Construir imagen Docker (pide Dockerfile en la raíz)
docker build -t ms-transactions:latest .
