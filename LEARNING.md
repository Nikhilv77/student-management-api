# Understanding the project

Start by running the app and adding one student using `requests.http` or Postman.

## Read the files in this order

1. **Student.java**: four fields (`id`, `name`, `email`, `course`) and ordinary getters and setters. `@Entity` tells JPA to store this class in a database table. `@Id` marks the primary key.
2. **StudentRepository.java**: extends `JpaRepository`, which provides methods such as `findAll()`, `findById()`, `save()`, and `delete()`.
3. **StudentService.java**: uses those repository methods. Updating means finding a student, changing its fields with setters, and saving it.
4. **StudentController.java**: maps GET, POST, PUT, and DELETE requests to service methods.
5. **StudentExceptionHandler.java**: turns validation failures and duplicate-email errors into simple responses.

## Trace a request

For `POST /api/students`:

1. `@PostMapping` selects `addStudent()` in the controller.
2. `@RequestBody` reads the JSON into a `Student` object.
3. `@Valid` checks annotations such as `@NotBlank` and `@Email`.
4. The controller calls `service.addStudent()`.
5. The service creates a student and calls `repository.save()`.
6. H2 stores the student and generates an ID.
7. Spring returns the saved student as JSON with status 201.

## A few things to explain

- A **controller** receives HTTP requests and returns responses.
- A **service** holds the application's logic.
- A **repository** reads and writes the database.
- **Constructor injection** means Spring supplies the service to the controller and the repository to the service through their constructors.
- A missing ID causes `ResponseStatusException` with status 404.
- The unique email column prevents two rows with the same email.
- The no-argument constructor and getters/setters let JPA and JSON handling work with the `Student` object.

## Try these yourself

1. Create a student, change their course, and delete them.
2. Submit an invalid email and inspect the 400 response.
3. Restart the app and check that a saved student remains.
4. Add a `phone` field and update the service and example requests.

The code was created with AI assistance; tracing a request and making a small change will help you explain how it works.
