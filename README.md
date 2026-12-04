# Student Mark Management System

## Overview

A production-quality **Student Mark Management System** built with Spring Boot 3.5.x REST API and a Bootstrap 5 / Vanilla JavaScript frontend. Provides full CRUD operations for student marks and three report endpoints: threshold filtering, subject filtering, and top-N scorers ranking.

## Key Features

- Add student marks
- View all student records
- Update student marks
- Delete student records
- Search student records by ID
- Generate reports based on minimum marks
- Filter reports by subject
- Display top-performing students
- Input validation and error handling

## Architecture

```mermaid
flowchart LR
    Browser["Browser<br/>index.html + app.js"] -->|"fetch() JSON"| MC["MarkController<br/>@RestController"]
    MC -->|"DTO ↔ Entity"| MS["MarkService<br/>@Service"]
    MS --> MR["MarkRepository<br/>JpaRepository"]
    MR -->|"JPA / Hibernate"| DB["MySQL<br/>StudentMarks table"]
```

## Tech Stack

| Component | Version |
|-----------|---------|
| Java | 17 (Temurin) |
| Spring Boot | 3.5.16 |
| Spring Data JPA | (managed by Boot) |
| MySQL | 8.x |
| H2 (dev/test) | (managed by Boot) |
| Springdoc OpenAPI | 2.8.17 |
| Bootstrap | 5.3.x (CDN) |
| Maven Wrapper | included |

## Prerequisites

- **JDK 17** or later
- **Git**
- **MySQL 8** running locally, **or** Docker Desktop, **or** use the H2 profile (no DB install needed)

## Quick Start

### Option A: MySQL Local

1. Create the database (MySQL must be running on port 3306):
   ```bash
   mysql -u root -p < database/schema.sql
   ```

2. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows: `mvnw.cmd spring-boot:run`

3. Open http://localhost:8080

### Option B: Docker Compose

```bash
docker compose up --build
```

The app starts at http://localhost:8080 with MySQL in a container.

### Option C: H2 In-Memory (no database install)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

On Windows: `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2`

> **Note:** Data is lost when the app stops. The H2 console is available at `/h2-console` (JDBC URL: `jdbc:h2:mem:student_marks_db`).

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `PORT` | `8080` | Server port |
| `DB_URL` | `jdbc:mysql://localhost:3306/student_marks_db?...` | JDBC connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | `root` | Database password |
| `DDL_AUTO` | `update` | Hibernate DDL strategy |
| `SHOW_SQL` | `false` | Log SQL queries |
| `APP_SEED_ENABLED` | `true` | Insert sample data on startup if table is empty |

## API Endpoints

| Operation | Method | Path | Status |
|-----------|--------|------|--------|
| Add Mark | POST | `/api/v1/marks` | 201 |
| List All | GET | `/api/v1/marks` | 200 |
| Get By ID | GET | `/api/v1/marks/{studentId}` | 200 / 404 |
| Update | PUT | `/api/v1/marks/{studentId}` | 200 / 400 / 404 |
| Delete | DELETE | `/api/v1/marks/{studentId}` | 204 / 404 |
| Report: Threshold | GET | `/api/v1/marks/reports/threshold?minMarks=` | 200 / 400 |
| Report: Subject | GET | `/api/v1/marks/reports/subject?subject=` | 200 / 400 |
| Report: Top Scorers | GET | `/api/v1/marks/reports/top?limit=` | 200 / 400 |

**Swagger UI:** http://localhost:8080/swagger-ui.html

## Project Structure

```
student-mark-management/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/
├── Dockerfile, .dockerignore, docker-compose.yml
├── .gitignore, .gitattributes, .env.example
├── README.md
├── database/
│   ├── schema.sql
│   └── sample-data.sql
├── docs/
│   ├── API.md
│   ├── SPEC_COMPLIANCE.md
│   ├── DEPLOYMENT.md
│   ├── PUSH_TO_GITHUB.md
│   ├── api-test-output.txt
│   └── screenshots/
└── src/
    ├── main/java/com/college/studentmark/
    │   ├── StudentMarkApplication.java
    │   ├── entity/StudentMark.java
    │   ├── dto/StudentMarkDTO.java, ErrorResponse.java
    │   ├── repository/MarkRepository.java
    │   ├── service/MarkService.java
    │   ├── service/impl/MarkServiceImpl.java
    │   ├── controller/MarkController.java
    │   ├── exception/ResourceNotFoundException.java,
    │   │            BadRequestException.java,
    │   │            GlobalExceptionHandler.java
    │   └── config/DataSeeder.java, OpenApiConfig.java
    ├── main/resources/
    │   ├── application.properties
    │   ├── application-h2.properties
    │   └── static/
    │       ├── index.html
    │       ├── css/style.css
    │       └── js/app.js
    └── test/
        ├── java/com/college/studentmark/
        │   ├── repository/MarkRepositoryTest.java
        │   ├── service/MarkServiceImplTest.java
        │   └── controller/MarkControllerTest.java
        └── resources/application-test.properties
```

