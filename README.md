# Student Management API

A small Spring Boot project to practise REST controllers and services. It manages students using Java 21, Spring Web, Spring Data JPA, and an H2 database.

## What it does

- Add a student with a name, email, and course.
- Get all students or one student by ID.
- Update or delete a student.
- Check required fields and email format.
- Return 404 for a missing student and 409 for a duplicate email.

## Project structure

The main code is in `src/main/java/in/nikhilv/demo/student/`:

| File | Purpose |
| --- | --- |
| `Student.java` | Student fields, validation, getters, and setters |
| `StudentController.java` | Receives HTTP requests |
| `StudentService.java` | Contains the logic for adding, updating, and deleting |
| `StudentRepository.java` | Saves and reads students using JPA |
| `StudentExceptionHandler.java` | Returns validation and duplicate-email errors |

The request flow is `Controller -> Service -> Repository -> Database`.

To keep this version small, the controller uses the `Student` class for both request and response data. There are no separate DTOs or custom exception classes.

## Run it

Install JDK 21, then open a terminal in this folder:

```sh
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. The first run needs internet access to download dependencies.

Open `http://localhost:8080/api/students` to see the student list. It starts empty. The original `/` endpoint still returns `Hello`.

## Endpoints

| Method | URL | Action | Success status |
| --- | --- | --- | --- |
| POST | `/api/students` | Add a student | 201 |
| GET | `/api/students` | Get all students | 200 |
| GET | `/api/students/{id}` | Get one student | 200 |
| PUT | `/api/students/{id}` | Update a student | 200 |
| DELETE | `/api/students/{id}` | Delete a student | 204 |

Example POST or PUT body:

```json
{
  "name": "Nikhil Verma",
  "email": "nikhil@example.com",
  "course": "Java"
}
```

Use Postman or [requests.http](requests.http) to try the endpoints. The database generates the ID; use the ID returned by POST for later requests. PUT requires all three editable fields.

All three fields are required. Names and courses can be up to 100 characters; emails can be up to 254. A validation error returns status 400 and a body such as `{"email":"Enter a valid email"}`.

Emails are stored as entered, and the duplicate check matches the stored value exactly. The local database is saved under `data/`, so students remain after restarting. Database files are excluded from Git.

## Test and build

```sh
./mvnw verify
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Tests use a separate in-memory database. GitHub Actions runs the same build when the repository is pushed.

This is a local learning project without login or authentication. Read [LEARNING.md](LEARNING.md), then try adding one small feature yourself.
