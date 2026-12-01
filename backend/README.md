# HostelHub Backend (Spring Boot + MySQL 8)

Multi-hostel management system REST API built as a modular monolith with Spring Boot 3.4, Spring Security + JWT, Spring Data JPA, Flyway, MySQL 8, and Springdoc OpenAPI.

## Prerequisites

- **Java 17+** (tested with OpenJDK 17)
- **MySQL 8.x** running on `localhost:3306`
- **Maven 3.9+** (or the cached Maven wrapper distribution)

## 1. Initialize MySQL Database

Run the provided SQL script using a privileged MySQL user (e.g., `root`):

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\init-mysql.sql
```

This creates:
- Database: `hostelhub` (`utf8mb4_unicode_ci`)
- Application user: `hostelhub_app` / `hostelhub_dev_pwd` (override in `.env` or environment variables for non-local use)

## 2. Run the Application

Set environment variables (optional; defaults in `src/main/resources/application.yml` match `init-mysql.sql`):

```powershell
mvn spring-boot:run
```

On startup:
- Flyway automatically executes `V1`–`V7` migrations in `src/main/resources/db/migration/`.
- `DefaultAdminBootstrap` creates the initial `superadmin` account (`username: superadmin`, `password: ChangeMe@123`) if no super admin exists yet.

## 3. Explore API Documentation

- Swagger UI: `http://localhost:8020/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8020/v3/api-docs`
- Health Check: `http://localhost:8020/actuator/health`

## 4. Run Tests

```powershell
mvn test
```
