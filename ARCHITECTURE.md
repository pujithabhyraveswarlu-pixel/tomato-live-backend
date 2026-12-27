# Tomato Live Backend - Architecture

## 1. System Overview

Tomato Live Backend follows a layered architecture using Spring Boot.

The application separates API handling, business logic, database operations, and security.

## 2. Architecture Flow

```text
                 CLIENT (POSTMAN)
                        |
                        v
                 REST CONTROLLERS
                        |
                        v
                    SERVICES
                        |
           +------------+------------+
           |            |            |
           v            v            v
       SECURITY      BUSINESS      TRACKING
       (JWT)          LOGIC         (SSE)
           |            |            |
           +------------+------------+
                        |
                        v
                   REPOSITORIES
                        |
                        v
                    POSTGRESQL
```

## 3. Application Layers

### Controller Layer
Handles incoming HTTP requests and returns API responses.

Examples:
- AuthController
- OrderController
- RiderController
- RiderLocationController
- PaymentWebhookController
- SupportController

### Service Layer
Contains application business logic.

Examples:
- UserService
- OrderService
- RiderService
- RiderLocationService
- DispatchService
- PaymentWebhookService
- SupportService

### Repository Layer
Uses Spring Data JPA to communicate with PostgreSQL.

### Entity Layer
Contains database entities such as:
- User
- Order
- Rider
- RiderLocation
- OrderAssignment
- RiderOffer
- Payment

### Security Layer
- JWT authentication.
- BCrypt password hashing.
- Role-based authorization.
- Stateless session management.

## 4. Order Processing Flow

```text
Customer
   |
   v
Create Order
   |
   v
Payment Webhook
   |
   v
Payment Verification
   |
   v
Order Accepted
   |
   v
Rider Dispatch
   |
   v
Rider Assignment
   |
   v
Order Tracking
   |
   v
Order Delivered
```

## 5. Rider Dispatch Flow

1. Rider location is stored in PostgreSQL.
2. Rider online status is checked using the latest location update.
3. Available riders are filtered based on capacity.
4. Distance is calculated using the Haversine formula.
5. The nearest eligible rider within 5 KM is selected.
6. Rider offers can be created and accepted.

## 6. Live Tracking

Server-Sent Events (SSE) are used to send order status and rider location updates to connected clients.

## 7. Payment Processing

The payment webhook verifies incoming requests using HMAC SHA256 signatures.

Duplicate payment events are handled using unique event IDs.

## 8. Database Design

PostgreSQL stores users, orders, riders, locations, assignments, offers, and payment information.

## 9. Future Enhancements

- Redis GEO-based rider search.
- Automatic rider location updates.
- Stronger concurrency control.
- AI-powered support integration.
- Cloud deployment and monitoring.