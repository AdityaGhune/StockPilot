# StockPilot – Smart Inventory & Order Management System

A full-stack inventory and order management application built with Java, Spring Boot, React and MySQL. StockPilot helps businesses manage products, suppliers, customers, purchase orders, sales orders and inventory movements through a centralized system.

## Overview

StockPilot provides a structured approach to inventory management by connecting purchasing, sales and stock tracking operations.

The system automatically updates inventory when purchase orders are received or sales orders are completed. It also maintains a stock movement history for tracking inventory changes.

## Key Features

### Authentication & Authorization
- User registration and login.
- JWT-based authentication.
- Role-based access control with ADMIN and STAFF roles.
- Protected API endpoints.

### Product & Category Management
- Create, update and view products.
- Product SKU management.
- Category-based product organization.
- Product search, filtering and pagination.
- Product deactivation.

### Supplier & Customer Management
- Supplier and customer CRUD operations.
- Active/inactive status management.
- Validation before creating orders.

### Purchase Order Management
- Create purchase orders with multiple products.
- Calculate order totals on the backend.
- Receive purchase orders to increase inventory.
- Cancel eligible purchase orders.

### Sales Order Management
- Create sales orders for customers.
- Calculate sales totals using product prices.
- Complete sales orders to deduct inventory.
- Validate available stock before completing an order.
- Cancel eligible sales orders.

### Inventory Management
- Real-time stock quantity updates through business transactions.
- Low-stock product identification.
- Inventory movement history.
- Tracking of stock-in and stock-out operations.

### Dashboard
- Centralized inventory and business overview.
- Key inventory and order information.

### API Documentation
- OpenAPI/Swagger integration.
- Interactive API documentation.
- JWT authorization support through Swagger UI.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, Tailwind CSS |
| Backend | Java 21, Spring Boot |
| Security | Spring Security, JWT |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| API Documentation | Springdoc OpenAPI, Swagger UI |
| Testing | JUnit 5, Mockito |
| API Testing | Postman |
| Containerization | Docker, Docker Compose |
| Web Server | Nginx |
| Build Tool | Maven |
| Version Control | Git, GitHub |

## System Architecture

```text
                 Client Browser
                       |
                       v
              React Frontend
                 (Nginx)
                       |
                       v
              Spring Boot API
                       |
              Spring Security
                 + JWT
                       |
                       v
               Service Layer
                       |
                       v
             Spring Data JPA
                       |
                       v
                  MySQL
```

## Screenshots

### Dashboard
![Dashboard](docs/screenshots/Dashboard.png)

### Inventory
![Inventory](docs/screenshots/Inventory.png)

### Login
![Login](docs/screenshots/Login.png)

The application uses a layered backend architecture:

- **Controller Layer:** Handles HTTP requests and responses.
- **Service Layer:** Implements business logic and transaction management.
- **Repository Layer:** Handles database operations using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **DTO Layer:** Controls data exchanged through API requests and responses.

## Database Entities

Major entities include:

- AppUser
- Role
- Category
- Product
- Supplier
- Customer
- PurchaseOrder
- PurchaseOrderItem
- SalesOrder
- SalesOrderItem
- StockMovement

## Running the Application with Docker

### Prerequisites

- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/AdityaGhune/StockPilot.git
cd StockPilot
```

### 2. Configure environment variables

Create a `.env` file in the project root.

Use the following structure:

```env
DB_USERNAME=stockpilot_user
DB_PASSWORD=your_database_password
MYSQL_ROOT_PASSWORD=your_root_password

JWT_SECRET=your_base64_encoded_jwt_secret

ADMIN_NAME=Admin
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=your_admin_password
```

Use your own secure values. Never commit `.env` to GitHub.

### 3. Start the application

```bash
docker compose up --build -d
```

### 4. Access the application

| Component | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |

### 5. Stop the application

```bash
docker compose down
```

The MySQL database uses a Docker volume to persist data when containers are stopped and restarted.

## API Documentation

StockPilot provides interactive API documentation through Swagger UI.

After starting the backend, visit:

`http://localhost:8080/swagger-ui/index.html`

Use the Authorize option to provide a valid JWT token when accessing protected endpoints.

## Engineering Practices

- Layered backend architecture.
- DTO-based request and response handling.
- Input validation.
- Centralized exception handling.
- JWT authentication and role-based authorization.
- Transaction management for inventory operations.
- Database persistence using Spring Data JPA.
- Docker multi-stage builds.
- Environment-based configuration.

## Future Improvements

- Automated integration testing.
- Advanced inventory analytics and reporting.
- Production deployment and monitoring.
- More comprehensive audit and operational reporting.

## Author

**Aditya Ghune**

- GitHub: https://github.com/AdityaGhune
- LinkedIn: https://www.linkedin.com/in/aditya-ghune

---

*StockPilot is a portfolio project developed to demonstrate full-stack application development, backend engineering, authentication, database management and containerization.*