# AcademiaDev - Plataforma de Cursos Online

**Instituição:** IFSP - Campus Guarulhos  
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas  
**Disciplina:** Arquitetura de Software  

---

## Estrutura do Projeto

```
src/
├── domain/
│   ├── entities/       → Course, User, Admin, Student, Enrollment, SupportTicket, SubscriptionPlan
│   ├── enums/          → CourseStatus, DifficultyLevel
│   └── exceptions/     → BusinessException, EnrollmentException
│
├── application/
│   ├── repositories/   → Interfaces: CourseRepository, UserRepository, EnrollmentRepository, SupportTicketQueue
│   └── usecases/       → MatricularAlunoUseCase, AtualizarProgressoUseCase, CancelarMatriculaUseCase,
│                          AbrirTicketUseCase, AtenderTicketUseCase, GerarRelatoriosUseCase
│
├── infrastructure/
│   ├── persistence/    → Implementações em memória das interfaces de repositório
│   ├── ui/             → ConsoleController, ConsoleView
│   └── utils/          → GenericCsvExporter
│
└── main/
    ├── Main.java        → Raiz de composição
    └── InitialData.java → Carga de dados iniciais
```

---

## Justificativa de Design

### 1. Regra da Dependência

A dependência entre as camadas flui sempre para dentro:

```
infrastructure  →  application  →  domain
```

A camada `domain` não importa nada de fora — nem das outras camadas, nem de bibliotecas externas. As entidades contêm a lógica de negócio central: por exemplo, `Student.canEnroll()` decide se o aluno tem vaga no plano dele, sem saber nada de repositório ou interface. `Enrollment.updateProgress()` valida o intervalo de 0 a 100 diretamente na entidade.

A camada `application` conhece apenas o `domain`. Os casos de uso orquestram o fluxo e definem as interfaces (portas) que precisam para funcionar — `CourseRepository`, `EnrollmentRepository` e assim por diante. Eles nunca referenciam nenhuma classe de `infrastructure`.

A camada `infrastructure` é a única que conhece todos os detalhes: como os dados ficam em memória, como o terminal exibe os menus, e como o CSV é gerado via Reflection. Ela implementa as interfaces definidas em `application`.

### 2. Injeção de Dependência no Main.java

Não foi utilizado nenhum framework de injeção de dependência. Toda a composição acontece manualmente em `Main.java`, que é a única classe do sistema que conhece todas as camadas ao mesmo tempo.

O fluxo é simples: instancia os repositórios concretos (infra), passa para os casos de uso via construtor (application recebe interfaces, não implementações), e passa os casos de uso para o controller (também via construtor). Isso garante que a camada `application` nunca precisa saber se os dados estão em memória, em banco de dados ou em qualquer outra fonte.

### 3. Pureza da Camada Domain

Nenhuma classe dentro de `domain` possui `import` de pacotes `application` ou `infrastructure`. As únicas dependências internas são entre classes do próprio domínio (ex: `Enrollment` usa `Student` e `Course`, que também são de `domain`).

### 4. Isolamento dos Detalhes de Infraestrutura

**Persistência em memória:** as classes `CourseRepositoryEmMemoria`, `UserRepositoryEmMemoria`, `EnrollmentRepositoryEmMemoria` e `SupportTicketQueueEmMemoria` ficam todas em `infrastructure.persistence`. Se amanhã for necessário trocar por um banco de dados real, basta criar novas implementações das mesmas interfaces — sem alterar nada em `domain` ou `application`.

Para unicidade de `title` e `email`, foi usado `ConcurrentHashMap` como chave natural. Para a fila FIFO de tickets, foi usado `ArrayDeque`, que garante o comportamento `poll()` na ordem de chegada. Para as matrículas, foi usado `CopyOnWriteArrayList`.

**Exportação CSV:** a classe `GenericCsvExporter` usa a API de Reflection do Java para ler os campos das entidades dinamicamente. Por ser um detalhe técnico pesado e acoplado à JVM, ela fica em `infrastructure.utils`. Os casos de uso retornam apenas listas de objetos de domínio — `List<Course>`, `List<Student>` — e o `ConsoleController` é quem passa essas listas para o exportador. A camada `application` não sabe que CSV existe.

---

## Como Executar

1. Compilar todos os arquivos `.java` a partir da pasta `src/`:

```bash
find src -name "*.java" | xargs javac -d out/
```

2. Executar:

```bash
java -cp out main.Main
```

### Usuários pré-cadastrados para teste

| E-mail                   | Tipo  | Plano   |
|--------------------------|-------|---------|
| admin@academiadev.com    | Admin | —       |
| eduardo@email.com        | Aluno | BASIC   |
| ana@email.com            | Aluno | PREMIUM |
| lucas@email.com          | Aluno | BASIC   |
