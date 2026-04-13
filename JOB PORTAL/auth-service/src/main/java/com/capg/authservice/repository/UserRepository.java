package com.capg.authservice.repository;

import com.capg.authservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Provides database access for the User entity using Spring Data JPA.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their email address, ignoring case sensitivity.
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Checks if a user already exists in the database with the given email.
     */
    boolean existsByEmailIgnoreCase(String email);
}
