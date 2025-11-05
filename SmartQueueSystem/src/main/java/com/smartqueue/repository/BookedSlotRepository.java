package com.smartqueue.repository;

import com.smartqueue.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookedSlotRepository extends JpaRepository<Slot, Long> {
    List<Slot> findByStoreId(Long storeId);
    List<Slot> findByUserId(Long userId);
    List<Slot> findByStoreIdAndDateAndStatus(Long storeId, LocalDate date, String status);
}
