# Order & Inventory Microservices System

A Spring Boot microservices application demonstrating synchronous inter-service communication using **Spring Cloud OpenFeign**, layered architecture (Controller → Facade → Service → Repository), centralized exception handling, and isolated PostgreSQL databases.

## Architecture Overview

```text
Client / Postman
       │
       ▼
┌───────────────────────────┐         OpenFeign          ┌───────────────────────────────┐
│      order-service        │ ─────────────────────────► │       inventory-service       │
│        (Port 8082)        │   POST /inventory/deduct   │          (Port 8081)          │
└─────────────┬─────────────┘                            └───────────────┬───────────────┘
              │                                                          │
              ▼                                                          ▼
      PostgreSQL (order_db)                                  PostgreSQL (inventory_db)