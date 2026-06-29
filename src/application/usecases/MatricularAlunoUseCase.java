package application.usecases;

import application.repositories.CourseRepository;
import application.repositories.EnrollmentRepository;
import domain.entities.Course;
import domain.entities.Enrollment;
import domain.entities.Student;
import domain.enums.CourseStatus;
import domain.exceptions.EnrollmentException;

public class MatricularAlunoUseCase {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public MatricularAlunoUseCase(EnrollmentRepository enrollmentRepository,
                                   CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
    }

    public void executar(Student student, String courseTitle) {
        Course course = courseRepository.findByTitle(courseTitle)
                .orElseThrow(() -> new EnrollmentException("Curso nao encontrado: " + courseTitle));

        if (course.getStatus() == CourseStatus.INACTIVE) {
            throw new EnrollmentException("O curso \"" + courseTitle + "\" esta inativo e nao aceita novas matriculas.");
        }

        boolean jaMatriculado = enrollmentRepository.findByStudent(student).stream()
                .anyMatch(e -> e.getCourse().getTitle().equalsIgnoreCase(courseTitle));

        if (jaMatriculado) {
            throw new EnrollmentException("Voce ja esta matriculado neste curso.");
        }

        long ativas = enrollmentRepository.countActiveByStudent(student);
        student.canEnroll(ativas);

        enrollmentRepository.save(new Enrollment(student, course));
    }
}
