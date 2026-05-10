package com.taskflow.domain.repository;

import com.taskflow.domain.entity.Project;
import com.taskflow.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByCode(String code);

    boolean existsByCode(String code);

    // Projetos onde o usuário é dono OU membro
    @Query("""
            SELECT DISTINCT p FROM Project p
            WHERE p.active = true
              AND (p.owner = :user OR :user MEMBER OF p.members)
            ORDER BY p.createdAt DESC
            """)
    List<Project> findAllByUser(@Param("user") User user);

    // Demonstra paginação com Spring Data
    @Query("""
            SELECT DISTINCT p FROM Project p
            WHERE p.active = true
              AND (p.owner = :user OR :user MEMBER OF p.members)
            """)
    Page<Project> findAllByUserPaged(@Param("user") User user, Pageable pageable);

    // Text blocks Java 13+: SQL legível
    @Query("""
            SELECT p FROM Project p
            WHERE p.active = true
              AND LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
              AND (p.owner = :user OR :user MEMBER OF p.members)
            """)
    List<Project> searchByNameAndUser(@Param("search") String search, @Param("user") User user);
}
