package com.example.rtrs.springapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rtrs.springapp.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
