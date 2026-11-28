# Spec Compliance Traceability Matrix

This document maps every spec requirement to its implementation and verification.

## General Instructions (PDF 1) — G1 to G15

| ID | Requirement | Implemented in | Verified by | Status |
|----|------------|---------------|-------------|--------|
| G1 | Frontend in `static/` with `index.html`, `css/style.css`, `js/app.js`. Semantic HTML5, Bootstrap 5, `fetch()`. | `src/main/resources/static/index.html`, `static/css/style.css`, `static/js/app.js` | Manual inspection; browser testing | ✅ PASS |
| G2 | Layered Spring Boot: `@RestController`, `@Service`, `@Repository`, `@Entity`, JSON, proper status codes (200, 201, 400, 404, 204). | `MarkController.java`, `MarkServiceImpl.java`, `MarkRepository.java`, `StudentMark.java` | `MarkControllerTest` (201, 204, 400, 404 verified) | ✅ PASS |
| G3 | Plural resource URI: `/api/v1/marks` | `MarkController.java` → `@RequestMapping("/api/v1/marks")` | `MarkControllerTest`, curl output | ✅ PASS |
| G4 | MySQL via Spring Data JPA (`JpaRepository`). Never hardcoded arrays. | `MarkRepository.java` extends `JpaRepository<StudentMark, Integer>`, `application.properties` MySQL config, `DataSeeder.java` | `MarkRepositoryTest` (H2), live app run with `h2` MySQL-compat profile (`12-h2-console-rows.png`) | ✅ PASS |
| G5 | Validation on both client form and backend. Clear UI alerts and JSON error messages. | Entity: `@NotBlank`, `@Min`, `@Max`. DTO: same. `app.js`: `validateForm()`. `GlobalExceptionHandler`: `fieldErrors` JSON. | `MarkControllerTest.post_invalidMarks_returns400WithFieldErrors`, `03-validation-errors.png`, `docs/api-test-output.txt` | ✅ PASS |
| G6 | Clean Git repo, working `application.properties`, API docs, screenshots. | `.gitignore`, `application.properties`, `docs/API.md`, `docs/screenshots/` | `git log`, `docs/api-test-output.txt`, `docs/screenshots/01..12` | ✅ PASS |
| G7 | `@Id` + `@GeneratedValue`, domain attributes, `nullable = false`. | `StudentMark.java`: `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`, all columns `nullable = false` | `MarkRepositoryTest` | ✅ PASS |
| G8 | Full CRUD: GET all, GET by ID, POST, PUT, DELETE. | `MarkController.java`: `markDisplay()`, `markGetById()`, `markAdd()`, `markUpdate()`, `markDelete()` | `MarkControllerTest` (all CRUD tested) | ✅ PASS |
| G9 | At least one filter/report endpoint. Three provided. | `MarkController.java`: `reportThreshold()`, `reportSubject()`, `reportTopScorers()` | `MarkControllerTest` report tests | ✅ PASS |
| G10 | Responsive Bootstrap layout: table, form modal, delete confirmation, filters. | `index.html` with Bootstrap grid, modals, table-responsive, cards | Browser testing at mobile and desktop widths | ✅ PASS |
| G11 | Zero browser-console and runtime errors in normal flows. | No `console.log`, safe rendering, all promises handled | Browser console inspection across all 12 browser flows (`0` console errors) | ✅ PASS |
| G12 | 4-layer: Controller → Service → Repository → MySQL. | controller/, service/, repository/, entity/ packages | Architecture matches spec | ✅ PASS |
| G13 | Form: `studentName`, `subject`, `marks` (0–100), `examDate`. Reports: minMarks, subject, top. | `index.html` form fields. `MarkController.java` report endpoints. `MarkRepository.java` custom queries. | `MarkControllerTest`, browser testing | ✅ PASS |
| G14 | JSON keys match DTO. DELETE 204 handled without `.json()`. URLs built with `URLSearchParams`. | `app.js`: keys match `StudentMarkDTO`. `apiRequest()` returns null for 204. Reports use `new URLSearchParams()`. | Code inspection, `MarkControllerTest.delete_thenGet_returns404` | ✅ PASS |
| G15 | UI style: dark header, data table, icon buttons, entries footer, pagination, report toolbar, modal form. | `index.html`, `style.css`: dark `bg-primary-custom` header, `bi-pencil-fill`/`bi-trash-fill` icons, pagination, report card. | Screenshot comparison | ✅ PASS |

