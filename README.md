# Order & Inventory Microservices System

A Spring Boot microservices project demonstrating synchronous REST communication (**OpenFeign**), asynchronous event-driven messaging (**Apache Kafka**), **PostgreSQL** persistence with optimistic locking, **Docker**, and **Kubernetes**.

## Architecture & Request Flow

When a client places an order via `POST /api/v1/orders`:

1. **`order-service` (port `8082`)** receives the request.
2. **OpenFeign (synchronous HTTP)** calls `inventory-service` (port `8081`) to check and update stock in `inventory_db` using JPA optimistic locking (`version` column).
3. **`order-service`** saves the order to `public.orders` in `order_db` with status `PLACED`.
4. **Apache Kafka (asynchronous event)** receives an `OrderPlacedEvent` published by `OrderEventProducer` on topic `order-events`.
5. **`OrderEventConsumer`** inside `inventory-service` (group `inventory-group`) consumes the event and logs it.
6. **`order-service`** returns `201 Created`.

## Tech Stack

- **Java / Spring Boot** (Spring Data JPA, OpenFeign, Spring for Apache Kafka)
- **PostgreSQL 17** (`order_db` and `inventory_db`)
- **Apache Kafka** (`apache/kafka:latest`)
- **Docker** (`order-service/Dockerfile`, `inventory-service/inventory-service/Dockerfile`, `docker-compose.yml`)
- **Kubernetes** (`k8s/kafka.yaml`, `k8s/inventory-service.yaml`, `k8s/order-service.yaml`)

## Project Structure

```text
order-inventory-system/
├── order-service/                # Port 8082 | DB: order_db | Kafka producer | OpenFeign client
├── inventory-service/            # Port 8081 | DB: inventory_db | Kafka consumer
│   └── inventory-service/
├── k8s/                          # Kubernetes Deployments and Services
│   ├── kafka.yaml
│   ├── inventory-service.yaml
│   └── order-service.yaml
└── docker-compose.yml
```

## Running on Local Kubernetes (Docker Desktop)

### Prerequisites
- Docker Desktop with Kubernetes enabled
- PostgreSQL 17 running locally on port `5432` with `order_db` and `inventory_db` created
- Local Docker images built from each service's `Dockerfile`:
  - `order-service:1.0`
  - `inventory-service:1.0`
  *(The Kubernetes manifests use `imagePullPolicy: Never` for both app images.)*

### 1. Create the database password secret
```bash
kubectl create secret generic postgres-secret --from-literal=password='<your-postgres-password>'
```

### 2. Deploy all services
```bash
kubectl apply -f k8s/
kubectl get pods
```
Wait until `kafka`, `inventory-service`, and `order-service` all show `1/1 Running`.
*(Inside Kubernetes, both apps connect to PostgreSQL on the host via `host.docker.internal:5432`, Kafka via `kafka-service:9092`, and `order-service` calls `http://inventory-service:8081`.)*

### 3. Forward port `8082` and test with Postman
```bash
kubectl port-forward service/order-service 8082:8082
```
Keep that terminal open, then send:
- **Method & URL:** `POST http://localhost:8082/api/v1/orders`
- **Body (JSON):**
  ```json
  {
    "skuCode": "IPHONE-16",
    "quantity": 3,
    "price": 1500
  }
  ```
- **Expected status:** `201 Created`

### 4. Verify Kafka consumption
In a separate terminal:
```bash
kubectl logs -l app=inventory-service --tail=20
```
Look for `Received OrderPlacedEvent from Kafka in inventory-service`.

### 5. Clean up pods (optional)
```bash
kubectl delete -f k8s/
```

## Running Locally in IntelliJ IDEA

Both `application.properties` files read the database password from an environment variable instead of storing it in source control:

```properties
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
```

Add `SPRING_DATASOURCE_PASSWORD` as an environment variable in each service's Run Configuration before starting locally.

## Architecture Overview

```mermaid
flowchart TB
    Client["Client / Postman<br/>POST /api/v1/orders (localhost:8082)"]

    subgraph K8s["Kubernetes Cluster (docker-desktop)"]
        Order["order-service<br/>Port 8082"]
        Inventory["inventory-service<br/>Port 8081"]
        Kafka["Apache Kafka (kafka-service:9092)<br/>Topic: order-events | Group: inventory-group"]
    end

    subgraph Win["Windows Host (host.docker.internal:5432)"]
        OrderDB[("PostgreSQL 17<br/>order_db")]
        InvDB[("PostgreSQL 17<br/>inventory_db")]
    end

    Client -->|"kubectl port-forward"| Order
    Order -->|"OpenFeign (Sync HTTP)<br/>POST /inventory/deduct"| Inventory
    Order -->|"Publish OrderPlacedEvent (Async)"| Kafka
    Kafka -->|"Consume OrderPlacedEvent"| Inventory
    Order -->|"JDBC + postgres-secret"| OrderDB
    Inventory -->|"JDBC + postgres-secret"| InvDB
```
