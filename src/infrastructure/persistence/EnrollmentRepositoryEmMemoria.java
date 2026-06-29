package infrastructure.persistence;

import application.repositories.EnrollmentRepository;
import domain.entities.Enrollment;
import domain.entities.Student;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class EnrollmentRepositoryEmMemoria implements EnrollmentRepository {
    private final List<Enrollment> store = new CopyOnWriteArrayList<>();

    @Override
    public void save(Enrollment enrollment) {
        store.add(enrollment);
    }

    @Override
    public void delete(Enrollment enrollment) {
        store.remove(enrollment);
    }

    @Override
    public Collection<Enrollment> findAll() {
        return store;
    }

    @Override
    public Collection<Enrollment> findByStudent(Student student) {
        return store.stream()
                .filter(e -> e.getStudent().getEmail().equalsIgnoreCase(student.getEmail()))
                .collect(Collectors.toList());
    }

    @Override
    public long countActiveByStudent(Student student) {
        return findByStudent(student).size();
    }
}
