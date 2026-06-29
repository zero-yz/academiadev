package application.usecases;

import application.repositories.CourseRepository;
import application.repositories.EnrollmentRepository;
import application.repositories.UserRepository;
import domain.entities.Course;
import domain.entities.Enrollment;
import domain.entities.Student;
import domain.entities.SubscriptionPlan;
import domain.enums.CourseStatus;
import domain.enums.DifficultyLevel;

import java.util.*;
import java.util.stream.Collectors;

public class GerarRelatoriosUseCase {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public GerarRelatoriosUseCase(CourseRepository courseRepository,
                                   UserRepository userRepository,
                                   EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Course> cursosPorNivel(DifficultyLevel level) {
        return courseRepository.findAll().stream()
                .filter(c -> c.getDifficultyLevel() == level)
                .sorted(Comparator.comparing(Course::getTitle))
                .collect(Collectors.toList());
    }

    public Set<String> instrutoresAtivos() {
        return courseRepository.findAll().stream()
                .filter(c -> c.getStatus() == CourseStatus.ACTIVE)
                .map(Course::getInstructorName)
                .collect(Collectors.toSet());
    }

    public Map<SubscriptionPlan, List<Student>> alunosPorPlano() {
        return userRepository.findAll().stream()
                .filter(u -> !u.isAdmin())
                .map(u -> (Student) u)
                .collect(Collectors.groupingBy(Student::getSubscriptionPlan));
    }

    public double mediaProgressoGeral() {
        return enrollmentRepository.findAll().stream()
                .mapToInt(Enrollment::getProgress)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> alunoComMaisMatriculas() {
        return userRepository.findAll().stream()
                .filter(u -> !u.isAdmin())
                .map(u -> (Student) u)
                .max(Comparator.comparingLong(enrollmentRepository::countActiveByStudent));
    }

    public List<Course> cursosAtivos() {
        return courseRepository.findAll().stream()
                .filter(c -> c.getStatus() == CourseStatus.ACTIVE)
                .sorted(Comparator.comparing(Course::getTitle))
                .collect(Collectors.toList());
    }

    public List<Course> todosCursos() {
        return new ArrayList<>(courseRepository.findAll());
    }

    public List<Student> todosAlunos() {
        return userRepository.findAll().stream()
                .filter(u -> !u.isAdmin())
                .map(u -> (Student) u)
                .collect(Collectors.toList());
    }
}
