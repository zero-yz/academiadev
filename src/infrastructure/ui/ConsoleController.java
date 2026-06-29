package infrastructure.ui;

import application.repositories.EnrollmentRepository;
import application.repositories.CourseRepository;
import application.repositories.UserRepository;
import application.repositories.SupportTicketQueue;
import application.usecases.*;
import domain.entities.*;
import domain.enums.CourseStatus;
import domain.enums.DifficultyLevel;
import domain.exceptions.BusinessException;
import infrastructure.utils.GenericCsvExporter;

import java.util.*;

public class ConsoleController {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SupportTicketQueue ticketQueue;

    private final MatricularAlunoUseCase matricularUseCase;
    private final AtualizarProgressoUseCase atualizarProgressoUseCase;
    private final CancelarMatriculaUseCase cancelarMatriculaUseCase;
    private final AbrirTicketUseCase abrirTicketUseCase;
    private final AtenderTicketUseCase atenderTicketUseCase;
    private final GerarRelatoriosUseCase relatoriosUseCase;

    private User sessao = null;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleController(CourseRepository courseRepository,
                              UserRepository userRepository,
                              EnrollmentRepository enrollmentRepository,
                              SupportTicketQueue ticketQueue,
                              MatricularAlunoUseCase matricularUseCase,
                              AtualizarProgressoUseCase atualizarProgressoUseCase,
                              CancelarMatriculaUseCase cancelarMatriculaUseCase,
                              AbrirTicketUseCase abrirTicketUseCase,
                              AtenderTicketUseCase atenderTicketUseCase,
                              GerarRelatoriosUseCase relatoriosUseCase) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.ticketQueue = ticketQueue;
        this.matricularUseCase = matricularUseCase;
        this.atualizarProgressoUseCase = atualizarProgressoUseCase;
        this.cancelarMatriculaUseCase = cancelarMatriculaUseCase;
        this.abrirTicketUseCase = abrirTicketUseCase;
        this.atenderTicketUseCase = atenderTicketUseCase;
        this.relatoriosUseCase = relatoriosUseCase;
    }

    public void iniciar() {
        while (true) {
            if (sessao == null) {
                fazerLogin();
            } else if (sessao.isAdmin()) {
                menuAdmin();
            } else {
                menuAluno();
            }
        }
    }

    private void fazerLogin() {
        ConsoleView.menuLogin();
        String email = scanner.nextLine().trim();

        Optional<User> resultado = userRepository.findByEmail(email);
        if (resultado.isPresent()) {
            sessao = resultado.get();
            ConsoleView.ok("Bem-vindo(a), " + sessao.getName() + "!");
        } else {
            ConsoleView.erro("Nenhum usuario encontrado com esse e-mail.");
        }
    }

    private void menuAdmin() {
        ConsoleView.menuAdmin(sessao.getName());
        int opcao = lerOpcao();

        try {
            switch (opcao) {
                case 1 -> alternarStatusCurso();
                case 2 -> alterarPlanoAluno();
                case 3 -> atenderTicket();
                case 4 -> relatorios();
                case 5 -> exportarCSV();
                case 6 -> catalogoCursos();
                case 7 -> abrirTicket();
                case 0 -> {
                    sessao = null;
                    ConsoleView.ok("Sessao encerrada.");
                }
                default -> ConsoleView.erro("Opcao invalida.");
            }
        } catch (BusinessException e) {
            ConsoleView.erro(e.getMessage());
        }
    }

    private void menuAluno() {
        Student aluno = (Student) sessao;
        ConsoleView.menuAluno(aluno.getName(), aluno.getSubscriptionPlan().name());
        int opcao = lerOpcao();

        try {
            switch (opcao) {
                case 1 -> matricular(aluno);
                case 2 -> minhasMatriculas(aluno);
                case 3 -> atualizarProgresso(aluno);
                case 4 -> cancelarMatricula(aluno);
                case 5 -> catalogoCursos();
                case 6 -> abrirTicket();
                case 0 -> {
                    sessao = null;
                    ConsoleView.ok("Sessao encerrada.");
                }
                default -> ConsoleView.erro("Opcao invalida.");
            }
        } catch (BusinessException e) {
            ConsoleView.erro(e.getMessage());
        }
    }

    private void matricular(Student aluno) {
        System.out.print("Titulo do curso: ");
        String titulo = scanner.nextLine();
        matricularUseCase.executar(aluno, titulo);
        ConsoleView.ok("Matricula realizada com sucesso!");
    }

    private void minhasMatriculas(Student aluno) {
        Collection<Enrollment> lista = enrollmentRepository.findByStudent(aluno);
        if (lista.isEmpty()) {
            System.out.println("Voce nao possui matriculas ativas.");
            return;
        }
        System.out.println("Suas matriculas:");
        lista.forEach(e ->
            System.out.printf("  - %-40s %d%%\n", e.getCourse().getTitle(), e.getProgress())
        );
    }

    private void atualizarProgresso(Student aluno) {
        System.out.print("Titulo do curso: ");
        String titulo = scanner.nextLine();
        System.out.print("Progresso (0-100): ");
        int progresso = Integer.parseInt(scanner.nextLine().trim());
        atualizarProgressoUseCase.executar(aluno, titulo, progresso);
        ConsoleView.ok("Progresso atualizado!");
    }

    private void cancelarMatricula(Student aluno) {
        System.out.print("Titulo do curso: ");
        String titulo = scanner.nextLine();
        cancelarMatriculaUseCase.executar(aluno, titulo);
        ConsoleView.ok("Matricula cancelada.");
    }

    private void catalogoCursos() {
        List<Course> cursos = relatoriosUseCase.cursosAtivos();
        if (cursos.isEmpty()) {
            System.out.println("Nenhum curso ativo no momento.");
            return;
        }
        System.out.println("Catalogo de cursos ativos:");
        cursos.forEach(c ->
            System.out.printf("  %-40s | %s | %dh | %s\n",
                c.getTitle(), c.getDifficultyLevel(), c.getDurationInHours(), c.getInstructorName())
        );
    }

    private void abrirTicket() {
        System.out.print("Titulo: ");
        String titulo = scanner.nextLine();
        System.out.print("Mensagem: ");
        String mensagem = scanner.nextLine();
        abrirTicketUseCase.executar(sessao, titulo, mensagem);
        ConsoleView.ok("Ticket enviado para a fila.");
    }

    private void alternarStatusCurso() {
        System.out.print("Titulo do curso: ");
        String titulo = scanner.nextLine();
        Course course = courseRepository.findByTitle(titulo)
                .orElseThrow(() -> new BusinessException("Curso nao encontrado: " + titulo));

        System.out.print("Novo status (1 - ACTIVE / 2 - INACTIVE): ");
        String opt = scanner.nextLine().trim();
        CourseStatus novoStatus = opt.equals("1") ? CourseStatus.ACTIVE : CourseStatus.INACTIVE;
        course.setStatus(novoStatus);
        ConsoleView.ok("Status alterado para " + novoStatus.name());
    }

    private void alterarPlanoAluno() {
        System.out.print("E-mail do aluno: ");
        String email = scanner.nextLine();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Usuario nao encontrado."));

        if (user.isAdmin()) {
            throw new BusinessException("Administradores nao possuem plano de assinatura.");
        }

        Student aluno = (Student) user;
        System.out.print("Novo plano (1 - BASIC / 2 - PREMIUM): ");
        String opt = scanner.nextLine().trim();
        SubscriptionPlan novoPlano = opt.equals("1") ? SubscriptionPlan.BASIC : SubscriptionPlan.PREMIUM;
        aluno.setSubscriptionPlan(novoPlano);
        ConsoleView.ok("Plano alterado para " + novoPlano.name());
    }

    private void atenderTicket() {
        SupportTicket ticket = atenderTicketUseCase.executar();
        ConsoleView.separador();
        System.out.println("Ticket atendido:");
        System.out.println("  De:      " + ticket.getUser().getName() + " (" + ticket.getUser().getEmail() + ")");
        System.out.println("  Titulo:  " + ticket.getTitle());
        System.out.println("  Mensagem: " + ticket.getMessage());
        ConsoleView.separador();
    }

    private void relatorios() {
        boolean voltar = false;
        while (!voltar) {
            ConsoleView.menuRelatorios();
            int opcao = lerOpcao();

            switch (opcao) {
                case 1 -> relatorioCursosPorNivel();
                case 2 -> {
                    Set<String> instrutores = relatoriosUseCase.instrutoresAtivos();
                    System.out.println("Instrutores com cursos ativos:");
                    instrutores.forEach(i -> System.out.println("  - " + i));
                }
                case 3 -> {
                    Map<SubscriptionPlan, List<Student>> agrupado = relatoriosUseCase.alunosPorPlano();
                    agrupado.forEach((plano, alunos) -> {
                        System.out.println("Plano " + plano.name() + ":");
                        alunos.forEach(a -> System.out.println("  - " + a.getName() + " (" + a.getEmail() + ")"));
                    });
                }
                case 4 -> System.out.printf("Media geral de progresso: %.1f%%\n", relatoriosUseCase.mediaProgressoGeral());
                case 5 -> relatoriosUseCase.alunoComMaisMatriculas()
                        .ifPresentOrElse(
                            a -> System.out.println("Aluno mais ativo: " + a.getName() + " (" + enrollmentRepository.countActiveByStudent(a) + " matriculas)"),
                            () -> System.out.println("Nenhum aluno com matriculas.")
                        );
                case 0 -> voltar = true;
                default -> ConsoleView.erro("Opcao invalida.");
            }
        }
    }

    private void relatorioCursosPorNivel() {
        System.out.println("Nivel (1 - BEGINNER / 2 - INTERMEDIATE / 3 - ADVANCED): ");
        String opt = scanner.nextLine().trim();
        DifficultyLevel nivel = switch (opt) {
            case "1" -> DifficultyLevel.BEGINNER;
            case "2" -> DifficultyLevel.INTERMEDIATE;
            default  -> DifficultyLevel.ADVANCED;
        };
        List<Course> cursos = relatoriosUseCase.cursosPorNivel(nivel);
        if (cursos.isEmpty()) {
            System.out.println("Nenhum curso encontrado para esse nivel.");
            return;
        }
        System.out.println("Cursos " + nivel.name() + ":");
        cursos.forEach(c -> System.out.println("  - " + c.getTitle()));
    }

    private void exportarCSV() {
        System.out.println("O que deseja exportar? (1 - Cursos / 2 - Alunos)");
        String tipo = scanner.nextLine().trim();
        System.out.print("Colunas separadas por virgula (ex: title,instructorName): ");
        List<String> colunas = Arrays.asList(scanner.nextLine().split(","));

        if (tipo.equals("1")) {
            List<Course> dados = relatoriosUseCase.todosCursos();
            System.out.println(GenericCsvExporter.exportar(dados, colunas));
        } else {
            List<Student> dados = relatoriosUseCase.todosAlunos();
            System.out.println(GenericCsvExporter.exportar(dados, colunas));
        }
    }

    private int lerOpcao() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
