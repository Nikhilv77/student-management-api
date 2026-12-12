package in.nikhilv.demo.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request data is separate from the entity: clients cannot choose a database ID.
public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 254, message = "Email must be at most 254 characters")
        String email,
        @NotBlank(message = "Course is required")
        @Size(max = 100, message = "Course must be at most 100 characters")
        String course
) {
    public StudentRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip();
        course = course == null ? null : course.strip();
    }
}
