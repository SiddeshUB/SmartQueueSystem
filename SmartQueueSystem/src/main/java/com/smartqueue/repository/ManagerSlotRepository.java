package com.smartqueue.repository;

import com.smartqueue.model.Slots;
import com.smartqueue.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ManagerSlotRepository extends JpaRepository<Slots, Long> {
    List<Slots> findByStore(Store store);
    List<Slots> findByStoreAndDate(Store store, LocalDate date);
}
