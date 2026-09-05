# TaskFlow

Sistema de gerenciamento de projetos e tarefas (estilo Jira/Trello simplificado), construído em **Java 17** e **Spring Boot 3**. Expõe tanto uma **API REST** quanto uma **interface web** (Thymeleaf) a partir do mesmo backend, com dois modelos de autenticação convivendo lado a lado: JWT para a API e sessão para a web.

## Sobre o projeto

Cada usuário pode criar projetos, convidar membros e organizar o trabalho em tarefas com status, prioridade, responsável e prazo. O fluxo de status das tarefas segue uma máquina de estados explícita (`TODO → IN_PROGRESS → IN_REVIEW → DONE`, com `CANCELLED` como saída em qualquer ponto não terminal), então uma tarefa não pode pular etapas arbitrariamente.

Além de ser uma aplicação funcional, o repositório também serve como material de estudo do ecossistema Java/Spring: [CONCEPTS.md](CONCEPTS.md) mapeia cada conceito (Core Java, Spring Boot, Spring MVC, Spring Security, JPA/Hibernate, testes, design patterns) ao arquivo onde ele é aplicado.

## Domínio

- **User** — implementa `UserDetails` diretamente (integração nativa com Spring Security); tem papel `ADMIN` ou `USER`, pode ser dono (`owner`) de vários projetos e membro de outros.
- **Project** — tem um dono, uma lista de membros (`ManyToMany`) e uma lista de tarefas (`OneToMany`, com `cascade` e `orphanRemoval`). Identificado por um `code` curto e único (ex.: `PROJ`).
- **Task** — pertence a um projeto, tem um `reporter` (quem criou) e um `assignee` opcional (`Optional`), `status`, `priority`, `dueDate` e `storyPoints`. É numerada sequencialmente dentro do projeto, formando uma chave tipo `PROJ-1`, `PROJ-2` (`getTaskKey()`).

### Transições de status

```
TODO ──────► IN_PROGRESS ──────► IN_REVIEW ──────► DONE
  │               │  ▲                │
  └──► CANCELLED ◄┘  └── TODO ◄───────┘
```

A regra vive no próprio enum `TaskStatus.canTransitionTo(...)`; tentar uma transição inválida lança `IllegalStateException`.

## Funcionalidades

- Registro e login de usuários (senha com BCrypt, força 12)
- Emissão de JWT no login (`/api/auth/login`) para consumo da API
- CRUD de projetos, com dono e membros
- CRUD de tarefas, com filtros por projeto, status, prioridade e responsável, e paginação
- Atualização parcial de status de tarefa (`PATCH /api/tasks/{id}/status`), validando a transição
- Listagem de tarefas em atraso (`isOverdue()`: prazo vencido e status não terminal)
- Estatísticas de tarefas por status, por projeto
- Job agendado diário (relatório de tarefas) e job periódico a cada 30 min (`ScheduledJobService`)
- Autorização por papel com `@PreAuthorize` (ex.: rotas `/api/admin/**` e `/admin/**` exigem `ROLE_ADMIN`)
- Erros padronizados no formato `ProblemDetail` (RFC 7807) via `@ControllerAdvice`

## Stack

| Camada | Tecnologia |
|---|---|
| Linguagem / runtime | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Web | Spring MVC — `@RestController` (API) + `@Controller`/Thymeleaf (web) |
| Segurança | Spring Security 6, JWT (`jjwt`), BCrypt |
| Persistência | Spring Data JPA / Hibernate, PostgreSQL |
| Migrações | Flyway |
| Cache | Caffeine (`@Cacheable`/`@CacheEvict`) |
| Mapeamento objeto↔DTO | MapStruct |
| Boilerplate | Lombok |
| Testes | JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers, H2 |
| Observabilidade | Spring Boot Actuator |
| Empacotamento | Docker (build multi-stage), Docker Compose |

## Arquitetura

Fluxo padrão de uma requisição: `Controller → Service → Repository`, com DTOs na entrada/saída e mapeamento via MapStruct.

```
Controller (api/ ou web/)
      │  DTO de request (@Valid)
      ▼
   Service            ← regra de negócio, @Transactional, @PreAuthorize, @Cacheable
      │  Entity
      ▼
  Repository (Spring Data JPA)
      │
      ▼
  PostgreSQL (schema versionado via Flyway)
```

### Autenticação: duas security chains

O projeto define **duas `SecurityFilterChain`** (`SecurityConfig`), roteadas por `securityMatcher`:

