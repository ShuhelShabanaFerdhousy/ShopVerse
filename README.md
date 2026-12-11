# 🛒 ShopVerse – Microservices E-Commerce Backend

A learning-first, production-inspired e-commerce backend built using Java, Spring Boot and Spring Cloud, following a distributed microservices architecture.

The project explores real-world backend concepts, including service discovery, API Gateway routing, inter-service communication, event-driven architecture, and secure authentication.

---

## 🚀 Tech Stack

* Java 21
* Spring Boot 3.2.5
* Spring Cloud 2023.0.3
* Spring Security & JWT
* Spring Data JPA
* PostgreSQL
* Apache Kafka
* Netflix Eureka
* Spring Cloud Gateway
* OpenFeign & WebClient
* Maven

---

## 🧩 Architecture

ShopVerse is built using a distributed microservices architecture with independent services communicating via both synchronous and asynchronous patterns.

| Service | Responsibility | Port |
|---|---|---:|
| API Gateway | Request routing and security | 8080 |
| Discovery Server | Service registration and discovery | 8761 |
| User Service | User management and authentication | 8081 |
| Product Service | Product and stock management | 8082 |
| Order Service | Order creation and lifecycle management | 8083 |
| Cart Service | Shopping cart management | 8084 |
| Payment Service | Online and COD payment simulation | 8085 |

A shared Common Module contains reusable event classes, enums and utility components.

---

## 🔄 Service Communication

ShopVerse implements both synchronous and asynchronous communication.

* OpenFeign & WebClient: Synchronous inter-service REST communication.
* Netflix Eureka: Service registration and discovery.
* Apache Kafka: Asynchronous, event-driven communication between services.

---

## 🔐 Security

* JWT-based authentication using RSA (RS256).
* BCrypt password hashing.
* Role-based access control.
* Resource ownership validation.
* Stateless authentication.
* Independent JWT validation in individual microservices.

---

## 📁 Project Structure

```
shopverse/
└── api-gateway/
└── common/
└── discovery-server/
└── services/
    ├── product-service/
    ├── cart-service/
    ├── order-service/
    ├── payment-service/
    └── user-service/
```

---

## 🚧 Status

* 🟢 Core microservices implemented.
* 🟢 API Gateway and service discovery configured.
* 🟢 Synchronous communication (Feign/WebClient) implemented.
* 🟢 Asynchronous communication (Kafka) implemented
* 🟢 JWT authentication and authorization implemented.
* 🟡 React frontend planned.

---

## 👨‍💻 Author

Built as a hands-on backend engineering project focused on distributed systems, microservices architecture, secure REST APIs and event-driven communication.
