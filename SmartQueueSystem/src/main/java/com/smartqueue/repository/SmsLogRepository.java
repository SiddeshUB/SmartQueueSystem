package com.smartqueue.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartqueue.model.SmsLog;

public interface SmsLogRepository extends JpaRepository<SmsLog, Long> {
	List<SmsLog> findByTimestampBefore(LocalDateTime cutoff);
	long countByStatus(String status);
	List<SmsLog> findTop5ByOrderByTimestampDesc();
	List<SmsLog> findTop10ByOrderByTimestampDesc();
}
