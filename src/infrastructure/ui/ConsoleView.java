package infrastructure.ui;

public class ConsoleView {

    public static void separador() {
        System.out.println("--------------------------------------------------");
    }

    public static void menuLogin() {
        separador();
        System.out.println("  ACADEMIADEV - Plataforma de Cursos Online");
        separador();
        System.out.print("E-mail: ");
    }

    public static void menuAdmin(String nome) {
        separador();
        System.out.println("  Painel Admin | " + nome);
        separador();
        System.out.println("[1] Ativar / Inativar curso");
        System.out.println("[2] Alterar plano de aluno");
        System.out.println("[3] Atender proximo ticket");
        System.out.println("[4] Relatorios da plataforma");
        System.out.println("[5] Exportar dados para CSV");
        System.out.println("[6] Consultar catalogo de cursos");
        System.out.println("[7] Abrir ticket de suporte");
        System.out.println("[0] Logout");
        System.out.print("Opcao: ");
    }

    public static void menuAluno(String nome, String plano) {
        separador();
        System.out.println("  Area do Aluno | " + nome + " (" + plano + ")");
        separador();
        System.out.println("[1] Matricular-se em curso");
        System.out.println("[2] Minhas matriculas");
        System.out.println("[3] Atualizar progresso");
        System.out.println("[4] Cancelar matricula");
        System.out.println("[5] Consultar catalogo de cursos");
        System.out.println("[6] Abrir ticket de suporte");
        System.out.println("[0] Logout");
        System.out.print("Opcao: ");
    }

    public static void menuRelatorios() {
        separador();
        System.out.println("  Relatorios");
        separador();
        System.out.println("[1] Cursos por nivel de dificuldade");
        System.out.println("[2] Instrutores com cursos ativos");
        System.out.println("[3] Alunos agrupados por plano");
        System.out.println("[4] Media geral de progresso");
        System.out.println("[5] Aluno com mais matriculas ativas");
        System.out.println("[0] Voltar");
        System.out.print("Opcao: ");
    }

    public static void erro(String msg) {
        System.out.println("[ERRO] " + msg);
    }

    public static void ok(String msg) {
        System.out.println("[OK] " + msg);
    }
}
