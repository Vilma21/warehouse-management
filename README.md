# Warehouse Management System

A Spring Boot 3 REST API project for a Warehouse Management System, intended to manage warehouse inventory, customer orders, deliveries, trucks, and users with role-based access control.

JUnit is included in the project, and test classes are implemented only for selected example modules:

- `InventoryItemServiceImplTest`
- `TruckServiceImplTest`
- `UserServiceImplTest`

The remaining modules and workflows described in this README represent the intended full system design and planned functionality.

## Tech Stack

- Java 21
- Spring Boot 3.5.11
- Spring MVC
- Spring Data JPA / Hibernate
- Spring Security with JWT
- PostgreSQL
- Liquibase
- Maven
- Log4j2
- Swagger / OpenAPI
- Spring Mail
- JUnit

## Architecture

The application follows a layered architecture:

- `controller` - REST endpoints
- `service` - business logic
- `repository` - database access
- `entity` - JPA entities
- `dto` - request and response models
- `mapper` - entity/DTO mapping
- `security` - JWT authentication and authorization
- `config` - configuration classes
- `exception` - global exception handling
- `projection` - optimized query projections
- `enums` - domain enums

## Roles and Permissions

### CLIENT
- Create a new order
- Update an order if status is `CREATED` or `DECLINED`
- Add items to an order
- Remove items from an order
- Modify item quantities
- Submit an order if status is `CREATED` or `DECLINED`
- Cancel an order if status is not `FULFILLED`, `UNDER_DELIVERY`, or `CANCELED`
- View own orders
- Filter own orders by status

### WAREHOUSE_MANAGER
- View all orders
- Filter orders by status
- View detailed order information
- Approve or decline orders awaiting approval
- Provide a decline reason
- Manage inventory items (CRUD)
- Manage trucks (CRUD)
- Schedule deliveries for approved orders
- View available delivery dates for an order based on delivery constraints

### SYSTEM_ADMIN
- Manage users (CRUD)

## Order Lifecycle

An order can have the following statuses:

- `CREATED`
- `AWAITING_APPROVAL`
- `APPROVED`
- `DECLINED`
- `UNDER_DELIVERY`
- `FULFILLED`
- `CANCELED`

## Delivery Rules

- Deliveries are completed within one day
- One or more trucks must be assigned to a delivery
- A truck can only complete one delivery per day
- Trucks have limited container volume
- Inventory items have package volume
- Weekend deliveries are not allowed
- Available scheduling dates are limited by an admin-defined period up to 30 days
- When a delivery is scheduled:
    - the order status becomes `UNDER_DELIVERY`
    - inventory quantities are updated
- A daily cron job updates deliveries to `FULFILLED` when the delivery date is reached

## Authentication

The system uses JWT-based authentication with Spring Security.

Implemented authentication features include:

- Login
- Logout
- Forgot password
- Reset password

Example authentication endpoints:

- `POST /api/auth/login`
- `POST /api/auth/logout`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password`

## Demo Access

A demo admin user is preconfigured for testing.  
You can log in with this account and create other users.

**Username:** vilma  
**Password:** admin123

## API Documentation

Swagger/OpenAPI documentation is available after the application starts.

Default URL:

```text
http://localhost:8080/swagger-ui/index.html
