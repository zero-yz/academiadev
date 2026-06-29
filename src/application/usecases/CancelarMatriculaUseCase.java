package application.usecases;

import application.repositories.EnrollmentRepository;
import domain.entities.Enrollment;
import domain.entities.Student;
import domain.exceptions.BusinessException;

public class CancelarMatriculaUseCase {
    private final EnrollmentRepository enrollmentRepository;

    public CancelarMatriculaUseCase(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public void executar(Student student, String courseTitle) {
        Enrollment enrollment = enrollmentRepository.findByStudent(student).stream()
                .filter(e -> e.getCourse().getTitle().equalsIgnoreCase(courseTitle))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Nenhuma matricula encontrada para o curso: " + courseTitle));

        enrollmentRepository.delete(enrollment);
    }
}
