# Deployment Guide — Student Mark Management System

This guide explains three ways to deploy the **Student Mark Management System** using the exact same build artifact (`student-mark-management-0.0.1-SNAPSHOT.jar` / `Dockerfile`).

Because `application.properties` uses environment-variable placeholders without hardcoding a Hibernate dialect or driver class, the same JAR works against **MySQL 8** or **PostgreSQL** simply by changing `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

---

## Health Check Endpoint

Spring Boot Actuator exposes a lightweight health endpoint (no sensitive internals):

- **Path:** `/actuator/health`
- **Expected Response (`200 OK`):** `{"status":"UP"}`

The application binds to the port specified by the `PORT` environment variable (default `8080`).

---

## Option 1: Docker Compose (Local App + MySQL 8)

Run both the Spring Boot app and a MySQL 8 database together:

```bash
docker compose up --build -d
```

- Application URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health check: `http://localhost:8080/actuator/health`
- MySQL data persists in the `mysql-data` Docker volume.

To stop and remove containers (keeping data):
```bash
docker compose down
```

---

## Option 2: Docker-Capable PaaS (Railway, Render, Fly.io, etc.)

Any PaaS that supports building from a `Dockerfile` can run this project directly.

### Required Environment Variables

| Variable | Description | Example |
|---|---|---|
| `PORT` | HTTP port assigned by the platform (often injected automatically) | `8080` |
| `DB_URL` | Full JDBC connection URL | See formats below |
| `DB_USERNAME` | Database user | `admin` |
| `DB_PASSWORD` | Database password | `secret` |
| `DDL_AUTO` | Hibernate schema management (`update` or `validate`) | `update` |
| `APP_SEED_ENABLED` | Seed initial sample rows if the table is empty | `true` (or `false`) |

### Converting Managed Database URLs to JDBC

Most cloud PaaS providers give you a standard connection URI such as `mysql://user:pass@host:port/dbname` or `postgres://user:pass@host:port/dbname`. Spring Boot requires a **JDBC URL** and separate username/password variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

#### For MySQL:
Convert:
```text
mysql://USER:PASSWORD@HOST:PORT/DBNAME
```
Into:
- `DB_URL=jdbc:mysql://HOST:PORT/DBNAME?createDatabaseIfNotExist=true&useSSL=true&serverTimezone=UTC`
- `DB_USERNAME=USER`
- `DB_PASSWORD=PASSWORD`

*(If the managed MySQL server does not allow `createDatabaseIfNotExist=true` or uses self-signed certificates, adjust the query parameters per your database provider's documentation.)*

#### For PostgreSQL:
The PostgreSQL JDBC driver (`org.postgresql:postgresql`) is already included in `pom.xml`, and Hibernate auto-detects the dialect from the JDBC URL.

Convert:
```text
postgres://USER:PASSWORD@HOST:PORT/DBNAME
```
Into:
- `DB_URL=jdbc:postgresql://HOST:PORT/DBNAME`
- `DB_USERNAME=USER`
- `DB_PASSWORD=PASSWORD`

---

## Option 3: Plain Executable JAR

1. Build the JAR:
   ```bash
   ./mvnw clean package
   ```
   *(On Windows: `mvnw.cmd clean package`)*

2. Set environment variables and run the JAR:
   ```bash
   export PORT=8080
   export DB_URL="jdbc:mysql://localhost:3306/student_marks_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   export DB_USERNAME=root
   export DB_PASSWORD=your_password
   java -jar target/student-mark-management-0.0.1-SNAPSHOT.jar
   ```

   Or on Windows PowerShell:
   ```powershell
   $env:PORT="8080"
   $env:DB_URL="jdbc:mysql://localhost:3306/student_marks_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_password"
   java -jar target\student-mark-management-0.0.1-SNAPSHOT.jar
   ```

   To run without MySQL using the optional in-memory H2 profile:
   ```bash
   java -jar target/student-mark-management-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
   ```
