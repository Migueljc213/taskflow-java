package com.taskflow.domain.repository;

import com.taskflow.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

// Spring Data JPA: métodos automáticos a partir do nome
// Demonstra: derived queries, JPQL, @Query
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Derived query: Spring gera SQL automaticamente
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // JPQL customizado: busca usuários ativos
    @Query("SELECT u FROM User u WHERE u.active = true ORDER BY u.fullName")
    List<User> findAllActive();

    // Native query: quando JPQL não é suficiente
    @Query(value = "SELECT * FROM users WHERE role = 'ADMIN'", nativeQuery = true)
    List<User> findAllAdmins();
}
