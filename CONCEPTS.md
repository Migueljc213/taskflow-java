# TaskFlow — Mapa de Conceitos Java

Use este arquivo como guia de estudo: cada conceito está linkado ao arquivo onde é demonstrado.

---

## Core Java

| Conceito | Onde está |
|----------|-----------|
| **Enums com comportamento** (métodos, switch expression) | `domain/enums/TaskStatus.java` |
| **Records** (Java 16+, DTOs imutáveis) | `dto/response/AuthResponse.java`, `TaskResponse.java` |
| **Generics** (`<T>`) | `security/JwtService.java` — método `extractClaim<T>` |
| **Optional** | `service/TaskService.java` — assignee nullable |
| **Streams + Lambda** | `service/DashboardService.java`, `service/TaskService.java` |
| **Method References** (`::`) | `service/TaskService.java` — `taskMapper::toResponse` |
| **Text Blocks** (Java 13+) | `domain/repository/ProjectRepository.java` — JPQL |
| **Switch Expressions** | `domain/enums/TaskStatus.java` — `canTransitionTo` |
| **Herança** | `domain/entity/BaseEntity.java` → `User`, `Project`, `Task` |
| **Interfaces** | `UserDetails`, `UserRepository extends JpaRepository` |
| **Functional Interfaces** | `JwtService` — `Function<Claims, T>` |
| **Varargs / Builder Pattern** | Lombok `@Builder` em todas as entidades |

---

## Spring Boot

| Conceito | Onde está |
|----------|-----------|
| **Auto-configuration** | `TaskflowApplication.java` — `@SpringBootApplication` |
| **Dependency Injection** | Todos os services — `@RequiredArgsConstructor` |
| **@ConfigurationProperties** | `application.yml` + `@Value` em `JwtService` |
| **Profiles** (`dev`/`test`) | `application.yml` — seção `---` |
| **@Scheduled** | `service/ScheduledJobService.java` |
| **@Cacheable / @CacheEvict** | `service/ProjectService.java` |
| **@Transactional** | Todos os services |
| **Spring Events** | (extensão futura — base está em `AppConfig`) |

---

## Spring MVC

| Conceito | Onde está |
|----------|-----------|
| **@RestController** | `controller/api/` |
| **@Controller + Thymeleaf** | `controller/web/` |
| **@RequestBody / @PathVariable / @RequestParam** | `TaskApiController.java` |
| **@Valid + BindingResult** | `AuthWebController.java`, `ProjectWebController.java` |
| **ResponseEntity** | Todos os API controllers |
| **ProblemDetail (RFC 7807)** | `exception/GlobalExceptionHandler.java` |
| **@ControllerAdvice** | `exception/GlobalExceptionHandler.java` |
| **Paginação (Pageable)** | `TaskApiController.java` — `@PageableDefault` |
| **RedirectAttributes / Flash** | `AuthWebController.java` |

---

## Spring Security

| Conceito | Onde está |
|----------|-----------|
| **SecurityFilterChain** | `config/SecurityConfig.java` |
| **JWT Authentication** | `security/JwtService.java`, `JwtAuthFilter.java` |
| **UserDetails** | `domain/entity/User.java` |
| **BCrypt** | `config/SecurityConfig.java` |
| **@PreAuthorize** | `service/ProjectService.java` |
| **@AuthenticationPrincipal** | Todos os controllers autenticados |
| **Roles** | `domain/enums/Role.java` + `SecurityConfig` |
| **CSRF** | Desabilitado para API, habilitado para Web |
| **Session vs Stateless** | Dual chain: API stateless, Web com sessão |

---

## Spring Data JPA / Hibernate

| Conceito | Onde está |
|----------|-----------|
| **@Entity / @Table** | `domain/entity/` |
| **Relacionamentos** | `User` (OneToMany, ManyToMany), `Task` (ManyToOne) |
| **Cascade / OrphanRemoval** | `Project.tasks` |
| **Auditoria automática** | `BaseEntity.java` — `@CreatedDate` |
| **Derived Queries** | `UserRepository` — `findByUsername` |
| **@Query (JPQL)** | `ProjectRepository`, `TaskRepository` |
| **Native Query** | `UserRepository.findAllAdmins()` |
| **Paginação** | `TaskRepository.findByProjectWithFilters` |
| **Lazy / Eager Loading** | `@ManyToOne(fetch = FetchType.LAZY)` |
| **Flyway Migrations** | `resources/db/migration/V1, V2, V3` |

---

## Testes

| Conceito | Onde está |
|----------|-----------|
| **@ExtendWith(MockitoExtension)** | `service/TaskServiceTest.java` |
| **@InjectMocks / @Mock** | `service/TaskServiceTest.java` |
| **BDD Style (given/when/then)** | `service/TaskServiceTest.java` |
| **AssertJ** | `assertThat(...).isInstanceOf(...)` |
| **@Nested** | `service/TaskServiceTest.java` |
| **@WebMvcTest** | `controller/TaskApiControllerTest.java` |
| **MockMvc** | `controller/TaskApiControllerTest.java` |
| **@WithMockUser** | `controller/TaskApiControllerTest.java` |
| **@SpringBootTest (integração)** | `integration/TaskFlowIntegrationTest.java` |
| **@ActiveProfiles("test")** | `integration/TaskFlowIntegrationTest.java` |

---

## Design Patterns

| Pattern | Onde está |
|---------|-----------|
| **Builder** | Todas as entidades com Lombok `@Builder` |
| **Repository** | `domain/repository/` |
| **Service Layer** | `service/` |
| **DTO (Data Transfer Object)** | `dto/request/` e `dto/response/` |
| **Factory Method** | `AuthResponse.of(...)` |
| **Template Method** | `OncePerRequestFilter` em `JwtAuthFilter` |
| **Strategy** | `AuthenticationProvider` em `SecurityConfig` |
| **Composite** | `SecurityFilterChain` com múltiplas regras |

---

## Como rodar

```bash
# 1. Subir banco PostgreSQL com Docker
docker-compose up -d postgres

# 2. Rodar a aplicação
./mvnw spring-boot:run

# 3. Acessar
# Web UI: http://localhost:8080/login
# API:    http://localhost:8080/api/auth/login
# Actuator: http://localhost:8080/actuator/health

# 4. Rodar testes
./mvnw test

# 5. Subir tudo com Docker
docker-compose up --build
```

## Credenciais padrão
- Username: `admin`
- Senha: `Admin@123`
