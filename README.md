# StockFlow – Inventory & Warehouse Management System

A Spring Boot REST API for managing products, monitoring inventory levels, and maintaining accurate stock transaction history.

## Overview

StockFlow is an inventory management backend designed to simplify product management and stock operations.

It allows users to manage products, update stock quantities, track inventory transactions, identify low-stock products, and retrieve product records using pagination and sorting.

## Features

- **Product Management:** Create, retrieve, update, and delete products.
- **Stock Management:** Perform stock-in and stock-out operations.
- **Transaction History:** Maintain a record of stock operations, including previous and updated quantities.
- **Low Stock Detection:** Identify products whose inventory falls below the defined threshold.
- **Pagination:** Retrieve product records page by page.
- **Sorting:** Sort product records using supported fields and directions.
- **Input Validation:** Validate incoming requests and reject invalid product data.
- **Exception Handling:** Return appropriate error responses for invalid requests and missing resources.
- **Transactional Consistency:** Maintain consistency between product stock updates and transaction history.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Relational database |
| Maven | Dependency management |
| Postman | API testing |
| Git & GitHub | Version control |

## Project Architecture

The application follows a layered architecture:

```text
Client (Postman)
      |
      v
Controller Layer
      |
      v
Service Layer
      |
      v
Repository Layer
      |
      v
MySQL Database
```

**Layer responsibilities:**

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business logic and inventory operations.
- **Repository:** Performs database operations using Spring Data JPA.
- **Entity:** Represents database tables.
- **DTO:** Controls request and response data.
- **Exception Handler:** Handles application exceptions centrally.

## Core Modules

### 1. Product Management

- Create products with product details.
- Retrieve individual products and product listings.
- Update existing product information.
- Delete products.
- Validate mandatory fields and invalid values.

### 2. Stock Operations

- Increase stock through stock-in operations.
- Decrease stock through stock-out operations.
- Prevent invalid stock deductions.
- Maintain accurate inventory quantities.

### 3. Stock Transaction History

Each stock operation is recorded with relevant information, including:

- Product reference
- Transaction type
- Previous stock quantity
- Quantity changed
- Updated stock quantity
- Transaction timestamp

This provides traceability for inventory changes.

### 4. Pagination and Sorting

Product listings support pagination and sorting.

Example:

```http
GET /api/products?page=0&size=10
```

Sorting example:

```http
GET /api/products?page=0&size=10&sortBy=price&direction=desc
```

## API Overview

| Module | Operations |
|---|---|
| Products | Create, retrieve, update, delete |
| Stock | Stock-in and stock-out |
| Transactions | Retrieve stock transaction history |
| Inventory | Retrieve low-stock products |
| Product Listing | Pagination and sorting |

Refer to the controller mappings in the source code for the exact endpoint paths and request formats.

## Getting Started

### Prerequisites

Make sure you have installed:

- Java 17 or compatible configured JDK
- Maven
- MySQL
- Git

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Navigate to the Project

```bash
cd inventory-management
```

### 3. Configure the Database

Create a MySQL database:

```sql
CREATE DATABASE stockflow;
```

Update your `application.properties` with your database configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/stockflow
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Use your actual project configuration and do not commit database passwords.

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on the configured server port (Spring Boot default: `8080`).

## Testing

APIs have been tested using Postman, covering:

- Product CRUD operations
- Stock-in and stock-out operations
- Stock transaction history
- Low-stock product retrieval
- Pagination and sorting
- Invalid pagination parameters
- Product-not-found scenarios
- Invalid request body validation
- Stock transaction consistency

## Future Improvements

- Authentication and role-based authorization
- Warehouse and multi-location inventory support
- Automated inventory alerts
- Dashboard and reporting
- Automated integration testing

## Author

**Your Name**

Java Backend Developer | Spring Boot | REST APIs | MySQL

GitHub: YOUR_GITHUB_PROFILE_URL

---

*StockFlow is a backend learning project focused on practical inventory management, REST API development, and database consistency using Spring Boot.*