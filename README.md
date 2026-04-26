# 🚀 Online Order & Payment Processing System
### Microservices | Kafka | Spring Boot | React

A real-world, enterprise-grade project built to demonstrate **Event-Driven Microservices Architecture**.
This system allows users to place orders, processes payments asynchronously, and sends notifications — all through loosely coupled services connected via Apache Kafka.

---

## 📖 Table of Contents
1. [What is this project?](#1-what-is-this-project)
2. [System Architecture](#2-system-architecture)
3. [How the Services are Connected](#3-how-the-services-are-connected)
4. [Complete Event Flow (Step by Step)](#4-complete-event-flow-step-by-step)
5. [Each Microservice Explained](#5-each-microservice-explained)
6. [Database Design](#6-database-design)
7. [Kafka Topics Explained](#7-kafka-topics-explained)
8. [Java 8 Features Used](#8-java-8-features-used)
9. [Frontend Application](#9-frontend-application)
10. [Testing Strategy](#10-testing-strategy)
11. [How to Run the Project](#11-how-to-run-the-project)
12. [Interview Questions & Answers](#12-interview-questions--answers)

---

## 1. What is this project?

This project simulates how a **real e-commerce order + payment system** works:

> A **user places an order** → the **order service** records it and tells Kafka → the **payment service** picks it up and processes payment → it tells Kafka whether it succeeded or failed → the **notification service** picks that up and sends the user an email + SMS.

**Nobody calls each other directly.** Every service communicates through **Kafka messages (events)**.
This is called **Event-Driven Architecture**.

---

## 2. System Architecture

```
┌─────────────────────────────────────────────────┐
│            React Frontend  (Port 5173)           │
│  Login │ Register │ Orders │ Create │ Admin      │
└──────────────────────┬──────────────────────────┘
                       │ REST API calls (Axios)
           ┌───────────┼───────────┐
           │           │           │
           ▼           ▼           ▼
  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────────┐
  │ User Service │ │Order Service │ │Payment Service│ │Notification Svc  │
  │  Port 8081   │ │  Port 8082   │ │  Port 8083    │ │  Port 8084       │
  │  DB: user_db │ │ DB: order_db │ │ DB:payment_db │ │ DB:notification  │
  └──────────────┘ └──────┬───────┘ └──────┬────────┘ └────────┬─────────┘
                          │                │                    │
                          ▼                ▼                    │
                   ┌─────────────────────────────────────────┐  │
                   │         Apache Kafka (Port 9092)         │  │
                   │  Topics:                                 │  │
                   │  • order-created    (Order → Payment)   │  │
                   │  • payment-success  (Payment → Notif)   │◄─┘
                   │  • payment-failure  (Payment → Notif)   │
                   └─────────────────────────────────────────┘
```

---

## 3. How the Services are Connected

> **Key Principle:** Services do NOT call each other via REST. They communicate ONLY through Kafka events. This is called **Loose Coupling**.

| From | To | How | Topic |
|------|----|-----|-------|
| User/Frontend | User Service | REST call | — |
| User/Frontend | Order Service | REST call | — |
| **Order Service** | **Payment Service** | **Kafka Event** | `order-created` |
| **Payment Service** | **Notification Service** | **Kafka Event** | `payment-success` |
| **Payment Service** | **Notification Service** | **Kafka Event** | `payment-failure` |
| User/Frontend | Payment Service | REST (query only) | — |
| User/Frontend | Notification Service | REST (query only) | — |

### Why not REST between services?
If Payment Service calls Order Service directly:
- If Order Service is **down** → Payment Service fails too (tight coupling)
- **Kafka acts as a buffer** — Payment Service processes the message whenever it's ready
- Services can be **deployed independently** and **scaled independently**

---

## 4. Complete Event Flow (Step by Step)

```
STEP 1: User registers
        Frontend ──POST /api/users/register──► User Service ──► user_db (INSERT)
        Response: { id, name, email, role }

STEP 2: User places an order
        Frontend ──POST /api/orders──► Order Service
                                         │
                                         ├──► order_db (INSERT, status=PENDING)
                                         │
                                         └──► Kafka.publish("order-created")
                                                 payload: { orderId, userId, productName, amount }

STEP 3: Payment Service picks up the Kafka event
        Kafka ──"order-created"──► Payment Service (OrderEventConsumer.java)
                                         │
                                         ├──► @Async thread pool (non-blocking!)
                                         │
                                         ├──► payment_db (INSERT, status=PENDING)
                                         │
                                         ├──► simulate payment gateway (500ms delay)
                                         │
                                         ├── 90% chance SUCCESS:
                                         │     ├──► payment_db (UPDATE status=SUCCESS)
                                         │     └──► Kafka.publish("payment-success")
                                         │
                                         └── 10% chance FAILED:
                                               ├──► payment_db (UPDATE status=FAILED)
                                               └──► Kafka.publish("payment-failure")

STEP 4: Notification Service picks up the result
        Kafka ──"payment-success"──► Notification Service
                                         │
                                         ├──► @Async thread (non-blocking!)
                                         ├──► Send EMAIL (simulated) ──► notification_db
                                         └──► Send SMS   (simulated) ──► notification_db

        (or if payment failed:)
        Kafka ──"payment-failure"──► Notification Service
                                         └──► Send EMAIL + SMS (failure message)

STEP 5: User checks payment status
        Frontend ──GET /api/payments/order/{orderId}──► Payment Service ──► payment_db
        Frontend ──GET /api/notifications/user/{userId}──► Notification Service ──► notification_db
```

---

## 5. Each Microservice Explained

### 🔹 User Service (Port 8081)

**Purpose:** Manages user registration and retrieval.

**Key Files:**
```
user-service/
├── entity/User.java              ← Database table mapping
├── dto/UserRequest.java          ← Input validation (Jakarta Bean Validation)
├── dto/UserResponse.java         ← Output (password never returned!)
├── repository/UserRepository.java ← JPA queries
├── service/UserService.java      ← Business logic (Streams, Optional)
├── controller/UserController.java ← REST endpoints
└── exception/GlobalExceptionHandler.java ← Handles 404, 409, 400
```

**REST Endpoints:**
```
POST   /api/users/register     → Register a new user
GET    /api/users/{id}          → Get user by ID
GET    /api/users               → Get all users
GET    /api/users/admins        → Get admin users only
```

**Java 8 features used:**
- `Optional.orElseThrow()` → avoids NullPointerException
- `stream().filter()` → filter admin users
- `stream().map()` → convert Entity → DTO

---

### 🔹 Order Service (Port 8082)

**Purpose:** Accepts orders from users and publishes Kafka events.

**Key Files:**
```
order-service/
├── entity/Order.java             ← Stores order info + status
├── kafka/OrderEventProducer.java ← Publishes to 'order-created' topic
├── service/OrderService.java     ← @Async parallel validation
├── config/AsyncConfig.java       ← Thread pool (5–10 threads)
└── test/
    ├── service/OrderServiceTest.java        ← Unit tests (Mockito)
    └── bdd/OrderStepDefinitions.java        ← Cucumber BDD tests
```

**What happens when order is created:**
1. Validates request (Jakarta Bean Validation)
2. Saves order to DB with `status = PENDING`
3. **Publishes Kafka message** to `order-created` topic
4. Returns order response to frontend

**@Async Parallel Validation:**
```java
// Both checks run simultaneously (not one after the other)
CompletableFuture<Boolean> stockCheck = checkStockAsync(request);
CompletableFuture<Boolean> userCheck  = validateUserAsync(request.getUserId());
CompletableFuture.allOf(stockCheck, userCheck).join();
```

**REST Endpoints:**
```
POST   /api/orders                → Create a new order
GET    /api/orders/{id}           → Get order by ID
GET    /api/orders                → Get all orders
GET    /api/orders/user/{userId}  → Get orders by user
```

---

### 🔹 Payment Service (Port 8083)

**Purpose:** Listens to order events, processes payment asynchronously, and publishes the result.

**Key Files:**
```
payment-service/
├── entity/Payment.java              ← Stores payment record + status
├── kafka/OrderEventConsumer.java    ← LISTENS to 'order-created' topic
├── kafka/PaymentEventProducer.java  ← PUBLISHES payment-success/failure
├── service/PaymentService.java      ← @Async payment processing
└── config/
    ├── AsyncConfig.java             ← Thread pool (Payment- prefix)
    └── KafkaConsumerConfig.java     ← Kafka deserialization config
```

**How it works (critical to understand!):**
```
Kafka delivers "order-created"
         │
         ▼
OrderEventConsumer.consumeOrderCreatedEvent()   ← Runs on Kafka thread
         │
         └──► paymentService.processPaymentAsync()  ← @Async = new thread!
                       │                              Kafka thread is FREE immediately
                       ├──► Check: already processed? (idempotency)
                       ├──► Save PENDING payment to DB
                       ├──► Call payment gateway (simulated 500ms)
                       ├──► Update status to SUCCESS or FAILED
                       └──► Publish to Kafka (payment-success or payment-failure)
```

**Why idempotency check?**
If Kafka delivers the same message twice (network issue), we don't want to charge the customer twice. We check: `if (paymentRepository.existsByOrderId(orderId)) return;`

**REST Endpoints:**
```
GET    /api/payments/order/{orderId}  → Status of payment for an order
GET    /api/payments                  → All payments (sorted by amount DESC)
GET    /api/payments/user/{userId}    → Payments by user
```

---

### 🔹 Notification Service (Port 8084)

**Purpose:** Final step in the chain. Listens to payment results and sends Email + SMS.

**Key Files:**
```
notification-service/
├── entity/Notification.java            ← Records every sent notification
├── kafka/PaymentEventConsumer.java     ← LISTENS to BOTH success & failure topics
├── service/NotificationService.java    ← @Async dual-channel sender
└── config/
    ├── AsyncConfig.java
    └── KafkaConsumerConfig.java
```

**How it works:**
```java
// Two separate Kafka listeners in one class
@KafkaListener(topics = "payment-success")
public void consumePaymentSuccess(PaymentSuccessEvent event) {
    notificationService.sendSuccessNotificationsAsync(event); // @Async!
}

@KafkaListener(topics = "payment-failure")
public void consumePaymentFailure(PaymentFailureEvent event) {
    notificationService.sendFailureNotificationsAsync(event); // @Async!
}
```

**For every payment result:**
- Sends **EMAIL** (simulated — would use JavaMail/AWS SES in production)
- Sends **SMS** (simulated — would use Twilio/AWS SNS in production)
- Saves both records to `notification_db` for audit

**REST Endpoints:**
```
GET    /api/notifications/user/{userId}    → All notifications for a user
GET    /api/notifications/order/{orderId}  → Notifications for an order
```

---

## 6. Database Design

Each microservice has its **own separate database** (Database-per-Service pattern):

### user_db — `users` table
```sql
id       BIGINT PK AUTO_INCREMENT
name     VARCHAR(100) NOT NULL
email    VARCHAR(150) NOT NULL UNIQUE
password VARCHAR(255) NOT NULL
role     ENUM('USER','ADMIN') DEFAULT 'USER'
created_at TIMESTAMP
```

### order_db — `orders` table
```sql
id           BIGINT PK AUTO_INCREMENT
user_id      BIGINT NOT NULL          ← Cross-service reference (no FK!)
product_name VARCHAR(255) NOT NULL
quantity     INT NOT NULL
amount       DECIMAL(10,2) NOT NULL
status       ENUM('PENDING','CONFIRMED','FAILED') DEFAULT 'PENDING'
created_at   TIMESTAMP
INDEX(user_id), INDEX(status)
```

### payment_db — `payments` table
```sql
id             BIGINT PK AUTO_INCREMENT
order_id       BIGINT NOT NULL         ← Cross-service reference (no FK!)
user_id        BIGINT NOT NULL
amount         DECIMAL(10,2) NOT NULL
status         ENUM('PENDING','SUCCESS','FAILED') DEFAULT 'PENDING'
failure_reason VARCHAR(500)
processed_at   TIMESTAMP
created_at     TIMESTAMP
INDEX(order_id), INDEX(user_id), INDEX(status)
```

### notification_db — `notifications` table
```sql
id        BIGINT PK AUTO_INCREMENT
user_id   BIGINT NOT NULL
order_id  BIGINT
type      ENUM('EMAIL','SMS') NOT NULL
subject   VARCHAR(255)
message   TEXT NOT NULL
status    ENUM('SENT','FAILED') DEFAULT 'SENT'
created_at TIMESTAMP
```

> ⚠️ **Why no foreign keys across service DBs?**
> In microservices, each service owns its data. Putting a foreign key from `payments.order_id` → `orders.id` would create a **hard dependency between databases**, breaking service independence.

---

## 7. Kafka Topics Explained

| Topic | Published By | Consumed By | Payload |
|-------|-------------|-------------|---------|
| `order-created` | Order Service | Payment Service | orderId, userId, productName, quantity, amount |
| `payment-success` | Payment Service | Notification Service | orderId, userId, paymentId, amount, productName |
| `payment-failure` | Payment Service | Notification Service | orderId, userId, reason, productName |

**Topics are auto-created by Spring Boot** on first startup. No manual creation needed.

---

## 8. Java 8 Features Used

| Feature | Where | Example |
|---------|-------|---------|
| **Streams** | All services | `users.stream().filter(...).map(...).collect(...)` |
| **Optional** | UserService, PaymentController | `findById(id).orElseThrow(...)` |
| **Lambda** | All services | `Comparator.comparing(Payment::getAmount).reversed()` |
| **Comparator** | PaymentService, OrderService | Sort payments by amount descending |
| **CompletableFuture** | OrderService | Parallel async validation |
| **@Async** | Order, Payment, Notification | Non-blocking processing |
| **Method References** | All services | `users.stream().map(this::mapToResponse)` |
| **Predicate** | UserService | `.filter(u -> u.getRole() == ADMIN)` |

---

## 9. Frontend Application

**Tech stack:** React 18 + Vite + Tailwind CSS + Formik + Yup + Axios + React Toastify

### Pages

| Page | Route | What it does |
|------|-------|-------------|
| **Login** | `/login` | Email + password form, stores user in Context + localStorage |
| **Register** | `/register` | Create account with role (USER/ADMIN) |
| **Create Order** | `/create-order` | Quick-pick products, live price preview, POST to Order Service |
| **Order Dashboard** | `/orders` | View all orders, filter by status, stats cards |
| **Payment Status** | `/payment/:id` | Event flow timeline, payment details, notification history |
| **Admin View** | `/admin` | System-wide orders/payments/users — ADMIN role only |

### Key Patterns Used
- **AuthContext** — Global login state (React Context API)
- **Protected Routes** — Redirect to `/login` if not authenticated
- **Admin Guard** — Redirect non-admins away from `/admin`
- **Formik + Yup** — Form handling + schema validation
- **Promise.allSettled()** — Fetch order + payment + notifications in parallel

---

## 10. Testing Strategy

### Unit Tests (JUnit 5 + Mockito)
Tests service logic **without real database or Kafka**. Everything is mocked.

```
User Service:
  ✅ Register new user
  ✅ Duplicate email → 409 Conflict
  ✅ Get user by ID
  ✅ User not found → 404
  ✅ Get all users with Streams
  ✅ Filter admin users

Payment Service:
  ✅ Process payment for valid order
  ✅ Skip duplicate order (idempotency)
  ✅ Publish success event on success
  ✅ Publish failure event on failure
  ✅ Sort payments by amount descending

Notification Service:
  ✅ Save 2 notifications (email + SMS) on success event
  ✅ Save 2 notifications (email + SMS) on failure event
  ✅ Sort notifications newest first
  ✅ Return empty list for unknown user
```

### BDD Tests — Cucumber + RestAssured (Order Service)
Tests the **full API behaviour** described in plain English:

```gherkin
Feature: Order Management

  Scenario: Successfully create an order
    Given a valid order request with userId 1 and product "Laptop"
    When the client sends POST to /api/orders
    Then the response status should be 201
    And the order status should be PENDING

  Scenario: Payment success after order
    Given an order is created with orderId 101
    When payment is successfully processed
    Then the order status should be CONFIRMED
```

### Code Coverage — JaCoCo
After running `mvn test`, find coverage report at:
```
target/site/jacoco/index.html
```

---

## 11. How to Run the Project

### Prerequisites
- ✅ Java 17+
- ✅ Maven 3.x
- ✅ MySQL 8.x running on `localhost:3306` (user: `root`, password: `root`)
- ✅ Apache Kafka + Zookeeper running on `localhost:9092`
- ✅ Node.js 18+

### Start Kafka (Two Terminals)
```powershell
# Terminal A — Zookeeper
cd "C:\Users\vivek\Downloads\kafka_2.13-3.6.2\kafka_2.13-3.6.2"
.\bin\windows\zookeeper-server-start.bat .\config\zookeeper.properties

# Terminal B — Kafka
cd "C:\Users\vivek\Downloads\kafka_2.13-3.6.2\kafka_2.13-3.6.2"
.\bin\windows\kafka-server-start.bat .\config\server.properties
```

### Start All Services
```bash
# Terminal 1
cd user-service && mvn spring-boot:run

# Terminal 2
cd order-service && mvn spring-boot:run

# Terminal 3
cd payment-service && mvn spring-boot:run

# Terminal 4
cd notification-service && mvn spring-boot:run

# Terminal 5 — Frontend
cd frontend && npm install && npm run dev
```

### Open the App
```
http://localhost:5173
```

### Swagger API Docs
```
User Service:         http://localhost:8081/swagger-ui.html
Order Service:        http://localhost:8082/swagger-ui.html
Payment Service:      http://localhost:8083/swagger-ui.html
Notification Service: http://localhost:8084/swagger-ui.html
```

> **Databases are auto-created.** No manual SQL scripts to run.

---

## 12. Interview Questions & Answers

---

**Q: What is a Microservices Architecture?**

> An architecture where a large application is broken into **small, independent services**, each responsible for one business domain. Each service runs in its own process, has its own database, and communicates with other services through APIs or message brokers. In this project: User, Order, Payment, and Notification are separate services.

---

**Q: Why did you use Kafka instead of direct REST calls between services?**

> REST calls create **tight coupling** — if Payment Service calls Order Service directly, and Order Service is down, the payment fails too. With Kafka:
> - Order Service just **publishes an event** and moves on.
> - Payment Service processes the event **whenever it's ready** — even if it was briefly down.
> - Services are **independently deployable** and **independently scalable**.
> - Kafka is also fault-tolerant — messages are persisted and won't be lost.

---

**Q: Explain the Kafka event flow in this project.**

> 1. User places an order → Order Service publishes `order-created` event to Kafka.
> 2. Payment Service is subscribed to `order-created` → it picks up the message and starts processing asynchronously.
> 3. If payment is successful → publishes `payment-success` event.
> 4. If payment fails → publishes `payment-failure` event.
> 5. Notification Service is subscribed to **both** `payment-success` and `payment-failure` → sends email + SMS.

---

**Q: What is @Async and why did you use it?**

> `@Async` makes a method run in a **separate thread from the thread pool** instead of the calling thread. I used it so that when Kafka delivers a message to the `OrderEventConsumer`, the Kafka listener thread is **immediately freed** to process the next Kafka message. The heavy payment processing (500ms gateway call + DB writes) runs in the background on the `paymentExecutor` thread pool. Without `@Async`, one slow payment would block all other Kafka messages.

---

**Q: What is idempotency and where did you implement it?**

> Idempotency means an operation produces the **same result even if executed multiple times**. Kafka can sometimes deliver the same message twice (network retries). In the Payment Service, before processing, I check: `if (paymentRepository.existsByOrderId(orderId)) return;` — this ensures a customer is **never charged twice** for the same order, even if the Kafka message is delivered more than once.

---

**Q: How did you use Java 8 Streams in this project?**

> - **Filtering:** `users.stream().filter(u -> u.getRole() == ADMIN)` — to get admin users
> - **Mapping:** `.map(this::mapToResponse)` — to convert Entity objects to DTO objects
> - **Sorting:** `payments.stream().sorted(Comparator.comparing(Payment::getAmount).reversed())` — sort payments by amount descending
> - **Collecting:** `.collect(Collectors.toList())` — gather results into a List

---

**Q: What is the Database-per-Service pattern?**

> Each microservice has its **own dedicated database** that only that service can access. In this project:
> - User Service → `user_db`
> - Order Service → `order_db`
> - Payment Service → `payment_db`
> - Notification Service → `notification_db`
>
> This means if Order Service's DB goes down, it **doesn't affect** User Service. Services can also use **different database technologies** if needed (one could use MongoDB, another MySQL).

---

**Q: Why are there no foreign keys between service databases?**

> Foreign keys create a **database-level coupling**. If `payments.order_id` had an FK to `orders.id`, then both services would need to share a database or coordinate schema migrations together. In microservices, a service should be **completely independent** — including its database. We use application-level consistency (Kafka events) instead of DB-level constraints.

---

**Q: How does CompletableFuture work in this project?**

> In the Order Service, when validating an order, I run stock check and user validation **in parallel** using CompletableFuture:
> ```java
> CompletableFuture<Boolean> stock = checkStockAsync(request);
> CompletableFuture<Boolean> user  = validateUserAsync(request.getUserId());
> CompletableFuture.allOf(stock, user).join(); // Wait for both to finish
> ```
> Without this, stock check would finish first, then user check — running sequentially. With `allOf()`, both run simultaneously, cutting validation time in half.

---

**Q: What is BDD and what did you use it for?**

> **Behaviour-Driven Development (BDD)** writes tests in plain English that non-technical stakeholders can read. I used **Cucumber** with **RestAssured**:
> ```gherkin
> Given a valid order request with userId 1 and product "Laptop"
> When the client sends POST to /api/orders
> Then the response status should be 201
> ```
> Cucumber converts these sentences into code (step definitions) that makes real HTTP calls to the API and verifies the response.

---

**Q: How does the frontend communicate with multiple backend services?**

> The React frontend uses **Axios** with a centralized API file (`api.js`) that has separate Axios instances for each service:
> ```javascript
> const userApi    = axios.create({ baseURL: 'http://localhost:8081/api' })
> const orderApi   = axios.create({ baseURL: 'http://localhost:8082/api' })
> const paymentApi = axios.create({ baseURL: 'http://localhost:8083/api' })
> ```
> Vite's dev server also has a **proxy configuration** that routes `/api/users` to port 8081, `/api/orders` to port 8082, etc.

---

**Q: How does authentication work in the frontend?**

> The app uses **React Context API** (`AuthContext`) to store the logged-in user globally. On login, the user object is stored in both React state and `localStorage` so it survives page refresh. Routes are protected using route guards — unauthenticated users are redirected to `/login`, and non-admins are redirected away from `/admin`.

---

**Q: What design patterns did you use?**

> - **Event-Driven Pattern** — Services communicate through Kafka events
> - **DTO Pattern** — Never expose JPA entities directly; always map to Data Transfer Objects
> - **Repository Pattern** — Data access abstracted behind JPA repositories
> - **Strategy Pattern** — Payment gateway is pluggable (simulated now, Stripe in production)
> - **Builder Pattern** — Lombok `@Builder` on entities and DTOs
> - **Guard Clause** — Idempotency check at the top of `processPaymentAsync()`

---

*Built with ❤️ — Interview-Ready Spring Boot Microservices Project*
