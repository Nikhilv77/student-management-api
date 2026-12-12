# Learn this project

This project was built with AI assistance. Run it, read each layer, and make a small change before presenting the details to someone else.

## Follow one request

Start with `POST /api/students` in `requests.http`.

1. Spring routes the request to `StudentController.create()` because of `@PostMapping`.
2. `@RequestBody` turns JSON into a `StudentRequest`. `@Valid` checks the constraints on its fields.
3. The controller calls `StudentService.create()`.
4. The service normalizes the email and checks whether it already exists.
5. `StudentRepository.saveAndFlush()` inserts the student into H2. JPA generates the ID.
6. The service maps the entity to `StudentResponse`; the controller returns JSON with status 201.

If validation fails, the controller's method does not run. `GlobalExceptionHandler` creates the 400 response. If the email is already taken, the service throws `DuplicateEmailException`, which the handler maps to 409. A database unique constraint also prevents duplicate emails when requests arrive at the same time.

## Questions you should be able to answer

- **What is a REST controller?** A Spring class that maps HTTP requests to Java methods and returns response data, usually JSON.
- **Why have a service?** It keeps business rules out of HTTP handlers and groups database operations into transactions.
- **What is a repository?** A data access interface. Spring Data JPA supplies standard CRUD implementations and derives queries from method names.
- **What is constructor injection?** Spring supplies required dependencies through the constructor. Here, the controller receives the service, and the service receives the repository.
- **Why use a DTO?** Request and response objects describe the API independently of the database entity. The request has no ID field, so the client cannot choose the generated ID.
- **Why validate twice with an email check and a database constraint?** The service check gives a readable error; the constraint still protects the data if simultaneous requests pass that check.
- **What does `@Transactional` do?** It groups database work into a transaction that commits on success or rolls back on an unchecked exception.
- **PUT vs POST?** POST creates a student in this API. PUT replaces the editable fields of an existing student at a known ID.
- **Which status codes are used?** 200 for reads and updates, 201 for creation, 204 for deletion, 400 for invalid input, 404 for a missing student, and 409 for a duplicate email.

## Small changes to make yourself

1. Change the root greeting in `HelloWorld.java` and restart the app.
2. Use `requests.http` to create two students and inspect the generated IDs.
3. Read `StudentApiTests` and run a single test using `./mvnw -Dtest=StudentApiTests#createsStudentWithLocationAndPersistsIt test`.
4. Add a new `phone` field: update the entity, request DTO, response DTO, validation, service mapping, requests, and tests.
5. Later, add pagination or a course filter.

## A truthful introduction

"This is a Spring Boot Student Management API built with AI assistance. It has controller, service, and repository layers, validation, database storage, and integration tests. I am learning it by tracing requests through each layer and adding small features."
