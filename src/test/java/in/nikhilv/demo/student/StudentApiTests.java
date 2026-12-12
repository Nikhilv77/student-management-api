package in.nikhilv.demo.student;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
class StudentApiTests {
    @Autowired private MockMvc mvc;
    @Autowired private StudentRepository repository;

    private static final String STUDENT = """
            {"name":"Nikhil Verma","email":"nikhil@example.com","course":"Java"}
            """;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void createsStudentWithLocationAndPersistsIt() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(STUDENT))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Nikhil Verma"));
        Student saved = repository.findAll().getFirst();
        assertThat(saved.getEmail()).isEqualTo("nikhil@example.com");
        mvc.perform(get("/api/students/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("Java"));
    }

    @Test
    void listsStudentsAndReturnsEmptyListInitially() throws Exception {
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        repository.save(new Student("Asha", "asha@example.com", "Spring Boot"));
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updatesAllFieldsAndAllowsKeepingSameEmail() throws Exception {
        Student saved = repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        mvc.perform(put("/api/students/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Nikhil Verma","email":"nikhil@example.com","course":"Spring Boot"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nikhil Verma"))
                .andExpect(jsonPath("$.course").value("Spring Boot"));
        assertThat(repository.findById(saved.getId()).orElseThrow().getCourse()).isEqualTo("Spring Boot");
    }

    @Test
    void deletesStudentAndReturns404Afterwards() throws Exception {
        Student saved = repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        mvc.perform(delete("/api/students/{id}", saved.getId())).andExpect(status().isNoContent());
        assertThat(repository.existsById(saved.getId())).isFalse();
        mvc.perform(get("/api/students/{id}", saved.getId())).andExpect(status().isNotFound());
    }

    @Test
    void missingStudentsReturn404ForGetUpdateAndDelete() throws Exception {
        mvc.perform(get("/api/students/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with ID 99999 was not found"))
                .andExpect(jsonPath("$.path").value("/api/students/99999"));
        mvc.perform(put("/api/students/99999").contentType(MediaType.APPLICATION_JSON).content(STUDENT))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/students/99999")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankFieldsAndInvalidEmailWithoutSaving() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"   ","email":"invalid","course":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.course").exists());
        assertThat(repository.count()).isZero();
    }

    @Test
    void rejectsMissingFieldsAndOverlongValues() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.email").exists());
        String overlong = "{\"name\":\"" + "a".repeat(101)
                + "\",\"email\":\"a@example.com\",\"course\":\"Java\"}";
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(overlong))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void normalizesWhitespaceAndEmailCaseAndRejectsDuplicates() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":" Nikhil ","email":" NIKHIL@EXAMPLE.COM ","course":" Java "}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nikhil"))
                .andExpect(jsonPath("$.email").value("nikhil@example.com"))
                .andExpect(jsonPath("$.course").value("Java"));
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(STUDENT))
                .andExpect(status().isConflict());
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void rejectsUpdatingToAnotherStudentsEmailAndPreservesOriginalData() throws Exception {
        repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        Student second = repository.save(new Student("Asha", "asha@example.com", "Spring Boot"));
        mvc.perform(put("/api/students/{id}", second.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(STUDENT))
                .andExpect(status().isConflict());
        assertThat(repository.findById(second.getId()).orElseThrow().getEmail()).isEqualTo("asha@example.com");
    }

    @Test
    void rejectsInvalidUpdatesWithoutChangingStoredData() throws Exception {
        Student saved = repository.save(new Student("Nikhil", "nikhil@example.com", "Java"));
        mvc.perform(put("/api/students/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertThat(repository.findById(saved.getId()).orElseThrow().getName()).isEqualTo("Nikhil");
    }

    @Test
    void rejectsMalformedJsonAndNonNumericIds() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Student ID must be a whole number"));
    }
}
