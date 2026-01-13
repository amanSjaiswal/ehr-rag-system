package com.medrag.ehr_rag_system.repository;
import com.medrag.ehr_rag_system.entity.User;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    // Spring Data JPA automatically implements this method based on the name!
    Optional<User> findByUsername(String username);
}
