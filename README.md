# Idempotency Gateway

## Overview

This project is a RESTful payment processing API built with Java and Spring Boot.

The system prevents duplicate payment processing using an Idempotency-Key mechanism. It ensures that repeated requests with the same key return the same response instead of charging the customer multiple times.

---

## Technologies Used

- Java 17
- Spring Boot
- Maven
- ConcurrentHashMap
- REST API

---

## Architecture Diagram

```text
Client Request
      |
      v
Check Idempotency-Key
      |
      |---- Existing Key?
      |          |
      |          |---- Same Payload?
      |                    |
      |                    |---- YES --> Return Cached Response
      |                    |
      |                    |---- NO --> Return 409 Conflict
      |
      |---- New Key
                 |
                 v
         Process Payment
                 |
                 v
         Save Response
                 |
                 v
          Return Response
```

---

## Setup Instructions

1. Clone the repository

```bash
git clone <your-repository-link>
```

2. Navigate into the project folder

```bash
cd idempotency-gateway
```

3. Run the application

```bash
./mvnw spring-boot:run
```

The server will start on:

```text
http://localhost:8080
```

---

## API Endpoints

### Process Payment

```http
POST /process-payment
```

Required Header:

```http
Idempotency-Key: unique-key
```

Request Body:

```json
{
  "amount": 100,
  "currency": "RWF"
}
```

---

## Example Requests

### First Request

```bash
curl -i -X POST http://localhost:8080/process-payment \
-H "Content-Type: application/json" \
-H "Idempotency-Key: payment999" \
-d "{\"amount\":100,\"currency\":\"RWF\"}"
```

Response:

```json
{
  "message": "Charged 100 RWF"
}
```

---

### Duplicate Request

Returns cached response:

```http
X-Cache-Hit: true
```

---

### Different Payload with Same Key

Returns:

```http
409 Conflict
```

Error:

```json
{
  "error": "Idempotency key already used for a different request body."
}
```

---

## Design Decisions

- Used ConcurrentHashMap for thread-safe storage
- Used synchronized locking to prevent race conditions
- Stored both request and response for idempotency validation
- Returned cached responses for duplicate requests

---

## Developer's Choice Feature

Implemented concurrency protection using:

```java
synchronized (idempotencyKey.intern())
```

This prevents multiple simultaneous requests with the same idempotency key from processing duplicate payments.

---

## Future Improvements

- Add Redis for distributed caching
- Add database persistence
- Add request expiration/TTL
- Add authentication and authorization
- Add unit and integration tests