1. **`/api/**`** (`@Order(1)`) — stateless, sem CSRF, autenticação via `JwtAuthFilter` (Bearer token). `/api/auth/**` é público; o resto exige token válido.
2. **Demais rotas** (`@Order(2)`) — form login tradicional com sessão (`JSESSIONID`), CSRF habilitado, usada pela interface Thymeleaf (`/login`, `/dashboard`, `/projects`, `/tasks`).

Isso permite que a mesma aplicação sirva um SPA/cliente externo via API e, ao mesmo tempo, uma UI server-side renderizada, cada uma com o modelo de sessão apropriado.

## Estrutura do projeto

```
src/main/java/com/taskflow
├── config              # Security config e configuração geral (cache, etc.)
├── controller
│   ├── api              # REST controllers (@RestController)
│   └── web               # Controllers Thymeleaf (@Controller)
├── domain
│   ├── entity            # Entidades JPA (User, Project, Task, BaseEntity)
│   ├── enums              # Role, TaskStatus, TaskPriority
│   └── repository         # Spring Data JPA repositories
├── dto
│   ├── request            # DTOs de entrada (records)
│   └── response            # DTOs de saída (records)
├── exception             # Exceções de negócio + GlobalExceptionHandler
├── mapper                # Mappers MapStruct (Entity ↔ DTO)
├── security              # JwtService e JwtAuthFilter
└── service               # Regras de negócio (Auth, Project, Task, Dashboard, Scheduled)

src/main/resources
├── application.yml       # Config (perfis default e test)
├── db/migration          # Scripts Flyway (V1, V2, V3)
├── static/                # CSS e JS da interface web
└── templates/             # Views Thymeleaf (auth, dashboard, projects, tasks)
```

## Como rodar

### Com Docker Compose (recomendado)

```bash
docker-compose up --build
```

Sobe o PostgreSQL e a aplicação. A aplicação fica disponível em `http://localhost:8080`.

### Local

```bash
# 1. Subir apenas o banco PostgreSQL
docker-compose up -d postgres

# 2. Rodar a aplicação (aplica as migrações Flyway automaticamente)
./mvnw spring-boot:run

# 3. Rodar os testes (usa H2 em memória, perfil "test")
./mvnw test
```

### Acessos

| Recurso | URL |
|---|---|
| Interface web | http://localhost:8080/login |
| API (login) | http://localhost:8080/api/auth/login |
| Actuator (health) | http://localhost:8080/actuator/health |

**Credenciais padrão:** `admin` / `Admin@123`

## API

Todas as rotas de recurso (exceto `/api/auth/**`) exigem header `Authorization: Bearer <token>`, obtido em `/api/auth/login`.

```
POST   /api/auth/register
POST   /api/auth/login

GET    /api/projects
GET    /api/projects/{id}
POST   /api/projects
PUT    /api/projects/{id}
DELETE /api/projects/{id}
POST   /api/projects/{projectId}/members/{userId}

GET    /api/tasks?projectId=&status=&priority=&assigneeId=&page=&size=
GET    /api/tasks/{id}
POST   /api/tasks
PUT    /api/tasks/{id}
PATCH  /api/tasks/{id}/status?newStatus=
DELETE /api/tasks/{id}
GET    /api/tasks/overdue
GET    /api/tasks/stats?projectId=
```

Erros seguem o formato `ProblemDetail` (RFC 7807), retornado pelo `GlobalExceptionHandler`.

## Interface web

Além da API, há uma UI server-side renderizada com Thymeleaf, autenticada por sessão (form login):

- `/login`, `/register` — autenticação
- `/dashboard` — visão geral com estatísticas
- `/projects`, `/projects/{id}` — listagem e detalhe de projetos
- `/tasks/{id}` — detalhe de tarefa, formulários de criação/edição

## Testes

```bash
./mvnw test
```

- **Unitários** (`service/`) — Mockito + AssertJ, estilo BDD (given/when/then)
- **Controller** (`@WebMvcTest` + MockMvc) — testa a camada web isolada, com `@WithMockUser`
- **Integração** (`@SpringBootTest`) — sobe o contexto completo com Testcontainers/PostgreSQL, perfil `test`

## Docker

O `Dockerfile` usa build multi-stage: uma imagem `eclipse-temurin:17-jdk-alpine` compila o projeto com Maven, e a imagem final usa apenas `eclipse-temurin:17-jre-alpine`, rodando como usuário não-root, com flags de JVM ajustadas para containers (`-XX:MaxRAMPercentage=75.0`).
