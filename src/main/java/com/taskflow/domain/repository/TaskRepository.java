package com.taskflow.domain.repository;

import com.taskflow.domain.entity.Project;
import com.taskflow.domain.entity.Task;
import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.TaskPriority;
import com.taskflow.domain.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectOrderByCreatedAtDesc(Project project);

    Page<Task> findByProject(Project project, Pageable pageable);

    List<Task> findByAssignee(User assignee);

    Optional<Task> findByProjectAndTaskNumber(Project project, Integer taskNumber);

    // Próximo número de tarefa no projeto
    @Query("SELECT COALESCE(MAX(t.taskNumber), 0) + 1 FROM Task t WHERE t.project = :project")
    Integer nextTaskNumber(@Param("project") Project project);

    // Tarefas atrasadas
    @Query("""
            SELECT t FROM Task t
            WHERE t.assignee = :user
              AND t.dueDate < :today
              AND t.status NOT IN ('DONE', 'CANCELLED')
            ORDER BY t.dueDate
            """)
    List<Task> findOverdueByUser(@Param("user") User user, @Param("today") LocalDate today);

    // Filtro combinado com múltiplos parâmetros opcionais
    @Query("""
            SELECT t FROM Task t
            WHERE t.project = :project
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:assigneeId IS NULL OR t.assignee.id = :assigneeId)
            ORDER BY t.priority DESC, t.createdAt DESC
            """)
    Page<Task> findByProjectWithFilters(
            @Param("project") Project project,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("assigneeId") Long assigneeId,
            Pageable pageable
    );

    // Contagem por status para dashboard
    @Query("SELECT t.status, COUNT(t) FROM Task t WHERE t.project = :project GROUP BY t.status")
    List<Object[]> countByStatusForProject(@Param("project") Project project);

    long countByProjectAndStatus(Project project, TaskStatus status);
}
