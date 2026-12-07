# Pedidos API

API REST de pedidos com pagamento simulado, construída para demonstrar **consistência
sob concorrência, idempotência e modelagem de domínio com máquina de estados**.

## Stack
- Spring Boot 4.1.3 · Java 21 · Maven
- PostgreSQL 17 (Docker) · Flyway · Spring Data JPA
- springdoc-openapi 3.2.0 (`/docs`)

## Como rodar

O banco precisa estar de pé **antes** da aplicação e dos testes.

```bash
docker compose up -d          # sobe o PostgreSQL
./mvnw spring-boot:run        # aplica as migrations e inicia a API