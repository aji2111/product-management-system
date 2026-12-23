# Product Management System

A full-stack web application designed to simplify and manage product information through a centralized, secure, and user-friendly platform.

## Project Overview

Product Management System is a web-based application developed to provide an efficient way to manage product information in a structured environment.

The application allows authorized users to manage product data, while other registered users can browse and search available products. It provides essential product management capabilities, including creating, viewing, updating, deleting, searching, filtering, sorting, and pagination.

The system is built using Java 21 and Spring Boot 3 for the backend, React and Vite for the frontend, and PostgreSQL as the primary database.

Security is implemented using Spring Security and JWT-based authentication, with role-based authorization to ensure that users can only access operations permitted by their assigned roles.

This project emphasizes clean code, maintainable architecture, secure API development, input validation, centralized exception handling, structured logging, and automated testing.

## Project Objectives

The main objectives of this project are:

- Build a secure RESTful API for product management.
- Implement authentication and role-based authorization.
- Provide complete product lifecycle management through CRUD operations.
- Enable efficient product discovery using keyword search and price range filtering.
- Apply clean architecture and separation of concerns.
- Ensure data consistency and input validation.
- Implement centralized error handling and application logging.
- Provide automated tests to improve application reliability.
- Simplify deployment and local execution through Docker Compose.

## Main Modules

### 1. Authentication and User Management

Handles user registration and authentication.

Features:
- User registration.
- User login.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control.
- Protected REST API endpoints.

### 2. Product Management

Provides functionality to manage product information.

Features:
- Create new products.
- Retrieve product details.
- Display all available products.
- Update existing products.
- Delete products.
- Automatically manage creation and update timestamps.

### 3. Product Search and Discovery

Helps users find products efficiently.

Features:
- Search products by name.
- Filter products by minimum and maximum price.
- Combine search and filtering criteria.
- Sort products by supported attributes.
- Paginate product results.

### 4. Security and Access Control

Protects application resources and business operations.

Features:
- Spring Security integration.
- JWT token validation.
- Password encryption using BCrypt.
- ADMIN and USER roles.
- Endpoint-level authorization.

### 5. Application Reliability

Ensures consistent application behavior and easier troubleshooting.

Features:
- Jakarta Bean Validation.
- Global exception handling.
- Custom business exceptions.
- Consistent API response structures.
- Log4j2 application logging.
- Unit testing with JUnit 5 and Mockito.

## User Roles and Permissions

| Functionality | ADMIN | USER |
|---|:---:|:---:|
| Register | Yes | Yes |
| Login | Yes | Yes |
| View products | Yes | Yes |
| Search products | Yes | Yes |
| Filter products | Yes | Yes |
| Create products | Yes | No |
| Update products | Yes | No |
| Delete products | Yes | No |

Newly registered accounts are assigned the USER role by default.

## Application Workflow

1. Users register an account or log in.
2. The backend validates credentials and generates an authentication token.
3. The frontend uses the token to communicate with protected backend endpoints.
4. Spring Security validates authentication and authorization.
5. Authorized users access the product management functionality according to their roles.
6. Product operations are processed through the service and repository layers.
7. PostgreSQL stores the application data.
8. The backend returns standardized API responses to the frontend.

## Architecture and Design Principles

The application follows a layered architecture to separate responsibilities and improve maintainability.

**Backend architecture:**

- Controller Layer: Handles HTTP requests and responses.
- Service Layer: Contains business logic and transaction management.
- Repository Layer: Handles database access.
- Entity Layer: Represents database entities.
- DTO Layer: Defines API request and response structures.
- Security Layer: Handles authentication and authorization.
- Exception Layer: Centralizes application error handling.
- Configuration Layer: Manages application settings and infrastructure configuration.

**Frontend architecture:**

- Pages: Application screens and route-level components.
- Components: Reusable UI elements.
- Services: API communication and Axios configuration.
- Routes: Navigation and route protection.
- Contexts/Hooks: Shared application state and reusable logic.

## Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 3.4.1 |
| Security | Spring Security, JWT |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation |
| Logging | Log4j2 |
| Frontend Framework | React 18 |
| Build Tool | Vite 6 |
| Routing | React Router |
| HTTP Client | Axios |
| UI Framework | Bootstrap 5 |
| Testing | JUnit 5, Mockito |
| Containerization | Docker, Docker Compose |
| Web Server | Nginx |

## Project Scope

This project focuses on core product management functionality and secure REST API development.

The application is designed as a modular monolithic system to maintain simplicity while preserving clear separation of concerns.

## Intended Use

This application can serve as a foundation for a product catalog or administrative product management platform. Its modular structure allows additional capabilities to be introduced in the future without requiring a complete architectural redesign.
