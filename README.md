# Tomato Live Backend

## Project Overview

Tomato Live Backend is a Spring Boot REST API application designed to manage food delivery operations, including order management, rider assignment, live tracking, payment processing, and customer support.

The application provides backend services for customers, restaurants, riders, and administrators.

## Technologies Used

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL
- JWT Authentication
- REST APIs
- Server-Sent Events (SSE)
- Maven
- Postman

## Main Features

### 1. Authentication and Authorization
- Customer, Restaurant, Rider, and Admin roles.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based API access.

### 2. Order Management
- Create food delivery orders.
- Retrieve order details.
- Idempotent order creation.
- Order status management.
- Order cancellation and validation.

### 3. Rider Location Tracking
- Update rider location.
- Check rider online/offline status.
- Calculate distance between locations.
- Find the nearest available rider within 5 KM.

### 4. Rider Dispatch and Assignment
- Find available riders.
- Assign riders to orders.
- Manage rider capacity.
- Create and manage rider offers.
- Accept rider offers.

### 5. Live Order Tracking
- Server-Sent Events (SSE).
- Real-time order status updates.
- Rider location updates.

### 6. Payment Webhook
- HMAC SHA256 signature verification.
- Payment event processing.
- Duplicate event handling.
- Update order status after successful payment.

### 7. Customer Support
- Order-related support API.
- Retrieve order status and rider location.
- Provide basic delay information.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login |
| POST | `/api/orders` | Create order |
| GET | `/api/orders/{id}` | Get order |
| POST | `/api/orders/{id}/status` | Update order status |
| GET | `/api/orders/{id}/track` | Live tracking |
| POST | `/api/riders/{id}/location` | Update rider location |
| GET | `/api/riders/{id}/status` | Rider online status |
| GET | `/api/riders/nearest` | Find nearest rider |
| POST | `/api/payments/webhook` | Payment webhook |
| POST | `/api/support/ask` | Customer support |

## Database

PostgreSQL is used to store application data, including users, orders, riders, rider locations, assignments, offers, and payments.

## Running the Application

1. Clone the repository.
2. Configure PostgreSQL database credentials.
3. Create the database named `tomato_live`.
4. Configure application properties.
5. Run the application using IntelliJ IDEA or Maven.

The application runs on:

`http://localhost:8080`

## Testing

APIs are tested using Postman.

## Future Improvements

- Redis GEO for efficient rider location search.
- Automatic rider location updates every 5 seconds.
- Improved concurrency-safe rider assignment.
- AI-powered customer support integration.
- Cloud deployment and monitoring.

## Author

Pujitha