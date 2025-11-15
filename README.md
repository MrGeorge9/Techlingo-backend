# Techlingo Backend

REST API backend pre Techlingo - viacjazyčný stavebný slovník. Postavené na Spring Boot 3 s JWT autentifikáciou, JPA/Hibernate a PostgreSQL databázou v Dockeri.

## Technológie

- **Java 17**
- **Spring Boot 3.2.0**
  - Spring Web (REST API)
  - Spring Security (JWT autentifikácia)
  - Spring Data JPA (databázová vrstva)
  - Spring Validation
- **Hibernate** (ORM)
- **PostgreSQL 16** (Docker)
- **JWT** (io.jsonwebtoken:jjwt 0.12.3)
- **Lombok** (redukcia boilerplate kódu)
- **Maven** (build tool)
- **Docker & Docker Compose**

## Funkcionality

- ✅ REST API pre termíny (CRUD)
- ✅ REST API pre kategórie (CRUD)
- ✅ JWT autentifikácia s Bearer tokens
- ✅ Role-based access control (USER, ADMIN)
- ✅ Vyhľadávanie termínov s filtrovaním
- ✅ Štatistiky
- ✅ CORS konfigurácia pre frontend
- ✅ Global exception handling
- ✅ SQL seed data pre inicializáciu databázy
- ✅ JPA Auditing
- ✅ PostgreSQL v Dockeri s automatickou inicializáciou