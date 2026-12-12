package in.nikhilv.demo.student;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private StudentRepository repository;

    private static final String STUDENT_JSON = """
            {"name":"Nikhil","email":"nikhil@example.com","course":"Java"}
            """;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void canAddAndGetStudent() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Nikhil"));

        Student saved = repository.findAll().getFirst();
        mvc.perform(get("/api/students/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nikhil@example.com"));
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void canUpdateAndDeleteStudent() throws Exception {
        Student saved = repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        mvc.perform(put("/api/students/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(STUDENT_JSON.replace("Java", "Spring Boot")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("Spring Boot"));
        assertThat(repository.findById(saved.getId()).orElseThrow().getCourse()).isEqualTo("Spring Boot");

        mvc.perform(delete("/api/students/{id}", saved.getId())).andExpect(status().isNoContent());
        assertThat(repository.existsById(saved.getId())).isFalse();
    }

    @Test
    void missingStudentReturns404() throws Exception {
        mvc.perform(get("/api/students/99999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/students/99999").contentType(MediaType.APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/students/99999")).andExpect(status().isNotFound());
    }

    @Test
    void invalidStudentReturns400() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"","email":"invalid","course":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.course").exists());
        assertThat(repository.count()).isZero();
    }

    @Test
    void duplicateEmailReturns409WithoutChangingSavedStudent() throws Exception {
        repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        Student second = repository.save(new Student("Asha", "asha@example.com", "Java"));
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/students/{id}", second.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(STUDENT_JSON))
                .andExpect(status().isConflict());
        assertThat(repository.findById(second.getId()).orElseThrow().getEmail()).isEqualTo("asha@example.com");
        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void addingStudentCannotOverwriteExistingStudentBySupplyingId() throws Exception {
        Student saved = repository.save(new Student("Asha", "asha@example.com", "Java"));
        String body = "{\"id\":" + saved.getId() + "," + STUDENT_JSON.substring(1);
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        assertThat(repository.findById(saved.getId()).orElseThrow().getName()).isEqualTo("Asha");
        assertThat(repository.count()).isEqualTo(2);
    }
}
