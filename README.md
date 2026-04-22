# 📚 BookStore Service Solution

A professional e-commerce web application built with **Spring Boot 3**. This project implements a complete bookstore ecosystem with distinct user roles, secure data management, and a focus on clean code and maintainability.

---

## 🏗 Architectural Overview
The application follows the **Layered Architecture** pattern to ensure a clean separation of concerns:
* **Controller Layer:** Manages REST/Web endpoints and handles request mapping.
* **Service Layer:** Contains core business logic and manages transactions.
* **Repository Layer:** Leverages **Spring Data JPA** for data persistence.
* **DTO Pattern:** Employs Data Transfer Objects to decouple the database schema from the UI layer.

## 🔒 Security Implementation (Spring Security)
* **RBAC (Role-Based Access Control):** Granular access management for `CLIENT` and `EMPLOYEE` roles.
* **Method-Level Security:** Integrated `@EnableMethodSecurity` to protect sensitive service methods using `@PreAuthorize`.
* **Custom Access Handling:** Implemented a `CustomAccessDeniedHandler` to bridge the gap between Security Filter Chains and the `@ControllerAdvice` global error handler.

## 🛠 Key Engineering Solutions

### 1. Advanced Pagination & Sorting System
A dynamic data fetching system implemented using Spring Data's `Pageable`:
* **Stateful Sorting:** Ensures sorting parameters persist across page transitions.
* **Technical Challenge Resolved:** Addressed `PropertyReferenceException` by implementing precise mapping between Frontend sort strings and Backend Entity field names.

### 2. Global Exception Handling & i18n
A centralized error management system built with `@ControllerAdvice`:
* **Unified Error Interface:** Automatically intercepts `NotFoundException`, `AccessDeniedException`, and validation errors.
* **Internationalization (i18n):** All error messages are localized using `MessageSource` from `messages.properties` based on the user's locale.

### 3. Aspect-Oriented Programming (AOP)
Implemented a custom `ControllerLoggingAspect` to enhance system observability:
* **Request Logging:** Automatically logs method signatures and input arguments.
* **Performance Monitoring:** Tracks and logs execution time for critical operations.
* **Security Auditing:** Captures the identity of the authenticated user performing specific actions.

## 🧩 Core Functional Modules
* **Inventory Management:** Full CRUD capabilities for books, including stock tracking and filtering.
* **Order Workflow:** Logic for cart management, balance verification, and order status updates.
* **User Lifecycle:** Secure registration with password encryption and personalized profiles.

## 💻 Tech Stack
* **Language:** Java 17
* **Framework:** Spring Boot 3.2.1
* **Database:** H2 (In-memory) / Hibernate
* **Frontend:** Thymeleaf, Bootstrap 5
* **Build Tool:** Maven
* **Other:** Lombok, Spring AOP

---
*Developed by Сергій — Aspiring Java Developer*
