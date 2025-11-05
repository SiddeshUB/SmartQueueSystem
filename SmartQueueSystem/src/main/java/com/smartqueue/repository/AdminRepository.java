package com.smartqueue.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartqueue.model.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByUsernameAndPassword(String username, String password);
}

