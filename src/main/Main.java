package main;

import application.repositories.*;
import application.usecases.*;
import infrastructure.persistence.*;
import infrastructure.ui.ConsoleController;

public class Main {
    public static void main(String[] args) {
        CourseRepository courseRepository       = new CourseRepositoryEmMemoria();
        UserRepository userRepository           = new UserRepositoryEmMemoria();
        EnrollmentRepository enrollmentRepository = new EnrollmentRepositoryEmMemoria();
        SupportTicketQueue ticketQueue          = new SupportTicketQueueEmMemoria();

        InitialData.popular(courseRepository, userRepository);

        MatricularAlunoUseCase matricularUseCase       = new MatricularAlunoUseCase(enrollmentRepository, courseRepository);
        AtualizarProgressoUseCase atualizarUseCase     = new AtualizarProgressoUseCase(enrollmentRepository);
        CancelarMatriculaUseCase cancelarUseCase        = new CancelarMatriculaUseCase(enrollmentRepository);
        AbrirTicketUseCase abrirTicketUseCase           = new AbrirTicketUseCase(ticketQueue);
        AtenderTicketUseCase atenderTicketUseCase       = new AtenderTicketUseCase(ticketQueue);
        GerarRelatoriosUseCase relatoriosUseCase        = new GerarRelatoriosUseCase(courseRepository, userRepository, enrollmentRepository);

        ConsoleController app = new ConsoleController(
            courseRepository,
            userRepository,
            enrollmentRepository,
            ticketQueue,
            matricularUseCase,
            atualizarUseCase,
            cancelarUseCase,
            abrirTicketUseCase,
            atenderTicketUseCase,
            relatoriosUseCase
        );

        app.iniciar();
    }
}
