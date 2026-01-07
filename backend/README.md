# Retail Order Processor API

A robust, asynchronous Order Processing System designed to simulate high-throughput retail scenarios. This project demonstrates the decoupling of **Order Placement (fast)** from **Inventory Management (slow)** using **Java Message Service (JMS)**.

## Architecture Overview

Although designed as a monolithic Spring Boot application for ease of deployment and testing (POC), the internal architecture is modular and ready for extraction into Microservices.

**The Flow**:

1. **API Layer**: Accepts orders via REST, validates input using DTOs.

2. **Service Layer**: Persists the order immediately as PENDING and dispatches a message to the Message Broker.

3. **Messaging**: Uses **ActiveMQ (Embedded)** to decouple the flow.

4. **Worker Layer**: A `JmsListener` asynchronously consumes the message, simulates legacy system latency (5s), updates inventory, and finalizes the order status.

```mermaid
graph LR
    User[Client / Angular] -- POST Order --> API[Spring Boot API]
    API -- 1. Save PENDING --> DB[(H2 Database)]
    API -- 2. Publish Message --> Queue{ActiveMQ Queue}
    API -- 3. Return 201 Created --> User
    
    Queue -- 4. Consume Async --> Worker[Inventory Listener]
    Worker -- 5. Update Stock/Status --> DB
```

## Tech Stack

- **Java 17**
- **Spring Boot 4.0.1** (Web, Data JPA)
- **Messaging**: Spring JMS + Apache ActiveMQ (Classic)
- **Database**: H2 In-Memory (for rapid prototyping)
- **Utilities**: Lombok, SLF4J, Bean Validation

## Key Architectural Decisions

1. **Asynchronous Processing with JMS**

    **Why**? In a real-world retail environment, inventory checks often involve calling legacy ERPs or physical warehouse systems which are slow. **Implementation**: We return `201 Created` immediately to the user while the heavy lifting happens in the background. This improves User Experience (UX) and prevents HTTP Timeouts.

2. **DTO Pattern (Records)**

    **Why?** To avoid Mass Assignment vulnerabilities and decouple the internal Database Schema (`@Entity`) from the external API Contract. **Implementation**: Java Records are used for immutability and concise syntax.

3. **Financial Precision**

    **Why?** Floating point errors (`0.1 + 0.2 != 0.3`) are unacceptable in retail. **Implementation**: `BigDecimal` is used for all monetary values. The Order entity creates a "price snapshot" at the moment of purchase, protecting historical data even if product prices change later.

4. **Monorepo Structure (Modular Monolith)**

    **Why?** For this specific proof of concept, running a single JVM with an embedded Broker reduces infrastructure complexity (no need for Docker/Kubernetes to review the code). **Future Proofing**: The `OrderService` (Producer) and `InventoryListener` (Consumer) are loosely coupled. Splitting them into separate Microservices would only require changing the `application.properties` to point to an external ActiveMQ Broker.

## Project Structure

```bash
├── config/         # JMS and Web/CORS Configuration
├── controller/     # REST Endpoints (Validation & Routing)
├── dto/            # Immutable Data Transfer Objects (Records)
├── listener/       # Async Workers (JMS Consumers)
├── model/          # JPA Entities
│   └── converter/  # Custom JPA Converters (e.g., OrderStatus)
├── repository/     # Spring Data JPA Interfaces
└── service/        # Business Logic & Transaction Management
```

## How to Run

**Prerequisites**

- JDK 17 or higher
- Maven

**Steps**

1. Clone the repository.
2. Navigate to the `backend/retail-orders-api` folder.
3. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```

4. The API will start at `http://localhost:8080`.

## Testing the Flow

1. **Check Initial Products**

    The system starts with seeded data. **GET** `http://localhost:8080/api/products` or check H2 Console.

2. Place an Order
    Send a **POST** request to `http://localhost:8080/api/orders`:

    ```json
    {
        "customerName": "Samantha Interface",
        "productId": 1,
        "quantity": 1
    }
    ```

   **Response (Immediate)**:

   ```json
    {
        "id": 1,
        "status": "PENDING",
        "...": "..."
    }
   ```

3. **Observe the Magic (Logs)**
    Watch the console. You will see:

    1. `INFO` Order saved and sent to Queue.

    2. `INFO` Consumer received message.

    3. (5 seconds delay simulating legacy system).

    4. `INFO` Stock updated and Order processed.

4. Verify Final Status
GET `http://localhost:8080/api/orders` You should see the order status changed to PROCESSED or ERROR (if stock was insufficient).
