# Inkspace Server

Welcome to the backend repository of **Inkspace**, the engine driving our full-stack developer blogging ecosystem. Built on **Spring Boot**, this production-ready Java REST API manages everything from secure data persistence to relational mapping, user role authorization, and state distribution.

## 🚀 Key Features
* **Secure Stateless Authentication:** Configured with Spring Security and stateless JSON Web Tokens (JWT) for robust request authorization.
* **RESTful Blog Architecture:** Complete CRUD processing for Users, Articles, and relational Tags, optimizing performance via database indexing.
* **Relational Mapping & Validation:** Utilizing Spring Data JPA (PostgreSQL/MySQL) with strict server-side Jakarta validation (`@Valid`) to preserve data integrity.
* **Data Transfer Objects (DTOs):** Structural separation of database entity models from custom client payloads using clean DTO record mappings.
* **Global Exception Handling:** Unified controller advice system returning standardized, predictable error matrices across the ecosystem.

## 🛠️ Tech Stack
* **Language/Framework:** Java 17+ / Spring Boot 3+
* **Security:** Spring Security, JWT (JJWT or Nimbus-JOSE)
* **Persistence:** Spring Data JPA / Hibernate
* **Database Target:** PostgreSQL / MySQL