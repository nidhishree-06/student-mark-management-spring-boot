# Student Mark Management API Documentation

## Base URL

```
http://localhost:8080/api/v1/marks
```

**Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 1. MarkAdd — Create a New Student Mark

**POST** `/api/v1/marks`

### Request Body

```json
{
  "studentName": "Amit Sharma",
  "subject": "Mathematics",
  "marks": 85,
  "examDate": "2026-03-15"
}
```

### Response — 201 Created

**Headers:** `Location: /api/v1/marks/1`

```json
{
  "studentId": 1,
  "studentName": "Amit Sharma",
  "subject": "Mathematics",
  "marks": 85,
  "examDate": "2026-03-15"
}
```

### Error Response — 400 Bad Request

```json
{
  "timestamp": "2026-11-28T23:10:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/marks",
  "fieldErrors": {
    "marks": "Marks must be between 0 and 100"
  }
}
```

### curl

```bash
curl -X POST http://localhost:8080/api/v1/marks \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Amit Sharma","subject":"Mathematics","marks":85,"examDate":"2026-03-15"}'
```

---

## 2. MarkDisplay — List All Student Marks

**GET** `/api/v1/marks`

### Response — 200 OK

```json
[
  {
    "studentId": 1,
    "studentName": "Amit Sharma",
    "subject": "Mathematics",
    "marks": 85,
    "examDate": "2026-03-15"
  }
]
```

### curl

```bash
curl http://localhost:8080/api/v1/marks
```

---

## 3. MarkGetById — Get a Student Mark by ID

**GET** `/api/v1/marks/{studentId}`

### Response — 200 OK

```json
{
  "studentId": 1,
  "studentName": "Amit Sharma",
  "subject": "Mathematics",
  "marks": 85,
  "examDate": "2026-03-15"
}
```

### Error Response — 404 Not Found

```json
{
  "timestamp": "2026-11-28T23:10:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student mark not found with ID: 9999",
  "path": "/api/v1/marks/9999"
}
```

### curl

```bash
curl http://localhost:8080/api/v1/marks/1
```

---

## 4. MarkUpdate — Update a Student Mark

**PUT** `/api/v1/marks/{studentId}`

> The path ID wins. Any ID in the body is ignored.

### Request Body

```json
{
  "studentName": "Amit Sharma Updated",
  "subject": "Physics",
  "marks": 92,
  "examDate": "2026-04-10"
}
```

### Response — 200 OK

```json
{
  "studentId": 1,
  "studentName": "Amit Sharma Updated",
  "subject": "Physics",
  "marks": 92,
  "examDate": "2026-04-10"
}
```

### curl

```bash
curl -X PUT http://localhost:8080/api/v1/marks/1 \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Amit Sharma Updated","subject":"Physics","marks":92,"examDate":"2026-04-10"}'
```

---

## 5. MarkDelete — Delete a Student Mark

**DELETE** `/api/v1/marks/{studentId}`

### Response — 204 No Content

(Empty body)

### Error Response — 404 Not Found

```json
{
  "timestamp": "2026-11-28T23:10:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student mark not found with ID: 9999",
  "path": "/api/v1/marks/9999"
}
```

### curl

```bash
curl -X DELETE http://localhost:8080/api/v1/marks/1 -v
```

---

## 6. Report: Threshold — Marks Above Minimum

**GET** `/api/v1/marks/reports/threshold?minMarks={value}`

### Parameters

| Name | Type | Required | Description |
|------|------|----------|-------------|
| `minMarks` | Integer | Yes | Minimum marks (0–100) |

### Response — 200 OK

```json
[
  {
    "studentId": 1,
    "studentName": "Amit Sharma",
    "subject": "Mathematics",
    "marks": 85,
    "examDate": "2026-03-15"
  }
]
```

### curl

```bash
curl "http://localhost:8080/api/v1/marks/reports/threshold?minMarks=60"
```

---

## 7. Report: Subject — Filter by Subject

**GET** `/api/v1/marks/reports/subject?subject={value}`

### Parameters

| Name | Type | Required | Description |
|------|------|----------|-------------|
| `subject` | String | Yes | Subject name (case-insensitive) |

### Response — 200 OK

```json
[
  {
    "studentId": 1,
    "studentName": "Amit Sharma",
    "subject": "Mathematics",
    "marks": 85,
    "examDate": "2026-03-15"
  }
]
```

### curl

```bash
curl "http://localhost:8080/api/v1/marks/reports/subject?subject=Mathematics"
```

---

## 8. Report: Top Scorers — Top N by Marks

**GET** `/api/v1/marks/reports/top?limit={value}`

### Parameters

| Name | Type | Required | Default | Description |
|------|------|----------|---------|-------------|
| `limit` | Integer | No | 5 | Number of top scorers (1–100) |

### Response — 200 OK

```json
[
  {
    "studentId": 9,
    "studentName": "Arjun Verma",
    "subject": "Computer Science",
    "marks": 95,
    "examDate": "2026-07-12"
  },
  {
    "studentId": 4,
    "studentName": "Sneha Reddy",
    "subject": "Physics",
    "marks": 91,
    "examDate": "2026-04-10"
  }
]
```

### curl

```bash
curl "http://localhost:8080/api/v1/marks/reports/top?limit=5"
```

---

## Error Cases

### Invalid marks (101)

```bash
curl -X POST http://localhost:8080/api/v1/marks \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Test","subject":"Math","marks":101,"examDate":"2026-01-01"}'
```

### Non-numeric ID

```bash
curl http://localhost:8080/api/v1/marks/abc
```

### Missing ID (404)

```bash
curl http://localhost:8080/api/v1/marks/9999
```

### Invalid limit (0)

```bash
curl "http://localhost:8080/api/v1/marks/reports/top?limit=0"
```
