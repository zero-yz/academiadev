package application.repositories;

import domain.entities.Enrollment;
import domain.entities.Student;

import java.util.Collection;

public interface EnrollmentRepository {
    void save(Enrollment enrollment);
    void delete(Enrollment enrollment);
    Collection<Enrollment> findAll();
    Collection<Enrollment> findByStudent(Student student);
    long countActiveByStudent(Student student);
}
