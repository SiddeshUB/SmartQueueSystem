package com.smartqueue.repository;

import com.smartqueue.model.Slot;
import com.smartqueue.model.Store;
import com.smartqueue.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot, Long> {
	List<Slot> findByDateAndStatus(LocalDate date, String status);
    List<Slot> findByStoreAndDate(Store store, LocalDate date);
	long countByDate(LocalDate date);
	long countByDateAndStatus(LocalDate date, String status);
	List<Slot> findByUser(User user);
	List<Slot> findByStoreId(Long storeId);
	List<Slot> findByStore_Manager_Id(Long managerId);
	 List<Slot> findByStore(Store store);
	 List<Slot> findByStoreIdAndDate(Long storeId, LocalDate date);
	 List<Slot> findByStoreIdAndDateAndTimeBetween(Long storeId, LocalDate date, LocalTime start, LocalTime end);
	    @Query("SELECT s FROM Slot s WHERE s.store.id = :storeId AND s.date = :date AND s.status = 'AVAILABLE'")
	    List<Slot> findAvailableSlots(Long storeId, LocalDate date);
	    boolean existsByStoreIdAndDateAndTime(Long storeId, LocalDate date, java.time.LocalTime time);
	    List<Slot> findByStoreIdAndDateAndStatus(Long storeId, LocalDate date, String status);
	    List<Slot> findByStoreIdAndDateAndStatusIn(Long storeId, LocalDate date, List<String> statuses);
	    
	    long countByStoreIdAndDateAndStatus(Long storeId, LocalDate date, String status);

	    long countByStoreIdAndDateBetweenAndStatus(Long storeId, LocalDate start, LocalDate end, String status);

	    @Query("SELECT s.status, COUNT(s) FROM Slot s WHERE s.store.id = :storeId GROUP BY s.status")
	    List<Object[]> countSlotsByStatus(Long storeId);
}


