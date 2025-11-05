package com.smartqueue.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartqueue.model.StoreManager;

public interface StoreManagerRepository extends JpaRepository<StoreManager, Long> {
    Optional<StoreManager> findByEmail(String email);
}



