package com.example.demoproject1loginpage.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demoproject1loginpage.domain.User;
import com.example.demoproject1loginpage.domain.Role;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    long countByRole(Role role);
}