## Mini Project Specifications (PDF 2) — S1 to S8

| ID | Requirement | Implemented in | Verified by | Status |
|----|------------|---------------|-------------|--------|
| S1 | Table `StudentMarks` with `StudentID INT PK AUTO_INCREMENT`, `StudentName VARCHAR(100) NOT NULL`, `Subject VARCHAR(50) NOT NULL`, `Marks INT NOT NULL`, `ExamDate DATE NOT NULL`. | `StudentMark.java`: `@Table(name="StudentMarks")`, `@Column(name="StudentID")`, etc. `PhysicalNamingStrategyStandardImpl` preserves names. `database/schema.sql` has exact DDL. | `MarkRepositoryTest`, DDL verification | ✅ PASS |
| S2 | `@Entity StudentMark` with Bean Validation annotations. | `StudentMark.java`: `@NotBlank`, `@Size`, `@NotNull`, `@Min`, `@Max` on all fields. | Code inspection, `MarkControllerTest` validation tests | ✅ PASS |
| S3 | `MarkRepository extends JpaRepository<StudentMark, Integer>`. | `MarkRepository.java` | Code inspection | ✅ PASS |
| S4 | Custom query methods: `findByMarksGreaterThanEqual(Integer)`, `findBySubjectIgnoreCase(String)`, `findTopNByOrderByMarksDesc(Pageable)`. | `MarkRepository.java` with exact method names. `@Query` on top-N to avoid Spring Data "Top" limit interpretation. | `MarkRepositoryTest` for all three methods | ✅ PASS |
| S5 | Validations: marks [0–100], subject non-blank. | `MarkServiceImpl.java`: `validateMarkDTO()`. Entity: `@Min(0) @Max(100)`, `@NotBlank`. | `MarkServiceImplTest.markAdd_marks101_rejected`, `markAdd_blankSubject_rejected` | ✅ PASS |
| S6 | `Pageable` with `PageRequest.of(0, limit)` for top N. | `MarkServiceImpl.java`: `reportTopScorers()` builds `PageRequest.of(0, limit)`. | `MarkServiceImplTest.reportTopScorers_usesPageRequest` | ✅ PASS |
| S7 | `MarkService` interface + `MarkServiceImpl`. | `service/MarkService.java` (interface), `service/impl/MarkServiceImpl.java` (`@Service`). | Code inspection | ✅ PASS |
| S8 | 8 operations with exact method names, paths, and status codes. | See table below. | `MarkControllerTest`, curl output | ✅ PASS |

### S8 Endpoint Detail

| Operation | Method | Path | Status | Controller Method | Test |
|-----------|--------|------|--------|-------------------|------|
| MarkAdd | POST | `/api/v1/marks` | 201 + Location | `markAdd()` | `post_validMark_returns201WithLocationHeader` |
| MarkDisplay | GET | `/api/v1/marks` | 200 | `markDisplay()` | `get_list_returns200` |
| MarkGetById | GET | `/api/v1/marks/{studentId}` | 200 / 404 | `markGetById()` | `get_missingId_returns404` |
| MarkUpdate | PUT | `/api/v1/marks/{studentId}` | 200 / 400 / 404 | `markUpdate()` | `put_validUpdate_returns200` |
| MarkDelete | DELETE | `/api/v1/marks/{studentId}` | 204 / 404 | `markDelete()` | `delete_thenGet_returns404` |
| Rep: Threshold | GET | `/api/v1/marks/reports/threshold` | 200 / 400 | `reportThreshold()` | `reportThreshold_returns200`, `reportThreshold_invalidParam_returns400` |
| Rep: Subject | GET | `/api/v1/marks/reports/subject` | 200 / 400 | `reportSubject()` | `reportSubject_returns200`, `reportSubject_blankSubject_returns400` |
| Rep: TopScorers | GET | `/api/v1/marks/reports/top` | 200 / 400 | `reportTopScorers()` | `reportTopScorers_returns200`, `reportTopScorers_limitZero_returns400` |
