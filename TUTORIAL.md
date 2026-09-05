# Tutorial Completo: Java + Spring Boot com o Projeto TaskFlow

Este documento explica **cada conceito do zero**, conectando a teoria diretamente
ao código do projeto. Leia do começo ao fim na primeira vez; depois use como referência.

---

## ÍNDICE

1. [Antes de começar: instalação e como rodar](#1-instalação-e-como-rodar)''
2. [O que é Java e como funciona por baixo dos panos](#2-o-que-é-java)
3. [Orientação a Objetos em Java](#3-orientação-a-objetos)
4. [Tipos modernos do Java: Enum, Record, Optional](#4-tipos-modernos)
5. [Streams e Lambdas](#5-streams-e-lambdas)
6. [Tratamento de Exceções](#6-exceções)
7. [Maven: gerenciador de dependências](#7-maven)
8. [Spring Boot: o framework](#8-spring-boot)
9. [Injeção de Dependência (IoC)](#9-injeção-de-dependência)
10. [Spring MVC: Controllers e Rotas](#10-spring-mvc)
11. [Thymeleaf: Frontend em Java](#11-thymeleaf)
12. [Spring Data JPA: Banco de Dados](#12-spring-data-jpa)
13. [Spring Security: Autenticação e Autorização](#13-spring-security)
14. [JWT: Tokens de Autenticação](#14-jwt)
15. [Testes com JUnit e Mockito](#15-testes)
16. [Explicação arquivo por arquivo do projeto](#16-explicação-dos-arquivos)

---

## 1. Instalação e Como Rodar

### O que você precisa instalar

**Java 17 (JDK)** — obrigatório:
```bash
# Ubuntu/Debian:
sudo apt install openjdk-17-jdk

# Verificar instalação:
java -version
# Deve mostrar: openjdk version "17.x.x"
```

**Docker** — para o banco de dados:
```bash
# Ubuntu:
sudo apt install docker.io docker-compose
sudo usermod -aG docker $USER  # adiciona seu usuário ao grupo docker
# Faça logout e login para o grupo ter efeito
```

### Como rodar o projeto

```bash
# 1. Entre na pasta do projeto
cd /home/miguel/projetos/java/taskflow

# 2. Suba o banco de dados PostgreSQL (roda em background)
docker-compose up -d postgres

# 3. Aguarde 10 segundos para o banco inicializar, depois rode a aplicação
./mvnw spring-boot:run
```

Se `./mvnw` der erro de permissão:
```bash
chmod +x mvnw
./mvnw spring-boot:run
```

### Onde acessar

Quando aparecer `Started TaskflowApplication` no terminal:
- **Interface web**: http://localhost:8080/login
- **Login padrão**: usuário `admin`, senha `Admin@123`
- **API REST**: http://localhost:8080/api/auth/login

---

## 2. O que é Java

### A ideia fundamental: "Write Once, Run Anywhere"

Diferente de C ou C++ onde você compila para um sistema específico (Windows, Linux),
Java compila para um formato intermediário chamado **bytecode** (arquivo `.class`).
Esse bytecode roda em qualquer sistema que tenha a **JVM (Java Virtual Machine)**.

```
Você escreve    → Java compila →   JVM executa
arquivo .java      arquivo .class    em qualquer SO
(texto)            (bytecode)
```

### JDK vs JRE vs JVM

- **JVM** (Java Virtual Machine): executa o bytecode
- **JRE** (Java Runtime Environment): JVM + bibliotecas padrão. Para *usar* Java
- **JDK** (Java Development Kit): JRE + compilador + ferramentas. Para *desenvolver* em Java

Como desenvolvedor, você sempre instala o **JDK**.

### Tipagem estática

Java é **fortemente tipado**: toda variável precisa ter seu tipo declarado.
O compilador verifica os tipos antes de executar — erros de tipo são pegos em compilação,
não em produção.

```java
// Java — tipagem explícita
String nome = "João";     // String
int idade = 25;            // inteiro
boolean ativo = true;      // booleano
double salario = 5000.50;  // decimal

// var (Java 10+): inferência de tipo LOCAL — o compilador deduz o tipo
var cidade = "São Paulo";  // ainda é String, o compilador sabe
var lista = new ArrayList<String>();  // o tipo é inferido
```

### Onde ver no projeto

Em [TaskflowApplication.java](src/main/java/com/taskflow/TaskflowApplication.java):
```java
// var sendo usado em SecurityConfig.java
var provider = new DaoAuthenticationProvider();
var authToken = new UsernamePasswordAuthenticationToken(...);
```

---

## 3. Orientação a Objetos

Java é orientado a objetos. Tudo (quase) é um objeto.
Os 4 pilares são: **Encapsulamento**, **Herança**, **Polimorfismo**, **Abstração**.

### 3.1 Classes e Objetos

Uma **classe** é um molde. Um **objeto** é uma instância desse molde.

```java
// CLASSE (molde) — define o que um usuário tem e pode fazer
public class User {
    private String username;  // atributo
    private String email;

    // Construtor: chamado ao criar um objeto com "new"
    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    // Método: comportamento do objeto
    public String getUsername() {
        return username;
    }
}

// OBJETO (instância) — um usuário real criado a partir da classe
User joao = new User("joao123", "joao@email.com");
String nome = joao.getUsername();  // "joao123"
```

### 3.2 Encapsulamento — private + getters/setters

Esconder os detalhes internos e expor só o necessário.
No projeto isso aparece com `private` nos atributos das entidades:

```java
// Em User.java — atributos são private
private String username;
private String password;  // ninguém acessa direto a senha
private Role role;

// Acesso controlado via getter
public String getUsername() { return username; }
// Sem setter para password — força uso do método seguro
```

### 3.3 Herança — extends

Uma classe filha **herda** atributos e métodos da classe pai.

**No projeto:** [BaseEntity.java](src/main/java/com/taskflow/domain/entity/BaseEntity.java)
é a classe pai de `User`, `Project` e `Task`.

```java
// CLASSE PAI: campos comuns a TODAS as entidades
@MappedSuperclass  // JPA: não vira tabela, só compartilha campos
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

// CLASSE FILHA: herda id, createdAt, updatedAt automaticamente
public class User extends BaseEntity implements UserDetails {
    private String username;  // + campos específicos de User
    private String email;
    // User também tem getId(), getCreatedAt() herdados de BaseEntity
}

// CLASSE FILHA: também herda de BaseEntity
public class Task extends BaseEntity {
    private String title;
    private TaskStatus status;
    // Task também tem getId(), getCreatedAt() herdados
}
```

**Por que usar?** Sem a herança, você teria que repetir `id`, `createdAt` e `updatedAt`
em todas as 3 entidades. Com herança, define uma vez e todas herdam.

### 3.4 Interfaces — implements

Uma **interface** é um contrato: define *o que* uma classe deve fazer, sem dizer *como*.

```java
// INTERFACE: contrato
public interface UserDetails {
    String getUsername();
    String getPassword();
    Collection<? extends GrantedAuthority> getAuthorities();
    boolean isEnabled();
    // ... outros métodos
}

// IMPLEMENTAÇÃO: User "assina" o contrato e implementa os métodos
public class User extends BaseEntity implements UserDetails {

    @Override
    public String getUsername() {
        return username;  // implementação concreta
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    // ...
}
```

**Por que usar interfaces?** O Spring Security só precisa saber que `User` implementa
`UserDetails` — não importa como `User` funciona internamente. Isso é **polimorfismo**.

### 3.5 Classes Abstratas

Uma classe abstrata é um meio-termo entre classe normal e interface:
pode ter código concreto E métodos sem implementação.

```java
// BaseEntity é abstract: não pode ser instanciada diretamente
// Você não pode fazer: new BaseEntity()
// Precisa de uma subclasse: new User(), new Task(), etc.
public abstract class BaseEntity {
    // tem implementação concreta (campos, métodos)
    private Long id;
    // ...
}
```

### 3.6 Modificadores de acesso

| Modificador | Quem acessa |
|-------------|-------------|
| `public` | Qualquer classe |
| `protected` | Mesma classe + subclasses + mesmo pacote |
| `private` | Só a própria classe |
| (sem modificador) | Mesmo pacote |

### 3.7 Lombok: eliminando boilerplate

Getters, setters, construtores e toString são código repetitivo ("boilerplate").
**Lombok** gera tudo isso via anotações em tempo de compilação:

```java
// SEM Lombok (trabalhoso):
public class CreateProjectRequest {
    private String name;
    private String description;

    public CreateProjectRequest() {}

    public CreateProjectRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    // equals, hashCode, toString...
}

// COM Lombok (equivalente ao acima):
@Data               // gera getters, setters, equals, hashCode, toString
@NoArgsConstructor  // gera construtor vazio
@AllArgsConstructor // gera construtor com todos os campos
public class CreateProjectRequest {
    private String name;
    private String description;
}
```

| Anotação Lombok | O que gera |
|-----------------|------------|
| `@Getter` | `getNome()` para cada campo |
| `@Setter` | `setNome(valor)` para cada campo |
| `@NoArgsConstructor` | Construtor sem parâmetros |
| `@AllArgsConstructor` | Construtor com todos os parâmetros |
| `@Data` | @Getter + @Setter + equals + hashCode + toString |
| `@Builder` | Padrão Builder (ver abaixo) |
| `@SuperBuilder` | Builder que inclui campos da superclasse |
| `@RequiredArgsConstructor` | Construtor para campos `final` |
| `@Slf4j` | Adiciona `log.info(...)`, `log.debug(...)` |

**Builder Pattern** — cria objetos de forma legível:
```java
// Sem Builder: difícil de ler, fácil de errar a ordem dos parâmetros
User user = new User("joao", "joao@email.com", "123456", "João Silva", Role.USER, true, null, null);

// COM @Builder: cada campo nomeado, ordem não importa
User user = User.builder()
    .username("joao")
    .email("joao@email.com")
    .password(encodedPassword)
    .fullName("João Silva")
    .build();
```

---

## 4. Tipos Modernos

### 4.1 Enum — valores fixos com segurança de tipo

Um enum representa um conjunto fixo de valores. Melhor que usar Strings soltas ("TODO",
"DONE") porque o compilador verifica se o valor é válido.

**No projeto:** [TaskStatus.java](src/main/java/com/taskflow/domain/enums/TaskStatus.java)

```java
// ENUM simples — só os valores
public enum TaskStatus {
    TODO, IN_PROGRESS, DONE, CANCELLED
}

// ENUM com atributos e métodos — enums podem ter comportamento!
public enum TaskStatus {
    TODO("A Fazer", 0),
    IN_PROGRESS("Em Progresso", 1),
    DONE("Concluído", 3),
    CANCELLED("Cancelado", -1);

    private final String displayName;
    private final int order;

    // Construtor do enum (privado por padrão)
    TaskStatus(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }

    public String getDisplayName() { return displayName; }

    // Lógica de negócio DENTRO do enum — encapsula as regras de transição
    // "Switch expression" (Java 14+): mais compacto que switch statement
    public boolean canTransitionTo(TaskStatus next) {
        return switch (this) {
            case TODO -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == IN_REVIEW || next == CANCELLED;
            case DONE, CANCELLED -> false;  // estados terminais: não pode mover
        };
    }
}

// USO:
TaskStatus status = TaskStatus.TODO;
status.getDisplayName();              // "A Fazer"
status.canTransitionTo(TaskStatus.IN_PROGRESS);  // true
status.canTransitionTo(TaskStatus.DONE);         // false (precisa passar por IN_PROGRESS)

// Verificação de tipo segura:
if (task.getStatus() == TaskStatus.DONE) { ... }  // compila
if (task.getStatus() == "DONE") { ... }  // ERRO DE COMPILAÇÃO — seguro!
```

### 4.2 Record — DTOs imutáveis (Java 16+)

Um **record** é uma classe imutável compacta. Perfeito para objetos que só carregam dados
(como respostas de API).

**No projeto:** [AuthResponse.java](src/main/java/com/taskflow/dto/response/AuthResponse.java)

```java
// SEM record (boilerplate enorme):
public class AuthResponse {
    private final String token;
    private final String username;

    public AuthResponse(String token, String username) {
        this.token = token;
        this.username = username;
    }
    public String getToken() { return token; }
    public String getUsername() { return username; }
    // equals, hashCode, toString...
}

// COM record (tudo automático):
public record AuthResponse(String token, String username) {}

// Para acessar: método com o NOME do campo (sem "get")
AuthResponse r = new AuthResponse("meu-token", "joao");
r.token()     // "meu-token"  ← não é r.getToken()!
r.username()  // "joao"

// Records podem ter métodos:
public record ProjectResponse(Long id, String name, long totalTasks, long completedTasks) {
    public int completionPercentage() {
        if (totalTasks == 0) return 0;
        return (int) ((completedTasks * 100) / totalTasks);
    }
}
```

**Quando usar record vs classe normal?**
- **Record**: respostas de API, objetos que só carregam dados, imutáveis
- **Classe**: quando precisa de setters (formulários Thymeleaf, entidades JPA)

### 4.3 Optional — fim do NullPointerException

O erro mais comum em Java é `NullPointerException` — tentar usar algo que é `null`.
`Optional<T>` é um wrapper que força você a lidar com a possibilidade de ausência.

**No projeto:** [TaskService.java](src/main/java/com/taskflow/service/TaskService.java)

```java
// SEM Optional (perigoso):
User assignee = userRepository.findById(id);  // pode ser null!
String email = assignee.getEmail();           // CRASH se assignee for null

// COM Optional:
Optional<User> optional = userRepository.findById(id);

// Opção 1: verificar se existe
if (optional.isPresent()) {
    User user = optional.get();
}

// Opção 2: orElse — valor padrão se não encontrar
User user = optional.orElse(null);

// Opção 3: orElseThrow — lança exceção se não encontrar (mais comum no projeto)
User user = userRepository.findById(id)
    .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));

// Opção 4: map — transforma o valor se existir
String email = optional.map(User::getEmail).orElse("sem email");

// Opção 5: flatMap — para Optionals aninhados (usado no TaskService)
// request.getAssigneeId() pode ser null → Optional.ofNullable
// userRepository.findById() retorna Optional → flatMap encadeia
User assignee = Optional.ofNullable(request.getAssigneeId())
    .flatMap(userRepository::findById)  // se assigneeId existir, busca no banco
    .orElse(null);                      // se não encontrar, null
```

---

## 5. Streams e Lambdas

Streams são uma forma funcional de processar coleções. Lambdas são funções anônimas.
Ambos foram introduzidos no Java 8 e são muito cobrados em entrevistas.

### 5.1 Lambda — funções anônimas

```java
// ANTES do Java 8: classe anônima verbosa
Comparator<String> comp = new Comparator<String>() {
    @Override
    public int compare(String a, String b) {
        return a.compareTo(b);
    }
};

// COM lambda (Java 8+): muito mais simples
Comparator<String> comp = (a, b) -> a.compareTo(b);

// Sintaxe: (parâmetros) -> { corpo }
// Se o corpo for uma linha, as chaves e o return são opcionais
Runnable r = () -> System.out.println("Executando!");
Function<String, Integer> toInt = s -> Integer.parseInt(s);
Predicate<Task> isDone = task -> task.getStatus() == TaskStatus.DONE;
```

### 5.2 Method Reference — referência a métodos existentes

```java
// Lambda que só chama um método existente:
tasks.stream().map(task -> taskMapper.toResponse(task))  // lambda

// Simplificado com method reference:
tasks.stream().map(taskMapper::toResponse)  // equivalente
//                  objeto::método

// Tipos de method reference:
tasks.stream().map(Task::getTitle)          // Classe::métodoInstância
tasks.stream().filter(String::isEmpty)      // Classe::método
tasks.stream().map(TaskStatus::getDisplayName)
```

### 5.3 Streams — pipeline de operações

Um Stream é uma sequência de dados com operações encadeadas.
Não modifica a lista original — cria um novo resultado.

**No projeto:** [DashboardService.java](src/main/java/com/taskflow/service/DashboardService.java)

```java
List<Task> tarefas = taskRepository.findByAssignee(user);

// Operações INTERMEDIÁRIAS (retornam Stream, lazy — só executam quando tem terminal)
// filter  → seleciona elementos que passam no critério
// map     → transforma cada elemento
// sorted  → ordena
// limit   → pega só os primeiros N
// distinct → remove duplicatas

// Operações TERMINAIS (retornam resultado, executam o pipeline)
// collect → junta em coleção
// count   → conta
// findFirst → pega o primeiro
// anyMatch / allMatch / noneMatch → booleanos

// EXEMPLO 1: filtrar tarefas concluídas e contar
long concluidas = tarefas.stream()
    .filter(t -> t.getStatus() == TaskStatus.DONE)  // só DONE
    .count();                                         // terminal: conta

// EXEMPLO 2: transformar lista de Task em lista de TaskResponse
List<TaskResponse> responses = tarefas.stream()
    .map(taskMapper::toResponse)     // transforma cada Task em TaskResponse
    .collect(Collectors.toList());   // terminal: junta em List

// EXEMPLO 3: pegar só as 5 mais recentes e transformar
List<TaskResponse> recentes = tarefas.stream()
    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))  // mais recente primeiro
    .limit(5)                    // só os 5 primeiros
    .map(taskMapper::toResponse) // transforma
    .collect(Collectors.toList());

// EXEMPLO 4: groupingBy — agrupar por status e contar
Map<TaskStatus, Long> porStatus = tarefas.stream()
    .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));
// Resultado: { TODO: 3, IN_PROGRESS: 2, DONE: 5 }

// EXEMPLO 5: toMap — transformar em Map
Map<String, String> userMap = users.stream()
    .collect(Collectors.toMap(
        User::getUsername,  // chave
        User::getEmail      // valor
    ));
```

### 5.4 Generics — código genérico

Generics permitem escrever código que funciona com qualquer tipo, mantendo a segurança de tipos.

**No projeto:** [JwtService.java](src/main/java/com/taskflow/security/JwtService.java)

```java
// SEM generics: precisa de cast manual e pode dar ClassCastException
Object result = someMethod();
String str = (String) result;  // perigoso!

// COM generics <T>: o tipo é definido pelo chamador
public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);  // retorna o tipo que o chamador pediu
}

// CHAMANDO:
String subject = extractClaim(token, Claims::getSubject);   // T = String
Date expiry = extractClaim(token, Claims::getExpiration);   // T = Date
// O mesmo método, tipos diferentes, sem cast!

// Generics em coleções (muito comum):
List<String> nomes = new ArrayList<>();  // só aceita String
List<Task> tarefas = new ArrayList<>();  // só aceita Task

// Repository genérico:
public interface JpaRepository<T, ID> {
    Optional<T> findById(ID id);
    T save(T entity);
    List<T> findAll();
}
// UserRepository extends JpaRepository<User, Long>
// → findById retorna Optional<User>
// → save retorna User
```

---

## 6. Exceções

Java usa exceções para sinalizar erros. Existem dois tipos:

```
Throwable
├── Error (erros graves do sistema — não capture)
│   └── OutOfMemoryError, StackOverflowError
└── Exception
    ├── Checked Exception (você é OBRIGADO a tratar ou declarar)
    │   └── IOException, SQLException
    └── RuntimeException (Unchecked — não precisa declarar)
        ├── NullPointerException
        ├── IllegalArgumentException
        └── ... suas exceções customizadas
```

**No projeto:** [exception/](src/main/java/com/taskflow/exception/)

```java
// LANÇAR uma exceção:
throw new ResourceNotFoundException("Projeto", id);

// CAPTURAR com try-catch:
try {
    User user = userRepository.findById(id).orElseThrow();
} catch (NoSuchElementException e) {
    System.out.println("Usuário não encontrado: " + e.getMessage());
} finally {
    // executa sempre (com ou sem exceção)
}

// EXCEÇÃO CUSTOMIZADA:
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " com id " + id + " não encontrado");
    }
}

// @ControllerAdvice: captura exceções de TODOS os controllers em um lugar só
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)  // captura esse tipo
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        // transforma a exceção em resposta HTTP 404
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
```

**ProblemDetail (Spring Boot 3+)** é o padrão RFC 7807 para erros de API:
```json
{
  "type": "https://taskflow.com/errors/not-found",
  "title": "Recurso não encontrado",
  "status": 404,
  "detail": "Projeto com id 5 não encontrado",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

## 7. Maven

Maven é a ferramenta que gerencia dependências (bibliotecas externas) e o build do projeto.
É como o `npm` do Node.js ou o `pip` do Python.

### O arquivo pom.xml explicado

**No projeto:** [pom.xml](pom.xml)

```xml
<!-- IDENTIDADE DO PROJETO -->
<groupId>com.taskflow</groupId>       <!-- organização (como domínio reverso) -->
<artifactId>taskflow</artifactId>     <!-- nome do projeto -->
<version>1.0.0</version>             <!-- versão -->

<!-- HERANÇA DO SPRING BOOT: já configura versões compatíveis de tudo -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<!-- DEPENDÊNCIAS: bibliotecas que seu projeto usa -->
<dependencies>

    <!-- spring-boot-starter-web: Spring MVC, Tomcat embutido, Jackson (JSON) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <!-- sem <version>: herdada do parent -->
    </dependency>

    <!-- spring-boot-starter-data-jpa: Hibernate + Spring Data -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <!-- postgresql: driver do banco (só em runtime, não precisa no código) -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>  <!-- não precisa importar no código -->
    </dependency>

    <!-- lombok: geração de código em compilação -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>  <!-- não vai para o jar final -->
    </dependency>

    <!-- h2: banco em memória só para testes -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>test</scope>  <!-- só disponível nos testes -->
    </dependency>

</dependencies>
```

### Comandos Maven mais usados

```bash
./mvnw compile          # compila o código
./mvnw test             # roda os testes
./mvnw package          # compila + testa + cria o .jar
./mvnw spring-boot:run  # roda a aplicação direto
./mvnw clean            # limpa arquivos gerados
./mvnw dependency:tree  # mostra todas as dependências
```

---

## 8. Spring Boot

### O que é Spring Framework

Spring é um **framework** Java que resolve problemas comuns de desenvolvimento:
- Gerenciar objetos e suas dependências (IoC/DI)
- Mapear requisições HTTP (MVC)
- Conectar ao banco de dados (Data JPA)
- Segurança (Security)
- Cache, Scheduling, e muito mais

### Spring Boot vs Spring

**Spring puro** exige muita configuração XML ou Java. É trabalhoso.

**Spring Boot** adiciona:
1. **Auto-configuration**: detecta o que está no classpath e configura automaticamente
2. **Starters**: dependências agrupadas (web-starter inclui MVC + Tomcat + Jackson)
3. **Servidor embutido**: Tomcat roda dentro do seu .jar (sem precisar instalar servidor)
4. **Opinionated defaults**: configurações sensatas por padrão

```java
// Tudo que você precisa para ter uma aplicação rodando:
@SpringBootApplication  // = @Configuration + @EnableAutoConfiguration + @ComponentScan
public class TaskflowApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskflowApplication.class, args);
    }
}
```

Quando você roda isso, o Spring Boot:
1. Vê que tem `spring-boot-starter-web` → inicia Tomcat na porta 8080
2. Vê que tem `spring-boot-starter-data-jpa` → configura Hibernate
3. Vê que tem `spring-boot-starter-security` → habilita segurança
4. Vê que tem `postgresql` no classpath → configura o driver do banco
5. Lê o `application.yml` → aplica suas configurações

### application.yml — arquivo de configuração

**No projeto:** [application.yml](src/main/resources/application.yml)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskflow   # endereço do banco
    username: taskflow
    password: taskflow123

  jpa:
    hibernate:
      ddl-auto: validate   # não altera o schema; Flyway cuida disso
    show-sql: false         # true para ver as SQLs no console (útil para debug)

  thymeleaf:
    cache: false           # false em dev: vê mudanças sem reiniciar

app:
  jwt:
    secret: "chave-secreta..."
    expiration-ms: 86400000   # 24h em milissegundos

# Profile "test": usa banco H2 em memória nos testes
---
spring:
  config:
    activate:
      on-profile: test   # só ativa com @ActiveProfiles("test")
  datasource:
    url: jdbc:h2:mem:testdb
```

---

## 9. Injeção de Dependência

Este é o conceito mais fundamental do Spring. Entender isso é essencial.

### O problema sem DI

```java
// SEM injeção de dependência: acoplamento forte
public class TaskService {
    // TaskService cria o repositório — problema!
    private TaskRepository repo = new TaskRepository();
    // Se mudar o TaskRepository, tem que mudar aqui também
    // Não dá pra testar facilmente (não consigo trocar por um mock)
}
```

### Com DI — Inversão de Controle (IoC)

**IoC**: você não cria os objetos — o Spring cria e injeta para você.

```java
// COM injeção de dependência: acoplamento fraco
@Service
public class TaskService {
    // Declaro que PRECISO de um TaskRepository
    // O Spring vai encontrar um e injetar automaticamente
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    // @RequiredArgsConstructor (Lombok) gera este construtor:
    // Spring usa o construtor para injetar as dependências
    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }
}
```

### Anotações que tornam uma classe um Bean

```java
@Component  // Componente genérico
@Service    // Camada de serviço (negócio) — semântico
@Repository // Camada de dados — habilita tratamento de exceções JPA
@Controller // Camada web (retorna HTML)
@RestController // Camada web (retorna JSON)
@Configuration  // Classe de configuração (define outros beans)
```

O Spring escaneia todos os pacotes em busca dessas anotações
(`@ComponentScan` que está dentro de `@SpringBootApplication`).
Encontrou? Cria o objeto e registra no **IoC Container**.

### Exemplo no projeto

```java
// SecurityConfig.java — define beans de configuração
@Configuration
public class SecurityConfig {

    // @Bean: método que produz um objeto gerenciado pelo Spring
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // AuthService precisa de um PasswordEncoder:
    // Spring encontra o bean acima e injeta automaticamente
}

// AuthService.java — usa o bean injetado
@Service
@RequiredArgsConstructor  // gera construtor para injeção
public class AuthService {
    private final PasswordEncoder passwordEncoder;  // injetado pelo Spring
    private final UserRepository userRepository;   // injetado pelo Spring
    private final JwtService jwtService;           // injetado pelo Spring
}
```

---

## 10. Spring MVC

MVC = **M**odel **V**iew **C**ontroller. Separa: dados, apresentação e lógica de controle.

### @RestController — API JSON

**No projeto:** [TaskApiController.java](src/main/java/com/taskflow/controller/api/TaskApiController.java)

```java
@RestController  // retorna JSON automaticamente (via Jackson)
@RequestMapping("/api/tasks")  // prefixo de todas as rotas desta classe
public class TaskApiController {

    // GET /api/tasks?projectId=1&status=TODO
    @GetMapping  // método HTTP GET na rota base (/api/tasks)
    public ResponseEntity<Page<TaskResponse>> listTasks(
        @RequestParam Long projectId,              // ?projectId=1 (obrigatório)
        @RequestParam(required = false) TaskStatus status,  // ?status=TODO (opcional)
        @PageableDefault(size = 20) Pageable pageable,  // ?page=0&size=10&sort=title
        @AuthenticationPrincipal User currentUser  // usuário logado do token JWT
    ) {
        return ResponseEntity.ok(taskService.findByProjectFiltered(...));
    }

    // GET /api/tasks/42
    @GetMapping("/{id}")  // rota: /api/tasks/{id}
    public ResponseEntity<TaskResponse> getTask(
        @PathVariable Long id,  // {id} da URL → variável
        @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(taskService.findById(id, currentUser));
    }

    // POST /api/tasks
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
        @Valid @RequestBody CreateTaskRequest request,  // corpo JSON → objeto Java
        // @Valid: ativa as validações (@NotBlank, @Size, etc.)
        @AuthenticationPrincipal User currentUser
    ) {
        var created = taskService.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
        // HTTP 201 Created
    }

    // PATCH /api/tasks/42/status?newStatus=IN_PROGRESS
    @PatchMapping("/{id}/status")  // PATCH = atualização parcial
    public ResponseEntity<TaskResponse> updateStatus(
        @PathVariable Long id,
        @RequestParam TaskStatus newStatus,
        @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(taskService.updateStatus(id, newStatus, currentUser));
    }

    // DELETE /api/tasks/42
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id,
                                            @AuthenticationPrincipal User currentUser) {
        taskService.delete(id, currentUser);
        return ResponseEntity.noContent().build();  // HTTP 204 No Content
    }
}
```

### ResponseEntity — controle total da resposta HTTP

```java
// 200 OK com corpo
ResponseEntity.ok(objeto)

// 201 Created com corpo
ResponseEntity.status(HttpStatus.CREATED).body(objeto)

// 204 No Content (sem corpo)
ResponseEntity.noContent().build()

// 404 Not Found
ResponseEntity.notFound().build()

// Resposta customizada com cabeçalhos:
ResponseEntity.status(200)
    .header("X-Custom-Header", "valor")
    .body(objeto)
```

### Bean Validation — @Valid

```java
// No DTO de request:
public class CreateTaskRequest {
    @NotBlank(message = "Título é obrigatório")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String title;

    @Future(message = "Data deve ser no futuro")
    private LocalDate dueDate;

    @Min(1) @Max(100)
    private Integer storyPoints;

    @NotNull
    private Long projectId;
}

// No Controller: @Valid ativa as validações
// Se falhar, lança MethodArgumentNotValidException
// → GlobalExceptionHandler captura e retorna HTTP 422
```

---

## 11. Thymeleaf

Thymeleaf é um motor de templates: você escreve HTML com atributos especiais `th:*`
que o servidor substitui por dados reais antes de enviar ao navegador.

**No projeto:** pasta [templates/](src/main/resources/templates/)

```html
<!-- th:text: substitui o texto do elemento -->
<h1 th:text="${project.name()}">Nome Placeholder</h1>
<!-- Resultado: <h1>Meu Projeto</h1> -->

<!-- th:each: loop em uma lista -->
<tr th:each="task : ${tasks}">
    <td th:text="${task.title()}"></td>
    <td th:text="${task.statusDisplay()}"></td>
</tr>

<!-- th:if / th:unless: condicional -->
<div th:if="${#lists.isEmpty(tasks)}">Nenhuma tarefa</div>
<div th:unless="${#lists.isEmpty(tasks)}">Lista de tarefas aqui</div>

<!-- th:href: URL resolvida (adiciona context path automaticamente) -->
<a th:href="@{/projects/{id}(id=${project.id()})}">Ver projeto</a>
<!-- Resultado: <a href="/projects/42">Ver projeto</a> -->

<!-- th:action: URL do form -->
<form th:action="@{/tasks/new}" method="post">

<!-- th:object + th:field: bind do form ao objeto Java -->
<form th:object="${registerRequest}" method="post">
    <input type="text" th:field="*{username}">
    <!-- Gera: <input type="text" id="username" name="username" value=""> -->

    <!-- th:errors: exibe mensagem de erro de validação -->
    <div th:errors="*{username}" class="text-danger"></div>
</form>

<!-- th:classappend: adiciona classe condicionalmente -->
<span class="badge"
      th:classappend="'bg-' + ${task.priority().getBadgeClass()}">
</span>

<!-- Formatação de data com #temporals -->
<span th:text="${#temporals.format(task.dueDate(), 'dd/MM/yyyy')}"></span>

<!-- Fragmentos reutilizáveis: define em um arquivo, usa em outro -->
<!-- Em layout/base.html: -->
<nav th:fragment="navbar">...</nav>

<!-- Em outro template: inclui o fragmento -->
<div th:replace="~{layout/base :: navbar}"></div>

<!-- Spring Security no Thymeleaf: -->
<!-- sec:authorize: mostra baseado na role do usuário -->
<li sec:authorize="hasRole('ADMIN')">
    <a href="/admin">Painel Admin</a>
</li>
<!-- sec:authentication: exibe dados do usuário logado -->
<span sec:authentication="name">João</span>
```

### Como o Controller envia dados para o template

```java
// @Controller (sem @Rest): retorna nome do template
@Controller
public class DashboardWebController {

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User currentUser, Model model) {
        // Model: mapa de dados enviado ao template
        var dashboard = dashboardService.getDashboard(currentUser);
        model.addAttribute("dashboard", dashboard);  // ${dashboard} no template
        model.addAttribute("user", currentUser);     // ${user} no template
        return "dashboard/index";  // → templates/dashboard/index.html
    }
}
```

---

## 12. Spring Data JPA

**JPA** (Jakarta Persistence API) é uma especificação para persistência de dados em Java.
**Hibernate** é a implementação mais usada.
**Spring Data JPA** adiciona uma camada de repositórios automáticos em cima.

### Entidades — mapeando objetos para tabelas

**No projeto:** [Task.java](src/main/java/com/taskflow/domain/entity/Task.java)

```java
@Entity                   // esta classe é uma entidade JPA (mapeada para tabela)
@Table(name = "tasks")    // nome da tabela no banco
public class Task extends BaseEntity {

    @Column(nullable = false, length = 200)  // NOT NULL, máx 200 chars
    private String title;

    // Enum persistido como texto legível ("TODO", "IN_PROGRESS")
    // sem isso, persiste como número (0, 1, 2) — ilegível no banco
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.TODO;

    @Column(name = "due_date")  // nome diferente no banco
    private LocalDate dueDate;

    // ManyToOne: muitas tarefas pertencem a um projeto
    // FetchType.LAZY: não carrega o projeto automaticamente (melhor performance)
    // JoinColumn: coluna de chave estrangeira
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    // ManyToOne opcional: tarefa pode não ter responsável
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")  // pode ser null
    private User assignee;
}
```

### Relacionamentos JPA

```
Um Projeto tem muitas Tarefas  →  @OneToMany (Project) + @ManyToOne (Task)
Um Projeto tem muitos Membros  →  @ManyToMany
Uma Tarefa tem um Responsável  →  @ManyToOne (Task) + @OneToMany (User)
```

```java
// Em Project.java:
@OneToMany(
    mappedBy = "project",    // campo em Task que aponta para Project
    cascade = CascadeType.ALL,  // operações em Project afetam Tasks (save, delete)
    orphanRemoval = true         // remove Task se for removida da lista
)
private List<Task> tasks = new ArrayList<>();

// Em Task.java (lado dono do relacionamento):
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "project_id")  // coluna FK na tabela tasks
private Project project;

// ManyToMany com tabela intermediária:
@ManyToMany
@JoinTable(
    name = "project_members",          // tabela intermediária
    joinColumns = @JoinColumn(name = "project_id"),
    inverseJoinColumns = @JoinColumn(name = "user_id")
)
private List<User> members;
```

### Lazy vs Eager Loading

```java
// LAZY (padrão para @ManyToOne, @ManyToMany):
// Dados só são carregados quando você ACESSA o campo
Task task = taskRepository.findById(1L).get();
// project ainda não foi carregado do banco
String projectName = task.getProject().getName();  // agora carrega
// Gera um SELECT separado para o projeto

// EAGER:
// Dados são carregados JUNTO com a entidade (JOIN)
@ManyToOne(fetch = FetchType.EAGER)
private Project project;
// SELECT * FROM tasks JOIN projects ...
// Pode ser problemático (carrega tudo sempre, N+1 queries)
```

### Repositórios — o padrão Repository

**No projeto:** [TaskRepository.java](src/main/java/com/taskflow/domain/repository/TaskRepository.java)

```java
// JpaRepository<Entidade, TipoDoId>: 20+ métodos prontos
public interface TaskRepository extends JpaRepository<Task, Long> {

    // DERIVED QUERIES: Spring gera SQL a partir do nome do método
    // findBy + Nome do Campo + Condição
    List<Task> findByProject(Project project);
    List<Task> findByAssignee(User assignee);
    List<Task> findByStatus(TaskStatus status);
    // findBy + Campo1 + And + Campo2
    Optional<Task> findByProjectAndTaskNumber(Project project, Integer number);

    // @Query JPQL: linguagem parecida com SQL mas usa classes Java, não tabelas
    @Query("""
        SELECT t FROM Task t          -- Task é a CLASSE, não a tabela "tasks"
        WHERE t.assignee = :user      -- :user é um parâmetro nomeado
          AND t.dueDate < :today
          AND t.status NOT IN ('DONE', 'CANCELLED')
        ORDER BY t.dueDate
        """)
    List<Task> findOverdueByUser(@Param("user") User user,
                                 @Param("today") LocalDate today);

    // Paginação: retorna Page<T> com metadados (total, página atual, etc.)
    Page<Task> findByProject(Project project, Pageable pageable);
    // Chamada: taskRepo.findByProject(proj, PageRequest.of(0, 10, Sort.by("title")))
    // Resultado: { content: [...], totalElements: 50, totalPages: 5, ... }
}
```

### Flyway — versionamento do banco

Flyway executa scripts SQL em ordem de versão, controlando a evolução do schema.

**No projeto:** [db/migration/](src/main/resources/db/migration/)

```
V1__create_users_table.sql   → executado primeiro, uma única vez
V2__create_projects_table.sql → executado depois
V3__create_tasks_table.sql   → executado por último
```

Flyway guarda o histórico na tabela `flyway_schema_history`.
Se um script já foi executado, nunca roda de novo.
Se você mudar um script já executado, Flyway acusa erro (proteção contra inconsistência).

### @Transactional

```java
// @Transactional: todas as operações de banco são atômicas
// Se qualquer coisa falhar, tudo é revertido (rollback)
@Transactional
public ProjectResponse create(CreateProjectRequest request, User user) {
    // INSERT project
    var project = projectRepository.save(project);
    // INSERT project_members (membro = dono)
    project.addMember(user);
    // Se o segundo falhar → o primeiro também é revertido
    return projectMapper.toResponse(project);
}

// readOnly = true: otimização para operações de leitura
// Hibernate não verifica mudanças (dirty checking) — mais rápido
@Transactional(readOnly = true)
public List<ProjectResponse> findAllByUser(User user) {
    return ...;
}
```

---

## 13. Spring Security

### Fluxo de autenticação web (formulário)

```
Usuário acessa /dashboard
→ Não está autenticado?
→ Spring redireciona para /login
→ Usuário preenche username/senha e faz POST /login
→ Spring verifica: UserDetailsService.loadUserByUsername("joao")
→ Verifica senha com BCrypt
→ Senha ok? Cria sessão, redireciona para /dashboard
→ Senha errada? Redireciona para /login?error=true
```

### Fluxo de autenticação API (JWT)

```
Cliente faz POST /api/auth/login com {"username": "joao", "password": "123"}
→ AuthApiController recebe e chama AuthService.login()
→ AuthenticationManager verifica as credenciais
→ OK? JwtService gera um token JWT
→ Retorna {"token": "eyJ...", "username": "joao"}

Próxima requisição: GET /api/tasks
→ Header: Authorization: Bearer eyJ...
→ JwtAuthFilter intercepta
→ Extrai username do token
→ Carrega User do banco
→ Autentica no SecurityContext
→ Controller executa normalmente
```

### SecurityFilterChain — o que está configurado

**No projeto:** [SecurityConfig.java](src/main/java/com/taskflow/config/SecurityConfig.java)

```java
// CHAIN 1: API (JWT, sem sessão)
@Order(1)  // verificada primeiro
@Bean
public SecurityFilterChain apiChain(HttpSecurity http) {
    return http
        .securityMatcher("/api/**")  // só para URLs que começam com /api/
        .csrf(csrf -> csrf.disable()) // APIs não precisam (tokens JWT já protegem)
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        // STATELESS: não cria sessão no servidor
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/**").permitAll()  // login/register livres
            .requestMatchers("/api/admin/**").hasRole("ADMIN")  // só admin
            .anyRequest().authenticated()  // todo o resto: precisa estar logado
        )
        .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
}

// CHAIN 2: Web (formulário, com sessão)
@Order(2)  // verificada depois (fallback para URLs não capturadas pelo chain 1)
@Bean
public SecurityFilterChain webChain(HttpSecurity http) {
    return http
        .formLogin(form -> form
            .loginPage("/login")           // página de login customizada
            .loginProcessingUrl("/login")  // Spring processa o POST aqui
            .defaultSuccessUrl("/dashboard")  // redireciona após login
            .failureUrl("/login?error=true")  // redireciona após falha
        )
        .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout=true")
            .invalidateHttpSession(true)   // destrói a sessão
            .deleteCookies("JSESSIONID")   // remove o cookie de sessão
        )
        .build();
}
```

### @PreAuthorize — segurança no nível do método

```java
// @EnableMethodSecurity (em SecurityConfig) habilita isso

@PreAuthorize("hasRole('ADMIN')")  // só admin pode chamar
public void adminOnlyMethod() { }

// SpEL (Spring Expression Language) — expressões mais complexas
@PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#id, #user)")
// @projectService → chama o bean projectService
// #id, #user → parâmetros do método
public void delete(Long id, User user) { }
```

---

## 14. JWT

**JWT** (JSON Web Token) é um padrão de token para autenticação stateless (sem sessão).

### Estrutura do JWT

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2FvIiwiaWF0IjoxNjAwMDAwfQ.abc123
│                    │                                          │
Header (base64)      Payload (base64)                           Assinatura
```

```json
// Header: algoritmo de assinatura
{ "alg": "HS256" }

// Payload: dados ("claims")
{
  "sub": "joao",          // subject: quem é o usuário
  "iat": 1600000000,      // issued at: quando foi gerado
  "exp": 1600086400       // expiration: quando expira
}

// Assinatura: Header + Payload assinados com a chave secreta
// Se alguém modificar o payload, a assinatura invalida o token
```

O token é **enviado em cada requisição** no cabeçalho:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

O servidor **não precisa armazenar sessão** — o próprio token contém quem é o usuário.

**No projeto:** [JwtService.java](src/main/java/com/taskflow/security/JwtService.java)

```java
// GERAR token:
public String generateToken(UserDetails user) {
    return Jwts.builder()
        .subject(user.getUsername())   // quem é
        .issuedAt(new Date())          // quando foi criado
        .expiration(new Date(System.currentTimeMillis() + 86400000))  // expira em 24h
        .signWith(getSigningKey())     // assina com a chave secreta
        .compact();                    // serializa para String
}

// VALIDAR token:
public boolean isTokenValid(String token, UserDetails user) {
    String username = extractUsername(token);
    return username.equals(user.getUsername()) && !isTokenExpired(token);
}
```

---

## 15. Testes

Testar é saber que seu código funciona — e continua funcionando quando você mudar algo.

### Pirâmide de testes

```
        /\
       /  \       E2E (Selenium, Playwright) — raros, lentos, caros
      /----\
     /      \     Integração (@SpringBootTest) — médios, sobem contexto Spring
    /--------\
   /          \   Unitários (@ExtendWith Mockito) — muitos, rápidos, isolados
  /____________\
```

### JUnit 5 — estrutura de testes

**No projeto:** [TaskServiceTest.java](src/test/java/com/taskflow/service/TaskServiceTest.java)

```java
@ExtendWith(MockitoExtension.class)  // inicializa Mockito sem subir o Spring
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;  // objeto falso controlado por você

    @InjectMocks
    private TaskService taskService;  // instância REAL, com mocks injetados

    @BeforeEach  // executa antes de CADA teste
    void setUp() {
        // prepara dados de teste
    }

    @Test  // marca o método como teste
    @DisplayName("deve criar tarefa quando usuário é membro")  // nome legível
    void shouldCreateTask() {
        // PADRÃO AAA: Arrange, Act, Assert
        // ou PADRÃO BDD: Given, When, Then

        // GIVEN: configura o comportamento dos mocks
        given(projectRepository.findById(10L)).willReturn(Optional.of(project));
        // "quando alguém chamar findById(10), retorne este projeto"

        // WHEN: executa o método que está testando
        var result = taskService.create(request, member);

        // THEN: verifica o resultado
        assertThat(result).isNotNull();
        assertThat(result.taskKey()).isEqualTo("TEST-1");

        // Verifica se o mock foi chamado
        then(taskRepository).should(times(1)).save(any(Task.class));
        then(taskRepository).should(never()).delete(any());
    }

    @Test
    void shouldThrowWhenUnauthorized() {
        given(projectRepository.findById(10L)).willReturn(Optional.of(project));

        // Testa que a exceção é lançada
        assertThatThrownBy(() -> taskService.create(request, outsider))
            .isInstanceOf(UnauthorizedException.class)
            .hasMessageContaining("não é membro");
    }

    @Nested  // agrupa testes relacionados
    @DisplayName("Testes de atualização de status")
    class StatusTests {
        @Test void test1() { }
        @Test void test2() { }
    }
}
```

### Mockito — objetos falsos controlados

```java
// MOCK: objeto falso com comportamento configurável
@Mock
TaskRepository mockRepo;

// Configurar o comportamento:
given(mockRepo.findById(1L)).willReturn(Optional.of(task));
// "quando findById(1) for chamado, retorne task"

given(mockRepo.findById(99L)).willReturn(Optional.empty());
// "quando findById(99) for chamado, retorne Optional vazio"

given(mockRepo.save(any(Task.class))).willAnswer(i -> i.getArgument(0));
// "quando save() for chamado com qualquer Task, retorne o próprio argumento"

// Verificar se foi chamado:
then(mockRepo).should(times(1)).save(any());    // chamado 1 vez
then(mockRepo).should(never()).delete(any());    // nunca chamado
then(mockRepo).should(atLeast(2)).findById(1L); // chamado 2+ vezes
```

### @WebMvcTest — testando Controllers sem subir tudo

**No projeto:** [TaskApiControllerTest.java](src/test/java/com/taskflow/controller/TaskApiControllerTest.java)

```java
@WebMvcTest(TaskApiController.class)  // sobe APENAS o controller + MVC
class TaskApiControllerTest {

    @Autowired
    MockMvc mockMvc;  // simula requisições HTTP sem servidor real

    @MockBean  // mock gerenciado pelo Spring (diferente de @Mock)
    TaskService taskService;

    @Test
    @WithMockUser(username = "joao")  // simula usuário autenticado
    void shouldReturn200() throws Exception {
        given(taskService.findById(anyLong(), any())).willReturn(sampleTask);

        mockMvc.perform(
            get("/api/tasks/1")              // faz GET /api/tasks/1
                .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())           // verifica HTTP 200
        .andExpect(jsonPath("$.title").value("Tarefa Teste"))  // verifica JSON
        .andExpect(jsonPath("$.taskKey").value("PROJ-1"));
    }

    @Test
    @WithMockUser
    void shouldReturn422WithInvalidData() throws Exception {
        var request = new CreateTaskRequest();
        // título em branco: viola @NotBlank

        mockMvc.perform(
            post("/api/tasks")
                .with(csrf())  // CSRF token necessário para POST
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isUnprocessableEntity());  // HTTP 422
    }
}
```

### Rodar os testes

```bash
./mvnw test                    # roda todos os testes
./mvnw test -pl . -Dtest=TaskServiceTest   # roda só um arquivo
./mvnw test -Dtest=TaskServiceTest#shouldCreateTask  # roda só um método
```

---

## 16. Explicação dos Arquivos

### Estrutura de Pacotes

```
com.taskflow/
├── TaskflowApplication.java      ← ponto de entrada
├── config/                       ← configurações do Spring
│   ├── AppConfig.java            ← habilita features (@EnableCaching, etc.)
│   └── SecurityConfig.java       ← segurança, JWT, login
├── controller/                   ← recebe as requisições HTTP
│   ├── api/                      ← endpoints JSON (/api/**)
│   │   ├── AuthApiController     ← POST /api/auth/login e /register
│   │   ├── ProjectApiController  ← CRUD /api/projects
│   │   └── TaskApiController     ← CRUD /api/tasks
│   └── web/                      ← páginas HTML (Thymeleaf)
│       ├── AuthWebController     ← /login, /register (formulários)
│       ├── DashboardWebController← /dashboard
│       ├── ProjectWebController  ← /projects/**
│       └── TaskWebController     ← /tasks/**
├── domain/                       ← o coração do sistema (regras de negócio)
│   ├── entity/                   ← classes mapeadas para tabelas do banco
│   │   ├── BaseEntity.java       ← id + timestamps (herdado por todos)
│   │   ├── User.java             ← tabela "users"
│   │   ├── Project.java          ← tabela "projects"
│   │   └── Task.java             ← tabela "tasks"
│   ├── enums/                    ← tipos enumerados
│   │   ├── Role.java             ← ADMIN, USER
│   │   ├── TaskStatus.java       ← TODO, IN_PROGRESS, DONE, CANCELLED
│   │   └── TaskPriority.java     ← LOW, MEDIUM, HIGH, CRITICAL
│   └── repository/               ← acesso ao banco (interfaces)
│       ├── UserRepository.java
│       ├── ProjectRepository.java
│       └── TaskRepository.java
├── dto/                          ← objetos de transferência de dados
│   ├── request/                  ← dados que chegam (formulários, API)
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── CreateProjectRequest.java
│   │   └── CreateTaskRequest.java
│   └── response/                 ← dados que saem (JSON, template)
│       ├── AuthResponse.java     ← record: token + dados do usuário
│       ├── UserResponse.java     ← record: dados públicos do usuário
│       ├── ProjectResponse.java  ← record: dados do projeto
│       ├── TaskResponse.java     ← record: dados da tarefa
│       └── DashboardResponse.java
├── exception/                    ← exceções e tratamento centralizado
│   ├── ResourceNotFoundException ← HTTP 404
│   ├── BusinessException         ← HTTP 400
│   ├── UnauthorizedException     ← HTTP 403
│   └── GlobalExceptionHandler    ← captura todas as exceções dos controllers
├── mapper/                       ← converte Entidade ↔ DTO
│   ├── UserMapper.java           ← User → UserResponse
│   ├── ProjectMapper.java        ← Project → ProjectResponse
│   └── TaskMapper.java           ← Task → TaskResponse
├── security/                     ← JWT e filtros de segurança
│   ├── JwtService.java           ← gera e valida tokens JWT
│   └── JwtAuthFilter.java        ← intercepta requisições e valida o JWT
└── service/                      ← lógica de negócio
    ├── AuthService.java          ← login, registro
    ├── ProjectService.java       ← criar, listar, editar projetos
    ├── TaskService.java          ← criar, mover, filtrar tarefas
    ├── DashboardService.java     ← estatísticas para o dashboard
    └── ScheduledJobService.java  ← tarefas periódicas (@Scheduled)
```

### Por que essa separação em camadas?

```
Requisição HTTP
     ↓
[Controller]  → recebe dados, valida formato, chama o service
     ↓
[Service]     → lógica de negócio, regras, orquestra repositórios
     ↓
[Repository]  → acessa o banco de dados
     ↓
[Entity]      → representa os dados no banco
```

**Cada camada tem uma única responsabilidade** (Princípio da Responsabilidade Única).
Isso facilita testar cada parte isoladamente.

### Por que DTOs separados de Entidades?

```java
// ENTIDADE: representa o banco — tem TUDO
class User {
    private String username;
    private String password;  // senha em hash!
    private String email;
    private Role role;
    private List<Project> projects;  // pode ser lazy, gera N+1
}

// DTO de RESPOSTA: só o que o cliente precisa ver
record UserResponse(Long id, String username, String email, String fullName) {}
// Não expõe: senha, projetos, campos internos
```

---

## Conceitos Cobrados em Entrevistas

Com base no projeto, você já domina:

### Core Java
- [x] OOP (Herança, Interfaces, Encapsulamento, Polimorfismo)
- [x] Generics (`<T>`, `Function<Claims, T>`)
- [x] Streams e Lambdas (`filter`, `map`, `collect`, `sorted`, `limit`)
- [x] Optional (`orElseThrow`, `flatMap`, `map`)
- [x] Enums com comportamento
- [x] Records (Java 16+)
- [x] Switch expressions (Java 14+)
- [x] Text blocks (Java 13+)
- [x] `var` (Java 10+)
- [x] Tratamento de exceções customizadas

### Spring Boot
- [x] Auto-configuration
- [x] Injeção de Dependência e IoC
- [x] @Transactional (ACID, readOnly)
- [x] @Cacheable / @CacheEvict
- [x] @Scheduled (jobs periódicos)
- [x] Bean Validation (@Valid, @NotBlank, @Size)
- [x] Profiles (dev, test)

### Spring MVC
- [x] REST API completa (GET, POST, PUT, PATCH, DELETE)
- [x] ResponseEntity e códigos HTTP
- [x] @RequestBody, @PathVariable, @RequestParam
- [x] GlobalExceptionHandler com ProblemDetail
- [x] Paginação (Pageable, Page<T>)

### Spring Security
- [x] JWT (geração, validação, extração de claims)
- [x] BCrypt (hash de senha)
- [x] SecurityFilterChain (Spring Security 6 — sem WebSecurityConfigurerAdapter)
- [x] @PreAuthorize
- [x] Dupla cadeia (API stateless + Web com sessão)

### Spring Data JPA
- [x] Entidades e relacionamentos (OneToMany, ManyToOne, ManyToMany)
- [x] Lazy vs Eager loading
- [x] Derived queries
- [x] @Query (JPQL e native)
- [x] Flyway migrations
- [x] Auditoria automática (@CreatedDate, @LastModifiedDate)

### Testes
- [x] JUnit 5 (@Test, @BeforeEach, @Nested, @DisplayName)
- [x] Mockito (given/when/then, verify)
- [x] AssertJ (assertThat fluente)
- [x] @WebMvcTest + MockMvc
- [x] @SpringBootTest (integração)

### Design Patterns
- [x] Builder (Lombok @Builder)
- [x] Repository
- [x] DTO (Data Transfer Object)
- [x] Strategy (authentication providers)
- [x] Factory Method (AuthResponse.of())
- [x] Template Method (OncePerRequestFilter)
