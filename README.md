# Student Management REST API

A Java 21 and Spring Boot learning project for managing students. It demonstrates how a REST controller calls a service, how the service uses a repository, and how records are stored in a relational database.

## Features

- Create, list, view, update, and delete students.
- Validate required fields, email format, and field lengths.
- Prevent duplicate email addresses, including differences in letter case.
- Return JSON errors for invalid requests, missing students, and conflicting emails.
- Store data in a local H2 database that survives application restarts.
- Exercise the HTTP API and database together with automated integration tests.

## Run locally

Install **JDK 21**. Maven is included through the Maven Wrapper; the first run needs internet access to download dependencies.

On macOS or Linux:

```sh
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080/api/students`. The root `/` retains the starter's `Hello` response. If port 8080 is busy, run `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

## Try the API

Use curl, Postman, or the included [requests.http](requests.http). No account, API key, or external database setup is needed.

Create a student:

```sh
curl -i -X POST http://localhost:8080/api/students \
  -H 'Content-Type: application/json' \
  -d '{"name":"Nikhil Verma","email":"nikhil@example.com","course":"Java"}'
```

The response has status `201 Created`, a `Location` header, and a body like this:

```json
{"id":1,"name":"Nikhil Verma","email":"nikhil@example.com","course":"Java"}
```

Use the returned `id` in later requests; IDs may differ if the database already contains records.

```sh
curl http://localhost:8080/api/students
curl http://localhost:8080/api/students/1

curl -i -X PUT http://localhost:8080/api/students/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Nikhil Verma","email":"nikhil@example.com","course":"Spring Boot"}'

curl -i -X DELETE http://localhost:8080/api/students/1
```

| Method | Endpoint | Purpose | Success |
| --- | --- | --- | --- |
| POST | `/api/students` | Create a student | 201 |
| GET | `/api/students` | List students, ordered by ID | 200 |
| GET | `/api/students/{id}` | Get one student | 200 |
| PUT | `/api/students/{id}` | Replace all editable fields | 200 |
| DELETE | `/api/students/{id}` | Delete a student | 204, no body |

`name`, `email`, and `course` are required. Names and courses have a maximum of 100 characters; emails have a maximum of 254. Leading and trailing whitespace is removed. Emails are stored in lowercase. PUT requires all three fields.

Invalid input returns `400`, an unknown student returns `404`, and a duplicate email returns `409`. For example, sending empty fields returns an error shaped like this (timestamp varies):

```json
{
  "timestamp": "2026-12-13T00:00:00Z",
  "status": 400,
  "message": "Validation failed",
  "path": "/api/students",
  "errors": {
    "name": "Name is required",
    "email": "Email is required",
    "course": "Course is required"
  }
}
```

## How the code works

```text
HTTP request
  -> StudentController   Maps URLs and HTTP methods, validates request data
  -> StudentService      Applies business rules and manages transactions
  -> StudentRepository   Uses Spring Data JPA to read and write records
  -> H2 database         Stores the students table
```

| File | What to learn |
| --- | --- |
| `student/StudentController.java` | `@RestController`, request mappings, HTTP response codes |
| `student/StudentService.java` | `@Service`, constructor injection, business logic, transactions |
| `student/StudentRepository.java` | `JpaRepository` and derived query methods |
| `student/Student.java` | `@Entity`, primary keys, columns, and unique constraints |
| `student/StudentRequest.java` | Request DTOs and Jakarta validation |
| `student/StudentResponse.java` | Response DTOs |
| `error/GlobalExceptionHandler.java` | `@RestControllerAdvice` and shared error handling |

Java source files are under `src/main/java/in/nikhilv/demo/`.

## Build and test

```sh
./mvnw verify
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Tests use an isolated, in-memory H2 database. They cover CRUD, persistence through the repository, missing IDs, validation, malformed requests, email normalization, and duplicate email handling. GitHub Actions runs the build on pushes and pull requests.

## Database and scope

The running app stores records in `data/students.mv.db`, relative to the directory from which it is started. Local database files are excluded from Git. Tests do not modify this file.

This is a local learning API. It binds to the loopback address and has no authentication, pagination, or production database migration setup. Future improvements could include those features and a MySQL or PostgreSQL profile. The schema is currently managed by Hibernate's `ddl-auto=update` setting.

## Five-minute mentor demo

1. Start the application and create a student with POST.
2. List and retrieve the saved student with GET.
3. Change the course with PUT, then retrieve it again.
4. Send an invalid email to show a 400 response; resend an existing email to show 409.
5. Delete the student and show the subsequent 404 response.
6. Run `./mvnw test` and walk through controller -> service -> repository.

See [LEARNING.md](LEARNING.md) for a short reading path and practice tasks.

## Put it on GitHub

Once GitHub CLI is signed in, run these commands from this project folder if a local repository has not already been initialized:

```sh
git init -b main
git add .
git commit -m "Build student management REST API"
```

Then create and push the repository:

```sh
gh auth login
gh repo create student-management-api --public --source=. --remote=origin --push
```

GitHub prints the repository link after creation. Use `--private` instead of `--public` if you prefer a private repository, then grant your mentor access.