## Running Tests

```bash
./mvnw test
```

Tests use an H2 in-memory database automatically (via `application-test.properties`).

## Assumptions

1. **Pass/Distinction badge thresholds (frontend only):**
   - Distinction: marks ≥ 75 (green badge)
   - Pass: marks 40–74 (blue badge)
   - Fail: marks < 40 (red badge)
2. **Top Scorers default limit:** 5 when `limit` query parameter is not provided.
3. **Client-side pagination page sizes:** 5, 10, 25 entries per page.
4. **Sample data:** ~15 rows across Mathematics, Physics, Chemistry, English, and Computer Science, with exam dates in 2026.
5. **No authentication** is implemented (not in the specs).
6. **No unique constraint** on student name + subject (not in the specs).

## Screenshot Gallery

| # | Description | File |
|---|-------------|------|
| 01 | Initial table with 15 seed records & summary cards | [01-initial-table.png](docs/screenshots/01-initial-table.png) |
| 02 | Add Student Mark modal | [02-add-modal.png](docs/screenshots/02-add-modal.png) |
| 03 | Client-side validation errors | [03-validation-errors.png](docs/screenshots/03-validation-errors.png) |
| 04 | Table after adding a new record | [04-after-add.png](docs/screenshots/04-after-add.png) |
| 05 | Edit modal prefilled via `GET /{studentId}` | [05-edit-modal.png](docs/screenshots/05-edit-modal.png) |
| 06 | Delete confirmation modal | [06-delete-confirmation.png](docs/screenshots/06-delete-confirmation.png) |
| 07 | Minimum Marks report (`>= 75`) | [07-report-threshold.png](docs/screenshots/07-report-threshold.png) |
| 08 | Subject report (case-insensitive `physics`) | [08-report-subject.png](docs/screenshots/08-report-subject.png) |
| 09 | Top Scorers report (`limit=5`) with Rank column | [09-report-top-scorers.png](docs/screenshots/09-report-top-scorers.png) |
| 10 | Responsive mobile-width view (`390x844`) | [10-mobile-view.png](docs/screenshots/10-mobile-view.png) |
| 11 | Swagger UI (`/swagger-ui.html`) | [11-swagger-ui.png](docs/screenshots/11-swagger-ui.png) |
| 12 | Database rows (`SELECT * FROM StudentMarks;` in H2 console) | [12-h2-console-rows.png](docs/screenshots/12-h2-console-rows.png) |
| 13 | Manual screenshot instructions (`./mvnw test` & MySQL CLI) | [MISSING.md](docs/screenshots/MISSING.md) |




## Screenshots

### 1. Home Page
![Home Page](docs/screenshots/01-initial-table.png)

### 2. Add Student
![Add Student](docs/screenshots/02-add-modal.png)

### 3. Student Records
![Student Records](docs/screenshots/04-after-add.png)

### 4. Edit Student Details
![Edit Student](docs/screenshots/05-edit-modal.png)

### 5. Input Validation
![Validation](docs/screenshots/03-validation-errors.png)

### 6. Delete Student
![Delete Confirmation](docs/screenshots/06-delete-confirmation.png)

### 7. Subject-wise Report
![Subject Report](docs/screenshots/08-report-subject.png)

### 8. Top Scorers Report
![Top Scorers](docs/screenshots/09-report-top-scorers.png)

## License

This project is for educational / lab evaluation purposes.

## Final deployed link 
https://student-mark-management-spring-boot.onrender.com

## Author

- Name: Nidhishree Manjunath Naik
- USN: 4AL24CS136
