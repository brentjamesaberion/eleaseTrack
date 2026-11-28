package com.eleasetrack.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // Spring reads the method NAME and writes the SQL for us:
    // SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);

    Optional<User> findByTenantId(Long tenantId);
}
