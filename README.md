# Pedidos API

API REST de pedidos com pagamento simulado, construída para demonstrar **consistência
sob concorrência**, **idempotência** e **modelagem de domínio com máquina de estados**.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.3-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-migrations-CC0200?logo=flyway&logoColor=white)
![Tests](https://img.shields.io/badge/tests-14_passing-brightgreen)
![Postman](https://img.shields.io/badge/Postman-14_requests-FF6C37?logo=postman&logoColor=white)

## Por que este projeto existe

Vender a última unidade de um produto para dois clientes ao mesmo tempo é um bug fácil de
escrever e difícil de perceber. O mesmo vale para pedido duplicado quando o cliente
reenvia o formulário. Este projeto existe para tratar esses dois cenários de forma
explícita — com lock pessimista, hash de idempotência e constraints no banco — e para
provar cada um deles com teste automatizado.

## Stack

- Java 21 · Spring Boot 4.1.3 · Maven
- PostgreSQL 17 (Docker) · Flyway · Spring Data JPA / Hibernate
- Bean Validation · springdoc-openapi 3.2.0
- JUnit 5 · MockMvc · Postman / Newman

## Arquitetura

```mermaid
flowchart LR
    Client[Cliente] --> C[Controller]
    C --> S[Service]
    S --> R[Repository]
    R --> DB[(Banco PostgreSQL)]
