# StockWise API (Java)
API backend em Java para gestão de produtos, estoque e pedidos, construída com Spring Boot, PostgreSQL e foco em qualidade (validação, tratamento de erros, testes e Docker).

## Features
- CRUD de produtos com paginação e filtro
- Movimentações de estoque (IN/OUT) com regra de saldo insuficiente
- Pedidos com consistência transacional (baixa/estorno de estoque)
- Autenticação JWT e rotas protegidas por role (`ADMIN`/`USER`)
- Migrações com Flyway
- Documentação via OpenAPI/Swagger
- Métricas com Actuator + Prometheus
- Testes de integração com JUnit 5 + Testcontainers

## Tecnologias
Java 21, Spring Boot 3, Spring Data JPA, PostgreSQL, Flyway, Spring Security (JWT), Docker Compose, JUnit 5, Testcontainers, Micrometer/Prometheus.

## Como rodar
1. Suba o PostgreSQL:
```bash
docker compose up -d
```
2. Rode a aplicação:
```bash
./mvnw spring-boot:run
```
3. URLs principais:
- Swagger: `http://localhost:8080/swagger-ui.html`
- Healthcheck: `http://localhost:8080/actuator/health`
- Prometheus: `http://localhost:8080/actuator/prometheus`

## Auth
- Usuário admin default:
  - `username`: `admin`
  - `password`: `password`
- Endpoints públicos:
  - `POST /api/auth/register`
  - `POST /api/auth/login`

## Exemplo rápido
```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"password"}' | jq -r '.token')

# Criar produto
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-1","name":"Laptop","price":4999.90}'
```
