package javaweb.miniprojectservice.service;

import javaweb.miniprojectservice.model.entity.Student;
import javaweb.miniprojectservice.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void initializeData() {
        repository.deleteAll();
        repository.save(new Student(null, "Nguyen Van A", "a@example.com", 8.5));
        repository.save(new Student(null, "Tran Thi B", "b@example.com", 9.0));
        repository.save(new Student(null, "Pham Van C", "c@example.com", 7.5));
        repository.save(new Student(null, "Hoang Thi D", "d@example.com", 8.0));
        repository.save(new Student(null, "Le Van E", "e@example.com", 8.8));

        System.out.println("✓ Database initialized with 5 students!");
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Optional<Student> findById(Long id) {
        return repository.findById(id);
    }

    public Student create(Student student) {
        student.setId(null);
        return repository.save(student);
    }

    public Optional<Student> update(Long id, Student newStudent) {
        return repository.findById(id).map(existing -> {
            existing.setFullName(newStudent.getFullName());
            existing.setEmail(newStudent.getEmail());
            existing.setGpa(newStudent.getGpa());
            return repository.save(existing);
        });
    }

    public Optional<Student> patch(Long id, Map<String, Object> updates) {
        return repository.findById(id).map(student -> {
            if (updates.containsKey("fullName")) {
                Object v = updates.get("fullName");
                student.setFullName(v == null ? null : v.toString());
            }
            if (updates.containsKey("email")) {
                Object v = updates.get("email");
                student.setEmail(v == null ? null : v.toString());
            }
            if (updates.containsKey("gpa")) {
                Object v = updates.get("gpa");
                if (v instanceof Number) {
                    student.setGpa(((Number) v).doubleValue());
                } else {
                    try {
                        student.setGpa(Double.valueOf(v.toString()));
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid gpa value");
                    }
                }
            }
            return repository.save(student);
        });
    }

    public boolean delete(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
