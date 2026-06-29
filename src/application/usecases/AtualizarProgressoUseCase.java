package application.usecases;

import application.repositories.EnrollmentRepository;
import domain.entities.Enrollment;
import domain.entities.Student;
import domain.exceptions.BusinessException;

public class AtualizarProgressoUseCase {
    private final EnrollmentRepository enrollmentRepository;

    public AtualizarProgressoUseCase(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public void executar(Student student, String courseTitle, int progress) {
        Enrollment enrollment = enrollmentRepository.findByStudent(student).stream()
                .filter(e -> e.getCourse().getTitle().equalsIgnoreCase(courseTitle))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Matricula nao encontrada para o curso: " + courseTitle));

        enrollment.updateProgress(progress);
    }
}
