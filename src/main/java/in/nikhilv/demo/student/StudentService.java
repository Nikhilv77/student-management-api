package in.nikhilv.demo.student;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<StudentResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(StudentResponse::from).toList();
    }

    public StudentResponse findById(Long id) {
        return StudentResponse.from(requireStudent(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (repository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }
        Student student = new Student(request.name(), email, request.course());
        return StudentResponse.from(repository.saveAndFlush(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = requireStudent(id);
        String email = request.email().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException();
        }
        student.update(request.name(), email, request.course());
        return StudentResponse.from(repository.saveAndFlush(student));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(requireStudent(id));
    }

    private Student requireStudent(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }
}
