package com.smart.finance.repository;

import com.smart.finance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for User entity.
 *
 * Interview points:
 * - JpaRepository<User, Long> gives us: save(), findById(), findAll(), deleteById(), count() etc.
 * - Optional<User> prevents NullPointerException — forces caller to handle "not found" explicitly
 * - Spring reads method names like "findByUsername" and auto-generates:
 *   SELECT * FROM users WHERE username = ?
 * - No implementation class needed — Spring creates a proxy at runtime
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
